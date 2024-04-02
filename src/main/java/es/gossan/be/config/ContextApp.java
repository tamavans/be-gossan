package es.gossan.be.config;

import java.util.Map;
import java.util.Optional;

import org.apache.hc.core5.http.HttpHeaders;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import es.gossan.be.security.dto.GosUserDTO;
import es.gossan.common.dto.security.DomainDTO;
import es.gossan.common.utils.Constantes;
import es.gossan.common.utils.conn.ConnectionProfile;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Component
public class ContextApp {

    public ConnectionProfile getProfile() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof GosUserDTO) {
            GosUserDTO gosuser = (GosUserDTO) authentication.getPrincipal();
            if (gosuser != null) {
                return gosuser.getConnectionProfile();
            }
        }
        return null;
    }

    public Map<String, Object> userInfo() {
        Map<String, Object> map = null;
        ServletRequestAttributes servlet = null;
        servlet = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes());

        if (servlet != null && servlet.getRequest() != null) {
            String token = servlet.getRequest().getHeader(HttpHeaders.AUTHORIZATION);
            if (token != null && !token.trim().isEmpty()) {
                map = Jwts.parser().verifyWith(Keys.hmacShaKeyFor(Constantes.Securty.Jwt.SECURITY_KEY.getBytes())).build().parseSignedClaims(token)
                        .getPayload();
            }
        }

        return map;
    }

    public String getRequestLocale() {
        Map<String, Object> map = userInfo();
        if (map != null) {
            return (String) map.get(Constantes.Securty.Jwt.CLAIM_KEY_LANG);
        }
        return "es";
    }

    /**
     * 
     * @return Devuelve el usuario autenticado. Si no existe devuelve null.
     */
    public GosUserDTO getUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof GosUserDTO) {
            return (GosUserDTO) authentication.getPrincipal();
        }
        return null;
    }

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

    /**
     * Devuelve el objeto derivado del proceso de autenticación. Contiene todos los permisos del usuario.
     * 
     * @return objeto perfil de permisos del usuario.
     */
    public Authentication getUserAuthenticated() {
        return SecurityContextHolder.getContext().getAuthentication();
    }
}
