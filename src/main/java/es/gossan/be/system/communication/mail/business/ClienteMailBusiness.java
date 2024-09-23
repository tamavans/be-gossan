package es.gossan.be.system.communication.mail.business;

import java.io.Serializable;
import java.net.ConnectException;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.apache.velocity.app.VelocityEngine;
import org.apache.velocity.spring.VelocityEngineUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.mail.javamail.MimeMessagePreparator;
import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.be.system.communication.mail.exception.MailGosException;
import es.gossan.kernel.system.param.business.IParamGSBusiness;
import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.app.gs.param.ParamGSDTO;
import es.gossan.common.dto.mail.AttachementDTO;
import es.gossan.common.dto.mail.MailDTO;
import es.gossan.common.utils.Constantes;
import jakarta.annotation.PostConstruct;
import jakarta.mail.internet.MimeMessage;

@Component("clienteMailBusiness")
@RequestScope
public class ClienteMailBusiness implements IClienteMailBusiness, Serializable {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -2949558799430203431L;

    private static final Logger logger = LoggerFactory.getLogger(ClienteMailBusiness.class);

    // private static final String TEMPLATE_MAIL = "es/gossan/gosbilling/mail/envio_factura_generico.vm";
    public static final String TEMPLATE_MAIL_ENVIO_ALARMA = "envio_alarma_generico.vm";
    public static final String TEMPLATE_MAIL_ENVIO_NOTIFICACION = "envio_notificacion_generico.vm";
    public static final String TEMPLATE_MAIL_ERROR_PROCESO_IMPAGADO = "envio_error_proceso_impagado.vm";
    public static final String TEMPLATE_MAIL_GESTOR_DOCUMENTAL = "envio_gestor_documental.vm";
    public static final String TEMPLATE_MAIL_BUSCADOR = "envio_mail_buscador.vm";
    public static final String TEMPLATE_MAIL_EMPTY = "envio_mail_empty.vm";
    public static final String TEMPLATE_MAIL_NOTIFICACION_CLIENTE = "notificacion_cliente.vm";
    public static final String TEMPLATE_MAIL_NOTIFICACION_PAGO = "notificacion_pago.vm";

    @Autowired(required = true)
    private IParamGSBusiness paramGSBusiness;
    @Autowired(required = true)
    @Qualifier("velocityEngineExterno")
    private transient VelocityEngine velocityEngine;

    private JavaMailSender clienteMailSender;
    private String from;
    private String fromName;
    private String reply;

    @PostConstruct
    public void init() {
        try {
            JavaMailSenderImpl temp = new JavaMailSenderImpl();

            ParamGSDTO paramMail = paramGSBusiness.obtenerParametro(FinalParamGSEnum.APP_CLIENTE_MAIL_HOST);

            if (paramMail != null && !StringUtils.isBlank(paramMail.getValor())) {
                temp.setHost(paramMail.getValor());
            }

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

            paramMail = paramGSBusiness.obtenerParametro(FinalParamGSEnum.APP_CLIENTE_MAIL_FROM);
            if (paramMail != null) {
                from = paramMail.getValor();
            } else {
                from = "";
            }

            paramMail = paramGSBusiness.obtenerParametro(FinalParamGSEnum.APP_CLIENTE_MAIL_FROM_NAME);
            if (paramMail != null) {
                fromName = paramMail.getValor();
            } else {
                fromName = "";
            }

            paramMail = paramGSBusiness.obtenerParametro(FinalParamGSEnum.APP_CLIENTE_MAIL_REPLY);
            if (paramMail != null) {
                reply = paramMail.getValor();
            } else {
                reply = from;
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

            clienteMailSender = temp;
        } catch (Exception ex) {
            logger.error(ex.getMessage(), new BusinessException(ex.getMessage(), ex));
        }
    }

    public void inicializarJavaMail(Map<String, String> configMail, Properties javaMailProperties) {
        try {
            JavaMailSenderImpl temp = new JavaMailSenderImpl();
            temp.setHost(configMail.get(Constantes.Mail.Config.HOST));
            temp.setPort(Integer.parseInt(configMail.get(Constantes.Mail.Config.PORT)));
            temp.setUsername(configMail.get(Constantes.Mail.Config.USER));
            temp.setPassword(configMail.get(Constantes.Mail.Config.PASS));
            if (configMail.containsKey(Constantes.Mail.Config.PROTOCOLO)) {
                temp.setProtocol(configMail.get(Constantes.Mail.Config.PROTOCOLO));
            } else {
                temp.setProtocol(configMail.get(Constantes.Mail.Config.STMP));
            }
            if (configMail.containsKey(Constantes.Mail.Config.DEFAULT_ENCODING)) {
                temp.setDefaultEncoding(configMail.get(Constantes.Mail.Config.DEFAULT_ENCODING));
            }

            if (javaMailProperties != null && !javaMailProperties.isEmpty()) {
                if (temp.getJavaMailProperties() == null) {
                    temp.setJavaMailProperties(javaMailProperties);
                } else {
                    temp.getJavaMailProperties().putAll(javaMailProperties);
                }
            }
            fromName = configMail.get(Constantes.Mail.Config.FROM_NAME);
            from = configMail.get(Constantes.Mail.Config.FROM);
            clienteMailSender = temp;
        } catch (Exception ex) {
            logger.error(ex.getMessage(), new BusinessException(ex.getMessage(), ex));
        }
    }

    @Override
    public IMailSender externalMail() {
        return new MailSender(velocityEngine, clienteMailSender, from, fromName, reply);
    }

    @Override
    public void enviarAlarmas(final MailDTO dto, final Map<String, ?> params) throws MailGosException {
        if (dto != null) {
            try {
                ParamGSDTO p = paramGSBusiness.obtenerParametro(FinalParamGSEnum.TEMPLATE_MAIL_ENVIO_ALARMA);
                if (p != null && !StringUtils.isBlank(p.getValor())) {
                    dto.setTemplate(p.getValor());
                } else {
                    dto.setTemplate(TEMPLATE_MAIL_ENVIO_ALARMA);
                }
            } catch (Exception ex) {
                throw new MailGosException("Error param: " + FinalParamGSEnum.TEMPLATE_MAIL_ENVIO_ALARMA, ex);
            }
            sendMail(dto, params);
        }
    }

    @Override
    public void sendMail(final MailDTO dto) throws MailGosException {
        this.sendMail(dto, dto.getParamsTemplate(), fromName, from, dto.getAttachements());
    }

    @Override
    public void sendMail(final MailDTO dto, final Map<String, ?> params, final AttachementDTO... attachements) throws MailGosException {
        this.sendMail(dto, params, fromName, from, attachements);
    }

    // fromName --> fname
    // fromail --> from
    @Override
    public void sendMail(final MailDTO dto, final Map<String, ?> params, final String fname, final String frommail,
            final AttachementDTO... attachements) throws MailGosException {
        if (dto == null || StringUtils.isEmpty(dto.getTemplate())) {
            throw new MailGosException("Falta template");
        }
        try {
            if ((dto.getMails() != null && !dto.getMails().isEmpty()) || (dto.getBccmails() != null && !dto.getBccmails().isEmpty())
                    || (dto.getCcmails() != null && !dto.getCcmails().isEmpty())) {
                MimeMessagePreparator preparator = new MimeMessagePreparator() {
                    public void prepare(MimeMessage mimeMessage) throws Exception {
                        Map<String, Object> model = new HashMap<String, Object>();
                        MimeMessageHelper message = new MimeMessageHelper(mimeMessage, true, "UTF-8");

                        message.setSubject(dto.getSubject());
                        if (StringUtils.isBlank(dto.getFrom())) {
                            if (StringUtils.isBlank(fname)) {
                                message.setFrom(frommail);
                            } else {
                                message.setFrom(frommail, fname);
                            }
                        } else {
                            if (!StringUtils.isBlank(dto.getFromName())) {
                                message.setFrom(dto.getFrom(), dto.getFromName());
                            } else {
                                message.setFrom(dto.getFrom());
                            }
                        }

                        if (StringUtils.isBlank(dto.getReply())) {
                            message.setReplyTo(reply);
                        } else {
                            if (!StringUtils.isBlank(dto.getReplyName())) {
                                message.setReplyTo(dto.getReply(), dto.getReplyName());
                            } else {
                                message.setReplyTo(dto.getReply());
                            }
                        }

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
                        if (dto.getMails() != null && !dto.getMails().isEmpty())
                            message.setTo(dto.getMails().toArray(new String[dto.getMails().size()]));
                        if (dto.getCcmails() != null && !dto.getCcmails().isEmpty())
                            message.setCc(dto.getCcmails().toArray(new String[dto.getCcmails().size()]));
                        if (dto.getBccmails() != null && !dto.getBccmails().isEmpty())
                            message.setBcc(dto.getBccmails().toArray(new String[dto.getBccmails().size()]));

                        if (params != null) {
                            // Informamos los parametros
                            for (String key : params.keySet()) {
                                model.put(key, params.get(key));
                            }
                        }

                        // Generar el correo a partir de la plantilla.
                        String text = VelocityEngineUtils.mergeTemplateIntoString(velocityEngine, dto.getTemplate(), "UTF-8", model);
                        message.setText(text, true);
                    }
                };

                new Thread(new Runnable() {
                    @Override
                    public void run() {
                        logger.debug("Enviando mail...");

                        try {
                            clienteMailSender.send(preparator);
                            if (dto.getMails() != null && !dto.getMails().isEmpty())
                                logger.debug("Mail enviado: " + dto.getMails().toString());
                            if (dto.getCcmails() != null && !dto.getCcmails().isEmpty())
                                logger.debug("Mail CC enviado: " + dto.getCcmails().toString());
                            if (dto.getBccmails() != null && !dto.getBccmails().isEmpty())
                                logger.debug("Mail BCC enviado: " + dto.getBccmails().toString());
                        } catch (MailException me) {
                            if (me.getRootCause() instanceof ConnectException) {
                                logger.info("reintento de envio...");
                                clienteMailSender.send(preparator);
                                logger.debug("Mail enviado: " + dto.getMails().toString());
                            } else {
                                logger.error(me.getMessage(), me);
                            }
                        }
                    }
                }).start();
            }
        } catch (Throwable ex) {
            throw new MailGosException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }

    }

    /**
     * @return the clienteMailSender
     */
    public JavaMailSender getClienteMailSender() {
        return clienteMailSender;
    }

    /**
     * @param clienteMailSender
     *            the clienteMailSender to set
     */
    public void setClienteMailSender(JavaMailSender clienteMailSender) {
        this.clienteMailSender = clienteMailSender;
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

    /**
     * @return the paramGSBusiness
     */
    public IParamGSBusiness getParamGSBusiness() {
        return paramGSBusiness;
    }

    /**
     * @param paramGSBusiness
     *            the paramGSBusiness to set
     */
    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

}
