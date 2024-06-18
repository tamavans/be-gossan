package es.gossan.be.system.communication.sms.business;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.apache.hc.client5.http.classic.HttpClient;
import org.apache.hc.client5.http.classic.methods.HttpPost;
import org.apache.hc.client5.http.entity.UrlEncodedFormEntity;
import org.apache.hc.core5.http.ClassicHttpResponse;
import org.apache.hc.core5.http.HttpEntity;
import org.apache.hc.core5.http.HttpHost;
import org.apache.hc.core5.http.NameValuePair;
import org.apache.hc.core5.http.message.BasicNameValuePair;
import org.apache.log4j.Logger;

import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.common.utils.HTTPUtils;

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

        if (urlConsulta != null && !StringUtils.isBlank(urlConsulta)) {
            try {
                /*
                 * No existe documentación para obtener los créditos
                 */
            } catch (Exception ex) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
            }
        }
        return creditos;
    }

    @Override
    public void enviarSMS(String destinatario, String mensaje, boolean certificado) throws BusinessException {
        HttpClient vHttpClient;
        HttpPost vHttpPost;
        HttpEntity vHttpEntity;
        ClassicHttpResponse vClassicHttpResponse;
        String vLine;
        StringBuilder vResult;
        List<NameValuePair> vParams;

        try {
            vParams = new ArrayList<>(2);
            vParams.add(new BasicNameValuePair("text", mensaje));
            vParams.add(new BasicNameValuePair("number", destinatario));

            vHttpClient = HTTPUtils.client.createClient();

            vHttpPost = new HttpPost(urlEnvio);
            vHttpPost.setEntity(new UrlEncodedFormEntity(vParams, StandardCharsets.UTF_8));
            vClassicHttpResponse = vHttpClient.executeOpen(HttpHost.create(this.urlEnvio), vHttpPost, null);

            vHttpEntity = vClassicHttpResponse.getEntity();

            try (BufferedReader vBufferedReader = new BufferedReader(new InputStreamReader(vHttpEntity.getContent()))) {

                vResult = new StringBuilder();

                while ((vLine = vBufferedReader.readLine()) != null) {
                    vResult.append(vLine + " ");
                }
            }

            if ("0".equals(vResult.toString().trim())) {
                logger.info("##### Envio (" + destinatario + "): >> " + vResult.toString());
            } else {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, vResult.toString());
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
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
    }
}
