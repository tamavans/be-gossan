package es.gossan.be.security.dto;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.SortedSet;
import java.util.TreeSet;
import java.util.stream.Collectors;

import org.springframework.security.core.CredentialsContainer;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.SpringSecurityCoreVersion;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.util.Assert;

import es.gossan.common.dto.security.DomainDTO;
import es.gossan.common.dto.security.UserDTO;
import es.gossan.common.utils.conn.ConnectionProfile;

public final class GosUserDTO extends UserDTO implements UserDetails, CredentialsContainer {

    /**
     * 
     */
    private static final long serialVersionUID = -6360105211946112202L;

    private final Set<GrantedAuthority> authorities;

    private GosUserDTO(Set<GrantedAuthority> authorities) {
        this.authorities = authorities;
        setAccountNonExpired(true);
        setAccountNonLocked(true);
        setCredentialsNonExpired(true);
    }

    public static final GosUserDTO build() {
        return new GosUserDTO(Collections.emptySet());

    }

    public static final GosUserDTO build(UserDTO user) {

        GosUserDTO gu = null;
        if (user.getAuths() != null) {
            gu = new GosUserDTO(user.getAuths().stream().parallel().map(auth -> new SimpleGrantedAuthority(auth)).collect(Collectors.toSet()));
        } else {
            gu = new GosUserDTO(Collections.unmodifiableSet(new HashSet<>(AuthorityUtils.NO_AUTHORITIES)));
        }
        gu.setUsername(user.getUsername());
        gu.setPassword(user.getPassword());
        gu.setEnabled(user.isEnabled());
        gu.setAccountNonExpired(user.isAccountNonExpired());
        gu.setCredentialsNonExpired(user.isCredentialsNonExpired());
        gu.setAccountNonLocked(user.isAccountNonLocked());
        gu.setLastPasswordResetDate(user.getLastPasswordResetDate());
        gu.setPersonalName(user.getPersonalName());
        gu.setMail(user.getMail());
        gu.setPhone(user.getPhone());
        gu.setDominios(user.getDominios());
        gu.setConnectionProfile(user.getConnectionProfile());

        return gu;
    }

    public static final GosUserDTO build(List<GrantedAuthority> auths) {
        return new GosUserDTO(Collections.unmodifiableSet(sortAuthorities(auths)));
    }

    private static SortedSet<GrantedAuthority> sortAuthorities(Collection<? extends GrantedAuthority> authorities) {
        Assert.notNull(authorities, "Cannot pass a null GrantedAuthority collection");
        // Ensure array iteration order is predictable (as per
        // UserDetails.getAuthorities() contract and SEC-717)
        SortedSet<GrantedAuthority> sortedAuthorities = new TreeSet<GrantedAuthority>(new AuthorityComparator());

        for (GrantedAuthority grantedAuthority : authorities) {
            Assert.notNull(grantedAuthority, "GrantedAuthority list cannot contain any null elements");
            sortedAuthorities.add(grantedAuthority);
        }

        return sortedAuthorities;
    }

    private static class AuthorityComparator implements Comparator<GrantedAuthority>, Serializable {
        private static final long serialVersionUID = SpringSecurityCoreVersion.SERIAL_VERSION_UID;

        public int compare(GrantedAuthority g1, GrantedAuthority g2) {
            // Neither should ever be null as each entry is checked before adding it to
            // the set.
            // If the authority is null, it is a custom authority and should precede
            // others.
            if (g2.getAuthority() == null) {
                return -1;
            }

            if (g1.getAuthority() == null) {
                return 1;
            }

            return g1.getAuthority().compareTo(g2.getAuthority());
        }
    }

    @Override
    public void eraseCredentials() {
        setPassword(null);
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    public GosUserDTO withUsername(String username) {
        this.setUsername(username);
        return this;
    }

    public GosUserDTO withPassword(String password) {
        this.setPassword(password);
        return this;
    }

    public GosUserDTO withEnabled(boolean enabled) {
        this.setEnabled(enabled);
        return this;
    }

    public GosUserDTO withAccountNonExpired(boolean accountNonExpired) {
        this.setAccountNonExpired(accountNonExpired);
        return this;
    }

    public GosUserDTO withCredentialsNonExpired(boolean credentialsNonExpired) {
        this.setCredentialsNonExpired(credentialsNonExpired);
        return this;
    }

    public GosUserDTO withAccountNonLocked(boolean accountNonLocked) {
        this.setAccountNonLocked(accountNonLocked);
        return this;
    }

    public GosUserDTO withLastPasswordResetDate(Date lastPasswordResetDate) {
        this.setLastPasswordResetDate(lastPasswordResetDate);
        return this;
    }

    public GosUserDTO withPersonalName(String personalName) {
        this.setPersonalName(personalName);
        return this;
    }

    public GosUserDTO withMail(String mail) {
        this.setMail(mail);
        return this;
    }

    public GosUserDTO withPhone(String phone) {
        this.setPhone(phone);
        return this;
    }

    public GosUserDTO withSessionProfile(ConnectionProfile connProfile) {
        setConnectionProfile(connProfile);
        return this;
    }

    public GosUserDTO withDominios(List<DomainDTO> dominios) {
        this.setDominios(dominios);
        return this;
    }

    public UserDTO toUserDTO() {
        UserDTO user = new UserDTO();
        user.setUsername(this.getUsername());
        user.setPassword(this.getPassword());
        user.setEnabled(this.isEnabled());
        user.setAccountNonExpired(this.isAccountNonExpired());
        user.setCredentialsNonExpired(this.isCredentialsNonExpired());
        user.setAccountNonLocked(this.isAccountNonLocked());
        user.setAuths(new ArrayList<>());
        user.setPersonalName(this.getPersonalName());
        user.setMail(this.getMail());
        user.setPhone(this.getPhone());
        user.setDominios(this.getDominios());
        user.setConnectionProfile(this.getConnectionProfile());

        if (this.getAuthorities() != null)
            for (GrantedAuthority a : this.getAuthorities())
                user.getAuths().add(a.getAuthority());
        return user;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(super.toString()).append(": ");
        sb.append("Username: ").append(getUsername()).append("; ");
        sb.append("Password: [PROTECTED]; ");
        sb.append("Enabled: ").append(isEnabled()).append("; ");
        sb.append("AccountNonExpired: ").append(this.isAccountNonExpired()).append("; ");
        sb.append("credentialsNonExpired: ").append(this.isCredentialsNonExpired()).append("; ");
        sb.append("AccountNonLocked: ").append(this.isAccountNonLocked()).append("; ");

        if (!authorities.isEmpty()) {
            sb.append("Granted Authorities: ");

            boolean first = true;
            for (GrantedAuthority auth : authorities) {
                if (!first) {
                    sb.append(",");
                }
                first = false;

                sb.append(auth);
            }
        } else {
            sb.append("Not granted any authorities");
        }

        return sb.toString();
    }

}
