package es.gossan.be.system.communication.sms.business;

import java.io.ByteArrayInputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.xpath.XPath;
import javax.xml.xpath.XPathFactory;

import org.apache.commons.lang3.StringUtils;
import org.apache.http.entity.ContentType;
import org.w3c.dom.Document;

import es.gossan.be.core.exceptions.BusinessErrorCode;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.common.lang.FinalKeyPropertiesEnum;
import es.gossan.common.utils.IUtilsMessages;
import es.gossan.common.utils.RestUtils;
import es.gossan.common.utils.RestUtils.HTTP_METHOD;
import es.gossan.common.utils.UtilsMessagesEnum;

public class LleidanetSMS implements IProveedorSMS {

    private String urlEnvio;
    private String user;
    private String pass;

    private String cmail;
    private String ctipo;
    private String clang;
    private String cname;
    private String cid;
    private String src;

    private IUtilsMessages utilsMessages;

    public LleidanetSMS() {
        cmail = null;
        ctipo = null;
        clang = null;
        cname = null;
        cid = null;
        utilsMessages = UtilsMessagesEnum.es;
    }

    public LleidanetSMS(String user, String pass, String urlEnvio, IUtilsMessages utilsMessages) {
        this();
        this.user = user;
        this.pass = pass;
        this.urlEnvio = urlEnvio;
        this.utilsMessages = utilsMessages;
    }

    @Override
    public List<String> consultaCreditos() throws BusinessException {
        List<String> result = new ArrayList<>();
        // BufferedReader rd = null;
        // OutputStreamWriter wr = null;
        try {

            String data = urlEnvio;

            StringBuilder sbuild = new StringBuilder();
            sbuild.append("<?xml version=\"1.0\" encoding=\"ISO-8859-1\"?>");
            sbuild.append("<!DOCTYPE sms SYSTEM \"sms.dtd\">");
            sbuild.append("<userinfo>");
            sbuild.append("<user>").append(user).append("</user>");
            sbuild.append("<password>").append(pass).append("</password>");
            sbuild.append("</userinfo>");
            data += "?xml=" + URLEncoder.encode(sbuild.toString(), "ISO-8859-1");

            String response = RestUtils.instance.doRequest(HTTP_METHOD.GET, null, data, null, null, "text/xml; charset=ISO-8859-1",
                    "text/xml; charset=ISO-8859-1", ContentType.TEXT_XML);
            // HttpClient httpclient = new DefaultHttpClient();
            // // Prepare a request object
            // HttpGet httpget = new HttpGet(data);
            //
            // // Execute the request
            // HttpResponse response = httpclient.execute(httpget);
            //
            // // Get hold of the response entity
            // HttpEntity entity = response.getEntity();

            // If the response does not enclose an entity, there is no need
            // to worry about connection release
            if (!StringUtils.isBlank(response)) {
                // rd = new BufferedReader(new InputStreamReader(entity.getContent()));
                // StringBuilder xml = new StringBuilder();
                // String line = "";
                // while ((line = rd.readLine()) != null) {
                // xml.append(line);
                // }
                // line = null;

                DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
                DocumentBuilder db = dbf.newDocumentBuilder();
                // Document doc = db.parse(new ByteArrayInputStream(xml.toString().getBytes(StandardCharsets.ISO_8859_1)));
                Document doc = db.parse(new ByteArrayInputStream(response.getBytes(StandardCharsets.ISO_8859_1)));
                doc.normalize();
                XPath xPath = XPathFactory.newInstance().newXPath();
                if (!"100".equalsIgnoreCase(xPath.compile("//result/status").evaluate(doc))) {
                    result.add("ERROR: " + String.valueOf(xPath.compile("//result/msg").evaluate(doc)));
                } else {
                    result.add(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_ENVIO_SMS_EXITO_CREDITO) + ": "
                            + String.valueOf(xPath.compile("//result/userinfo/credit").evaluate(doc)));
                    result.add(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_ENVIO_SMS_EXITO_ESTADO) + ": "
                            + String.valueOf(xPath.compile("//result/userinfo/status").evaluate(doc)));
                }
            }
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        } finally {
            // if (rd != null) {
            // try {
            // rd.close();
            // } catch (IOException e) {
            // logger.warn(e.getMessage(), e);
            // }
            // }
            // if (wr != null) {
            // try {
            // wr.close();
            // } catch (Exception ex) {
            // logger.warn(ex.getMessage(), ex);
            // }
            // }
        }
        return result;
    }

    @Override
    public void enviarSMS(String destinatario, String mensaje, boolean certificado) throws BusinessException {
        try {

            String data = urlEnvio;

            StringBuilder sbuild = new StringBuilder();
            sbuild.append("<?xml version=\"1.0\" encoding=\"ISO-8859-1\"?>");
            sbuild.append("<!DOCTYPE sms SYSTEM \"sms.dtd\">");
            sbuild.append("<sms>");
            sbuild.append("<user>").append(user).append("</user>");
            sbuild.append("<password>").append(pass).append("</password>");
            sbuild.append("<dst>");
            sbuild.append("<num>").append(destinatario).append("</num>");
            sbuild.append("</dst>");
            if (!StringUtils.isBlank(src)) {
                sbuild.append("<src>").append(src).append("</src>");
            }
            sbuild.append("<txt>").append(mensaje).append("</txt>");
            if (certificado) {
                if (StringUtils.isBlank(cmail)) {
                    sbuild.append("<delivery_receipt ");
                    if (!StringUtils.isBlank(clang))
                        sbuild.append("lang=").append(clang).append(" ");
                    if (!StringUtils.isBlank(ctipo))
                        sbuild.append("cert_type=").append(ctipo).append(" ");
                    if (!StringUtils.isBlank(cname))
                        sbuild.append("cert_name=").append(cname).append(" ");
                    if (!StringUtils.isBlank(cid))
                        sbuild.append("cert_name_id=").append(cid).append(" ");
                    sbuild.append("/>");
                } else {
                    sbuild.append("<delivery_receipt ");
                    if (!StringUtils.isBlank(clang))
                        sbuild.append("lang=").append(clang).append(" ");
                    if (!StringUtils.isBlank(ctipo))
                        sbuild.append("cert_type=").append(ctipo).append(" ");
                    if (!StringUtils.isBlank(cname))
                        sbuild.append("cert_name=").append(cname).append(" ");
                    if (!StringUtils.isBlank(cid))
                        sbuild.append("cert_name_id=").append(cid).append(" ");
                    sbuild.append(">");
                    sbuild.append(cmail);
                    sbuild.append("</delivery_receipt>");
                }
            }

            sbuild.append("</sms>");
            data += "?xml=" + URLEncoder.encode(sbuild.toString(), "ISO-8859-1");

            String response = RestUtils.instance.doRequest(HTTP_METHOD.GET, null, data, null, null, "text/xml; charset=ISO-8859-1",
                    "text/xml; charset=ISO-8859-1", ContentType.TEXT_XML);
            //
            // HttpClient httpclient = new DefaultHttpClient();
            // // Prepare a request object
            // HttpGet httpget = new HttpGet(data);
            //
            // // Execute the request
            // HttpResponse response = httpclient.execute(httpget);
            //
            // // Get hold of the response entity
            // HttpEntity entity = response.getEntity();

            // If the response does not enclose an entity, there is no need
            // to worry about connection release
            if (!StringUtils.isBlank(response)) {
                // rd = new BufferedReader(new InputStreamReader(entity.getContent()));
                // StringBuilder xml = new StringBuilder();
                // String line = "";
                // logger.info("##### Envio (" + String.valueOf(destinatario) + "): >> ");
                // while ((line = rd.readLine()) != null) {
                // xml.append(line);
                // }
                // line = null;

                DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
                DocumentBuilder db = dbf.newDocumentBuilder();
                // Document doc = db.parse(new ByteArrayInputStream(xml.toString().getBytes(StandardCharsets.ISO_8859_1)));
                Document doc = db.parse(new ByteArrayInputStream(response.getBytes(StandardCharsets.ISO_8859_1)));
                doc.normalize();
                XPath xPath = XPathFactory.newInstance().newXPath();
                if (!"100".equalsIgnoreCase(xPath.compile("//result/status").evaluate(doc))) {
                    String emsg = xPath.compile("//result/msg").evaluate(doc);
                    throw new BusinessException(emsg, new Exception(emsg));
                }
            }
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        } finally {
            // if (rd != null) {
            // try {
            // rd.close();
            // } catch (IOException e) {
            // logger.warn(e.getMessage(), e);
            // }
            // }
            // if (wr != null) {
            // try {
            // wr.close();
            // } catch (Exception ex) {
            // logger.warn(ex.getMessage(), ex);
            // }
            // }
        }
    }

    public LleidanetSMS setCmail(String cmail) {
        this.cmail = cmail;
        return this;
    }

    public LleidanetSMS setCtipo(String ctipo) {
        this.ctipo = ctipo;
        return this;

    }

    public LleidanetSMS setClang(String clang) {
        this.clang = clang;
        return this;
    }

    public LleidanetSMS setCname(String cname) {
        this.cname = cname;
        return this;
    }

    public LleidanetSMS setCid(String cid) {
        this.cid = cid;
        return this;
    }

    public LleidanetSMS setSrc(String src) {
        this.src = src;
        return this;
    }

}
