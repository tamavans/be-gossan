package es.gossan.be.system.communication.sms.business;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.URLEncoder;
import java.util.Arrays;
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

public class EsendexSMS implements IProveedorSMS {

    private static final String TXT_CODIFICACION = "ISO-8859-1";

    private static final Logger logger = Logger.getLogger(EsendexSMS.class);

    private String urlEnvio;
    private String account;
    private String user;
    private String pass;

    public EsendexSMS() {
    }

    public EsendexSMS(String user, String pass, String urlEnvio, String account) {
        this.user = user;
        this.pass = pass;
        this.urlEnvio = urlEnvio;
        this.account = account;
    }

    @Override
    public List<String> consultaCreditos() throws BusinessException {
        return Arrays.asList("");
    }

    @Override
    public void enviarSMS(String destinatario, String mensaje, boolean certificado) throws BusinessException {
        BufferedReader rd = null;
        OutputStreamWriter wr = null;
        try {

            String data = "";
            // https://www.esendex.com/secure/messenger/formpost/SendSMS.aspx?username=xxx@xxx.com&account=ex000xxxx&password=xxx&recipient=xxx&body=xxx&plaintext=1
            data = urlEnvio + "?";
            // https://www.esendex.com/secure/messenger/formpost/SendSMS.aspx?

            data += "username=" + URLEncoder.encode(user, TXT_CODIFICACION);
            data += "&account=" + URLEncoder.encode(account, TXT_CODIFICACION);
            data += "&password=" + URLEncoder.encode(pass, TXT_CODIFICACION);
            data += "&recipient=" + URLEncoder.encode(destinatario, TXT_CODIFICACION);
            data += "&body=" + URLEncoder.encode(mensaje, TXT_CODIFICACION);
            data += "&plaintext=1";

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
