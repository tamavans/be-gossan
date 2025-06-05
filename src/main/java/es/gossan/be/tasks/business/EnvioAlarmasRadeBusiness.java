package es.gossan.be.tasks.business;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.RequestScope;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import es.gossan.common.dto.app.cc.sms.SMSDTO;
import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.app.gs.param.ParamGSDTO;
import es.gossan.common.dto.app.ra.alarmas.AlarmaBoolEjecutadoEnum;
import es.gossan.common.dto.app.ra.alarmas.AlarmasRADTO;
import es.gossan.common.dto.app.ra.alarmas.TiposAlarmasEnum;
import es.gossan.common.dto.mail.FileDTO;
import es.gossan.common.dto.mail.MailDTO;
import es.gossan.common.utils.Constantes;
import es.gossan.common.utils.UtilsEnum;
import es.gossan.common.utils.conn.ConnectionProfileEnum;
import es.gossan.common.utils.validate.EmailValidator;
import es.gossan.kernel.app.ra.alarmas.business.IAlarmasRABusiness;
import es.gossan.kernel.config.IContextApp;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.system.communication.mail.business.IMailBusiness;
import es.gossan.kernel.system.communication.sms.business.ISMSFacade;
import es.gossan.kernel.system.param.business.IParamGSBusiness;
import es.gossan.kernel.system.util.FSync;

@Component("envioAlarmasRadeBusiness")
@RequestScope
public class EnvioAlarmasRadeBusiness implements ITasksBusiness {

    private static final Logger logger = LoggerFactory.getLogger(EnvioAlarmasRadeBusiness.class);

    private final IContextApp contextApp;
    private final IParamGSBusiness paramGSBusiness;
    private final IAlarmasRABusiness alarmasRABusiness;
    private final IMailBusiness mailBusiness;
    private final ISMSFacade smsFacade;

    @Autowired
    public EnvioAlarmasRadeBusiness(//
            IContextApp contextApp, //
            IParamGSBusiness paramGSBusiness, //
            IAlarmasRABusiness alarmasRABusiness, //
            IMailBusiness mailBusiness, //
            ISMSFacade smsFacade //
    ) {
        super();
        this.contextApp = contextApp;
        this.paramGSBusiness = paramGSBusiness;
        this.alarmasRABusiness = alarmasRABusiness;
        this.mailBusiness = mailBusiness;
        this.smsFacade = smsFacade;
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

                    doAction();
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

    private void doAction() throws BusinessException, RuleException, ApiException {
        AlarmasRADTO alarmasFiltro = new AlarmasRADTO();

        alarmasFiltro.setCodTipAlarma(TiposAlarmasEnum.NOTIFICACION.getValue());
        alarmasFiltro.setBoolEjecutadoEnum(AlarmaBoolEjecutadoEnum.SIN_PROCESAR);

        List<AlarmasRADTO> listAlarmas = alarmasRABusiness.find(alarmasFiltro);

        if (listAlarmas != null && !listAlarmas.isEmpty()) {
            boolean alarmaProcesada = false;
            String empresa = null;
            Long delayMail = null;
            Long delaySMS = null;

            ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.NOMBRE_EMPRESA);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                empresa = param.getValor();
            }

            if (StringUtils.isBlank(empresa)) {
                empresa = "";
            }

            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.DELAY_MAIL);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                delayMail = UtilsEnum.instance.parseLongDefault(param.getValor(), null);
            }

            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.DELAY_SMS);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                delaySMS = UtilsEnum.instance.parseLongDefault(param.getValor(), null);
            }

            for (AlarmasRADTO alarma : listAlarmas) {
                try {
                    alarmaProcesada = false;

                    if (StringUtils.startsWithIgnoreCase(alarma.getTxtDirmail(), Constantes.Alarmas.PREFIJO_SMSTO)) {
                        String telefono = StringUtils.substringAfter(alarma.getTxtDirmail(), Constantes.Alarmas.PREFIJO_SMSTO);

                        if (UtilsEnum.instance.esTelefono(telefono)) {
                            smsFacade.enviarSMS(
                                    new SMSDTO().setCertificadoObject(false).setDestinatarioObject(telefono).setMensajeObject(alarma.getTxtTexto()));
                            alarmaProcesada = true;
                        }

                        if (delaySMS != null) {
                            UtilsEnum.instance.sleep(delaySMS);
                        }
                    } else if (StringUtils.startsWithIgnoreCase(alarma.getTxtDirmail(), Constantes.Alarmas.PREFIJO_MAILTO)) {
                        MailDTO mdto = new MailDTO();
                        Map<String, String> map = new HashMap<>();

                        mdto.setSubject(alarma.getTxtSubject());
                        map.put(Constantes.Mail.Templates.Alarmas.BODY_KEY_SUBJECT_MAIL, alarma.getTxtSubject());

                        setMailBody(alarma, mdto, map);

                        map.put(Constantes.Mail.Templates.Alarmas.BODY_KEY_EMPRESA, empresa);

                        mdto.setMails(new ArrayList<>());

                        for (String mail : UtilsEnum.instance
                                .tokenizer(StringUtils.substringAfter(alarma.getTxtDirmail(), Constantes.Alarmas.PREFIJO_MAILTO))) {
                            if (EmailValidator.instance.validarMail(mail))
                                mdto.getMails().add(mail);
                        }

                        mdto.setParamsTemplate(map);

                        if (!mdto.getMails().isEmpty()) {
                            if (alarma.getCliente() != null && alarma.getCliente().getId() != null) {
                                mailBusiness.configFromCliente(alarma.getCliente().getId());
                            } else {
                                mailBusiness.configFromGsParam();
                            }

                            mailBusiness.sendMail(mdto);
                            alarmaProcesada = true;
                        }

                        if (delayMail != null) {
                            UtilsEnum.instance.sleep(delayMail);
                        }
                    }

                    if (alarmaProcesada) {
                        alarmasRABusiness.updateProcesoEnvioAlarmaCliente(alarma);
                    }
                } catch (Exception ex) {
                    logger.info("Error en alarma: {}", alarma.getId());
                    logger.error(ex.getMessage(), ex);
                }
            }
        }
    }

    private void setMailBody(AlarmasRADTO a, MailDTO mdto, Map<String, String> map) {
        try {
            Map<String, String> jsonMap = new ObjectMapper().readValue(a.getTxtTexto().getBytes(), new TypeReference<Map<String, String>>() {
            });
            if (jsonMap != null && !jsonMap.isEmpty()) {
                for (Entry<String, String> e : jsonMap.entrySet()) {
                    map.put(e.getKey(), e.getValue());
                }
                if (jsonMap.containsKey(Constantes.Mail.Config.TEMPLATE))
                    mdto.setTemplate(new FileDTO(jsonMap.get(Constantes.Mail.Config.TEMPLATE)));
            } else {
                mdto.setTemplate(new FileDTO(Constantes.Mail.Templates.Alarmas.FILE));
                map.put(Constantes.Mail.Templates.Alarmas.BODY_KEY_BODY_MAIL, a.getTxtTexto());
            }
        } catch (Exception ex) {
            mdto.setTemplate(new FileDTO(Constantes.Mail.Templates.Alarmas.FILE));
            map.put(Constantes.Mail.Templates.Alarmas.BODY_KEY_BODY_MAIL, a.getTxtTexto());
        }
    }
}
