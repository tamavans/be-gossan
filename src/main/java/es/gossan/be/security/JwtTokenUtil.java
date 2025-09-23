package es.gossan.be.security;

import java.io.Serializable;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import es.gossan.common.utils.Constantes;
import es.gossan.kernel.security.dto.GosUserDTO;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Component
public class JwtTokenUtil implements Serializable {

    private static final long serialVersionUID = -8274977624596374577L;

    public String getUsernameFromToken(String token) {
        String username;
        try {
            final Claims claims = getClaimsFromToken(token);
            username = claims.getSubject();
        } catch (Exception e) {
            username = null;
        }
        return username;
    }

    public Date getCreatedDateFromToken(String token) {
        Date created;
        try {
            final Claims claims = getClaimsFromToken(token);
            created = new Date((Long) claims.get(Constantes.Security.Jwt.CLAIM_KEY_CREATED));
        } catch (Exception e) {
            created = null;
        }
        return created;
    }

    public Date getExpirationDateFromToken(String token) {
        Date expiration;
        try {
            final Claims claims = getClaimsFromToken(token);
            expiration = claims.getExpiration();
        } catch (Exception e) {
            expiration = null;
        }
        return expiration;
    }

    private Claims getClaimsFromToken(String token) {
        Claims claims;
        try {
            claims = Jwts.parser().verifyWith(Keys.hmacShaKeyFor(Constantes.Security.Jwt.SECURITY_KEY.getBytes())).build().parseSignedClaims(token)
                    .getPayload();
        } catch (Exception e) {
            claims = null;
        }
        return claims;
    }

    private Boolean isTokenExpired(String token) {
        final Date expiration = getExpirationDateFromToken(token);
        return expiration.before(new Date());
    }

    private Boolean isCreatedBeforeLastPasswordReset(Date created, Date lastPasswordReset) {
        return (lastPasswordReset != null && created.before(lastPasswordReset));
    }

    public String generateToken(UserDetails userDetails) {
        Map<String, Object> claims = new HashMap<>();

        claims.put(Constantes.Security.Jwt.CLAIM_KEY_USERNAME, userDetails.getUsername());

        GosUserDTO gu = (GosUserDTO) userDetails;
        claims.put(Constantes.Security.Jwt.CLAIM_KEY_PROFILE, gu.getConnectionProfile().name());

        final Date createdDate = new Date();
        claims.put(Constantes.Security.Jwt.CLAIM_KEY_CREATED, createdDate);

        return doGenerateToken(claims);
    }

    private String doGenerateToken(Map<String, Object> claims) {
        final Date createdDate = (Date) claims.get(Constantes.Security.Jwt.CLAIM_KEY_CREATED);
        final Date expirationDate = new Date(createdDate.getTime() + Constantes.Security.Jwt.LIMIT_EXPIRATION * 1000);

        return Jwts.builder().claims().add(claims).expiration(expirationDate).and()
                .signWith(Keys.hmacShaKeyFor(Constantes.Security.Jwt.SECURITY_KEY.getBytes())).compact();
    }

    public Boolean canTokenBeRefreshed(String token, Date lastPasswordReset) {
        final Date created = getCreatedDateFromToken(token);
        return !isCreatedBeforeLastPasswordReset(created, lastPasswordReset) && (!isTokenExpired(token));
    }

    public String refreshToken(String token) {
        String refreshedToken;
        try {
            Claims oldClaims = getClaimsFromToken(token); // No es posible modificar Claims es inmutable.

            Map<String, Object> claims = new HashMap<>();

            claims.put(Constantes.Security.Jwt.CLAIM_KEY_USERNAME, oldClaims.get(Constantes.Security.Jwt.CLAIM_KEY_USERNAME));
            claims.put(Constantes.Security.Jwt.CLAIM_KEY_PROFILE, oldClaims.get(Constantes.Security.Jwt.CLAIM_KEY_PROFILE));
            claims.put(Constantes.Security.Jwt.CLAIM_KEY_CREATED, new Date());

            refreshedToken = doGenerateToken(claims);
        } catch (Exception e) {
            refreshedToken = null;
        }
        return refreshedToken;
    }

    public boolean validateToken(String token, UserDetails userDetails) {
        GosUserDTO gosUser = (GosUserDTO) userDetails;
        final String username = getUsernameFromToken(token);
        final Date created = getCreatedDateFromToken(token);
        return (username.equals(gosUser.getUsername()) && !isTokenExpired(token)
                && !isCreatedBeforeLastPasswordReset(created, gosUser.getLastPasswordResetDate()));
    }
}