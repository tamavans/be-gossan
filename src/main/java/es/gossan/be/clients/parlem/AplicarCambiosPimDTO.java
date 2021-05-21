package es.gossan.be.clients.parlem;

import java.util.Date;
import java.util.List;

public class AplicarCambiosPimDTO {
    private Long codCliente;
    private Date fechaOperacion;
    private Long codPim;
    private List<String> lineas;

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
}
