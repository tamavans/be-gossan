package es.gossan.be.clients.parlem.dto;

import java.util.Date;

import es.gossan.common.dto.core.BasicDTO;

public class ParlemBbsNotificationPRDTO extends BasicDTO {

    /**
     * 
     */
    private static final long serialVersionUID = -1399087831558928818L;

    private String notification;
    private ParlemBbsNotificaionPRStatusEnum status;
    private Date dateIn;
    private String statusDetail;
    private Date dateUp;

    public String getNotification() {
        return notification;
    }

    public void setNotification(String notification) {
        this.notification = notification;
    }

    public ParlemBbsNotificaionPRStatusEnum getStatus() {
        return status;
    }

    public void setStatus(ParlemBbsNotificaionPRStatusEnum status) {
        this.status = status;
    }

    public void setIntStatus(Integer intStatus) {
        if (intStatus != null) {
            status = ParlemBbsNotificaionPRStatusEnum.get(intStatus);
        }
    }

    public Integer getIntStatus() {
        if (status != null) {
            return status.value();
        }

        return null;
    }

    public Date getDateIn() {
        return dateIn;
    }

    public void setDateIn(Date dateIn) {
        this.dateIn = dateIn;
    }

    public String getStatusDetail() {
        return statusDetail;
    }

    public void setStatusDetail(String statusDetail) {
        this.statusDetail = statusDetail;
    }

    public Date getDateUp() {
        return dateUp;
    }

    public void setDateUp(Date dateUp) {
        this.dateUp = dateUp;
    }
}
