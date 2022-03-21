package es.gossan.be.clients.parlem.dto.catalog;

import java.io.Serializable;

public class DiscountsDTO implements Serializable {

    /**
     * 
     */
    private static final long serialVersionUID = -229029065237854725L;

    private Double number;
    private Integer percentage;

    public Double getNumber() {
        return number;
    }

    public void setNumber(Double number) {
        this.number = number;
    }

    public Integer getPercentage() {
        return percentage;
    }

    public void setPercentage(Integer percentage) {
        this.percentage = percentage;
    }

}
