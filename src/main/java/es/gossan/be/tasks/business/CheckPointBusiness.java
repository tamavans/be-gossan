package es.gossan.be.tasks.business;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.common.dto.app.bi.facturacion.PeriodosBIDTO;
import es.gossan.common.dto.app.ge.query.ResultadosQuery;
import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.app.gs.param.ParamGSDTO;
import es.gossan.common.dto.app.re.informes.FieldItemDTO;
import es.gossan.common.dto.app.re.informes.InformesREDTO;
import es.gossan.common.dto.app.re.informes.ReportingDTO;
import es.gossan.common.dto.app.re.informes.TipoInformeREDTO;
import es.gossan.common.dto.app.re.informes.TipoReportingEnum;
import es.gossan.common.dto.core.StreamDTO;
import es.gossan.common.dto.mail.FileDTO;
import es.gossan.common.dto.mail.MailDTO;
import es.gossan.common.dto.system.ColumnModel;
import es.gossan.common.dto.system.DiskDTO;
import es.gossan.common.utils.Constantes;
import es.gossan.common.utils.UtilsEnum;
import es.gossan.common.utils.conn.ConnectionProfileEnum;
import es.gossan.kernel.app.bi.facturacion.business.IPeriodosBIBusiness;
import es.gossan.kernel.app.re.informes.business.IInformesREBusiness;
import es.gossan.kernel.app.re.informes.business.IReportingBusiness;
import es.gossan.kernel.app.re.informes.business.ReportingParserFacade;
import es.gossan.kernel.config.IContextApp;
import es.gossan.kernel.core.utils.IUtilsMessages;
import es.gossan.kernel.system.business.ISystemInfoBusiness;
import es.gossan.kernel.system.communication.mail.business.IMailBusiness;
import es.gossan.kernel.system.param.business.IParamGSBusiness;
import es.gossan.kernel.system.util.FSync;

@Component("checkPointBusiness")
@RequestScope
public class CheckPointBusiness implements ITasksBusiness {

    private static final Logger logger = LoggerFactory.getLogger(CheckPointBusiness.class);

    private static final String ETIQUETA_HTML_TABLE_INICIAL = "<table>";
    private static final String ETIQUETA_HTML_TABLE_FINAL = "</table>";
    private static final String ETIQUETA_HTML_TR_INICIAL = "<tr>";
    private static final String ETIQUETA_HTML_TR_FINAL = "</tr>";
    private static final String ETIQUETA_HTML_THEAD_INICAL = "<thead>";
    private static final String ETIQUETA_HTML_THEAD_FINAL = "</thead>";
    private static final String ETIQUETA_HTML_P_INICIAL = "<p>";
    private static final String ETIQUETA_HTML_P_FINAL = "</p>";
    private static final String ETIQUETA_HTML_TD_INICIAL = "<td>";
    private static final String ETIQUETA_HTML_TD_FINAL = "</td>";
    private static final String ETIQUETA_HTML_TH_INICIAL = "<th>";
    private static final String ETIQUETA_HTML_TH_FINAL = "</th>";
    private static final String ETIQUETA_HTML_H2_INICIAL = "<h2>";
    private static final String ETIQUETA_HTML_H2_FINAL = "</h2>";

    private static final long TIPO_INFORME_CHECK_POINT = 1;
    private static final String KEY_COD_PERIODO = "COD_PERIODO";

    private final IContextApp contextApp;
    private final IMailBusiness mailBusiness;
    private final IParamGSBusiness paramGSBusiness;
    private final IInformesREBusiness informesREBusiness;
    private final IReportingBusiness reportingBusiness;
    private final IPeriodosBIBusiness periodosBIBusiness;
    private final ISystemInfoBusiness systemInfoBusiness;
    private final IUtilsMessages utilsMessages;

    @Autowired
    public CheckPointBusiness(//
            IContextApp contextApp, //
            IMailBusiness mailBusiness, //
            IParamGSBusiness paramGSBusiness, //
            IInformesREBusiness informesREBusiness, //
            IReportingBusiness reportingBusiness, //
            IPeriodosBIBusiness periodosBIBusiness, //
            ISystemInfoBusiness systemInfoBusiness, //
            IUtilsMessages utilsMessages //
    ) {
        super();
        this.contextApp = contextApp;
        this.mailBusiness = mailBusiness;
        this.paramGSBusiness = paramGSBusiness;
        this.informesREBusiness = informesREBusiness;
        this.reportingBusiness = reportingBusiness;
        this.periodosBIBusiness = periodosBIBusiness;
        this.systemInfoBusiness = systemInfoBusiness;
        this.utilsMessages = utilsMessages;
    }

    private static final FSync<ConnectionProfileEnum, ConnectionProfileEnum, Object> runSync = new FSync<>();

    @Override
    public void run() {
        try {
            if (!contextApp.isValidConnectionProfile()) {
                logger.info("Perfil de conexión no válido {}", contextApp.getProfile());
                return;
            }

            runSync.execute(contextApp.getProfile(), contextApp.getProfile(), connectionProfile -> {
                try {
                    logger.info("Inicio perfil {}.", connectionProfile.name());

                    String checkPointMail = null;

                    ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.CHECK_POINT_MAIL);
                    if (param != null && !StringUtils.isBlank(param.getValor()))
                        checkPointMail = param.getValor();

                    if (StringUtils.isBlank(checkPointMail)) {
                        logger.info("Parámetro {} is blank.", FinalParamGSEnum.CHECK_POINT_MAIL);
                        return null;
                    }

                    logger.info("Parámetro {}: {}.", FinalParamGSEnum.CHECK_POINT_MAIL, checkPointMail);

                    StringBuilder stringBuild = new StringBuilder();
                    List<FileDTO> adjuntos = new ArrayList<>();

                    stringBuild.append(ETIQUETA_HTML_H2_INICIAL).append("PERFIL: ").append(connectionProfile.name()).append(ETIQUETA_HTML_H2_FINAL);

                    // La información del estado del disco y table space solo se muestra para el perfil de conexión DEFAULT
                    if (connectionProfile == ConnectionProfileEnum.DEFAULT) {
                        imprimeDisk(stringBuild, systemInfoBusiness.loadDiskData(), "Discos");
                        imprimeDisk(stringBuild, systemInfoBusiness.loadTableSpaceData(), "TableSpace");
                    }

                    List<ResultadosQuery> listResultadoQuery = systemInfoBusiness.querysInfoSystem();

                    if (!listResultadoQuery.isEmpty()) {
                        imprimeConsultas(stringBuild, listResultadoQuery);
                    }

                    InformesREDTO filtro = new InformesREDTO();

                    filtro.setTipo(new TipoInformeREDTO(TIPO_INFORME_CHECK_POINT, null));
                    filtro.setIndDescatalogado(0);

                    List<InformesREDTO> listInformes = informesREBusiness.find(filtro);

                    List<PeriodosBIDTO> listPeriodos = periodosBIBusiness.obtenerPeriodoActual(null);

                    if (listInformes != null && !listInformes.isEmpty()) {

                        for (InformesREDTO informesLoop : listInformes) {

                            logger.info("Generando informe {}.", informesLoop.getFichero());

                            ReportingDTO reporting = new ReportingDTO();

                            reporting.setName(informesLoop.getFichero());
                            reporting.setTipo(TipoReportingEnum.PDF);
                            reporting.setFieldItem(ReportingParserFacade.instance
                                    .getParser(new ByteArrayInputStream(informesLoop.getInforme().getBytes(StandardCharsets.UTF_8)), utilsMessages)
                                    .parserData());

                            for (PeriodosBIDTO periodoLoop : listPeriodos) {

                                // Establecemos el código del periodo si existe un parámetros con ese nombre.
                                if (reporting.getFieldItem() != null && !reporting.getFieldItem().isEmpty()) {

                                    for (FieldItemDTO fieldItemLoop : reporting.getFieldItem()) {

                                        if (StringUtils.equalsIgnoreCase(fieldItemLoop.getName(), KEY_COD_PERIODO)) {
                                            fieldItemLoop.setValue(String.valueOf(periodoLoop.getId()));
                                        }
                                    }
                                }

                                StreamDTO stream = reportingBusiness.generarInforme(reporting);

                                if (stream != null) {
                                    FileDTO attachement = new FileDTO();
                                    attachement.setName(connectionProfile.name() + "_P" + periodoLoop.getId() + "_"
                                            + StringUtils.split(informesLoop.getFichero(), ".")[0] + ".pdf");
                                    attachement.setData(stream.getStream());

                                    adjuntos.add(attachement);
                                }
                            }
                        }
                    }

                    MailDTO mailDto = new MailDTO();

                    Map<String, String> paramsTemplate = new HashMap<>();

                    paramsTemplate.put("datos", stringBuild.toString());
                    paramsTemplate.put("fecha", new SimpleDateFormat(Constantes.DateFormat.EU_DATE).format(new Date()));

                    mailDto.setTemplate(new FileDTO(Constantes.Mail.Templates.TEMPLATE_DISK_CHECKPOINT));
                    mailDto.setSubject("CheckPoint");
                    mailDto.setMails(Arrays.asList(UtilsEnum.instance.tokenizer(checkPointMail)));
                    mailDto.setParamsTemplate(paramsTemplate);
                    mailDto.setAttachements(adjuntos);

                    logger.info("Enviando email...");

                    mailBusiness.configFromSystem();
                    mailBusiness.sendMail(mailDto);

                    logger.info("Email enviado con éxito.");
                } catch (Exception e) {
                    logger.error(e.getMessage(), e);
                } finally {
                    logger.info("Fin perfil {}.", connectionProfile.name());
                }

                return null;
            });
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }
    }

    private void imprimeDisk(StringBuilder sbuild, List<DiskDTO> datos, String name) {
        sbuild.append(ETIQUETA_HTML_H2_INICIAL).append(name).append(ETIQUETA_HTML_H2_FINAL);

        if (datos != null && !datos.isEmpty()) {
            sbuild.append(ETIQUETA_HTML_TABLE_INICIAL);
            sbuild.append(ETIQUETA_HTML_THEAD_INICAL);
            sbuild.append(ETIQUETA_HTML_TH_INICIAL).append(name).append(ETIQUETA_HTML_TH_FINAL);
            sbuild.append(ETIQUETA_HTML_TH_INICIAL).append("Libre").append(ETIQUETA_HTML_TH_FINAL);
            sbuild.append(ETIQUETA_HTML_TH_INICIAL).append("Ocupado").append(ETIQUETA_HTML_TH_FINAL);
            sbuild.append(ETIQUETA_HTML_TH_INICIAL).append("Total").append(ETIQUETA_HTML_TH_FINAL);
            sbuild.append(ETIQUETA_HTML_THEAD_FINAL);

            for (DiskDTO disk : datos) {
                sbuild.append(ETIQUETA_HTML_TR_INICIAL);
                sbuild.append(ETIQUETA_HTML_TD_INICIAL).append(disk.getName()).append(ETIQUETA_HTML_TD_FINAL);
                sbuild.append(ETIQUETA_HTML_TD_INICIAL).append(disk.getLibre()).append(ETIQUETA_HTML_TD_FINAL);
                sbuild.append(ETIQUETA_HTML_TD_INICIAL).append(disk.getOcupado()).append(ETIQUETA_HTML_TD_FINAL);
                sbuild.append(ETIQUETA_HTML_TD_INICIAL).append(disk.getTotal()).append(ETIQUETA_HTML_TD_FINAL);
                sbuild.append(ETIQUETA_HTML_TR_FINAL);
            }

            sbuild.append(ETIQUETA_HTML_TABLE_FINAL);
        } else {
            sbuild.append(ETIQUETA_HTML_P_INICIAL).append("Información no diposible, informe a soporte Gossan.").append(ETIQUETA_HTML_P_FINAL);
        }
    }

    private void imprimeConsultas(StringBuilder sbuild, List<ResultadosQuery> datos) {
        for (ResultadosQuery rq : datos) {
            sbuild.append(ETIQUETA_HTML_H2_INICIAL).append(rq.getTitulo()).append(ETIQUETA_HTML_H2_FINAL);

            if (rq.getDescription() != null) {
                sbuild.append(ETIQUETA_HTML_P_INICIAL).append(rq.getDescription()).append(ETIQUETA_HTML_P_FINAL);
            }

            sbuild.append(ETIQUETA_HTML_TABLE_INICIAL);
            sbuild.append(ETIQUETA_HTML_THEAD_INICAL);
            for (ColumnModel c : rq.getColumn()) {
                sbuild.append(ETIQUETA_HTML_TH_INICIAL).append(c.getProperty()).append(ETIQUETA_HTML_TH_FINAL);
            }
            sbuild.append(ETIQUETA_HTML_THEAD_FINAL);

            for (Map<String, Object> m : rq.getValue()) {
                sbuild.append(ETIQUETA_HTML_TR_INICIAL);
                for (ColumnModel c : rq.getColumn()) {
                    sbuild.append(ETIQUETA_HTML_TD_INICIAL).append(m.get(c.getProperty()) == null ? "" : m.get(c.getProperty()))
                            .append(ETIQUETA_HTML_TD_FINAL);
                }
                sbuild.append(ETIQUETA_HTML_TR_FINAL);
            }
            sbuild.append(ETIQUETA_HTML_TABLE_FINAL);
        }
    }
}
