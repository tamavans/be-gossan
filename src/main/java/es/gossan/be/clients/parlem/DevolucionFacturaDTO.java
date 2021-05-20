package es.gossan.be.clients.parlem;

import java.util.Date;

public class DevolucionFacturaDTO {
    private Long idGossan;
    private String codeMotive;
    private Double amount;
    private Date date;

    public DevolucionFacturaDTO() {

    }

    public Long getIdGossan() {
        return idGossan;
    }

    public void setIdGossan(Long idGossan) {
        this.idGossan = idGossan;
    }

    public String getCodeMotive() {
        return codeMotive;
    }

    public void setCodeMotive(String codeMotive) {
        this.codeMotive = codeMotive;
    }

    public Double getAmount() {
        return amount;
    }

    public void setAmount(Double amount) {
        this.amount = amount;
    }

    public Date getDate() {
        return date;
    }

    public void setDate(Date date) {
        this.date = date;
    }
}
