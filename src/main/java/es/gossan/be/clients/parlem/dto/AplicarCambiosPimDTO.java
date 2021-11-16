package es.gossan.be.clients.parlem.dto;

import java.util.Date;
import java.util.List;

public class AplicarCambiosPimDTO {
    private Long codCliente;
    private Date fechaOperacion;
    private Long codPim;
    private List<String> lineas;
    private Boolean Baja;

    public Long getCodCliente() {
        return codCliente;
    }

    public void setCodCliente(Long codCliente) {
        this.codCliente = codCliente;
    }

    public Date getFechaOperacion() {
        return fechaOperacion;
    }

    public void setFechaOperacion(Date fechaOperacion) {
        this.fechaOperacion = fechaOperacion;
    }

    public Long getCodPim() {
        return codPim;
    }

    public void setCodPim(Long codPim) {
        this.codPim = codPim;
    }

    public List<String> getLineas() {
        return lineas;
    }

    public void setLineas(List<String> lineas) {
        this.lineas = lineas;
    }

    public Boolean getBaja() {
        return Baja;
    }

    public void setBaja(Boolean baja) {
        Baja = baja;
    }
}
