package es.gossan.be.clients.parlem.dto.catalog;

import java.io.Serializable;
import java.util.Date;

public class TimeWindowDTO implements Serializable {

    /**
     * 
     */
    private static final long serialVersionUID = 2034652015732225337L;

    private Date startDate;
    private Date endDate;

    public Date getStartDate() {
        return startDate;
    }

    public void setStartDate(Date startDate) {
        this.startDate = startDate;
    }

    public Date getEndDate() {
        return endDate;
    }

    public void setEndDate(Date endDate) {
        this.endDate = endDate;
    }
}
