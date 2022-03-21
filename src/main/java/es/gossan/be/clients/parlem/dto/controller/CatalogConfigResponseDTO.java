package es.gossan.be.clients.parlem.dto.controller;

import java.io.Serializable;

public class CatalogConfigResponseDTO implements Serializable {

    /**
     * 
     */
    private static final long serialVersionUID = 7530594677392509358L;

    private Long codPaquete;
    private Long codServicioPromocion;
    private Long codPenalizacion;

    public Long getCodPaquete() {
        return codPaquete;
    }

    public void setCodPaquete(Long codPaquete) {
        this.codPaquete = codPaquete;
    }

    public Long getCodServicioPromocion() {
        return codServicioPromocion;
    }

    public void setCodServicioPromocion(Long codServicioPromocion) {
        this.codServicioPromocion = codServicioPromocion;
    }

    public Long getCodPenalizacion() {
        return codPenalizacion;
    }

    public void setCodPenalizacion(Long codPenalizacion) {
        this.codPenalizacion = codPenalizacion;
    }

}
