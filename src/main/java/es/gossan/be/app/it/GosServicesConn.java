package es.gossan.be.app.it;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.HttpResponse;
import org.apache.http.HttpStatus;
import org.apache.http.entity.ContentType;
import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import es.gossan.be.core.exceptions.BusinessErrorCode;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.system.param.business.IParamGSBusiness;
import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.app.gs.param.ParamGSDTO;
import es.gossan.common.utils.Constantes;
import es.gossan.common.utils.GosConnectionException;
import es.gossan.common.utils.HTTPUtils;
import es.gossan.common.utils.HTTPUtils.METHOD;

public class GosServicesConn {

    public GosServicesConn() {
    }

    private static Logger logger = Logger.getLogger(GosServicesConn.class);

    @Autowired
    private IParamGSBusiness paramGSBusiness;

    private String urlService = "";
    private String apiToken = "";
    private ObjectMapper omapper = null;

    public void init() {
        try {
            ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.GOSSERVICES_API);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                urlService = param.getValor();
            }
            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.GOSSERVICES_TOKEN);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                apiToken = param.getValor();
            }
            omapper = new ObjectMapper();
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        }
    }

    public void readResponseEmpty(HttpResponse response) throws BusinessException, RuleException {
        try {
            if (response != null) {
                if (response.getStatusLine().getStatusCode() != HttpStatus.SC_OK) {
                    if (response.getStatusLine().getStatusCode() == HttpStatus.SC_UNPROCESSABLE_ENTITY) {
                        throw new RuleException(HTTPUtils.client.readResponse(response));
                    } else {
                        throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                                String.valueOf(response.getStatusLine().getStatusCode()));
                    }
                }
            } else {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Error de comunicacion. Response null");
            }

        } catch (GosConnectionException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Error de comunicacion. Response null");
        }
    }

    public <B> B readResponseOtherEntity(HttpResponse response, TypeReference<B> typeReference) throws BusinessException, RuleException {
        try {
            if (response != null) {

                if (response.getStatusLine().getStatusCode() == HttpStatus.SC_OK) {
                    byte[] data = IOUtils.toByteArray(response.getEntity().getContent());
                    if (data != null && data.length > 0) {
                        return omapper.readValue(data, typeReference);
                    }
                } else {
                    if (response.getStatusLine().getStatusCode() == HttpStatus.SC_UNPROCESSABLE_ENTITY) {
                        throw new RuleException(HTTPUtils.client.readResponse(response));
                    }
                    throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), String.valueOf(response.getStatusLine().getStatusCode()));
                }
            } else {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Error de comunicacion. Response null");
            }
        } catch (GosConnectionException | IOException ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
        return null;
    }

    public HttpResponse sendRequest(METHOD method, String url, Object dto) throws BusinessException {
        try {
            return HTTPUtils.client.send(method, headers(), urlService() + url, dto != null ? omapper.writeValueAsString(dto) : null,
                    ContentType.APPLICATION_JSON);
        } catch (GosConnectionException | JsonProcessingException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Error de comunicacion. Response null");
        }
    }

    public Map<String, String> headers() {
        Map<String, String> header = new HashMap<>();
        header.put("Accept", ContentType.APPLICATION_JSON.toString());
        header.put("Content-Type", ContentType.APPLICATION_JSON.toString());
        header.put(Constantes.Header.TOKEN_ID, apiToken);
        return header;
    }

    public ObjectMapper mapper() {
        return omapper;
    }

    public String urlService() {
        return urlService;
    }
}
