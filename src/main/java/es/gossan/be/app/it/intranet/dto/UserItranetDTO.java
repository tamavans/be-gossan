package es.gossan.be.app.it.intranet.dto;

public class UserItranetDTO {

    private String username;

    public UserItranetDTO() {
    }

    public UserItranetDTO(String username) {
        this.username = username;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

}
