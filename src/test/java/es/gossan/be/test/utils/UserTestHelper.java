package es.gossan.be.test.utils;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import es.gossan.be.security.dto.GosUserDTO;
import es.gossan.common.dto.security.DomainDTO;
import es.gossan.common.dto.security.UserDTO;
import es.gossan.common.utils.conn.ConnectionProfile;
import es.gossan.common.utils.security.GosPermisosEnum;

public enum UserTestHelper {
    build;

    public GosUserDTO user() {
        return userWithDomain(null);
    }

    public GosUserDTO userWithDomain(List<DomainDTO> dominios) {
        UserDTO user = new UserDTO();
        user.setAccountNonExpired(true);
        user.setPassword("password");
        user.setUsername("test");
        user.setEnabled(true);
        user.setAccountNonExpired(true);
        user.setCredentialsNonExpired(true);
        user.setAccountNonLocked(true);
        user.setLastPasswordResetDate(new Date());
        user.setPersonalName("Test Personal Name");
        user.setMail("jmsanchez@gossan.es");
        user.setPhone("111222333");
        user.setConnectionProfile(ConnectionProfile.DEFAULT);
        user.setAuths(new ArrayList<>(GosPermisosEnum.values().length));
        for (GosPermisosEnum perm : GosPermisosEnum.values()) {
            user.getAuths().add(perm.name());
        }
        user.setDominios(dominios);

        return GosUserDTO.build(user);
    }
}
