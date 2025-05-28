package es.gossan.be.app.it;

import java.util.HashMap;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.apache.hc.core5.http.ClassicHttpResponse;
import org.apache.hc.core5.http.ContentType;
import org.apache.hc.core5.http.HttpHeaders;
import org.apache.hc.core5.http.Method;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.app.gs.param.ParamGSDTO;
import es.gossan.helpers.http.GosConnectionException;
import es.gossan.helpers.http.GosRuleConnectionException;
import es.gossan.helpers.http.HTTPUtils;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.system.param.business.IParamGSBusiness;

public class GosServicesConn {

    public GosServicesConn() {
        // No hacemos nada
    }

    private static Logger logger = LoggerFactory.getLogger(GosServicesConn.class);

    private static final String HEADER_TOKEN_ID = "tokenId";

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

    public void readResponseEmpty(ClassicHttpResponse response) throws BusinessException, RuleException {
        try {
            HTTPUtils.client.validateResponse(response);
        } catch (GosConnectionException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        } catch (GosRuleConnectionException e) {
            throw new RuleException(e, e.getMessage());
        }
    }

    public <B> B readResponseOtherEntity(ClassicHttpResponse response, TypeReference<B> typeReference) throws BusinessException, RuleException {
        try {
            HTTPUtils.client.validateResponse(response);
            return HTTPUtils.client.readResponseOtherEntity(response, omapper, typeReference);
        } catch (GosConnectionException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        } catch (GosRuleConnectionException e) {
            throw new RuleException(e, e.getMessage());
        }
    }

    public ClassicHttpResponse sendRequest(Method method, String url, Object dto) throws BusinessException {
        try {
            return HTTPUtils.client.send(method, headers(), urlService() + url, dto != null ? omapper.writeValueAsString(dto) : null,
                    ContentType.APPLICATION_JSON);
        } catch (GosConnectionException | JsonProcessingException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "Error de comunicacion. Response null");
        }
    }

    public Map<String, String> headers() {
        Map<String, String> header = new HashMap<>();
        header.put(HttpHeaders.ACCEPT, ContentType.APPLICATION_JSON.toString());
        header.put(HttpHeaders.CONTENT_TYPE, ContentType.APPLICATION_JSON.toString());
        header.put(HEADER_TOKEN_ID, apiToken);
        return header;
    }

    public ObjectMapper mapper() {
        return omapper;
    }

    public String urlService() {
        return urlService;
    }
}
