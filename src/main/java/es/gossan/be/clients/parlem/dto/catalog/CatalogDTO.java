package es.gossan.be.clients.parlem.dto.catalog;

import java.io.Serializable;

public class CatalogDTO implements Serializable {

    /**
     * 
     */
    private static final long serialVersionUID = -5365798768640965622L;

    private String id;
    private DisplayDTO display;
    private FinalPriceDTO finalPrice;
    private TimeWindowDTO timeWindow;
    private PackDTO pack;
    private SpecificationsDTO specifications;
    private DiscountsDTO discounts;
    private OfferPriceDTO offerPrice;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public DisplayDTO getDisplay() {
        return display;
    }

    public void setDisplay(DisplayDTO display) {
        this.display = display;
    }

    public FinalPriceDTO getFinalPrice() {
        return finalPrice;
    }

    public void setFinalPrice(FinalPriceDTO finalPrice) {
        this.finalPrice = finalPrice;
    }

    public TimeWindowDTO getTimeWindow() {
        return timeWindow;
    }

    public void setTimeWindow(TimeWindowDTO timeWindow) {
        this.timeWindow = timeWindow;
    }

    public PackDTO getPack() {
        return pack;
    }

    public void setPack(PackDTO pack) {
        this.pack = pack;
    }

    public SpecificationsDTO getSpecifications() {
        return specifications;
    }

    public void setSpecifications(SpecificationsDTO specifications) {
        this.specifications = specifications;
    }

    public DiscountsDTO getDiscounts() {
        return discounts;
    }

    public void setDiscounts(DiscountsDTO discounts) {
        this.discounts = discounts;
    }

    public OfferPriceDTO getOfferPrice() {
        return offerPrice;
    }

    public void setOfferPrice(OfferPriceDTO offerPrice) {
        this.offerPrice = offerPrice;
    }

}
