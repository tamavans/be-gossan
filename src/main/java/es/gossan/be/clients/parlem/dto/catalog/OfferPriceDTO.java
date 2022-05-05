package es.gossan.be.clients.parlem.dto.catalog;

import java.io.Serializable;
import java.util.Date;

public class OfferPriceDTO implements Serializable {

    /**
     * 
     */
    private static final long serialVersionUID = 1655649144047411565L;

    private Integer durationDaysPromotionalPrize;
    private Date promotionalPrizeEndDate;
    private String promotionalDurationCalculationMethod;

    public Integer getDurationDaysPromotionalPrize() {
        return durationDaysPromotionalPrize;
    }

    public void setDurationDaysPromotionalPrize(Integer durationDaysPromotionalPrize) {
        this.durationDaysPromotionalPrize = durationDaysPromotionalPrize;
    }

    public Date getPromotionalPrizeEndDate() {
        return promotionalPrizeEndDate;
    }

    public void setPromotionalPrizeEndDate(Date promotionalPrizeEndDate) {
        this.promotionalPrizeEndDate = promotionalPrizeEndDate;
    }

    public String getPromotionalDurationCalculationMethod() {
        return promotionalDurationCalculationMethod;
    }

    public void setPromotionalDurationCalculationMethod(String promotionalDurationCalculationMethod) {
        this.promotionalDurationCalculationMethod = promotionalDurationCalculationMethod;
    }
}
