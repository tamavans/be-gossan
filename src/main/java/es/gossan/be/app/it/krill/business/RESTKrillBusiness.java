package es.gossan.be.app.it.krill.business;

import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.apache.hc.core5.http.ContentType;
import org.apache.hc.core5.http.Method;
import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.system.param.business.IParamGSBusiness;
import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.app.gs.param.ParamGSDTO;
import es.gossan.common.dto.app.it.krillws.AddressProfileDTO;
import es.gossan.common.dto.app.it.krillws.CPEModelDTO;
import es.gossan.common.dto.app.it.krillws.CPEProfileDTO;
import es.gossan.common.dto.app.it.krillws.ContextDTO;
import es.gossan.common.dto.app.it.krillws.CustomerDTO;
import es.gossan.common.dto.app.it.krillws.KrillCPEDTO;
import es.gossan.common.dto.app.it.krillws.KrillCustomerDTO;
import es.gossan.common.dto.app.it.krillws.LineaProfileDTO;
import es.gossan.common.dto.app.it.krillws.PBXDTO;
import es.gossan.common.dto.app.it.krillws.TVProfileDTO;
import es.gossan.common.dto.core.ResponseDTO;
import es.gossan.helpers.http.RestUtils;
import jakarta.annotation.PostConstruct;

@Component("krillBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.SUPPORTS)
public class RESTKrillBusiness implements IRESTKrillBusiness {

    private static final Logger logger = LoggerFactory.getLogger(RESTKrillBusiness.class);

    private static final String HEADER_TOKEN_ID = "tokenId";

    @Autowired
    private IParamGSBusiness paramGSBusiness;
    private String urlService = "";
    private String apiToken = "";

    @PostConstruct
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
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        }
    }

    @Override
    public ResponseDTO<CustomerDTO> createCustomer(CustomerDTO dto) {
        ResponseDTO<CustomerDTO> error = new ResponseDTO<>();
        error.setError(Boolean.FALSE);
        ObjectMapper mapper = new ObjectMapper();
        mapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);
        try {
            String response = RestUtils.instance.doRequest(Method.POST, HEADER_TOKEN_ID, urlService + "/krillws/customer", apiToken,
                    mapper.writeValueAsString(dto), ContentType.APPLICATION_JSON, ContentType.APPLICATION_JSON, ContentType.APPLICATION_JSON);

            logger.info(response);
            if (!StringUtils.isBlank(response)) {
                error = mapper.readValue(response.getBytes(), new TypeReference<ResponseDTO<CustomerDTO>>() {
                });
            }
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            error.setError(Boolean.TRUE);
            error.addMessage(ex.getMessage());
        }
        return error;
    }

    @Override
    public KrillCustomerDTO readCustomer(String idExterno) throws BusinessException {
        KrillCustomerDTO kcdto = null;
        ObjectMapper mapper = new ObjectMapper();
        mapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);
        try {
            String response = RestUtils.instance.doRequest(Method.GET, HEADER_TOKEN_ID, urlService + "/krillws/customer/" + String.valueOf(idExterno),
                    apiToken, null);

            logger.info(response);
            if (!StringUtils.isBlank(response)) {
                kcdto = mapper.readValue(response.getBytes(), KrillCustomerDTO.class);
            }
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        }

        return kcdto;
    }

    @Override
    public KrillCustomerDTO readCustomerFull(String idExterno) throws BusinessException {
        KrillCustomerDTO kcdto = null;
        ObjectMapper mapper = new ObjectMapper();
        mapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);
        try {
            String response = RestUtils.instance.doRequest(Method.GET, HEADER_TOKEN_ID,
                    urlService + "/krillws/customer/" + String.valueOf(idExterno) + "/full", apiToken, null);

            logger.info(response);
            if (!StringUtils.isBlank(response)) {
                kcdto = mapper.readValue(response.getBytes(), KrillCustomerDTO.class);
            }
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        }

        return kcdto;
    }

    @Override
    public ResponseDTO<CustomerDTO> updateCustomer(CustomerDTO dto) throws BusinessException {
        ResponseDTO<CustomerDTO> error = new ResponseDTO<>();
        error.setError(Boolean.FALSE);
        ObjectMapper mapper = new ObjectMapper();
        mapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);
        try {
            String response = RestUtils.instance.doRequest(Method.PUT, HEADER_TOKEN_ID, urlService + "/krillws/customer", apiToken,
                    mapper.writeValueAsString(dto), ContentType.APPLICATION_JSON, ContentType.APPLICATION_JSON, ContentType.APPLICATION_JSON);

            logger.info(response);
            if (!StringUtils.isBlank(response)) {
                error = mapper.readValue(response.getBytes(), new TypeReference<ResponseDTO<CustomerDTO>>() {
                });
            }
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            error.setError(Boolean.TRUE);
        }
        return error;
    }

    @Override
    public ResponseDTO<CustomerDTO> deleteCustomer(String idCustomer) throws BusinessException {
        ResponseDTO<CustomerDTO> error = new ResponseDTO<>();
        error.setError(Boolean.FALSE);
        ObjectMapper mapper = new ObjectMapper();
        mapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);
        try {
            String response = RestUtils.instance.doRequest(Method.DELETE, HEADER_TOKEN_ID, urlService + "/krillws/customer/" + idCustomer, apiToken,
                    "");

            logger.info(response);
            if (!StringUtils.isBlank(response)) {
                error = mapper.readValue(response.getBytes(), new TypeReference<ResponseDTO<CustomerDTO>>() {
                });
            }
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            error.setError(Boolean.TRUE);
        }
        return error;
    }

    @Override
    public ResponseDTO<CustomerDTO> createCPE(KrillCPEDTO dto) throws BusinessException {
        ResponseDTO<CustomerDTO> error = new ResponseDTO<>();
        error.setError(Boolean.FALSE);
        ObjectMapper mapper = new ObjectMapper();
        mapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);
        try {
            String response = RestUtils.instance.doRequest(Method.POST, HEADER_TOKEN_ID, urlService + "/krillws/cpe/", apiToken,
                    mapper.writeValueAsString(dto), ContentType.APPLICATION_JSON, ContentType.APPLICATION_JSON, ContentType.APPLICATION_JSON);

            logger.info(response);
            if (!StringUtils.isBlank(response)) {
                error = mapper.readValue(response.getBytes(), new TypeReference<ResponseDTO<CustomerDTO>>() {
                });
            }
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            error.setError(Boolean.TRUE);
        }
        return error;
    }

    @Override
    public KrillCPEDTO readCPE(String idCPE) throws BusinessException {
        KrillCPEDTO kcdto = null;
        ObjectMapper mapper = new ObjectMapper();
        mapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);
        try {
            String response = RestUtils.instance.doRequest(Method.GET, HEADER_TOKEN_ID, urlService + "/krillws/cpe/" + idCPE, apiToken, null);

            logger.info(response);
            if (!StringUtils.isBlank(response)) {
                kcdto = mapper.readValue(response.getBytes(), KrillCPEDTO.class);
            }
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        }

        return kcdto;
    }

    @Override
    public KrillCPEDTO readCPERef(String referencia) throws BusinessException {
        KrillCPEDTO kcdto = null;
        ObjectMapper mapper = new ObjectMapper();
        mapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);
        try {
            String response = RestUtils.instance.doRequest(Method.GET, HEADER_TOKEN_ID, urlService + "/krillws/cpe/mac/" + referencia, apiToken,
                    null);

            logger.info(response);
            if (!StringUtils.isBlank(response)) {
                kcdto = mapper.readValue(response.getBytes(), KrillCPEDTO.class);
            }
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        }

        return kcdto;
    }

    @Override
    public ResponseDTO<CustomerDTO> updateCPE(KrillCPEDTO dto) throws BusinessException {
        ResponseDTO<CustomerDTO> error = new ResponseDTO<>();
        error.setError(Boolean.FALSE);
        ObjectMapper mapper = new ObjectMapper();
        mapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);
        try {
            String response = RestUtils.instance.doRequest(Method.PUT, HEADER_TOKEN_ID, urlService + "/krillws/cpe/", apiToken,
                    mapper.writeValueAsString(dto), ContentType.APPLICATION_JSON, ContentType.APPLICATION_JSON, ContentType.APPLICATION_JSON);

            logger.info(response);
            if (!StringUtils.isBlank(response)) {
                error = mapper.readValue(response.getBytes(), new TypeReference<ResponseDTO<CustomerDTO>>() {
                });
            }
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            error.setError(Boolean.TRUE);
        }
        return error;
    }

    @Override
    public ResponseDTO<CustomerDTO> deleteCPE(String idCPE) throws BusinessException {
        ResponseDTO<CustomerDTO> error = new ResponseDTO<>();
        error.setError(Boolean.FALSE);
        ObjectMapper mapper = new ObjectMapper();
        mapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);
        try {
            String response = RestUtils.instance.doRequest(Method.DELETE, HEADER_TOKEN_ID, urlService + "/krillws/cpe/" + idCPE, apiToken, "");

            logger.info(response);
            if (!StringUtils.isBlank(response)) {
                error = mapper.readValue(response.getBytes(), new TypeReference<ResponseDTO<CustomerDTO>>() {
                });
            }
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            error.setError(Boolean.TRUE);
        }
        return error;
    }

    @Override
    public List<CPEModelDTO> readCPEModels() throws BusinessException {
        List<CPEModelDTO> list = null;
        ObjectMapper mapper = new ObjectMapper();
        mapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);
        try {
            String response = RestUtils.instance.doRequest(Method.GET, HEADER_TOKEN_ID, urlService + "/krillws/cpe_models", apiToken, null);

            logger.info(response);
            if (!StringUtils.isBlank(response)) {
                list = mapper.readValue(response.getBytes(), new TypeReference<List<CPEModelDTO>>() {
                });
            }
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        }
        return list;
    }

    @Override
    public List<CPEProfileDTO> readCPEProfile(String tech) throws BusinessException {
        List<CPEProfileDTO> list = null;
        ObjectMapper mapper = new ObjectMapper();
        mapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);
        try {
            String response = null;
            if (StringUtils.isBlank(tech)) {
                response = RestUtils.instance.doRequest(Method.GET, HEADER_TOKEN_ID, urlService + "/krillws/cpe_profile", apiToken, null);
            } else {
                response = RestUtils.instance.doRequest(Method.GET, HEADER_TOKEN_ID, urlService + "/krillws/cpe_profile/" + tech, apiToken, null);
            }

            logger.info(response);
            if (!StringUtils.isBlank(response)) {
                list = mapper.readValue(response.getBytes(), new TypeReference<List<CPEProfileDTO>>() {
                });
            }
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        }
        return list;
    }

    @Override
    public List<ContextDTO> readContexts() throws BusinessException {
        List<ContextDTO> list = null;
        ObjectMapper mapper = new ObjectMapper();
        mapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);
        try {
            String response = RestUtils.instance.doRequest(Method.GET, HEADER_TOKEN_ID, urlService + "/krillws/contexts", apiToken, null);

            logger.info(response);
            if (!StringUtils.isBlank(response)) {
                list = mapper.readValue(response.getBytes(), new TypeReference<List<ContextDTO>>() {
                });
            }
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        }
        return list;
    }

    @Override
    public List<PBXDTO> readPBXs() throws BusinessException {
        List<PBXDTO> list = null;
        ObjectMapper mapper = new ObjectMapper();
        mapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);
        try {
            String response = RestUtils.instance.doRequest(Method.GET, HEADER_TOKEN_ID, urlService + "/krillws/bpxs", apiToken, null);

            logger.info(response);
            if (!StringUtils.isBlank(response)) {
                list = mapper.readValue(response.getBytes(), new TypeReference<List<PBXDTO>>() {
                });
            }
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        }
        return list;
    }

    @Override
    public List<TVProfileDTO> readTVProfiles() throws BusinessException {
        List<TVProfileDTO> list = null;
        ObjectMapper mapper = new ObjectMapper();
        mapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);
        try {
            String response = RestUtils.instance.doRequest(Method.GET, HEADER_TOKEN_ID, urlService + "/krillws/tv_profile", apiToken, null);

            logger.info(response);
            if (!StringUtils.isBlank(response)) {
                list = mapper.readValue(response.getBytes(), new TypeReference<List<TVProfileDTO>>() {
                });
            }
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        }
        return list;
    }

    @Override
    public List<LineaProfileDTO> readLineaProfiles() throws BusinessException {
        List<LineaProfileDTO> list = null;
        ObjectMapper mapper = new ObjectMapper();
        mapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);
        try {
            String response = RestUtils.instance.doRequest(Method.GET, HEADER_TOKEN_ID, urlService + "/krillws/line_profile", apiToken, null);

            logger.info(response);
            if (!StringUtils.isBlank(response)) {
                list = mapper.readValue(response.getBytes(), new TypeReference<List<LineaProfileDTO>>() {
                });
            }
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        }
        return list;
    }

    @Override
    public List<AddressProfileDTO> readAddressProfile() throws BusinessException {
        List<AddressProfileDTO> list = null;
        ObjectMapper mapper = new ObjectMapper();
        mapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);
        try {
            String response = RestUtils.instance.doRequest(Method.GET, HEADER_TOKEN_ID, urlService + "/krillws/address_profile", apiToken, null);

            logger.info(response);
            if (!StringUtils.isBlank(response)) {
                list = mapper.readValue(response.getBytes(), new TypeReference<List<AddressProfileDTO>>() {
                });
            }
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        }
        return list;
    }

    public IParamGSBusiness getParamGSBusiness() {
        return paramGSBusiness;
    }

    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

}
