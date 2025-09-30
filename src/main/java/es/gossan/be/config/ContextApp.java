package es.gossan.be.config;

import java.util.Map;
import java.util.Optional;

import org.apache.commons.lang3.StringUtils;
import org.apache.hc.core5.http.HttpHeaders;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.context.ContextLoader;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import es.gossan.be.core.SystemConfig;
import es.gossan.common.dto.security.DomainDTO;
import es.gossan.common.utils.Constantes;
import es.gossan.common.utils.conn.ConnectionProfileEnum;
import es.gossan.kernel.config.IContextApp;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.security.dto.GosUserDTO;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.ServletContext;

@Component("contextApp")
public class ContextApp implements IContextApp {

    @Autowired
    private ServletContext servletContext;

    @Autowired
    private SystemConfig systemConfig;

    @Override
    public ConnectionProfileEnum getProfile() {
        GosUserDTO gosUser = getUser();
        if (gosUser != null) {
            return gosUser.getConnectionProfile();
        }
        return null;
    }

    @Override
    public boolean isValidConnectionProfile() {
        ConnectionProfileEnum connectionProfile = getProfile();

        if (isActiveConnectionProfile(connectionProfile)) {
            String beanName = Constantes.ContextObjectName.TXM + String.valueOf(connectionProfile.id());
            WebApplicationContext webApplicationContext = ContextLoader.getCurrentWebApplicationContext();

            return webApplicationContext != null && webApplicationContext.containsBean(beanName);
        } else {
            return false;
        }
    }

    @Override
    public Map<String, Object> userInfo() {
        Map<String, Object> map = null;
        ServletRequestAttributes servlet = null;
        servlet = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes());

        if (servlet != null) {
            String token = servlet.getRequest().getHeader(HttpHeaders.AUTHORIZATION);
            if (token != null && !token.trim().isEmpty()) {
                map = Jwts.parser().verifyWith(Keys.hmacShaKeyFor(Constantes.Security.Jwt.SECURITY_KEY.getBytes())).build().parseSignedClaims(token)
                        .getPayload();
            }
        }

        return map;
    }

    @Override
    public String getRequestLocale() {
        Map<String, Object> map = userInfo();
        if (map != null) {
            return (String) map.get(Constantes.Security.Jwt.CLAIM_KEY_LANG);
        }
        return "es";
    }

    @Override
    public GosUserDTO getUser() {
        Authentication authentication = getUserAuthenticated();
        if (authentication != null && authentication.getPrincipal() instanceof GosUserDTO gosUser) {
            return gosUser;
        }
        return null;
    }

    @Override
    public Optional<DomainDTO> getDomain() {
        GosUserDTO user = getUser();
        if (user != null && user.getDominios() != null && !user.getDominios().isEmpty()) {
            DomainDTO domain = null;
            for (DomainDTO item : user.getDominios()) {
                if (domain == null || item.getDf() != null) {
                    domain = item;
                }
            }
            return Optional.of(domain);
        }
        return Optional.empty();
    }

    @Override
    public Authentication getUserAuthenticated() {
        return SecurityContextHolder.getContext().getAuthentication();
    }

    @Override
    public <T> T getBean(Class<T> requiredType) throws BusinessException {
        WebApplicationContext webApplicationContext = ContextLoader.getCurrentWebApplicationContext();

        if (webApplicationContext == null)
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "WebApplicationContext is null");

        return webApplicationContext.getBean(requiredType);
    }

    @Override
    public <T> T getBean(String name, Class<T> requiredType) throws BusinessException {
        WebApplicationContext webApplicationContext = ContextLoader.getCurrentWebApplicationContext();

        if (webApplicationContext == null)
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "WebApplicationContext is null");

        return webApplicationContext.getBean(name, requiredType);
    }

    @Override
    public Object getBean(String name) throws BusinessException {
        WebApplicationContext webApplicationContext = ContextLoader.getCurrentWebApplicationContext();

        if (webApplicationContext == null)
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "WebApplicationContext is null");

        return webApplicationContext.getBean(name);
    }

    @Override
    public void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Override
    public boolean isActiveConnectionProfile(ConnectionProfileEnum connectionProfile) {
        String value = systemConfig.value(Constantes.SystemConfig.NUM_PERFILES_CONEXION);

        if (StringUtils.isBlank(value) || !StringUtils.isNumeric(value)) {
            value = "0";
        }

        int perfilesConexionHabilitado = Integer.parseInt(value);

        return connectionProfile.id() <= perfilesConexionHabilitado;
    }

    @Override
    public void setAttribute(String key, Object value) {
        servletContext.setAttribute(key, value);
    }

    @Override
    public Object getAttribute(String key) {
        return servletContext.getAttribute(key);
    }
}
