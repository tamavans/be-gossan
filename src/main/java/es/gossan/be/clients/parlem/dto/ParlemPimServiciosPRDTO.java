package es.gossan.be.clients.parlem.dto;

import java.util.Date;

import es.gossan.common.dto.core.BasicDTO;

public class ParlemPimServiciosPRDTO extends BasicDTO {

    /**
     * 
     */
    private static final long serialVersionUID = -7083975220391625479L;

    Long codPim;
    Long codServicio;
    Double impServicio;
    Long codServicioPromo;
    Double impPromo;
    Integer numMesesPromo;
    Integer indMontoOPorcentajePromo;
    Date fecDesde;
    Date fecHasta;

    public Long getCodPim() {
        return codPim;
    }

    public void setCodPim(Long codPim) {
        this.codPim = codPim;
    }

    public Long getCodServicio() {
        return codServicio;
    }

    public void setCodServicio(Long codServicio) {
        this.codServicio = codServicio;
    }

    public Double getImpServicio() {
        return impServicio;
    }

    public void setImpServicio(Double impServicio) {
        this.impServicio = impServicio;
    }

    public Long getCodServicioPromo() {
        return codServicioPromo;
    }

    public void setCodServicioPromo(Long codServicioPromo) {
        this.codServicioPromo = codServicioPromo;
    }

    public Double getImpPromo() {
        return impPromo;
    }

    public void setImpPromo(Double impPromo) {
        this.impPromo = impPromo;
    }

    public Integer getNumMesesPromo() {
        return numMesesPromo;
    }

    public void setNumMesesPromo(Integer numMesesPromo) {
        this.numMesesPromo = numMesesPromo;
    }

    public Integer getIndMontoOPorcentajePromo() {
        return indMontoOPorcentajePromo;
    }

    public void setIndMontoOPorcentajePromo(Integer indMontoOPorcentajePromo) {
        this.indMontoOPorcentajePromo = indMontoOPorcentajePromo;
    }

    public Date getFecDesde() {
        return fecDesde;
    }

    public void setFecDesde(Date fecDesde) {
        this.fecDesde = fecDesde;
    }

    public Date getFecHasta() {
        return fecHasta;
    }

    public void setFecHasta(Date fecHasta) {
        this.fecHasta = fecHasta;
    }

    public static long getSerialversionuid() {
        return serialVersionUID;
    }
}
