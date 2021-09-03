package es.gossan.be.clients.avatel.dto;

import java.util.List;

import es.gossan.common.dto.core.BasicDTO;
import es.gossan.common.dto.security.DomainDTO;

public class AvatelDatosClientesAbonadosPorComercialDTO extends BasicDTO {

    /**
     * 
     */
    private static final long serialVersionUID = -222893884769176011L;

    private Long codComercial;
    private List<DomainDTO> listadoDominio;
    private List<Long> codComeriales;
    private AvatelPaginacionClientesAbonadosDTO paginacion;
    private AvatelFechasClientesAbonadosDTO fecha;

    public Long getCodComercial() {
        return codComercial;
    }

    public void setCodComercial(Long codComercial) {
        this.codComercial = codComercial;
    }

    public List<DomainDTO> getListadoDominio() {
        return listadoDominio;
    }

    public void setListadoDominio(List<DomainDTO> listadoDominio) {
        this.listadoDominio = listadoDominio;
    }

    public List<Long> getCodComeriales() {
        return codComeriales;
    }

    public void setCodComeriales(List<Long> codComeriales) {
        this.codComeriales = codComeriales;
    }

    public AvatelPaginacionClientesAbonadosDTO getPaginacion() {
        return paginacion;
    }

    public void setPaginacion(AvatelPaginacionClientesAbonadosDTO paginacion) {
        this.paginacion = paginacion;
    }

    public AvatelFechasClientesAbonadosDTO getFecha() {
        return fecha;
    }

    public void setFecha(AvatelFechasClientesAbonadosDTO fecha) {
        this.fecha = fecha;
    }

}
