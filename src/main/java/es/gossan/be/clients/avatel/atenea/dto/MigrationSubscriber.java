package es.gossan.be.clients.avatel.atenea.dto;

import java.util.Date;
import java.util.List;

public class MigrationSubscriber {

    private Long customerId;

    private Long subscriberId;
    private Long subscriberFtthId;
    private Long subscriberPrincipalLineId;

    private Long packageId;
    private List<MigrationService> optionalService;

    private Date operationDate;

    // --

    public Long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }

    public Long getSubscriberId() {
        return subscriberId;
    }

    public void setSubscriberId(Long subscriberId) {
        this.subscriberId = subscriberId;
    }

    public Long getSubscriberFtthId() {
        return subscriberFtthId;
    }

    public void setSubscriberFtthId(Long subscriberFtthId) {
        this.subscriberFtthId = subscriberFtthId;
    }

    public Long getSubscriberPrincipalLineId() {
        return subscriberPrincipalLineId;
    }

    public void setSubscriberPrincipalLineId(Long subscriberPrincipalLineId) {
        this.subscriberPrincipalLineId = subscriberPrincipalLineId;
    }

    public Long getPackageId() {
        return packageId;
    }

    public void setPackageId(Long packageId) {
        this.packageId = packageId;
    }

    public List<MigrationService> getOptionalService() {
        return optionalService;
    }

    public void setOptionalService(List<MigrationService> optionalService) {
        this.optionalService = optionalService;
    }

    public Date getOperationDate() {
        return operationDate;
    }

    public void setOperationDate(Date operationDate) {
        this.operationDate = operationDate;
    }

}
