package es.gossan.be.clients.parlem.dto.catalog;

import java.io.Serializable;

public class PackDTO implements Serializable {

    /**
     * 
     */
    private static final long serialVersionUID = -7300581687867705996L;

    private String pimBusinessCode;

    public String getPimBusinessCode() {
        return pimBusinessCode;
    }

    public void setPimBusinessCode(String pimBusinessCode) {
        this.pimBusinessCode = pimBusinessCode;
    }
}
