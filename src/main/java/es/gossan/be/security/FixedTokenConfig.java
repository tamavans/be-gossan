package es.gossan.be.security;

import java.io.Serializable;
import java.util.List;

public class FixedTokenConfig implements Serializable {

    /**
     * 
     */
    private static final long serialVersionUID = 2146226689970511712L;

    private String token;
    private String username;
    private List<String> listIpWhite;

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public List<String> getListIpWhite() {
        return listIpWhite;
    }

    public void setListIpWhite(List<String> listIpWhite) {
        this.listIpWhite = listIpWhite;
    }

}