package es.gossan.be.clients.parlem.dto.catalog;

import java.io.Serializable;

public class OfferPriceDTO implements Serializable {

    /**
     * 
     */
    private static final long serialVersionUID = 1655649144047411565L;

    private Integer durationDaysPromotionalPrize;

    public Integer getDurationDaysPromotionalPrize() {
        return durationDaysPromotionalPrize;
    }

    public void setDurationDaysPromotionalPrize(Integer durationDaysPromotionalPrize) {
        this.durationDaysPromotionalPrize = durationDaysPromotionalPrize;
    }
}
