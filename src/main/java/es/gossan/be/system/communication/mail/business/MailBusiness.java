package es.gossan.be.system.communication.mail.business;

import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Properties;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.apache.velocity.app.VelocityEngine;
import org.apache.velocity.spring.VelocityEngineUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.mail.javamail.MimeMessagePreparator;
import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.core.SystemConfig;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.be.system.communication.mail.exception.MailGosException;
import es.gossan.kernel.system.param.business.IParamGSBusiness;
import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.app.gs.param.ParamGSDTO;
import es.gossan.common.dto.mail.AttachementDTO;
import es.gossan.common.utils.Constantes;
import jakarta.annotation.PostConstruct;
import jakarta.mail.internet.MimeMessage;

@Component("mailBusiness")
@RequestScope
public class MailBusiness implements IMailBusiness, Serializable {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -1791309343284454953L;

    private static final String SALTO_LINEA = " <br />";

    private static final String SEPARADOR_TOKEN = "######--------------------------------------------######";

    private static final String PERFIL_BBDD = "perfil";

    private static final String FECHA_EX = "date";

    private static final String CLIENTE_ID = "cliente";

    private static final String VERSION = "appversion";

    private static final String PARAM_ERROR = "error";

    private static final String PARAM_MSG = "msg";

    private static final Logger logger = LoggerFactory.getLogger(MailBusiness.class);

    private static final SimpleDateFormat sdf = new SimpleDateFormat(Constantes.DateFormat.SHORT_PLUS_TIME);

    public static final String TEMPLATE_MAIL_ERROR = "es/gossan/mail/seguimiento_interno.vm";
    public static final String TEMPLATE_PROCESO_FINALIZADO = "es/gossan/mail/notificacion_proceso_finalizado.vm";
    public static final String TEMPLATE_NOTIFICACION_CLIENTE = "es/gossan/mail/notificacion_cliente.vm";

    @Autowired(required = true)
    private IParamGSBusiness paramGSBusiness;

    @Autowired(required = true)
    private VelocityEngine velocityEngine;

    @Autowired(required = true)
    private SystemConfig systemConfig;

    private JavaMailSender mailSender;
    private String from = null;

    @PostConstruct
    public void init() {
        try {
            JavaMailSenderImpl temp = new JavaMailSenderImpl();

            ParamGSDTO paramMail = paramGSBusiness.obtenerParametro(FinalParamGSEnum.APP_CLIENTE_MAIL_HOST);

            if (paramMail != null && !StringUtils.isBlank(paramMail.getValor())) {
                temp.setHost(paramMail.getValor());

                paramMail = paramGSBusiness.obtenerParametro(FinalParamGSEnum.APP_CLIENTE_MAIL_PORT);
                if (paramMail != null) {
                    try {
                        temp.setPort(Integer.parseInt(paramMail.getValor()));
                    } catch (Exception ex) {
                        logger.warn("Posible configuración incorrecta puerto mail");
                        temp.setPort(25);
                    }
                } else {
                    temp.setPort(25);
                }

                paramMail = paramGSBusiness.obtenerParametro(FinalParamGSEnum.APP_CLIENTE_MAIL_USR);
                if (paramMail != null) {
                    temp.setUsername(paramMail.getValor());
                } else {
                    temp.setUsername(null);
                }

                paramMail = paramGSBusiness.obtenerParametro(FinalParamGSEnum.APP_CLIENTE_MAIL_PASS);
                if (paramMail != null) {
                    temp.setPassword(paramMail.getValor());
                } else {
                    temp.setPassword(null);
                }

                paramMail = paramGSBusiness.obtenerParametro(FinalParamGSEnum.APP_CLIENTE_MAIL_PROTOCOLO);
                if (paramMail != null && !StringUtils.isBlank(paramMail.getValor())) {
                    temp.setProtocol(paramMail.getValor());
                } else {
                    temp.setProtocol("smtp");
                }

                paramMail = paramGSBusiness.obtenerParametro(FinalParamGSEnum.APP_CLIENTE_MAIL_FROM_ERROR);
                if (paramMail != null && !StringUtils.isBlank(paramMail.getValor())) {
                    from = paramMail.getValor();
                } else {
                    paramMail = paramGSBusiness.obtenerParametro(FinalParamGSEnum.APP_CLIENTE_MAIL_FROM);
                    if (paramMail != null) {
                        from = paramMail.getValor();
                    } else {
                        from = "";
                    }
                }

                paramMail = paramGSBusiness.obtenerParametro(FinalParamGSEnum.APP_CLIENTE_MAIL_DEFAULT_ENCODING);
                if (paramMail != null && !StringUtils.isBlank(paramMail.getValor())) {
                    temp.setDefaultEncoding(paramMail.getValor());
                }

                int i = 0;
                String key = null;
                do {
                    paramMail = paramGSBusiness.obtenerParametro(FinalParamGSEnum.APP_CLIENTE_MAIL_KEY_PROPERTIES.getKey() + String.valueOf(i));

                    if (paramMail != null && !StringUtils.isBlank(paramMail.getValor())) {
                        if (temp.getJavaMailProperties() == null) {
                            temp.setJavaMailProperties(new Properties());
                        }
                        key = paramMail.getValor();

                        paramMail = paramGSBusiness.obtenerParametro(FinalParamGSEnum.APP_CLIENTE_MAIL_VALUE_PROPERTIES.getKey() + String.valueOf(i));
                        if (paramMail != null && !StringUtils.isBlank(paramMail.getValor())) {
                            temp.getJavaMailProperties().put(key, paramMail.getValor()); //
                        }
                    }
                    i++;
                } while (paramMail != null);
                key = null;
            } else {
                temp.setHost(systemConfig.value(Constantes.SystemConfig.MAIL_HOST));
                temp.setPort(Integer.parseInt(systemConfig.value(Constantes.SystemConfig.MAIL_PORT)));
                temp.setUsername(systemConfig.value(Constantes.SystemConfig.MAIL_USR));
                temp.setPassword(systemConfig.value(Constantes.SystemConfig.MAIL_PASS));
                temp.setProtocol(systemConfig.value(Constantes.SystemConfig.MAIL_PROTOCOL));
                temp.setDefaultEncoding("UTF-8");
                from = systemConfig.value(Constantes.SystemConfig.MAIL_FROM);

                Map<String, String> extraConfig = systemConfig.keys(Constantes.SystemConfig.MAIL_EXTRA);
                if (extraConfig != null) {
                    temp.setJavaMailProperties(new Properties());
                    for (Entry<String, String> e : extraConfig.entrySet()) {
                        temp.getJavaMailProperties().put(e.getKey(), e.getValue());
                    }
                }
            }
            mailSender = temp;

        } catch (Exception ex) {
            logger.error(ex.getMessage(), new BusinessException(ex.getMessage(), ex));
        }
    }

    @Override
    public void sendMail(final String template, final String subject, final List<String> mail, final Map<String, ?> params,
            final AttachementDTO... attachements) throws MailGosException {
        sendMail(template, from, subject, mail, params, attachements);
    }

    @Override
    public void sendMail(final String template, final String mailFrom, final String subject, final List<String> mail, final Map<String, ?> params,
            final AttachementDTO... attachements) throws MailGosException {
        if (mail == null || mail.isEmpty() || StringUtils.isEmpty(template)) {
            throw new MailGosException("Faltan parámetros");
        }
        try {
            MimeMessagePreparator preparator = new MimeMessagePreparator() {
                public void prepare(MimeMessage mimeMessage) throws Exception {
                    Map<String, Object> model = new HashMap<String, Object>();
                    MimeMessageHelper message = new MimeMessageHelper(mimeMessage, true, "UTF-8");

                    message.setSubject(subject);
                    message.setFrom(mailFrom);

                    if (attachements != null) {
                        for (AttachementDTO item : attachements) {
                            if (!StringUtils.isBlank(item.getName()) && item.getData() != null) {
                                // if (item.getStream().markSupported()) {
                                // item.getStream().reset();
                                // }
                                message.addAttachment(item.getName(), new ByteArrayResource(item.getData()));
                            }
                        }
                    }

                    // Informamos los destinatarios
                    message.setTo(mail.toArray(new String[mail.size()]));

                    if (params != null) {
                        // Informamos los parametros
                        for (String key : params.keySet()) {
                            model.put(key, params.get(key));
                        }
                    }

                    // Generar el correo a partir de la plantilla.
                    String text = VelocityEngineUtils.mergeTemplateIntoString(velocityEngine, template, "UTF-8", model);
                    message.setText(text, true);
                }
            };
            this.mailSender.send(preparator);
        } catch (Throwable ex) {
            throw new MailGosException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }

    }

    public void volcarExcepcion(StringBuilder sbuild, final Throwable th) {
        if (th != null) {
            sbuild.append(SEPARADOR_TOKEN).append(SALTO_LINEA).append(th.getMessage()).append(SALTO_LINEA).append(SEPARADOR_TOKEN).append(" <br/>");
            for (StackTraceElement item : th.getStackTrace()) {
                sbuild.append(item.toString()).append(SALTO_LINEA);
            }
            volcarExcepcion(sbuild, th.getCause());
        }
    }

    /**
     * @return the mailSender
     */
    public JavaMailSender getMailSender() {
        return mailSender;
    }

    /**
     * @param mailSender
     *            the mailSender to set
     */
    public void setMailSender(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    /**
     * @return the velocityEngine
     */
    public VelocityEngine getVelocityEngine() {
        return velocityEngine;
    }

    /**
     * @param velocityEngine
     *            the velocityEngine to set
     */
    public void setVelocityEngine(VelocityEngine velocityEngine) {
        this.velocityEngine = velocityEngine;
    }

    public IParamGSBusiness getParamGSBusiness() {
        return paramGSBusiness;
    }

    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

}
