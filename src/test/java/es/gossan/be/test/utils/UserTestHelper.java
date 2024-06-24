package es.gossan.be.test.utils;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import es.gossan.kernel.security.dto.GosUserDTO;
import es.gossan.be.security.dto.GosUserControllerDTO;
import es.gossan.common.dto.security.DomainDTO;
import es.gossan.common.utils.conn.ConnectionProfileEnum;
import es.gossan.common.utils.security.GosPermisosEnum;

public enum UserTestHelper {
    build;

    public GosUserDTO user() {
        return userWithDomain(null);
    }

    public GosUserDTO userWithDomain(List<DomainDTO> dominios) {
        GosUserControllerDTO user = new GosUserControllerDTO();
        user.setAccountNonExpired(true);
        user.setPassword("password");
        user.setUsername("test");
        user.setEnabled(true);
        user.setAccountNonExpired(true);
        user.setCredentialsNonExpired(true);
        user.setAccountNonLocked(true);
        user.setLastPasswordResetDate(new Date());
        user.setPersonalName("Test Personal Name");
        user.setConnectionProfile(ConnectionProfileEnum.DEFAULT);
        user.setAuthorities(new ArrayList<>(GosPermisosEnum.values().length));
        for (GosPermisosEnum perm : GosPermisosEnum.values()) {
            user.getAuthorities().add(perm.name());
        }
        user.setDominios(dominios);

        return user.toGosUserDTO();
    }
}
