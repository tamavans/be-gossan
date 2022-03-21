package es.gossan.be.clients.parlem.dto.catalog;

import java.io.Serializable;

public class DisplayDTO implements Serializable {

    /**
     * 
     */
    private static final long serialVersionUID = -4414799717933156040L;

    private String name;
    private String pimBusinessKey;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPimBusinessKey() {
        return pimBusinessKey;
    }

    public void setPimBusinessKey(String pimBusinessKey) {
        this.pimBusinessKey = pimBusinessKey;
    }
}
