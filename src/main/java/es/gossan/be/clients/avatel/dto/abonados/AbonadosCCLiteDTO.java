package es.gossan.be.clients.avatel.dto.abonados;

import java.util.Date;

import es.gossan.common.dto.app.ge.direccion.DireccionCCDTO;
import es.gossan.common.dto.app.mk.comercial.PaquetesMKDTO;
import es.gossan.common.dto.core.BasicDTO;

public class AbonadosCCLiteDTO extends BasicDTO {

    /**
     * id
     */
    private static final long serialVersionUID = -3381810094466794951L;

    private Date fecAlta;
    private DireccionCCDTO direccion;
    private PaquetesMKDTO paquete;

    public AbonadosCCLiteDTO() {
        super();
        this.fecAlta = new Date();
        this.direccion = new DireccionCCDTO();
        this.paquete = new PaquetesMKDTO();
    }

    public AbonadosCCLiteDTO(Date fecAlta, DireccionCCDTO direccion, PaquetesMKDTO paquete) {
        super();
        this.fecAlta = fecAlta;
        this.direccion = direccion;
        this.paquete = paquete;
    }

    public Date getFecAlta() {
        return fecAlta;
    }

    public void setFecAlta(Date fecAlta) {
        this.fecAlta = fecAlta;
    }

    public DireccionCCDTO getDireccion() {
        return direccion;
    }

    public void setDireccion(DireccionCCDTO direccion) {
        this.direccion = direccion;
    }

    public PaquetesMKDTO getPaquete() {
        return paquete;
    }

    public void setPaquete(PaquetesMKDTO paquete) {
        this.paquete = paquete;
    }
}
