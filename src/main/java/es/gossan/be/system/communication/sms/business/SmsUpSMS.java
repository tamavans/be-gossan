package es.gossan.be.system.communication.sms.business;

import java.io.BufferedReader;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;

import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.HttpResponse;
import org.apache.http.client.HttpClient;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.ContentType;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.DefaultHttpClient;
import org.apache.log4j.Logger;

import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;

import es.gossan.be.core.exceptions.BusinessErrorCode;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.common.utils.UtilsEnum;

public class SmsUpSMS implements IProveedorSMS {

    private static final Logger logger = Logger.getLogger(SmsUpSMS.class);

    private String urlEnvio; // https://api.gateway360.com/api/3.0/sms/send
    private String urlConsulta; // https://api.gateway360.com/api/3.0/account/get-balance
    private String apiKey;
    private String nombreProveedor;

    public static class SmsUpSMSResultGetBalance {
        private String balance = null;
        private String currency = null;

        public SmsUpSMSResultGetBalance() {

        }

        public final String getBalance() {
            return balance;
        }

        public final void setBalance(String balance) {
            this.balance = balance;
        }

        public final String getCurrency() {
            return currency;
        }

        public final void setCurrency(String currency) {
            this.currency = currency;
        }
    }

    public static class SmsUpSMSResultSend {
        private String status = null;
        private String sms_id = null;
        private String custom = null;

        public SmsUpSMSResultSend() {
        }

        public final String getStatus() {
            return status;
        }

        public final void setStatus(String status) {
            this.status = status;
        }

        public final String getSms_id() {
            return sms_id;
        }

        public final void setSms_id(String sms_id) {
            this.sms_id = sms_id;
        }

        public final String getCustom() {
            return custom;
        }

        public final void setCustom(String custom) {
            this.custom = custom;
        }
    }

    public static class SmsUpSMSResponse {
        private String status = null;

        public SmsUpSMSResponse() {

        }

        public final String getStatus() {
            return status;
        }

        public final void setStatus(String status) {
            this.status = status;
        }
    }

    public static class SmsUpSMSResponseGetBalance extends SmsUpSMSResponse {
        private SmsUpSMSResultGetBalance result = null;

        public SmsUpSMSResponseGetBalance() {

        }

        public final SmsUpSMSResultGetBalance getResult() {
            return result;
        }

        public final void setResult(SmsUpSMSResultGetBalance result) {
            this.result = result;
        }
    }

    public static class SmsUpSMSResponseSend extends SmsUpSMSResponse {

        private List<SmsUpSMSResultSend> result = new ArrayList<SmsUpSMSResultSend>();

        public SmsUpSMSResponseSend() {
        }

        public final List<SmsUpSMSResultSend> getResult() {
            return result;
        }

        public final void setResult(List<SmsUpSMSResultSend> result) {
            this.result = result;
        }
    }

    public static class SmsUpSMSError {
        private String status = null;
        private String error_id = null;
        private String error_msg = null;

        public SmsUpSMSError() {

        }

        public final String getStatus() {
            return status;
        }

        public final void setStatus(String status) {
            this.status = status;
        }

        public final String getError_id() {
            return error_id;
        }

        public final void setError_id(String error_id) {
            this.error_id = error_id;
        }

        public final String getError_msg() {
            return error_msg;
        }

        public final void setError_msg(String error_msg) {
            this.error_msg = error_msg;
        }
    }

    public static class SmsUpSMSMessage {
        private String from = null;
        private String to = null;
        private String text = null;

        public SmsUpSMSMessage() {

        }

        public final String getFrom() {
            return from;
        }

        public final void setFrom(String from) {
            this.from = from;
        }

        public final String getTo() {
            return to;
        }

        public final void setTo(String to) {
            this.to = to;
        }

        public final String getText() {
            return text;
        }

        public final void setText(String text) {
            this.text = text;
        }
    }

    public static class SmsUPSMSRequest {
        private String api_key = null;

        public SmsUPSMSRequest() {

        }

        public final String getApi_key() {
            return api_key;
        }

        public final void setApi_key(String api_key) {
            this.api_key = api_key;
        }
    }

    public static class SmsUPSMSRequestSend extends SmsUPSMSRequest {
        private List<SmsUpSMSMessage> messages = new ArrayList<SmsUpSMSMessage>();

        public SmsUPSMSRequestSend() {

        }

        public final List<SmsUpSMSMessage> getMessages() {
            return messages;
        }

        public final void setMessages(List<SmsUpSMSMessage> messages) {
            this.messages = messages;
        }
    }

    public SmsUpSMS() {
    }

    public SmsUpSMS(String apiKey, String nombreProveedor, String urlEnvio, String urlConsulta) {
        this.apiKey = apiKey;
        this.nombreProveedor = nombreProveedor;
        this.urlEnvio = urlEnvio;
        this.urlConsulta = urlConsulta;
    }

    @Override
    public List<String> consultaCreditos() throws BusinessException, RuleException {
        BufferedReader vBufferedReader = null;
        HttpClient vHttpClient;
        HttpPost vHttpPost;
        HttpResponse vHttpResponse;
        SmsUpSMSResponseGetBalance vSmsUpSMSResponseGetBalance;
        ObjectMapper vObjectMapper = new ObjectMapper();
        SmsUPSMSRequest vSmsUPSMSRequest;
        List<String> vCreditos = null;

        if (this.urlConsulta != null && !StringUtils.isBlank(this.urlConsulta)) {
            try {
                vSmsUPSMSRequest = new SmsUPSMSRequestSend();

                vSmsUPSMSRequest.setApi_key(this.apiKey);

                vObjectMapper.setSerializationInclusion(Include.NON_NULL);

                if (StringUtils.startsWithIgnoreCase(this.urlConsulta, "https")) {
                    vHttpClient = UtilsEnum.instance.createHTTPSSLClient();
                } else {
                    vHttpClient = new DefaultHttpClient();
                }

                vHttpPost = new HttpPost(this.urlConsulta);
                // vHttpPost.addHeader("Content-Type", "application/json");

                vHttpPost.setEntity(new StringEntity(vObjectMapper.writeValueAsString(vSmsUPSMSRequest), ContentType.APPLICATION_JSON));
                vHttpResponse = vHttpClient.execute(vHttpPost);

                vSmsUpSMSResponseGetBalance = response(vHttpResponse, SmsUpSMSResponseGetBalance.class);

                vCreditos = new ArrayList<String>();

                vCreditos.add(vSmsUpSMSResponseGetBalance.getResult().getBalance() + " " + vSmsUpSMSResponseGetBalance.getResult().getCurrency());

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

    @Override
    public void enviarSMS(String destinatario, String mensaje, boolean certificado) throws BusinessException, RuleException {
        BufferedReader vBufferedReader = null;
        HttpClient vHttpClient;
        HttpPost vHttpPost;
        HttpResponse vHttpResponse;
        SmsUpSMSResponseSend vSmsUpSMSResponseSend;
        ObjectMapper vObjectMapper = new ObjectMapper();
        SmsUPSMSRequestSend vSmsUPSMSRequestSend;
        SmsUpSMSMessage vMessage;
        String ENC = "ISO-8859-1";

        try {
            logger.info("##### Envio (" + String.valueOf(destinatario) + "): >> ");

            mensaje = mensaje.replace("á", "a");
            mensaje = mensaje.replace("é", "e");
            mensaje = mensaje.replace("í", "i");
            mensaje = mensaje.replace("ó", "o");
            mensaje = mensaje.replace("ú", "u");

            mensaje = mensaje.replace("Á", "A");
            mensaje = mensaje.replace("É", "E");
            mensaje = mensaje.replace("Í", "I");
            mensaje = mensaje.replace("Ó", "O");
            mensaje = mensaje.replace("Ú", "U");

            mensaje = mensaje.replace("€", "E");

            vSmsUPSMSRequestSend = new SmsUPSMSRequestSend();
            vMessage = new SmsUpSMSMessage();

            vMessage.setFrom(this.nombreProveedor);
            vMessage.setTo("34" + destinatario);
            vMessage.setText(new String(mensaje.getBytes(), ENC));

            vSmsUPSMSRequestSend.setApi_key(this.apiKey);
            vSmsUPSMSRequestSend.getMessages().add(vMessage);

            vObjectMapper.setSerializationInclusion(Include.NON_NULL);

            if (StringUtils.startsWithIgnoreCase(urlConsulta, "https")) {
                vHttpClient = UtilsEnum.instance.createHTTPSSLClient();
            } else {
                vHttpClient = new DefaultHttpClient();
            }

            vHttpPost = new HttpPost(this.urlEnvio);
            vHttpPost.addHeader("Content-Type", "application/json");

            vHttpPost.setEntity(new StringEntity(vObjectMapper.writeValueAsString(vSmsUPSMSRequestSend), ContentType.APPLICATION_JSON));
            vHttpResponse = vHttpClient.execute(vHttpPost);

            vSmsUpSMSResponseSend = response(vHttpResponse, SmsUpSMSResponseSend.class);

            logger.info(vObjectMapper.writeValueAsString(vSmsUpSMSResponseSend));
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

    private <T> T readResponseOtherEntity(HttpResponse pResponse, Class<T> pValueType) throws Exception {
        byte[] vContent;
        ObjectMapper vObjectMapper;

        if (pResponse != null) {
            vContent = IOUtils.toByteArray(pResponse.getEntity().getContent());

            if (vContent != null && vContent.length > 0) {
                vObjectMapper = new ObjectMapper();
                vObjectMapper.setDateFormat(new SimpleDateFormat("d/M/yyyy"));
                vObjectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

                return vObjectMapper.readValue(vContent, pValueType);
            } else {
                throw new RuntimeException(pResponse.toString());
            }
        } else {
            throw new Exception("Error de comunicacion. Response null");
        }
    }

    private <T> T response(HttpResponse pResponse, Class<T> pValueType) throws Exception {
        SmsUpSMSError vSmsUpSMSError;
        ObjectMapper vObjectMapper = new ObjectMapper();

        switch (pResponse.getStatusLine().getStatusCode()) {
            case 200:
                return readResponseOtherEntity(pResponse, pValueType);
            case 400:
            case 401:
            case 403:
                vSmsUpSMSError = readResponseOtherEntity(pResponse, SmsUpSMSError.class);

                logger.info(vObjectMapper.writeValueAsString(vSmsUpSMSError));

                throw new RuleException(vSmsUpSMSError.error_msg);
            default:
                throw new RuntimeException(pResponse.toString());
        }
    }
}
