package es.gossan.be.app.bi.facturacion.business;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;
import java.util.stream.Collectors;

import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.hc.core5.http.ClassicHttpResponse;
import org.apache.hc.core5.http.Method;
import org.apache.http.HttpStatus;
import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.cc.log.business.ILogNotificacionCCBusiness;
import es.gossan.be.system.communication.mail.MailDataBuilder;
import es.gossan.be.system.communication.mail.business.IEnvioFacturasMailBusiness;
import es.gossan.be.system.communication.mail.business.IMailBusiness;
import es.gossan.be.system.communication.mail.business.MailBusiness;
import es.gossan.be.system.communication.mail.exception.MailGosException;
import es.gossan.common.dto.app.bi.facturacion.FacturaBIDTO;
import es.gossan.common.dto.app.cc.clientes.AtributosDTO;
import es.gossan.common.dto.app.cc.clientes.ClienteAtributoCCDTO;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.app.cc.log.LogNotificacionCCDTO;
import es.gossan.common.dto.app.cc.log.LogNotificacionCCDTO.ESTADO;
import es.gossan.common.dto.app.cc.log.LogNotificacionCCDTO.TIPO_ENVIO;
import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.app.gs.param.ParamGSDTO;
import es.gossan.common.dto.core.WrapperDTO;
import es.gossan.common.dto.mail.AttachementDTO;
import es.gossan.common.enumerados.facturas.impresion.OrigenPeticionEnum;
import es.gossan.common.lang.FinalKeyPropertiesEnum;
import es.gossan.common.utils.Constantes;
import es.gossan.common.utils.IUtilsMessages;
import es.gossan.common.utils.UtilsEnum;
import es.gossan.common.utils.validate.EmailValidator;
import es.gossan.helpers.http.GosConnectionException;
import es.gossan.helpers.http.HTTPUtils;
import es.gossan.kernel.app.cc.clientes.business.IClienteAtributoCCBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.security.dto.GosUserDTO;
import es.gossan.kernel.system.param.business.IParamGSBusiness;

@Component("procesoEnvioFacturacion")
@RequestScope
public class ProcesoEnvioFacturacion {

    private static final Logger logger = LoggerFactory.getLogger(ProcesoEnvioFacturacion.class);

    private static final int HTTP_TIME_OUT = 600000;
    private static final String FORMATO_MM_YY = "MM-yy";
    public static final String FLAG_PROCESO_ARRANCADO = "impresionMailProceso";

    public static final String ERROR_SENDING_EMAIL = "Error al Enviar el correo: ";
    public static final String ERROR_RECOVERING_INVOICE = "Error al recuperar la factura. ";
    public static final String INVALID_EMAIL_MESSAGE = "La cuenta de correo no es correcta: ";
    public static final String NOT_HAVE_EMAIL = "No tiene correo. ";

    @Autowired
    private IMailBusiness mailBusiness;
    @Autowired
    private IParamGSBusiness paramGSBusiness;
    @Autowired
    private IEnvioFacturasMailBusiness envioFacturasMailBusiness;
    @Autowired
    private IClienteAtributoCCBusiness clienteAtributoCCBusiness;
    @Autowired
    private ILogNotificacionCCBusiness logNotificacionCCBusiness;
    @Autowired(required = true)
    private IUtilsMessages utilsMessages;
    @Autowired
    private IFacturaBIBusiness facturaBIBusiness;

    private String tokenInfo = "";
    private String esquema = "";

    public void enviar(Map<String, String> configMail, Properties javaMailProperties, String mailNotificacion, String nombreFactura,
            List<FacturaBIDTO> list, boolean envioMasivo, GosUserDTO gosUserDTO) throws BusinessException, RuleException, ApiException {

        Map<String, Object> map = new HashMap<>();
        JavaMailSender mailSender = null;

        String userName = "";
        String empresa = "";
        String template = "";
        boolean ponerFecha = false;
        boolean ponerNumFactura = false;
        Long delay = null;

        String urlBase = "";

        ParamGSDTO param = null;

        param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.SERVICIOS_EXTERNOS);
        if (param != null && !StringUtils.isBlank(param.getValor())) {
            urlBase = param.getValor();

            if (configMail.containsKey(Constantes.Mail.Config.Facturas.ORIGEN_PETICION)) {
                urlBase += "&origenPeticion=" + configMail.get(Constantes.Mail.Config.Facturas.ORIGEN_PETICION);
            } else {
                urlBase += "&origenPeticion=" + OrigenPeticionEnum.SIN_DEFINIR.getValor();
            }

            urlBase += "&GetBill=";
        }

        if (configMail.containsKey(FinalParamGSEnum.NOMBRE_EMPRESA.getKey())) {
            empresa = configMail.get(FinalParamGSEnum.NOMBRE_EMPRESA.getKey());
        }
        if (empresa == null) {
            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.NOMBRE_EMPRESA);
            if (param != null) {
                empresa = param.getValor();
            }
        }

        param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.ADOBE_LOGO);
        if (param != null) {
            map.put(Constantes.Mail.Body.Facturas.ADOBE_LOGO, param.getValor());
        } else {
            map.put(Constantes.Mail.Body.Facturas.ADOBE_LOGO, "");
        }

        if (StringUtils.isBlank(nombreFactura)) {
            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.NOMBRE_FACTURA);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                nombreFactura = param.getValor();
            }
        }

        param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.PONER_FECHA_NOMBRE_FACTURA);
        if (param != null && !StringUtils.isBlank(param.getValor())) {
            ponerFecha = true;
        } else {
            ponerFecha = false;
        }

        param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.PONER_NUM_FACTURA_NOMBRE_FACTURA);
        if (param != null && !StringUtils.isBlank(param.getValor())) {
            ponerNumFactura = true;
        } else {
            ponerNumFactura = false;
        }

        param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.PLANTILLA_ENVIO_PROCESO_FACTURAS);
        if (param != null && StringUtils.isBlank(param.getValor())) {
            template = param.getValor();
        } else {
            template = IEnvioFacturasMailBusiness.TEMPLATE_MAIL_ENVIO_FACTURA;
        }

        if (configMail.containsKey(FinalParamGSEnum.DELAY_MAIL.getKey())) {
            try {
                delay = Long.parseLong(configMail.get(FinalParamGSEnum.DELAY_MAIL.getKey()));
            } catch (Exception ex) {
                delay = null;
            }
        }
        if (delay == null) {
            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.DELAY_MAIL);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                try {
                    delay = Long.parseLong(param.getValor());
                } catch (Exception ex) {
                    logger.error("Delay mal configurado, no se usará", ex);
                    delay = null;
                }
            }
        }

        String fileLog = null;
        param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.LOG_ENVIO_MAIL);
        if (param != null && !StringUtils.isBlank(param.getValor())) {
            try {
                File f = new File(param.getValor());
                if (f.exists() && f.canWrite()) {
                    if (envioMasivo) {
                        fileLog = param.getValor();
                        fileLog += new SimpleDateFormat("yyyyMMdd_hhmm").format(new Date());
                        if (gosUserDTO != null) {
                            userName = gosUserDTO.getUsername();
                            esquema = gosUserDTO.getConnectionProfile().name();
                            fileLog += "_" + userName;
                        }
                    } else {
                        fileLog = param.getValor() + "envio_manual";

                        if (gosUserDTO != null) {
                            userName = gosUserDTO.getUsername();
                            esquema = gosUserDTO.getConnectionProfile().name();
                            fileLog += "_" + userName;
                        }
                        tokenInfo = " - Usuario: [" + userName + "] Esquema: [" + esquema + "] Hora: ["
                                + new SimpleDateFormat(Constantes.DateFormat.SHORT_PLUS_TIME).format(new Date()) + "]";
                    }
                }
            } catch (Exception ex) {
                fileLog = null;
                logger.error(ex.getMessage(), ex);
            }
        }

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

            if (configMail.containsKey(Constantes.Mail.Config.TEMPLATE)) {
                template = configMail.get(Constantes.Mail.Config.TEMPLATE);
            }

            if (javaMailProperties != null && !javaMailProperties.isEmpty()) {
                if (temp.getJavaMailProperties() == null) {
                    temp.setJavaMailProperties(javaMailProperties);
                } else {
                    temp.getJavaMailProperties().putAll(javaMailProperties);
                }
            }
            mailSender = temp;
        } catch (Exception ex) {
            logger.error(ex.getMessage(), new BusinessException(ex.getMessage(), ex));
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex.getMessage());
        }

        FileWriter file = null;
        PrintWriter pw = null;

        if (fileLog != null) {
            try {
                file = new FileWriter(fileLog, true);
                pw = new PrintWriter(file);
                if (StringUtils.isBlank(tokenInfo)) {
                    pw.println("#### Impresion de Facturas ####");
                    pw.println(
                            "--------------------------------------------------------------------------------------------------------------------------------------------------------------");
                    pw.println(" ");
                    pw.println("Usuario: " + userName);
                    pw.println("Esquema: " + esquema);
                    pw.println("Hora de Inicio: " + (new SimpleDateFormat(Constantes.DateFormat.SHORT_PLUS_TIME).format(new Date())));
                    pw.println("LT: " + System.currentTimeMillis());
                    pw.println(
                            "--------------------------------------------------------------------------------------------------------------------------------------------------------------");
                    pw.println(" ");
                }
            } catch (IOException e) {
                file = null;
                logger.error(e.getMessage(), e);
            } finally {
                pw.close();
            }
        }

        if (list != null) {

            List<WrapperDTO<FacturaBIDTO, String>> facturasErrores = new ArrayList<>();
            AttachementDTO adjunto = null;

            // formatos y locale
            Locale locale = null;
            SimpleDateFormat formatMonthName = null;
            SimpleDateFormat formatYear4 = null;
            SimpleDateFormat formatParamFechaEmision = null;
            String fechaEmi = null;
            String mesaniotxt = null;

            // Inicializamos el asunto del correo
            String asunto = null;
            if (configMail.containsKey(Constantes.Mail.Config.ASUNTO)) {
                asunto = configMail.get(Constantes.Mail.Config.ASUNTO);
            }

            for (FacturaBIDTO factura : list) {

                if (!StringUtils.isBlank(factura.getMail())) {
                    if (EmailValidator.instance.validarMail(factura.getMail())) {
                        adjunto = new AttachementDTO();
                        adjunto.setData(getFactura(urlBase, factura));
                        if (adjunto.getData() != null) {
                            try {
                                locale = findLocale(factura.getCodCliente());

                                formatMonthName = new SimpleDateFormat("MMMMM", locale);
                                formatYear4 = new SimpleDateFormat("yyyy", locale);

                                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.FORMATO_FECHA_EFMAIL);
                                if (param != null && !StringUtils.isBlank(param.getValor())) {
                                    formatParamFechaEmision = new SimpleDateFormat(param.getValor(), locale);
                                } else {
                                    formatParamFechaEmision = new SimpleDateFormat(FORMATO_MM_YY, locale);
                                }
                                if (pw != null) {
                                    pw.print(" Factura [" + (factura.getCodCliente() != null ? " CLI " + factura.getCodCliente() : "")
                                            + (StringUtils.isBlank(factura.getNumFactura()) ? " # NF " + factura.getNumFactura() : "") + " # FID "
                                            + factura.getId() + " # ML " + factura.getMail() + "]: ");
                                }

                                fechaEmi = formatParamFechaEmision.format(factura.getFecEmision());
                                mesaniotxt = StringUtils.capitalize(formatMonthName.format(factura.getFecEmision()).toLowerCase() + " "
                                        + formatYear4.format(factura.getFecEmision()));

                                // INI generar nombre adjunto

                                adjunto.setName(nombreFactura);

                                if (ponerFecha) {
                                    if (StringUtils.isNotBlank(adjunto.getName())) {
                                        if (!StringUtils.endsWith(adjunto.getName(), "_"))
                                            adjunto.setName(adjunto.getName() + "_");

                                        adjunto.setName(adjunto.getName() + fechaEmi);
                                    } else {
                                        adjunto.setName(fechaEmi);
                                    }
                                }

                                if (ponerNumFactura && StringUtils.isNotBlank(factura.getNumFactura())) {
                                    if (StringUtils.isNotBlank(adjunto.getName())) {
                                        if (!StringUtils.endsWith(adjunto.getName(), "_"))
                                            adjunto.setName(adjunto.getName() + "_");

                                        adjunto.setName(adjunto.getName() + factura.getNumFactura());
                                    } else {
                                        adjunto.setName(factura.getNumFactura());
                                    }
                                }

                                if (StringUtils.isBlank(adjunto.getName()))
                                    adjunto.setName(factura.getId().toString());

                                adjunto.setName(adjunto.getName() + ".pdf");

                                // FIN generar nombre adjunto

                                map.put(Constantes.Mail.Body.Facturas.EMPRESA, empresa);
                                map.put(Constantes.Mail.Body.Facturas.MES_ANIO, fechaEmi);
                                map.put(Constantes.Mail.Body.Facturas.MES_ANIO_TXT, mesaniotxt);
                                map.put(Constantes.Mail.Body.Facturas.FACTURA, factura);

                                if (factura.getCodCliente() != null) {
                                    map.put(Constantes.Mail.Body.Facturas.COD_CLIENTE, factura.getCodCliente().toString());
                                }

                                MailDataBuilder mailDataBuilder = new MailDataBuilder();
                                if (StringUtils.isBlank(asunto)) {
                                    mailDataBuilder.subject(empresa + ": " + utilsMessages.getMessageLocale(locale.getLanguage(),
                                            FinalKeyPropertiesEnum.MESSAGE_PROCESO_IMPRESION_MAIL_SUBJECT) + " " + fechaEmi);
                                } else {
                                    mailDataBuilder.subject(asunto);

                                }
                                mailDataBuilder.receiverMails(Arrays.stream(UtilsEnum.instance.tokenizer(factura.getMail()))
                                        .filter(m -> EmailValidator.instance.validarMail(m)).collect(Collectors.toList()));
                                mailDataBuilder.template(templateForLocale(template, locale));
                                mailDataBuilder.attachements(Arrays.asList(adjunto));
                                mailDataBuilder.from(configMail.get(Constantes.Mail.Config.FROM));
                                mailDataBuilder.fromName(configMail.get(Constantes.Mail.Config.FROM_NAME));
                                mailDataBuilder.reply(configMail.get(Constantes.Mail.Config.REPLY));
                                mailDataBuilder.replyName(configMail.get(Constantes.Mail.Config.REPLY_NAME));

                                envioFacturasMailBusiness.enviarMail(mailSender, mailDataBuilder.build(), map);

                                if (pw != null)
                                    pw.println("OK" + tokenInfo);

                                if (facturaBIBusiness != null) {
                                    facturaBIBusiness.actualizarFechaEnvio(factura);
                                } else {
                                    logger.error("Es null facturaBIBusiness, no update de fecha envio para factura:" + factura.getId());
                                }

                                if (delay != null)
                                    UtilsEnum.instance.sleep(delay);
                            } catch (Exception e) {
                                logger.error(e.getMessage(), e);
                                if (pw != null)
                                    pw.println(ERROR_SENDING_EMAIL + tokenInfo);
                                facturasErrores.add(new WrapperDTO<>(factura, ERROR_SENDING_EMAIL + e.getMessage()));
                                logNotificacionCCBusiness.create(new LogNotificacionCCDTO(factura.getCodCliente(), factura.getId(), userName,
                                        TIPO_ENVIO.FACTURAS.ID, ESTADO.ERROR.ID, ERROR_SENDING_EMAIL + e.getMessage()));
                            }
                        } else {
                            if (pw != null)
                                pw.println(ERROR_RECOVERING_INVOICE + tokenInfo);
                            facturasErrores.add(new WrapperDTO<>(factura, ERROR_RECOVERING_INVOICE));
                            logNotificacionCCBusiness.create(new LogNotificacionCCDTO(factura.getCodCliente(), factura.getId(), userName,
                                    TIPO_ENVIO.FACTURAS.ID, ESTADO.ERROR.ID, ERROR_RECOVERING_INVOICE));
                        }
                    } else {
                        if (pw != null)
                            pw.println(INVALID_EMAIL_MESSAGE + factura.getMail() + tokenInfo);
                        facturasErrores.add(new WrapperDTO<>(factura, INVALID_EMAIL_MESSAGE + factura.getMail()));
                        logNotificacionCCBusiness.create(new LogNotificacionCCDTO(factura.getCodCliente(), factura.getId(), userName,
                                TIPO_ENVIO.FACTURAS.ID, ESTADO.ERROR.ID, INVALID_EMAIL_MESSAGE + factura.getMail()));
                    }

                } else {
                    if (pw != null)
                        pw.println(NOT_HAVE_EMAIL + tokenInfo);
                    facturasErrores.add(new WrapperDTO<>(factura, NOT_HAVE_EMAIL));
                    logNotificacionCCBusiness.create(new LogNotificacionCCDTO(factura.getCodCliente(), factura.getId(), userName,
                            TIPO_ENVIO.FACTURAS.ID, ESTADO.ERROR.ID, NOT_HAVE_EMAIL));
                }
            }

            userNotification(mailNotificacion, facturasErrores);

            if (file != null) {
                if (pw != null) {
                    pw.flush();
                    pw.close();
                }

                try {
                    file.close();
                } catch (Exception ex) {
                    logger.error(ex.getMessage(), ex);
                }
            }

        }
    }

    private void userNotification(String mailNotificacion, List<WrapperDTO<FacturaBIDTO, String>> facturasErrores) {
        if (!StringUtils.isBlank(mailNotificacion)) {
            Map<String, String> mapMail = new HashMap<>();
            try {
                if (facturasErrores == null || facturasErrores.isEmpty()) {
                    mapMail.put("resumen", utilsMessages.getMessage("es.gossan.gosbilling.proceso.impresion.email.resumen.success"));
                } else {
                    StringBuilder sbuild = null;
                    for (WrapperDTO<FacturaBIDTO, String> item : facturasErrores) {
                        if (sbuild == null) {
                            sbuild = new StringBuilder().append(item.getDto().getId())

                                    .append(" (Email: ")

                                    .append(StringUtils.isBlank(item.getDto().getMail()) ? "no indicado" : item.getDto().getMail())

                                    .append("): ");
                        } else {
                            sbuild.append(",").append(String.valueOf(item.getDto().getId())).append(" (Email: ")
                                    .append((StringUtils.isBlank(item.getDto().getMail()) ? "no indicado" : item.getDto().getMail())).append("): ");
                        }
                        sbuild.append(item.getValue()).append("<br />");
                    }
                    mapMail.put("resumen", utilsMessages.getMessage("es.gossan.gosbilling.proceso.impresion.email.resumen.fail") + ": "
                            + (sbuild != null ? sbuild.toString() : ""));
                }
                mapMail.put("proceso", "GOSBILLING IMPRESION FACTURAS");
                mailBusiness.sendMail(MailBusiness.TEMPLATE_NOTIFICACION_CLIENTE, "Proceso Envio Impresion Finalizado",
                        Arrays.asList(mailNotificacion), mapMail, (AttachementDTO[]) null);
            } catch (MailGosException e) {
                logger.error(e.getMessage(), e);
            }
        }
    }

    private byte[] getFactura(String urlBase, FacturaBIDTO factura) {
        try {
            ClassicHttpResponse response = HTTPUtils.client.send(HTTP_TIME_OUT, Method.GET, new HashMap<>(),
                    urlBase + String.valueOf(factura.getId()), null, null);
            if (response != null && response.getCode() == HttpStatus.SC_OK) {
                return IOUtils.toByteArray(response.getEntity().getContent());
            }
        } catch (GosConnectionException | IllegalStateException | IOException e) {
            logger.error(e.getMessage(), e);
        }
        return null;
    }

    private String templateForLocale(String pTemplate, Locale pLocale) {
        String[] vTemplateNameExtension = null;

        if (Constantes.Enviroment.DEFAULT_LOCALE_LANG.equalsIgnoreCase(pLocale.getLanguage())
                && Constantes.Enviroment.DEFAULT_LOCALE_COUNTRY.equalsIgnoreCase(pLocale.getCountry())) {
            return pTemplate;
        } else {
            vTemplateNameExtension = pTemplate.split("\\.");

            return vTemplateNameExtension[0] + "_" + pLocale.getLanguage().toLowerCase() + "_" + pLocale.getCountry().toUpperCase() + "."
                    + vTemplateNameExtension[1];
        }
    }

    private Locale findLocale(Long pCodCliente) throws BusinessException, RuleException, ApiException {
        ParamGSDTO vParam = null;
        String[] vLanguageCountry = null;
        ClienteAtributoCCDTO vClienteAtributo = null;
        List<ClienteAtributoCCDTO> vClienteAtributos = null;

        if (pCodCliente != null) {
            vClienteAtributo = new ClienteAtributoCCDTO();
            vClienteAtributo.setCliente(new ClienteCCDTO(pCodCliente));
            vClienteAtributo.setAtributo(new AtributosDTO(Constantes.Atributos.LOCALE_CLIENTE));
            vClienteAtributos = clienteAtributoCCBusiness.find(vClienteAtributo);

            if (vClienteAtributos != null && !vClienteAtributos.isEmpty()) {
                vLanguageCountry = StringUtils.split(vClienteAtributos.get(0).getName(), "_");
            } else {
                vParam = paramGSBusiness.obtenerParametro(FinalParamGSEnum.LOCALE_FECHA_EFMAIL);

                if (vParam != null && !StringUtils.isBlank(vParam.getValor())) {
                    vLanguageCountry = StringUtils.split(vParam.getValor(), "_");
                }
            }
        }

        if (vLanguageCountry != null && vLanguageCountry.length == 2)
            return new Locale(vLanguageCountry[0], vLanguageCountry[1]);
        else
            return new Locale(Constantes.Enviroment.DEFAULT_LOCALE_LANG, Constantes.Enviroment.DEFAULT_LOCALE_COUNTRY);
    }

}
