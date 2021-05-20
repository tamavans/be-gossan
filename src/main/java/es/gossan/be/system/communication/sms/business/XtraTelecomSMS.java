package es.gossan.be.system.communication.sms.business;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.xpath.XPath;
import javax.xml.xpath.XPathFactory;

import org.apache.commons.lang3.StringUtils;
import org.apache.http.Consts;
import org.apache.http.HttpEntity;
import org.apache.http.HttpResponse;
import org.apache.http.client.HttpClient;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.ContentType;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.DefaultHttpClient;
import org.apache.log4j.Logger;
import org.w3c.dom.Document;

import es.gossan.be.core.exceptions.BusinessErrorCode;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.common.utils.UtilsEnum;

public class XtraTelecomSMS implements IProveedorSMS {

    private static final Logger logger = Logger.getLogger(XtraTelecomSMS.class);

    private String urlEnvio; // https://websms.xtratelecom.es/api_php/server.php
    private String urlConsulta; // https://websms.xtratelecom.es/api_php/server.php
    private String user;
    private String pass;
    private String remitente;
    private String mail;

    public XtraTelecomSMS() {
    }

    public XtraTelecomSMS(String user, String pass, String urlEnvio, String urlConsulta, String remitente, String mail) {
        this.user = user;
        this.pass = pass;
        this.urlEnvio = urlEnvio;
        this.urlConsulta = urlConsulta;
        this.remitente = remitente;
        this.mail = mail;
    }

    @Override
    public List<String> consultaCreditos() throws BusinessException, RuleException {
        BufferedReader vBufferedReader = null;
        HttpClient vHttpClient;
        HttpPost vHttpPost;
        HttpEntity vHttpEntity;
        HttpResponse vHttpResponse;
        String vLine;
        StringBuilder vResult;
        Document vDocument;
        XPath vXPath;
        String vXmlRequest;
        List<String> vCreditos = null;

        if (urlConsulta != null && !StringUtils.isBlank(urlConsulta)) {
            try {
                vCreditos = new ArrayList<String>();

                vXmlRequest = "<?xml version=\"1.0\" encoding=\"UTF-8\"?><SOAP-ENV:Envelope xmlns:SOAP-ENV=\"http://schemas.xmlsoap.org/soap/envelope/\" xmlns:ns1=\"urn:websms.xtratelecom.es/api_php/server.wsdl\" xmlns:xsd=\"http://www.w3.org/2001/XMLSchema\" xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\" xmlns:SOAP-ENC=\"http://schemas.xmlsoap.org/soap/encoding/\" SOAP-ENV:encodingStyle=\"http://schemas.xmlsoap.org/soap/encoding/\"><SOAP-ENV:Body><ns1:checkBalance><user xsi:type=\"xsd:string\">"
                        + this.user + "</user><pass xsi:type=\"xsd:string\">" + this.pass
                        + "</pass><type xsi:type=\"xsd:string\">SMS</type></ns1:checkBalance></SOAP-ENV:Body></SOAP-ENV:Envelope>";

                if (StringUtils.startsWithIgnoreCase(urlConsulta, "https")) {
                    vHttpClient = UtilsEnum.instance.createHTTPSSLClient();
                } else {
                    vHttpClient = new DefaultHttpClient();
                }

                vHttpPost = new HttpPost(this.urlConsulta);
                vHttpPost.addHeader("Content-Type", "application/xml;charset=UTF-8");
                vHttpPost.setEntity(new StringEntity(vXmlRequest, ContentType.create("text/xml", Consts.UTF_8)));
                vHttpResponse = vHttpClient.execute(vHttpPost);

                if (vHttpResponse.getStatusLine().getStatusCode() == 200) {
                    vHttpEntity = vHttpResponse.getEntity();

                    vBufferedReader = new BufferedReader(new InputStreamReader(vHttpEntity.getContent()));

                    vResult = new StringBuilder();

                    while ((vLine = vBufferedReader.readLine()) != null) {
                        vResult.append(vLine + " ");
                    }

                    vBufferedReader.close();

                    vDocument = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(new ByteArrayInputStream(
                            vResult.toString().replaceAll("&lt;", "<").replaceAll("&gt;", ">").getBytes(StandardCharsets.UTF_8)));
                    vDocument.normalize();
                    vXPath = XPathFactory.newInstance().newXPath();

                    if (!"".equalsIgnoreCase(vXPath.compile("//xtratelecom-sms-response/checkBalance/saldo").evaluate(vDocument))) {
                        vCreditos.add(vXPath.compile("//xtratelecom-sms-response/checkBalance/saldo").evaluate(vDocument));
                    } else {
                        throw new RuleException(vXPath.compile("//xtratelecom-sms-response/checkBalance/descripcion").evaluate(vDocument));
                    }
                } else {
                    throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), vHttpResponse.toString());
                }
            } catch (RuleException ex) {
                throw new RuleException(ex.getMessage());
            } catch (BusinessException ex) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
            } catch (Exception ex) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
            } finally {
                if (vBufferedReader != null) {
                    try {
                        vBufferedReader.close();
                    } catch (Exception ex) {
                        logger.error(ex.getMessage(), ex);
                    }
                }
            }
        }

        return vCreditos;
    }

    private String countryPhone(String pDestinatarios) {
        String[] vArrayTo;
        StringBuilder vReturn = new StringBuilder();

        vArrayTo = pDestinatarios.replace(",", ";").split(";");

        for (String vDestino : vArrayTo) {
            if (vReturn.length() > 0) {
                vReturn.append(";");
            }

            if (vDestino.length() == 9) {
                vReturn.append("34" + vDestino);
            } else {
                vReturn.append(vDestino);
            }
        }

        return vReturn.toString();
    }

    @Override
    public void enviarSMS(String destinatario, String mensaje, boolean certificado) throws BusinessException, RuleException {
        BufferedReader vBufferedReader = null;
        HttpClient vHttpClient;
        HttpPost vHttpPost;
        HttpEntity vHttpEntity;
        HttpResponse vHttpResponse;
        String vLine;
        StringBuilder vResult;
        Document vDocument;
        XPath vXPath;
        String vXmlRequest;

        try {
            if (certificado) {
                vXmlRequest = "<?xml version=\"1.0\" encoding=\"UTF-8\"?><SOAP-ENV:Envelope xmlns:SOAP-ENV=\"http://schemas.xmlsoap.org/soap/envelope/\" xmlns:ns1=\"urn:websms.xtratelecom.es/api_php/server.wsdl\" xmlns:xsd=\"http://www.w3.org/2001/XMLSchema\" xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\" xmlns:SOAP-ENC=\"http://schemas.xmlsoap.org/soap/encoding/\" SOAP-ENV:encodingStyle=\"http://schemas.xmlsoap.org/soap/encoding/\"><SOAP-ENV:Body><ns1:sendSMSCert><user xsi:type=\"xsd:string\">"
                        + this.user + "</user><pass xsi:type=\"xsd:string\">" + this.pass + "</pass><src xsi:type=\"xsd:string\">" + this.remitente
                        + "</src><dst xsi:type=\"xsd:string\">" + countryPhone(destinatario) + "</dst><msg xsi:type=\"xsd:string\">" + mensaje
                        + "</msg><mail xsi:type=\"xsd:string\">" + this.mail
                        + "</mail><smsContrato xsi:type=\"xsd:string\"></smsContrato></ns1:sendSMSCert></SOAP-ENV:Body></SOAP-ENV:Envelope>";
            } else {
                vXmlRequest = "<?xml version=\"1.0\" encoding=\"UTF-8\"?><SOAP-ENV:Envelope xmlns:SOAP-ENV=\"http://schemas.xmlsoap.org/soap/envelope/\" xmlns:ns1=\"urn:websms.xtratelecom.es/api_php/server.wsdl\" xmlns:xsd=\"http://www.w3.org/2001/XMLSchema\" xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\" xmlns:SOAP-ENC=\"http://schemas.xmlsoap.org/soap/encoding/\" SOAP-ENV:encodingStyle=\"http://schemas.xmlsoap.org/soap/encoding/\"><SOAP-ENV:Body><ns1:sendSMS><user xsi:type=\"xsd:string\">"
                        + this.user + "</user><pass xsi:type=\"xsd:string\">" + this.pass + "</pass><src xsi:type=\"xsd:string\">" + this.remitente
                        + "</src><dst xsi:type=\"xsd:string\">" + countryPhone(destinatario) + "</dst><msg xsi:type=\"xsd:string\">" + mensaje
                        + "</msg><date xsi:nil=\"true\"/><name xsi:nil=\"true\"/></ns1:sendSMS></SOAP-ENV:Body></SOAP-ENV:Envelope>";
            }

            if (StringUtils.startsWithIgnoreCase(urlConsulta, "https")) {
                vHttpClient = UtilsEnum.instance.createHTTPSSLClient();
            } else {
                vHttpClient = new DefaultHttpClient();
            }

            vHttpPost = new HttpPost(this.urlEnvio);
            vHttpPost.addHeader("Content-Type", "application/xml;charset=UTF-8");
            vHttpPost.setEntity(new StringEntity(vXmlRequest, ContentType.create("text/xml", Consts.UTF_8)));
            vHttpResponse = vHttpClient.execute(vHttpPost);

            if (vHttpResponse.getStatusLine().getStatusCode() == 200) {
                vHttpEntity = vHttpResponse.getEntity();

                vBufferedReader = new BufferedReader(new InputStreamReader(vHttpEntity.getContent()));

                vResult = new StringBuilder();

                while ((vLine = vBufferedReader.readLine()) != null) {
                    vResult.append(vLine + " ");
                }

                vBufferedReader.close();

                vDocument = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(new ByteArrayInputStream(
                        vResult.toString().replaceAll("&lt;", "<").replaceAll("&gt;", ">").getBytes(StandardCharsets.UTF_8)));
                vDocument.normalize();
                vXPath = XPathFactory.newInstance().newXPath();

                if (certificado) {
                    if ("200".equalsIgnoreCase(vXPath.compile("//xtratelecom-sms-response/smsCert/codigo").evaluate(vDocument))) {
                        logger.info("##### Envio (" + String.valueOf(destinatario) + "): >> " + vResult.toString());
                    } else {
                        throw new RuleException(vXPath.compile("//xtratelecom-sms-response/smsCert/descripcion").evaluate(vDocument));
                    }
                } else {
                    if ("200".equalsIgnoreCase(vXPath.compile("//xtratelecom-sms-response/sms/codigo").evaluate(vDocument))) {
                        logger.info("##### Envio (" + String.valueOf(destinatario) + "): >> " + vResult.toString());
                    } else {
                        throw new RuleException(vXPath.compile("//xtratelecom-sms-response/sms/descripcion").evaluate(vDocument));
                    }
                }
            } else {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), vHttpResponse.toString());
            }
        } catch (RuleException ex) {
            throw new RuleException(ex.getMessage());
        } catch (BusinessException ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        } finally {
            if (vBufferedReader != null) {
                try {
                    vBufferedReader.close();
                } catch (Exception ex) {
                    logger.error(ex.getMessage(), ex);
                }
            }
        }
    }
}
