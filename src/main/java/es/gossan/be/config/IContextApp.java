package es.gossan.be.config;

import java.util.Map;
import java.util.Optional;

import org.springframework.security.core.Authentication;

import es.gossan.be.security.dto.GosUserDTO;
import es.gossan.common.dto.security.DomainDTO;
import es.gossan.common.utils.conn.ConnectionProfileEnum;

public interface IContextApp {

    ConnectionProfileEnum getProfile();

    Map<String, Object> userInfo();

    String getRequestLocale();

    /**
     * @return Devuelve el usuario autenticado. Si no existe devuelve null.
     */
    GosUserDTO getUser();

    Optional<DomainDTO> getDomain();

    /**
     * @return Devuelve el objeto derivado del proceso de autenticación. Contiene todos los permisos del usuario.
     */
    Authentication getUserAuthenticated();

    /**
     * @return Devuelve {@code true} si el perfil de conexión es válido, en caso contrario {@code false}.
     */
    boolean isValidConnectionProfile();
}
