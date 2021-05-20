package es.gossan.be.app.bi.process.business;

import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component
@Scope("prototype")
public class EnvioFacturasBusiness {/*
                                     * 
                                     * private static final String FORMATO_MM_YY = "MM-yy"; private static final Logger logger =
                                     * Logger.getLogger(EnvioFacturasBusiness.class); public static final String FLAG_PROCESO_ARRANCADO =
                                     * "impresionMailProceso";
                                     * 
                                     * @Autowired private ContextApp contextApp;
                                     * 
                                     * @Autowired private IEnvioFacturasMailBusiness envioFacturasMailBusiness;
                                     * 
                                     * @Autowired private IParamGSBusiness paramGSBusiness;
                                     * 
                                     * @Autowired private IClienteAtributoCCBusiness clienteAtributoCCBusiness;
                                     * 
                                     * @Autowired private ILogNotificacionCCBusiness logNotificacionCCBusiness;
                                     * 
                                     * @Autowired private FacturaBIBusiness facturaBIBusiness;
                                     * 
                                     * @Autowired private IMailBusiness mailBusiness;
                                     * 
                                     * @Autowired private IUtilsMessages utilsMessages;
                                     * 
                                     * private PrintWriter pw;
                                     * 
                                     * @PostConstruct private void init() { try { ParamGSDTO param =
                                     * paramGSBusiness.obtenerParametro(FinalParamGSEnum.LOG_ENVIO_MAIL); if (param != null &&
                                     * !StringUtils.isBlank(param.getValor())) { pw = new PrintWriter(new FileWriter(param.getValor(), true)); } }
                                     * catch (Exception ex) { pw = null; logger.error(ex.getMessage(), ex); } }
                                     * 
                                     * public void enviar(Map<String, String> configMail, Properties javaMailProperties, String mailNotificacion,
                                     * String nombreFactura, List<FacturaBIDTO> list) throws BusinessException, RuleException {
                                     * 
                                     * Map<String, Object> map = new HashMap<String, Object>(); JavaMailSender mailSender = null;
                                     * 
                                     * String userName = ""; String empresa = ""; String template = ""; boolean ponerFecha = false; Long delay = null;
                                     * 
                                     * String urlBase = "";
                                     * 
                                     * ParamGSDTO param = null;
                                     * 
                                     * param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.SERVICIOS_EXTERNOS); if (param != null &&
                                     * !StringUtils.isBlank(param.getValor())) { urlBase = param.getValor();
                                     * 
                                     * if (configMail.containsKey("origenPeticion")) { urlBase += "&origenPeticion=" +
                                     * configMail.get("origenPeticion"); } else { urlBase += "&origenPeticion=" +
                                     * OrigenPeticionEnum.SIN_DEFINIR.getValor(); }
                                     * 
                                     * urlBase += "&GetBill="; }
                                     * 
                                     * param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.NOMBRE_EMPRESA); if (param != null) { empresa =
                                     * param.getValor(); }
                                     * 
                                     * param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.ADOBE_LOGO); if (param != null) {
                                     * map.put("adobe_logo", param.getValor()); } else { map.put("adobe_logo", ""); }
                                     * 
                                     * if (StringUtils.isBlank(nombreFactura)) { param =
                                     * paramGSBusiness.obtenerParametro(FinalParamGSEnum.NOMBRE_FACTURA); if (param != null &&
                                     * !StringUtils.isBlank(param.getValor())) { nombreFactura = param.getValor(); } }
                                     * 
                                     * param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.PONER_FECHA_NOMBRE_FACTURA); if (param != null &&
                                     * !StringUtils.isBlank(param.getValor())) { ponerFecha = true; } else { ponerFecha = false; }
                                     * 
                                     * param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.PLANTILLA_ENVIO_PROCESO_FACTURAS); if (param != null
                                     * && StringUtils.isBlank(param.getValor())) { template = param.getValor(); } else { template =
                                     * IEnvioFacturasMailBusiness.TEMPLATE_MAIL_ENVIO_FACTURA; }
                                     * 
                                     * param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.DELAY_MAIL); if (param != null &&
                                     * !StringUtils.isBlank(param.getValor())) { try { delay = Long.parseLong(param.getValor()); } catch (Exception
                                     * ex) { logger.error("Delay mal configurado, no se usará", ex); delay = null; } }
                                     * 
                                     * try { JavaMailSenderImpl temp = new JavaMailSenderImpl(); temp.setHost(configMail.get("host"));
                                     * temp.setPort(Integer.parseInt(configMail.get("port"))); temp.setUsername(configMail.get("user"));
                                     * temp.setPassword(configMail.get("pass")); if (configMail.containsKey("protocol")) {
                                     * temp.setProtocol(configMail.get("protocol")); } else { temp.setProtocol(configMail.get("stmp")); } if
                                     * (configMail.containsKey("defaultEncoding")) { temp.setDefaultEncoding(configMail.get("defaultEncoding")); }
                                     * 
                                     * if (configMail.containsKey("template")) { template = configMail.get("template"); }
                                     * 
                                     * if (javaMailProperties != null && !javaMailProperties.isEmpty()) { if (temp.getJavaMailProperties() == null) {
                                     * temp.setJavaMailProperties(javaMailProperties); } else {
                                     * temp.getJavaMailProperties().putAll(javaMailProperties); } } mailSender = temp; } catch (Exception ex) {
                                     * logger.error(ex.getMessage(), new BusinessException(ex.getMessage(), ex)); throw new
                                     * BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex.getMessage()); }
                                     * 
                                     * if (list != null) {
                                     * 
                                     * List<WrapperDTO<FacturaBIDTO, String>> facturasErrores = new ArrayList<>(); AttachementDTO adjunto = null;
                                     * 
                                     * // formatos y locale Locale locale = null; SimpleDateFormat formatMonthName = null; SimpleDateFormat
                                     * formatYear4 = null; SimpleDateFormat formatParamFechaEmision = null; String fechaEmi = null; String mesaniotxt
                                     * = null;
                                     * 
                                     * // Inicializamos el asunto del correo String asunto = null; if (configMail.containsKey("asunto")) { asunto =
                                     * configMail.get("asunto"); }
                                     * 
                                     * for (FacturaBIDTO factura : list) { if (!StringUtils.isBlank(factura.getMail())) { if
                                     * (EmailValidator.instance.validarMail(factura.getMail())) { adjunto = new AttachementDTO();
                                     * adjunto.setStream(getFactura(urlBase, factura)); if (adjunto.getStream() != null) { try { locale =
                                     * findLocale(factura.getCodCliente());
                                     * 
                                     * formatMonthName = new SimpleDateFormat("MMMMM", locale); formatYear4 = new SimpleDateFormat("yyyy", locale);
                                     * 
                                     * param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.FORMATO_FECHA_EFMAIL); if (param != null &&
                                     * !StringUtils.isBlank(param.getValor())) { formatParamFechaEmision = new SimpleDateFormat(param.getValor(),
                                     * locale); } else { formatParamFechaEmision = new SimpleDateFormat(FORMATO_MM_YY, locale); }
                                     * 
                                     * fechaEmi = formatParamFechaEmision.format(factura.getFecEmision()); mesaniotxt =
                                     * StringUtils.capitalize(formatMonthName.format(factura.getFecEmision()).toLowerCase() + " " +
                                     * formatYear4.format(factura.getFecEmision()));
                                     * 
                                     * if (ponerFecha) { adjunto.setName(nombreFactura + fechaEmi + ".pdf"); } else { adjunto.setName(nombreFactura +
                                     * ".pdf"); }
                                     * 
                                     * map.put("empresa", empresa); map.put("mesanio", fechaEmi); map.put("mesaniotxt", mesaniotxt);
                                     * map.put("factura", factura);
                                     * 
                                     * if (factura.getCodCliente() != null) { map.put("codcliente", factura.getCodCliente().toString()); }
                                     * 
                                     * List<String> correos = Arrays.stream(UtilsEnum.instance.tokenizer(factura.getMail())) .filter(m ->
                                     * EmailValidator.instance.validarMail(m)).collect(Collectors.toList());
                                     * 
                                     * if (StringUtils.isBlank(asunto)) { envioFacturasMailBusiness.enviarFacturas(mailSender, configMail,
                                     * templateForLocale(template, locale), empresa + ": " + utilsMessages.getMessageLocale(locale.getLanguage(),
                                     * FinalKeyPropertiesEnum.MESSAGE_PROCESO_IMPRESION_MAIL_SUBJECT) + " " + fechaEmi, correos, map, adjunto); } else
                                     * { envioFacturasMailBusiness.enviarFacturas(mailSender, configMail, templateForLocale(template, locale), asunto,
                                     * correos, map, adjunto); }
                                     * 
                                     * 
                                     * if (delay != null) Thread.sleep(delay); } catch (Throwable th) { logger.error(th.getMessage(), th);
                                     * facturasErrores.add(new WrapperDTO<FacturaBIDTO, String>(factura, "Error al Enviar el correo: " +
                                     * th.getMessage())); logNotificacionCCBusiness.create(new LogNotificacionCCDTO(factura.getCodCliente(),
                                     * factura.getId(), userName, TIPO_ENVIO.FACTURAS.ID, ESTADO.ERROR.ID, "Error al Enviar el correo: " +
                                     * th.getMessage())); } } else { facturasErrores.add(new WrapperDTO<FacturaBIDTO, String>(factura,
                                     * "Error al recuperar la factura.")); logNotificacionCCBusiness.create(new
                                     * LogNotificacionCCDTO(factura.getCodCliente(), factura.getId(), userName, TIPO_ENVIO.FACTURAS.ID,
                                     * ESTADO.ERROR.ID, "Error al recuperar la factura.")); } } else { facturasErrores .add(new
                                     * WrapperDTO<FacturaBIDTO, String>(factura, "La cuenta de correo no es correcta: " + factura.getMail()));
                                     * logNotificacionCCBusiness.create(new LogNotificacionCCDTO(factura.getCodCliente(), factura.getId(), userName,
                                     * TIPO_ENVIO.FACTURAS.ID, ESTADO.ERROR.ID, "La cuenta de correo no es correcta: " + factura.getMail())); }
                                     * 
                                     * } else { facturasErrores.add(new WrapperDTO<FacturaBIDTO, String>(factura, "No tiene correo"));
                                     * logNotificacionCCBusiness.create(new LogNotificacionCCDTO(factura.getCodCliente(), factura.getId(), userName,
                                     * TIPO_ENVIO.FACTURAS.ID, ESTADO.ERROR.ID, "No tiene Correo")); } }
                                     * 
                                     * sendNotificationMail(facturasErrores, mailNotificacion);
                                     * 
                                     * } }
                                     * 
                                     * public void send(List<FacturaBIDTO> list) { Map<String, String> map = new HashMap<>(); AttachementDTO adjunto =
                                     * null;
                                     * 
                                     * writeLogBeginProcess();
                                     * 
                                     * if (list != null && list.isEmpty()) { List<FacturaBIDTO> facturasErrores = new ArrayList<>(); }
                                     * 
                                     * String fechaEmi = null; String mesaniotxt = null; String asunto = null;
                                     * 
                                     * if (configMail.containsKey("asunto")) { asunto = configMail.get("asunto"); }
                                     * 
                                     * if (list != null) { ParamGSDTO param = null; Locale locale = null; SimpleDateFormat formatMonthName = null;
                                     * SimpleDateFormat formatYear4 = null; SimpleDateFormat formatParamFechaEmision = null;
                                     * 
                                     * for (FacturaBIDTO f : list) { try {
                                     * 
                                     * writeLogInfoFactura(f);
                                     * 
                                     * if (!StringUtils.isBlank(f.getMail())) {
                                     * 
                                     * locale = findLocale(f.getCodCliente());
                                     * 
                                     * formatMonthName = new SimpleDateFormat("MMMMM", locale); formatYear4 = new SimpleDateFormat("yyyy", locale);
                                     * 
                                     * param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.FORMATO_FECHA_EFMAIL); if (param != null &&
                                     * !StringUtils.isBlank(param.getValor())) { formatParamFechaEmision = new SimpleDateFormat(param.getValor(),
                                     * locale); } else { formatParamFechaEmision = new SimpleDateFormat(FORMATO_MM_YY, locale); } fechaEmi =
                                     * formatParamFechaEmision.format(f.getFecEmision());
                                     * 
                                     * mesaniotxt = StringUtils .capitalize(formatMonthName.format(f.getFecEmision()).toLowerCase() + " " +
                                     * formatYear4.format(f.getFecEmision()));
                                     * 
                                     * AttachementDTO adjunto = new AttachementDTO(); if (ponerFecha) { adjunto.setName(nombreFactura + fechaEmi +
                                     * ".pdf"); } else { adjunto.setName(nombreFactura + ".pdf"); } adjunto.setStream(printFactura(f, printMode));
                                     * 
                                     * if (StringUtils.isBlank(asunto)) { envioFacturasMailBusiness.enviarFacturas(mailSender, configMail,
                                     * templateForLocale(template, locale), empresa + ": " +
                                     * UtilsMessagesEnum.instance.getMessageLocale(locale.getLanguage(),
                                     * FinalKeyPropertiesEnum.MESSAGE_PROCESO_IMPRESION_MAIL_SUBJECT) + " " + fechaEmi, receiverListMail(f.getMail()),
                                     * map, adjunto); } else { envioFacturasMailBusiness.enviarFacturas(mailSender, configMail,
                                     * templateForLocale(template, locale), asunto, receiverListMail(f.getMail()), map, adjunto); }
                                     * 
                                     * } else { if (pw != null) pw.println("Mail Vacío"); facturasErrores.add(f);
                                     * logger.error("Factura con Mail vacío: " + String.valueOf(f.getId())); }
                                     * 
                                     * } catch (Exception ex) { } } } }
                                     * 
                                     * private InputStream printFactura(FacturaBIDTO factura, int printMode) throws BusinessException, RuleException {
                                     * byte[] pdfFile = facturaBIBusiness.imprime(factura, printMode); return new ByteArrayInputStream(pdfFile); }
                                     * 
                                     * private List<String> receiverListMail(FacturaBIDTO factura) { List<String> correos = new ArrayList<>();
                                     * 
                                     * for (String it : UtilsEnum.instance.tokenizer(factura.getMail())) { if (!StringUtils.isBlank(it)) {
                                     * correos.add(it.trim()); } } return correos; }
                                     * 
                                     * private void sendNotificationMail(List<WrapperDTO<FacturaBIDTO, String>> facturasErrores, final String
                                     * mailNotificacion) {
                                     * 
                                     * if (!StringUtils.isBlank(mailNotificacion)) {
                                     * 
                                     * Map<String, String> valuesFormMailTemplate = new HashMap<>(); try { if (facturasErrores == null ||
                                     * facturasErrores.isEmpty()) { valuesFormMailTemplate.put("resumen",
                                     * utilsMessages.getMessage("es.gossan.gosbilling.proceso.impresion.email.resumen.success")); } else {
                                     * StringBuilder sbuild = null; for (WrapperDTO<FacturaBIDTO, String> item : facturasErrores) { if (sbuild ==
                                     * null) { sbuild = new StringBuilder(String.valueOf(item.getDto().getId()) + " (Email: " +
                                     * (StringUtils.isBlank(item.getDto().getMail()) ? "no indicado" : item.getDto().getMail()) + "): "); } else {
                                     * sbuild.append(",").append(String.valueOf(item.getDto().getId())).append(" (Email: ")
                                     * .append((StringUtils.isBlank(item.getDto().getMail()) ? "no indicado" :
                                     * item.getDto().getMail())).append("): "); } sbuild.append(item.getValue()).append("<br />"); }
                                     * valuesFormMailTemplate.put("resumen",
                                     * utilsMessages.getMessage("es.gossan.gosbilling.proceso.impresion.email.resumen.fail") + ": " +
                                     * sbuild.toString()); } valuesFormMailTemplate.put("proceso", "GOSBILLING IMPRESION FACTURAS"); new Thread(() ->
                                     * { try { mailBusiness.sendMail("es/gossan/gosbilling/mail/notificacion_cliente.vm",
                                     * "Proceso Envio Impresion Finalizado", Arrays.asList(mailNotificacion), valuesFormMailTemplate,
                                     * (AttachementDTO[]) null); } catch (Exception ex) { logger.error(ex.getMessage(), ex); } }).start(); } catch
                                     * (Exception ex) { logger.error(ex.getMessage(), ex); } } }
                                     * 
                                     * private String templateForLocale(String template, Locale locale) {
                                     * 
                                     * if (Constantes.Locale.DEFAULT_LANG.equalsIgnoreCase(locale.getLanguage()) &&
                                     * Constantes.Locale.DEFAULT_COUNTRY.equalsIgnoreCase(locale.getCountry())) { return template; } else { String[]
                                     * templateSplit = template.split("\\.");
                                     * 
                                     * return new StringBuilder(templateSplit[0]).append("_").append(locale.getLanguage().toLowerCase()).append("_")
                                     * .append(locale.getCountry().toUpperCase()).append(".").append(templateSplit[1]).toString(); } }
                                     * 
                                     * private Locale findLocale(Long codCliente) throws BusinessException, RuleException { String[] localeSetting =
                                     * null; List<ClienteAtributoCCDTO> localeAtributes = null;
                                     * 
                                     * if (codCliente != null) { localeAtributes = clienteAtributoCCBusiness .find(new ClienteAtributoCCDTO(new
                                     * ClienteCCDTO(codCliente), new AtributosDTO(Constantes.Atributos.LOCALE_CLIENTE)));
                                     * 
                                     * if (localeAtributes != null && !localeAtributes.isEmpty()) { localeSetting =
                                     * StringUtils.split(localeAtributes.get(0).getName(), "_"); } else { ParamGSDTO paramLocale =
                                     * paramGSBusiness.obtenerParametro(FinalParamGSEnum.LOCALE_FECHA_EFMAIL);
                                     * 
                                     * if (paramLocale != null && !StringUtils.isBlank(paramLocale.getValor())) { localeSetting =
                                     * StringUtils.split(paramLocale.getValor(), "_"); } } }
                                     * 
                                     * if (localeSetting != null && localeSetting.length == 2) { return new Locale(localeSetting[0],
                                     * localeSetting[1]); } else { return new Locale(Constantes.Locale.DEFAULT_LANG,
                                     * Constantes.Locale.DEFAULT_COUNTRY); } }
                                     * 
                                     * private void writeLogBeginProcess() { if (pw != null) { GosUserDTO user = contextApp.getUser();
                                     * pw.println("#### Impresion de Facturas ####"); pw.println(
                                     * "--------------------------------------------------------------------------------------------------------------------------------------------------------------"
                                     * ); pw.println(" "); pw.println("Usuario: " + user.getUsername()); pw.println("Esquema: " +
                                     * user.getConnectionProfile().name()); pw.println("Hora de Inicio: " + (new
                                     * SimpleDateFormat("dd/MM/yyyy HH:mm:SS").format(new Date()))); pw.println("LT: " + System.currentTimeMillis());
                                     * pw.println(
                                     * "--------------------------------------------------------------------------------------------------------------------------------------------------------------"
                                     * ); pw.println(" ");
                                     * 
                                     * } }
                                     * 
                                     * private void writeLogInfoFactura(FacturaBIDTO f) { if (pw != null) { StringBuilder infoFactura = new
                                     * StringBuilder(); infoFactura.append(" Factura ["); if (f.getCodCliente() != null)
                                     * infoFactura.append(" CLI ").append(f.getCodCliente()); if (!StringUtils.isBlank(f.getNumFactura()))
                                     * infoFactura.append(" # NF ").append(f.getNumFactura());
                                     * infoFactura.append(" # FID ").append(f.getId()).append(" # ML ").append(f.getMail()).append("]: ");
                                     * 
                                     * pw.print(infoFactura.toString()); } }
                                     */
}
