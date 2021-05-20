package es.gossan.be.app.re.informes.business;

import java.io.ByteArrayInputStream;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

import org.apache.axis.encoding.Base64;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.HttpResponse;
import org.apache.http.HttpStatus;
import org.apache.http.entity.ContentType;
import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import es.gossan.be.app.cc.atributos.business.ICATClienteBusiness;
import es.gossan.be.app.cc.clientes.business.IClienteCCBusiness;
import es.gossan.be.app.cc.clientes.business.IGestionDocumentalCCBusiness;
import es.gossan.be.config.ContextApp;
import es.gossan.be.core.exceptions.BusinessErrorCode;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.BusinessInternalException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.security.dto.GosUserDTO;
import es.gossan.be.system.communication.mail.business.ClienteMailBusiness;
import es.gossan.be.system.communication.mail.business.IClienteMailBusiness;
import es.gossan.be.system.communication.mail.exception.MailGosException;
import es.gossan.be.system.param.business.IParamGSBusiness;
import es.gossan.common.dto.app.cc.clientes.CATClienteDTO;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.app.cc.clientes.ContratosREMailDTO;
import es.gossan.common.dto.app.cc.clientes.GestionDocumentalCCDTO;
import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.app.gs.param.ParamGSDTO;
import es.gossan.common.dto.app.re.informes.ContratoREDTO;
import es.gossan.common.dto.app.re.informes.FieldItemDTO;
import es.gossan.common.dto.app.re.informes.PIConfigDTO;
import es.gossan.common.dto.app.re.informes.ReportingDTO;
import es.gossan.common.dto.app.re.informes.SignatureDTO;
import es.gossan.common.dto.app.re.informes.TipoReportingEnum;
import es.gossan.common.dto.core.StreamDTO;
import es.gossan.common.dto.mail.AttachementDTO;
import es.gossan.common.dto.mail.MailDTO;
import es.gossan.common.lang.FinalKeyPropertiesEnum;
import es.gossan.common.utils.Constantes;
import es.gossan.common.utils.GosConnectionException;
import es.gossan.common.utils.HTTPUtils;
import es.gossan.common.utils.HTTPUtils.METHOD;
import es.gossan.common.utils.IUtilsMessages;
import es.gossan.common.utils.ProcesoImpresionConfig;
import es.gossan.common.utils.UtilsEnum;
import es.gossan.common.utils.validate.EmailValidator;

@Component("contratosREBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class ContratosREBusiness implements IContratoREBusiness {

    private static final Logger logger = Logger.getLogger(ContratosREBusiness.class);
    /**
     * 
     */
    private static final long serialVersionUID = 5563904132196881671L;

    private static class RequestBodyContrato {
        private SignatureDTO signature;

        @SuppressWarnings("unused")
        RequestBodyContrato() {
        }

        RequestBodyContrato(SignatureDTO signature) {
            this.signature = signature;
        }

        @SuppressWarnings("unused")
        public SignatureDTO getSignature() {
            return signature;
        }

        @SuppressWarnings("unused")
        public void setSignature(SignatureDTO signature) {
            this.signature = signature;
        }
    }

    @Autowired
    private ContextApp contextApp;
    @Autowired
    private IParamGSBusiness paramGSBusiness;
    @Autowired
    private IClienteCCBusiness clienteCCBusiness;
    @Autowired
    private IReportingBusiness reportingBusiness;
    @Autowired
    private IGestionDocumentalCCBusiness gestionDocumentalCCBusiness;
    @Autowired
    private ICATClienteBusiness catClienteBusiness;
    @Autowired
    private IClienteMailBusiness clienteMailBusiness;
    @Autowired
    protected IUtilsMessages utilsMessages;

    @Override
    public StreamDTO imprimeContrato(ContratoREDTO dto) throws RuleException, BusinessException {
        try {
            StreamDTO stream = null;
            ObjectMapper omapper = new ObjectMapper();

            if (dto.getCodCliente() != null && !StringUtils.isBlank(dto.getContrato())) {
                stream = new StreamDTO();

                clienteCCBusiness.comprobarDominio(new ClienteCCDTO(dto.getCodCliente()));

                String urlGosResources = paramGSBusiness.obtenerValor(FinalParamGSEnum.SERVICIOS_EXTERNOS);

                ParamGSDTO paramContrato = paramGSBusiness.obtenerParametro(dto.getContrato());

                if (paramContrato != null) {
                    if (paramContrato.getItipo().intValue() == Constantes.ImpresionContratoTipo.INFORME) {
                        ReportingDTO reportingDto = new ReportingDTO();
                        Map<String, String> paramQuery = UtilsEnum.instance.getQueryMap(paramContrato.getValor());
                        int index = 0;

                        reportingDto.setFieldItem(new ArrayList<>());
                        reportingDto.getFieldItem().add(new FieldItemDTO(index++, Constantes.ImpresionContratoParam.COD_CLIENTE.toUpperCase(),
                                dto.getCodCliente().toString()));

                        if (dto.getSignature() != null && dto.getSignature().getBase64() != null) {
                            reportingDto.getFieldItem().add(new FieldItemDTO(index++, Constantes.ImpresionContratoParam.FIRMA_IMG.toUpperCase(),
                                    new ByteArrayInputStream(Base64.decode(dto.getSignature().getBase64()))));
                        }

                        if (dto.getSignature() != null && dto.getSignature().getText() != null) {
                            reportingDto.getFieldItem().add(new FieldItemDTO(index++, Constantes.ImpresionContratoParam.FIRMA_TXT.toUpperCase(),
                                    dto.getSignature().getText()));
                        }

                        reportingDto.setTipo(TipoReportingEnum.PDF);
                        reportingDto.setName(paramQuery.get(Constantes.ImpresionContratoParam.INFORME));

                        stream = reportingBusiness.generarInforme(reportingDto);

                        if (stream != null) {
                            if (!StringUtils.isBlank(dto.getName())) {
                                if (dto.getName().toLowerCase().endsWith(TipoReportingEnum.PDF.getExtension())) {
                                    stream.setName(dto.getName());
                                } else {
                                    stream.setName(dto.getName() + TipoReportingEnum.PDF.getExtension());
                                }
                            } else {
                                if (paramQuery.get(Constantes.ImpresionContratoParam.NAME) != null) {
                                    if (paramQuery.get("name").toLowerCase().endsWith(TipoReportingEnum.PDF.getExtension())) {
                                        stream.setName(paramQuery.get(Constantes.ImpresionContratoParam.NAME));
                                    } else {
                                        stream.setName(paramQuery.get(Constantes.ImpresionContratoParam.NAME) + TipoReportingEnum.PDF.getExtension());
                                    }
                                } else {
                                    stream.setName("C" + String.valueOf(dto.getCodCliente()) + TipoReportingEnum.PDF.getExtension());
                                }
                            }
                        }
                    } else {
                        if (!StringUtils.isAllBlank(urlGosResources) && !StringUtils.isBlank(paramContrato.getValor())) {

                            StringBuilder urlBuilder = new StringBuilder(urlGosResources).append(paramContrato.getValor())
                                    .append("&" + Constantes.ImpresionContratoParam.COD + "=").append(dto.getCodCliente());
                            if (dto.getCodSecCliente() != null)
                                urlBuilder.append("&" + Constantes.ImpresionContratoParam.SEC + "=").append(dto.getCodSecCliente());
                            if (dto.getCodAbonado() != null)
                                urlBuilder.append("&" + Constantes.ImpresionContratoParam.ABID + "=").append(dto.getCodAbonado());
                            if (dto.getCodSecAbonado() != null)
                                urlBuilder.append("&" + Constantes.ImpresionContratoParam.ABSEQ + "=").append(dto.getCodSecAbonado());

                            if (StringUtils.isBlank(dto.getUser())) {
                                GosUserDTO user = contextApp.getUser();
                                urlBuilder.append("&" + Constantes.ImpresionContratoParam.USER + "=")
                                        .append(URLEncoder.encode(user.getPersonalName(), "UTF-8"));
                            } else {
                                urlBuilder.append("&" + Constantes.ImpresionContratoParam.USER + "=")
                                        .append(URLEncoder.encode(dto.getUser(), "UTF-8"));
                            }

                            HttpResponse response = HTTPUtils.client.send(METHOD.POST, new HashMap<>(), urlBuilder.toString(),
                                    omapper.writeValueAsString(new RequestBodyContrato(dto.getSignature())), ContentType.APPLICATION_JSON);

                            if (response != null && response.getEntity() != null && response.getStatusLine() != null
                                    && response.getStatusLine().getStatusCode() == HttpStatus.SC_OK) {
                                stream = new StreamDTO();
                                if (!StringUtils.isBlank(dto.getName())) {
                                    if (dto.getName().toLowerCase().endsWith(TipoReportingEnum.PDF.getExtension())) {
                                        stream.setName(dto.getName());
                                    } else {
                                        stream.setName(dto.getName() + TipoReportingEnum.PDF.getExtension());
                                    }
                                } else {
                                    stream.setName("C" + String.valueOf(dto.getCodCliente()) + TipoReportingEnum.PDF.getExtension());
                                }

                                stream.setStream(HTTPUtils.client.readResponseByte(response));
                                stream.setContentType(Constantes.ContentType.APPLICATION_PDF);
                            }
                        }
                    }

                    if (stream != null && dto.getAlmacenar()) {
                        GestionDocumentalCCDTO gestionDocumentalCCDTO = new GestionDocumentalCCDTO();
                        String[] splitName;
                        StringBuilder builder = new StringBuilder();

                        gestionDocumentalCCDTO.setBinFichero(stream.getStream());
                        gestionDocumentalCCDTO.setCodCliente(dto.getCodCliente());
                        gestionDocumentalCCDTO.setCodAbonado(dto.getCodAbonado());
                        gestionDocumentalCCDTO.setFecFichero(new Date());

                        splitName = stream.getName().split("\\.");

                        builder.append(splitName[0]);
                        builder.append("_");
                        builder.append(new SimpleDateFormat("yyyy-MM-dd-HH-mm-ss-SSS").format(new Date()));
                        builder.append(".");
                        builder.append(splitName[1]);

                        gestionDocumentalCCDTO.setName(builder.toString());

                        gestionDocumentalCCBusiness.create(gestionDocumentalCCDTO);
                    }

                    if (!StringUtils.isBlank(dto.getEmail())) {
                        ContratosREMailDTO contratosREMailDTO = new ContratosREMailDTO();

                        contratosREMailDTO.setCodCliente(dto.getCodCliente());
                        contratosREMailDTO.setMail(dto.getEmail());
                        contratosREMailDTO.setSubject(paramGSBusiness.obtenerValor(FinalParamGSEnum.NOMBRE_EMPRESA));
                        contratosREMailDTO.setBody(stream.getName());
                        contratosREMailDTO.setStream(stream);

                        send(contratosREMailDTO);
                    }
                }

            }

            return stream;
        } catch (UnsupportedEncodingException | JsonProcessingException | GosConnectionException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    private void send(ContratosREMailDTO mailRequest) throws RuleException, BusinessException {

        if (StringUtils.isBlank(mailRequest.getSubject()) || StringUtils.isBlank(mailRequest.getBody()) || StringUtils.isBlank(mailRequest.getMail())
                || mailRequest.getStream() == null) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_FALTAN_PARAMETROS));
        }

        Map<String, String> param = new HashMap<String, String>();
        param.put("body", mailRequest.getBody());

        MailDTO mdto = new MailDTO();
        ParamGSDTO p = paramGSBusiness.obtenerParametro(FinalParamGSEnum.TEMPLATE_MAIL_ENVIO_GESTOR_DOCUMENTAL);
        if (p != null && !StringUtils.isBlank(p.getValor())) {
            mdto.setTemplate(p.getValor());
        } else {
            mdto.setTemplate(ClienteMailBusiness.TEMPLATE_MAIL_GESTOR_DOCUMENTAL);
        }
        mdto.setSubject(mailRequest.getSubject());

        CATClienteDTO catcli = null;
        if (mailRequest.getCodCliente() != null) {
            catcli = catClienteBusiness.obtenerCatCliente(new CATClienteDTO().setCodClienteObject(mailRequest.getCodCliente()));
        }

        if (catcli != null && !StringUtils.isBlank(catcli.getTxtFichero())) {

            Properties javaMailProperties = null;
            Map<String, String> mapConfig = new HashMap<String, String>();

            PIConfigDTO pic;
            try {
                pic = ProcesoImpresionConfig.parser.obtenerDatos(catcli.getTxtFichero());
                if (pic.getControl() != null && !pic.getControl().isEmpty()) {
                    for (FieldItemDTO i : pic.getControl()) {
                        if (StringUtils.startsWith(i.getName(), ProcesoImpresionConfig.TOKEN_JAVA_MAIL_PROPERTIES)) {
                            if (javaMailProperties == null) {
                                javaMailProperties = new Properties();
                            }
                            javaMailProperties.put(
                                    StringUtils.replace(i.getName(), ProcesoImpresionConfig.TOKEN_JAVA_MAIL_PROPERTIES, StringUtils.EMPTY),
                                    i.getValue());
                        } else {
                            mapConfig.put(i.getName(), i.getValue());
                        }
                    }
                }
            } catch (Exception e) {
                logger.error(e.getMessage(), e);
            }
            clienteMailBusiness.inicializarJavaMail(mapConfig, javaMailProperties);
        }

        String[] listMail = StringUtils.split(StringUtils.replace(mailRequest.getMail(), ",", ";"), ";");
        if (listMail != null && listMail.length > 0) {
            mdto.setMails(new ArrayList<>());
            for (String sm : listMail) {
                if (EmailValidator.instance.validarMail(sm)) {
                    mdto.getMails().add(sm);
                }
            }
        }

        AttachementDTO adjunto = new AttachementDTO();
        adjunto.setName(mailRequest.getStream().getName());
        adjunto.setData(mailRequest.getStream().getStream());
        try {
            clienteMailBusiness.sendMail(mdto, param, adjunto);
        } catch (MailGosException mge) {
            logger.error(mge.getMessage(), mge);
        }
    }
}
