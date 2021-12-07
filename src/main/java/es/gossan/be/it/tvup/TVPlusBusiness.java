package es.gossan.be.it.tvup;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import javax.annotation.PostConstruct;

import org.apache.commons.lang3.StringUtils;
import org.apache.http.HttpResponse;
import org.apache.http.HttpStatus;
import org.apache.http.entity.ContentType;
import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;

import es.gossan.be.config.ContextApp;
import es.gossan.be.core.exceptions.BusinessErrorCode;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.BusinessInternalException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.system.param.business.IParamGSBusiness;
import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.app.gs.param.ParamGSDTO;
import es.gossan.common.dto.app.it.tvup.LoginTVPlusDTO;
import es.gossan.common.dto.app.it.tvup.ParamTVPlusDTO;
import es.gossan.common.dto.app.it.tvup.ParamValuesTVPlusDTO;
import es.gossan.common.dto.app.it.tvup.PlanTVPlusDTO;
import es.gossan.common.dto.app.it.tvup.UserTVPlusAbstractDTO;
import es.gossan.common.dto.app.it.tvup.UserTVPlusDTO;
import es.gossan.common.dto.app.it.tvup.UserTVPlusReadDTO;
import es.gossan.common.dto.security.DomainDTO;
import es.gossan.common.dto.security.UserDTO;
import es.gossan.common.utils.Constantes;
import es.gossan.common.utils.HTTPUtils;
import es.gossan.common.utils.HTTPUtils.METHOD;

/**
 * Debe ser session o request
 */

@Component("tvplusBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class TVPlusBusiness implements ITVPlusBusiness {

    private static final Logger logger = Logger.getLogger(TVPlusBusiness.class);
    private static final Map<String, String> manageToken = new ConcurrentHashMap<>(1);

    @Autowired
    private ContextApp contextApp;
    @Autowired
    private IParamGSBusiness paramGSBusiness;

    private String urlBase;

    @PostConstruct
    public void init() {
        try {
            ParamGSDTO p = paramGSBusiness.obtenerParametro(FinalParamGSEnum.TVPLUS_URL);
            if (p != null && !StringUtils.isBlank(p.getValor())) {
                urlBase = p.getValor();
            }
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        }
    }

    private HttpResponse doRequest(METHOD method, String url, String data) throws Exception {
        HttpResponse response = null;
        Map<String, String> header = new HashMap<>();
        header.put(Constantes.Header.CONTENT_TYPE, ContentType.APPLICATION_JSON.toString());
        header.put("x-access-token", getToken(false));

        response = HTTPUtils.client.send(method, header, url, data, ContentType.APPLICATION_JSON);
        if (response != null && (response.getStatusLine().getStatusCode() == HttpStatus.SC_UNAUTHORIZED
                || response.getStatusLine().getStatusCode() == HttpStatus.SC_FORBIDDEN)) {
            header.put(HTTPUtils.AUTH_HEADER.Authorization.name(), getToken(true));
            response = HTTPUtils.client.send(method, header, url, data, ContentType.APPLICATION_JSON);
        }

        return response;
    }

    private String getToken(boolean forceNew) {
        String token = null;
        UserDTO gsuser = contextApp.getUser();
        if (gsuser != null) {
            token = manageToken.get(gsuser.getConnectionProfile().name());
            if (StringUtils.isBlank(token) || forceNew) {
                try {
                    ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.TVPLUS_URL);
                    if (param != null && !StringUtils.isBlank(param.getValor())) {
                        String urlService = param.getValor();
                        String username = null;
                        String passwd = null;
                        param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.TVPLUS_USR);
                        if (param != null) {
                            username = param.getValor();
                        }
                        param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.TVPLUS_PWD);
                        if (param != null) {
                            passwd = param.getValor();
                        }
                        if (passwd == null) {
                            passwd = "";
                        }
                        if (username == null) {
                            username = "";
                        }

                        Map<String, String> header = new HashMap<>();
                        header.put(Constantes.Header.CONTENT_TYPE, ContentType.APPLICATION_JSON.toString());

                        HttpResponse response = HTTPUtils.client.send(METHOD.POST, header, urlService + "auth/login",
                                "{ \"username\": \"" + username + "\", \"password\": \"" + passwd + "\"}", ContentType.APPLICATION_JSON);
                        if (response != null && response.getStatusLine().getStatusCode() == HttpStatus.SC_OK) {
                            ObjectMapper omap = new ObjectMapper();
                            omap.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
                            LoginTVPlusDTO ldto = omap.readValue(response.getEntity().getContent(), new TypeReference<LoginTVPlusDTO>() {
                            });
                            if (ldto != null && !StringUtils.isBlank(ldto.getToken())) {
                                manageToken.put(gsuser.getConnectionProfile().name(), ldto.getToken());
                                token = ldto.getToken();
                            }
                        }

                    }
                } catch (Exception ex) {
                    logger.error(ex.getMessage(), ex);
                }
            }

        }
        return token;
    }

    public UserTVPlusDTO createUser(UserTVPlusDTO dto) throws RuleException, BusinessException {
        try {
            ObjectMapper omap = new ObjectMapper();
            omap.setSerializationInclusion(com.fasterxml.jackson.annotation.JsonInclude.Include.NON_NULL);
            if (StringUtils.isBlank(dto.getPassword())) {
                dto.setPassword(null);
            }

            addDomainCarrier(dto);

            HttpResponse response = doRequest(METHOD.POST, urlBase + "user/register", omap.writeValueAsString(dto));
            if (response != null) {
                if (response.getStatusLine().getStatusCode() == HttpStatus.SC_OK) {
                    omap.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
                    return omap.readValue(response.getEntity().getContent(), new TypeReference<UserTVPlusDTO>() {
                    });
                } else {
                    // IOUtils.toString(response.getEntity().getContent(), "UTF-8");
                    @SuppressWarnings("unchecked")
                    Map<String, String> map = omap.readValue(response.getEntity().getContent(), Map.class);
                    if (map.containsKey("message")) {
                        throw new RuleException(map.get("message"));
                    }
                    throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                            "Error: " + String.valueOf(response.getStatusLine().getStatusCode()));
                }
            }
        } catch (BusinessException | RuleException be) {
            throw be;
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
        return null;
    }

    public UserTVPlusReadDTO updateUser(UserTVPlusDTO dto) throws RuleException, BusinessException {
        try {
            ObjectMapper omap = new ObjectMapper();
            omap.setSerializationInclusion(com.fasterxml.jackson.annotation.JsonInclude.Include.NON_NULL);
            if (StringUtils.isBlank(dto.getPassword())) {
                dto.setPassword(null);
            }

            dto.setId(null); // No está permitido en el update
            dto.setDni(null); // No está permitido en el update

            HttpResponse response = doRequest(METHOD.PUT, urlBase + "user/" + String.valueOf(dto.getUsername()), omap.writeValueAsString(dto));
            if (response != null) {
                if (response.getStatusLine().getStatusCode() == HttpStatus.SC_OK) {
                    omap.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
                    return omap.readValue(response.getEntity().getContent(), new TypeReference<UserTVPlusReadDTO>() {
                    });
                } else {
                    // IOUtils.toString(response.getEntity().getContent(), "UTF-8");
                    @SuppressWarnings("unchecked")
                    Map<String, String> map = omap.readValue(response.getEntity().getContent(), Map.class);
                    if (map != null && map.containsKey("message")) {
                        throw new RuleException(map.get("message"));
                    }
                    throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                            "Error: " + String.valueOf(response.getStatusLine().getStatusCode()));
                }
            }
        } catch (BusinessException | RuleException be) {
            throw be;
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
        return null;
    }

    public UserTVPlusReadDTO getUser(UserTVPlusAbstractDTO dto) throws BusinessException {
        try {
            ObjectMapper omap = new ObjectMapper();
            HttpResponse response = doRequest(METHOD.GET, urlBase + "user/id/" + String.valueOf(dto.getId()), "");
            if (response != null) {
                if (response.getStatusLine().getStatusCode() == HttpStatus.SC_OK) {
                    omap.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
                    return omap.readValue(response.getEntity().getContent(), new TypeReference<UserTVPlusReadDTO>() {
                    });
                } else {
                    if (response.getStatusLine().getStatusCode() == HttpStatus.SC_NOT_FOUND) {
                        return null;
                    }
                    throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                            "Error: " + String.valueOf(response.getStatusLine().getStatusCode()));
                }
            }
        } catch (BusinessException be) {
            throw be;
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
        return null;
    }

    public List<PlanTVPlusDTO> getPlans() throws BusinessException {
        try {
            ObjectMapper omap = new ObjectMapper();
            HttpResponse response = doRequest(METHOD.GET, urlBase + "carrier/plans", "");
            if (response != null) {
                if (response.getStatusLine().getStatusCode() == HttpStatus.SC_OK) {
                    omap.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
                    return omap.readValue(response.getEntity().getContent(), new TypeReference<List<PlanTVPlusDTO>>() {
                    });
                } else {
                    throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                            "Error: " + String.valueOf(response.getStatusLine().getStatusCode()));
                }
            }
        } catch (BusinessException be) {
            throw be;
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
        return null;
    }

    public void addDomainCarrier(UserTVPlusDTO dto) {
        // se añade el dominio del usuario como carrier.
        UserDTO guser = contextApp.getUser();
        if (guser != null) {
            List<DomainDTO> li = guser.getDominios();
            if (li != null && !li.isEmpty()) { // nos quedamos con el por defecto, si no tiene con el primero.
                dto.setCarrier(String.valueOf(li.get(0).getId()));
                for (DomainDTO d : li) {
                    if (d.getDf() != null && d.getDf() == 1) {
                        dto.setCarrier(d.getName());
                        break;
                    }
                }
            }
        }
    }

    public List<ParamValuesTVPlusDTO> statusUser() throws BusinessException {
        try {
            ObjectMapper omap = new ObjectMapper();
            HttpResponse response = doRequest(METHOD.GET, urlBase + "config/param/statusUser", "");
            if (response != null) {
                if (response.getStatusLine().getStatusCode() == HttpStatus.SC_OK) {
                    omap.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
                    ParamTVPlusDTO p = omap.readValue(response.getEntity().getContent(), new TypeReference<ParamTVPlusDTO>() {
                    });
                    if (p != null)
                        return p.getValues();
                } else {
                    throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                            "Error: " + String.valueOf(response.getStatusLine().getStatusCode()));
                }
            }
        } catch (BusinessException be) {
            throw be;
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
        return null;
    }

    public IParamGSBusiness getParamGSBusiness() {
        return paramGSBusiness;
    }

    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }
}
