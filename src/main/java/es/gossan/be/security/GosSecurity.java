package es.gossan.be.security;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Component;

import es.gossan.be.config.ContextApp;
import es.gossan.be.security.dto.GosUserDTO;
import es.gossan.common.dto.security.DomainDTO;
import es.gossan.common.utils.security.GosPermisosEnum;

@Component
public class GosSecurity {

    @Autowired
    private ContextApp contextApp;

    public boolean tienePermiso(GosPermisosEnum permiso) {
        return tienePermiso(permiso.name());
    }

    public boolean tienePermiso(String permiso) {
        boolean valido = false;
        if (!StringUtils.isBlank(permiso)) {
            Authentication userAuthen = contextApp.getUserAuthenticated();
            // esto afecta a los test de clientes
            if (userAuthen != null && userAuthen.getAuthorities() != null && !userAuthen.getAuthorities().isEmpty()) {
                for (GrantedAuthority item : userAuthen.getAuthorities()) {
                    if (StringUtils.equalsIgnoreCase(item.getAuthority(), permiso)) {
                        valido = true;
                        break;
                    }
                }
            }
        }
        return valido;
    }

    public boolean estaEnElDominio(Long dominio) {
        if (dominio != null) {
            GosUserDTO user = contextApp.getUser();
            for (DomainDTO d : user.getDominios()) {
                if (d.getId().equals(dominio)) {
                    return true;
                }
            }
        }
        return false;
    }

    public ContextApp getContextApp() {
        return contextApp;
    }

    public void setContextApp(ContextApp contextApp) {
        this.contextApp = contextApp;
    }

}
