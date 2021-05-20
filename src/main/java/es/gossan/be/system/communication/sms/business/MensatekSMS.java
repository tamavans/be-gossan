package es.gossan.be.system.communication.sms.business;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.apache.http.HttpEntity;
import org.apache.http.HttpResponse;
import org.apache.http.client.HttpClient;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.impl.client.DefaultHttpClient;
import org.apache.log4j.Logger;

import es.gossan.be.core.exceptions.BusinessErrorCode;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.common.utils.UtilsEnum;

public class MensatekSMS implements IProveedorSMS {

    private static final String TXT_CODIFICACION = "ISO-8859-1";

    private static final Logger logger = Logger.getLogger(MensatekSMS.class);

    private String urlEnvio;
    private String urlConsulta;
    private String user;
    private String pass;
    private String remitente;
    private String mailReport;
    private String report;

    public MensatekSMS() {
    }

    public MensatekSMS(String user, String pass, String urlEnvio, String urlConsulta, String remitente, String mailReport, String report) {
        this.user = user;
        this.pass = pass;
        this.urlEnvio = urlEnvio;
        this.urlConsulta = urlConsulta;
        this.remitente = remitente;
        this.mailReport = mailReport;
        this.report = report;
    }

    @Override
    public List<String> consultaCreditos() throws BusinessException {
        String surl = "";
        List<String> creditos = null;

        if (urlConsulta != null && !StringUtils.isBlank(urlConsulta)) {
            BufferedReader rd = null;
            try {
                creditos = new ArrayList<String>();

                // Send data : "http://api.mensatek.com/v4/creditos.php"
                surl = urlConsulta + "?";
                surl += "Correo=" + URLEncoder.encode(user, TXT_CODIFICACION);
                surl += "&Passwd=" + URLEncoder.encode(pass, TXT_CODIFICACION);

                HttpClient httpclient = null;
                if (StringUtils.startsWithIgnoreCase(surl, "https")) {
                    httpclient = UtilsEnum.instance.createHTTPSSLClient();
                } else {
                    httpclient = new DefaultHttpClient();
                }
                // Prepare a request object
                HttpGet httpget = new HttpGet(surl);

                // Execute the request
                HttpResponse response = httpclient.execute(httpget);

                // Get hold of the response entity
                HttpEntity entity = response.getEntity();

                // If the response does not enclose an entity, there is no need
                // to worry about connection release
                if (entity != null) {
                    rd = new BufferedReader(new InputStreamReader(entity.getContent()));
                    String linea = null;
                    while ((linea = rd.readLine()) != null) {
                        if ((StringUtils.indexOf(linea, "Cred:")) >= 0) {
                            creditos.add(StringUtils.replace(linea, "Cred:", "").trim());
                        }
                    }
                    linea = null;
                }
            } catch (Exception ex) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parametros");
            } finally {
                if (rd != null) {
                    try {
                        rd.close();
                    } catch (Exception ex) {
                        logger.error(ex.getMessage(), ex);
                    }
                }
            }
        }
        return creditos;
    }

    @Override
    public void enviarSMS(String destinatario, String mensaje, boolean certificado) throws BusinessException {
        BufferedReader rd = null;
        OutputStreamWriter wr = null;
        try {

            String data = "";

            data = urlEnvio + "?";

            data += "Destinatarios=" + URLEncoder.encode(destinatario, TXT_CODIFICACION);
            data += "&Correo=" + URLEncoder.encode(user, TXT_CODIFICACION);
            data += "&Passwd=" + URLEncoder.encode(pass, TXT_CODIFICACION);
            data += "&Mensaje=" + URLEncoder.encode(mensaje, TXT_CODIFICACION);
            data += "&Remitente=" + URLEncoder.encode(remitente, TXT_CODIFICACION);
            data += "&Flash=" + URLEncoder.encode("1", TXT_CODIFICACION);
            data += "&Report=" + URLEncoder.encode(this.report, TXT_CODIFICACION);
            if (!StringUtils.isBlank(mailReport)) {
                data += "&EmailReport=" + URLEncoder.encode(mailReport, TXT_CODIFICACION);
            }

            data += "&Descuento=" + URLEncoder.encode("0", TXT_CODIFICACION);

            HttpClient httpclient = null;
            if (StringUtils.startsWithIgnoreCase(data, "https")) {
                httpclient = UtilsEnum.instance.createHTTPSSLClient();
            } else {
                httpclient = new DefaultHttpClient();
            }
            // Prepare a request object
            HttpGet httpget = new HttpGet(data);

            // Execute the request
            HttpResponse response = httpclient.execute(httpget);

            // Get hold of the response entity
            HttpEntity entity = response.getEntity();

            // If the response does not enclose an entity, there is no need
            // to worry about connection release
            if (entity != null) {
                rd = new BufferedReader(new InputStreamReader(entity.getContent()));
                String line;
                logger.info("##### Envio: >>");
                while ((line = rd.readLine()) != null) {
                    logger.info(line);
                }
                line = null;
            }

        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        } finally {
            if (rd != null) {
                try {
                    rd.close();
                } catch (IOException e) {
                    logger.warn(e.getMessage(), e);
                }
            }
            if (wr != null) {
                try {
                    wr.close();
                } catch (Exception ex) {
                    logger.warn(ex.getMessage(), ex);
                }
            }
        }
    }

}
