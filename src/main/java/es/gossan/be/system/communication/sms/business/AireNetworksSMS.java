package es.gossan.be.system.communication.sms.business;

import java.io.BufferedReader;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;

import org.apache.commons.codec.binary.Base64;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.HttpResponse;
import org.apache.http.NameValuePair;
import org.apache.http.client.HttpClient;
import org.apache.http.client.entity.UrlEncodedFormEntity;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.impl.client.DefaultHttpClient;
import org.apache.http.message.BasicNameValuePair;
import org.apache.log4j.Logger;

import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;

import es.gossan.be.core.exceptions.BusinessErrorCode;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.common.utils.UtilsEnum;

public class AireNetworksSMS implements IProveedorSMS {

    private static final Logger logger = Logger.getLogger(AireNetworksSMS.class);

    private String urlEnvio; // http://panel.sendingsms.es/lib_sending.ws?url=enviaSMS
    private String urlConsulta;
    private String user;
    private String pass;

    public static class Result {
        private String estado = null;
        private String msg = null;

        public Result() {
        }

        public final String getEstado() {
            return estado;
        }

        public final void setEstado(String estado) {
            this.estado = estado;
        }

        public final String getMsg() {
            return msg;
        }

        public final void setMsg(String msg) {
            this.msg = msg;
        }
    }

    public AireNetworksSMS() {
    }

    public AireNetworksSMS(String user, String pass, String urlEnvio, String urlConsulta) {
        this.user = user;
        this.pass = pass;
        this.urlEnvio = urlEnvio;
        this.urlConsulta = urlConsulta;
    }

    @Override
    public List<String> consultaCreditos() throws BusinessException, RuleException {
        BufferedReader vBufferedReader = null;
        List<String> vCreditos = null;

        if (urlConsulta != null && !StringUtils.isBlank(urlConsulta)) {
            try {
                /*
                 * No existe documentación para obtener los créditos
                 */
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
        Result vResult;
        Base64 vBase64 = new Base64();
        String ENC = "UTF-8";
        List<NameValuePair> vParams;
        ObjectMapper vObjectMapper = new ObjectMapper();

        try {
            vObjectMapper.setSerializationInclusion(Include.NON_NULL);

            if (StringUtils.startsWithIgnoreCase(urlConsulta, "https")) {
                vHttpClient = UtilsEnum.instance.createHTTPSSLClient();
            } else {
                vHttpClient = new DefaultHttpClient();
            }

            vHttpPost = new HttpPost(this.urlEnvio);
            vHttpPost.addHeader("Content-Type", "application/x-www-form-urlencoded");
            vHttpPost.addHeader("Authorization", "Basic " + new String(vBase64.encode((this.user + ":" + this.pass).getBytes(ENC)), ENC).trim());

            vParams = new ArrayList<NameValuePair>(2);
            vParams.add(new BasicNameValuePair("sms", mensaje));
            vParams.add(new BasicNameValuePair("destino", destinatario));

            vHttpPost.setEntity(new UrlEncodedFormEntity(vParams, ENC));
            vHttpResponse = vHttpClient.execute(vHttpPost);

            switch (vHttpResponse.getStatusLine().getStatusCode()) {
                case 200:
                    vResult = readResponseOtherEntity(vHttpResponse, Result.class);

                    logger.info("##### Envio (" + String.valueOf(destinatario) + "): >> " + vObjectMapper.writeValueAsString(vResult));
                    break;
                case 400:
                    vResult = readResponseOtherEntity(vHttpResponse, Result.class);

                    logger.info("##### Envio (" + String.valueOf(destinatario) + "): >> " + vObjectMapper.writeValueAsString(vResult));

                    throw new RuleException(vResult.msg);
                default:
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
}
