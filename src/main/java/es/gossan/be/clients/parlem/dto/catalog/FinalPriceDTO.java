package es.gossan.be.clients.parlem.dto.catalog;

import java.io.Serializable;

public class FinalPriceDTO implements Serializable {

    /**
     * 
     */
    private static final long serialVersionUID = -2379931345314474198L;

    private Double priceWithoutVATFinal;

    public Double getPriceWithoutVATFinal() {
        return priceWithoutVATFinal;
    }

    public void setPriceWithoutVATFinal(Double priceWithoutVATFinal) {
        this.priceWithoutVATFinal = priceWithoutVATFinal;
    }

}
