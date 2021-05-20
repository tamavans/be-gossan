package es.gossan.be.clients.parlem;

import java.util.Date;

public class DWHDTO {

    private String idSucripcion;
    private String msisdn;
    private String dateInstall;
    private String initDate;
    private String endDate;
    private Date fecIntstallAbonado;

    public DWHDTO() {
    }

    public String getIdSucripcion() {
        return idSucripcion;
    }

    public void setIdSucripcion(String idSucripcion) {
        this.idSucripcion = idSucripcion;
    }

    public String getMsisdn() {
        return msisdn;
    }

    public void setMsisdn(String msisdn) {
        this.msisdn = msisdn;
    }

    public String getDateInstall() {
        return dateInstall;
    }

    public void setDateInstall(String dateInstall) {
        this.dateInstall = dateInstall;
    }

    public String getInitDate() {
        return initDate;
    }

    public void setInitDate(String initDate) {
        this.initDate = initDate;
    }

    public String getEndDate() {
        return endDate;
    }

    public void setEndDate(String endDate) {
        this.endDate = endDate;
    }

    public Date getFecIntstallAbonado() {
        return fecIntstallAbonado;
    }

    public void setFecIntstallAbonado(Date fecIntstallAbonado) {
        this.fecIntstallAbonado = fecIntstallAbonado;
    }

}
