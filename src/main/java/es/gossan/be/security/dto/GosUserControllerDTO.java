package es.gossan.be.security.dto;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import es.gossan.common.dto.security.DomainDTO;
import es.gossan.common.utils.conn.ConnectionProfileEnum;
import es.gossan.kernel.security.dto.GosUserDTO;

public class GosUserControllerDTO implements Serializable {

    private static final long serialVersionUID = -8060007301724893643L;

    private String username;
    private String password;
    private boolean enabled;
    private boolean accountNonExpired;
    private boolean credentialsNonExpired;
    private boolean accountNonLocked;
    private Date lastPasswordResetDate;
    private List<String> authorities;
    private String personalName;
    private List<DomainDTO> dominios;
    private ConnectionProfileEnum connectionProfile;

    public GosUserControllerDTO() {
        // No hacemos nada
    }

    public GosUserControllerDTO(String username, String password, boolean enabled, boolean accountNonExpired, boolean credentialsNonExpired,
            boolean accountNonLocked, Date lastPasswordResetDate, List<String> authorities, String personalName, List<DomainDTO> dominios,
            ConnectionProfileEnum connectionProfile) {
        super();
        this.username = username;
        this.password = password;
        this.enabled = enabled;
        this.accountNonExpired = accountNonExpired;
        this.credentialsNonExpired = credentialsNonExpired;
        this.accountNonLocked = accountNonLocked;
        this.lastPasswordResetDate = lastPasswordResetDate;
        this.authorities = authorities;
        this.personalName = personalName;
        this.dominios = dominios;
        this.connectionProfile = connectionProfile;
    }

    public GosUserControllerDTO(GosUserDTO gosUser) {
        super();
        this.username = gosUser.getUsername();
        this.password = gosUser.getPassword();
        this.enabled = gosUser.isEnabled();
        this.accountNonExpired = gosUser.isAccountNonExpired();
        this.credentialsNonExpired = gosUser.isCredentialsNonExpired();
        this.accountNonLocked = gosUser.isAccountNonLocked();
        this.authorities = new ArrayList<>();

        for (GrantedAuthority grantedAuthority : gosUser.getAuthorities()) {
            this.authorities.add(grantedAuthority.getAuthority());
        }

        this.personalName = gosUser.getPassword();
        this.dominios = gosUser.getDominios();
        this.connectionProfile = gosUser.getConnectionProfile();
    }

    public GosUserControllerDTO(String username) {
        this.username = username;
    }

    public GosUserDTO toGosUserDTO() {
        List<GrantedAuthority> grantedAuthorities = new ArrayList<>();

        for (String authority : this.authorities) {
            grantedAuthorities.add(new SimpleGrantedAuthority(authority));
        }

        GosUserDTO gosUser = new GosUserDTO(username, password, enabled, accountNonExpired, credentialsNonExpired, accountNonLocked,
                grantedAuthorities, connectionProfile, personalName);

        gosUser.setDominios(dominios);

        return gosUser;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public boolean isAccountNonExpired() {
        return accountNonExpired;
    }

    public void setAccountNonExpired(boolean accountNonExpired) {
        this.accountNonExpired = accountNonExpired;
    }

    public boolean isCredentialsNonExpired() {
        return credentialsNonExpired;
    }

    public void setCredentialsNonExpired(boolean credentialsNonExpired) {
        this.credentialsNonExpired = credentialsNonExpired;
    }

    public boolean isAccountNonLocked() {
        return accountNonLocked;
    }

    public void setAccountNonLocked(boolean accountNonLocked) {
        this.accountNonLocked = accountNonLocked;
    }

    public Date getLastPasswordResetDate() {
        return lastPasswordResetDate;
    }

    public void setLastPasswordResetDate(Date lastPasswordResetDate) {
        this.lastPasswordResetDate = lastPasswordResetDate;
    }

    public List<String> getAuthorities() {
        return authorities;
    }

    public void setAuthorities(List<String> authorities) {
        this.authorities = authorities;
    }

    public String getPersonalName() {
        return personalName;
    }

    public void setPersonalName(String personalName) {
        this.personalName = personalName;
    }

    public List<DomainDTO> getDominios() {
        return dominios;
    }

    public void setDominios(List<DomainDTO> dominios) {
        this.dominios = dominios;
    }

    public ConnectionProfileEnum getConnectionProfile() {
        return connectionProfile;
    }

    public void setConnectionProfile(ConnectionProfileEnum connectionProfile) {
        this.connectionProfile = connectionProfile;
    }
}
