package es.gossan.be.system.communication.sms.business;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.apache.http.HttpEntity;
import org.apache.http.HttpResponse;
import org.apache.http.NameValuePair;
import org.apache.http.client.HttpClient;
import org.apache.http.client.entity.UrlEncodedFormEntity;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.impl.client.DefaultHttpClient;
import org.apache.http.message.BasicNameValuePair;
import org.apache.log4j.Logger;

import es.gossan.be.core.exceptions.BusinessErrorCode;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.common.utils.UtilsEnum;

public class AlmansaSMS implements IProveedorSMS {

    private static final Logger logger = Logger.getLogger(AlmansaSMS.class);

    private String urlEnvio; // http://scripts.tvalmansa.es/sms/gossan/sms.php
    private String urlConsulta; // No disponible
    private String user;
    private String pass;
    private String remitente;

    public AlmansaSMS() {
    }

    public AlmansaSMS(String user, String pass, String urlEnvio, String urlConsulta, String remitente) {
        this.user = user;
        this.pass = pass;
        this.urlEnvio = urlEnvio;
        this.urlConsulta = urlConsulta;
        this.remitente = remitente;
    }

    @Override
    public List<String> consultaCreditos() throws BusinessException {
        List<String> creditos = null;
        BufferedReader rd = null;

        if (urlConsulta != null && !StringUtils.isBlank(urlConsulta)) {
            try {
                /*
                 * No existe documentación para obtener los créditos
                 */
            } catch (Exception ex) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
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
        BufferedReader vBufferedReader = null;
        HttpClient vHttpClient;
        HttpPost vHttpPost;
        HttpEntity vHttpEntity;
        HttpResponse vHttpResponse;
        String vLine;
        StringBuilder vResult;
        List<NameValuePair> vParams;

        try {
            vParams = new ArrayList<NameValuePair>(2);
            vParams.add(new BasicNameValuePair("text", mensaje));
            vParams.add(new BasicNameValuePair("number", destinatario));

            if (StringUtils.startsWithIgnoreCase(urlEnvio, "https")) {
                vHttpClient = UtilsEnum.instance.createHTTPSSLClient();
            } else {
                vHttpClient = new DefaultHttpClient();
            }

            vHttpPost = new HttpPost(urlEnvio);
            vHttpPost.setEntity(new UrlEncodedFormEntity(vParams, "UTF-8"));
            vHttpResponse = vHttpClient.execute(vHttpPost);

            vHttpEntity = vHttpResponse.getEntity();

            vBufferedReader = new BufferedReader(new InputStreamReader(vHttpEntity.getContent()));

            vResult = new StringBuilder();

            while ((vLine = vBufferedReader.readLine()) != null) {
                vResult.append(vLine + " ");
            }

            vBufferedReader.close();

            if ("0".equals(vResult.toString().trim())) {
                logger.info("##### Envio (" + String.valueOf(destinatario) + "): >> " + vResult.toString());
            } else {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), vResult.toString());
                // /////////// ERROR CODES //////////////////
                // 0 -> OK
                // 1 –> POST mal formado
                // 2 -> campos vacío o campos con formato incorrecto
                // 3 -> texto mal formado
                // 4 -> error al insertar en la base de datos
                // 5 -> error al conectar al servidor de base de datos
                // 6 -> error al conectar a la base de datos
                // //////////////////////////////////////////////
            }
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
