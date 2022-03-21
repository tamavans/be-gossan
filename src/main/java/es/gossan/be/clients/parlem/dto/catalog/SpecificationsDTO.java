package es.gossan.be.clients.parlem.dto.catalog;

import java.io.Serializable;

public class SpecificationsDTO implements Serializable {

    /**
     * 
     */
    private static final long serialVersionUID = 5534715423561442007L;

    private String permanenceComment;
    private String permanenceTime;
    private Boolean permanence;

    public String getPermanenceComment() {
        return permanenceComment;
    }

    public void setPermanenceComment(String permanenceComment) {
        this.permanenceComment = permanenceComment;
    }

    public String getPermanenceTime() {
        return permanenceTime;
    }

    public void setPermanenceTime(String permanenceTime) {
        this.permanenceTime = permanenceTime;
    }

    public Boolean getPermanence() {
        return permanence;
    }

    public void setPermanence(Boolean permanence) {
        this.permanence = permanence;
    }

}
