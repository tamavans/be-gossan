package es.gossan.be.app.bi.facturacion.business;

import java.util.Date;
import java.util.GregorianCalendar;

import com.fasterxml.jackson.annotation.JsonIgnore;

import es.gossan.be.core.utils.RangoFechas;
import es.gossan.common.dto.app.co.cobros.CodigoProcesoPagoEnum;

public class BonoSocial {

    private static final GregorianCalendar FECHA_HASTA_DEFECTO = new GregorianCalendar(2999, 0, 1);
    private final Double cantidad;
    private final RangoFechas rangoFechas;
    private final CodigoProcesoPagoEnum codigoProcesoPago;

    public BonoSocial(Double importeConfigurado, Date fechaDesdeConfigurada, Date fechaHastaConfigurada, CodigoProcesoPagoEnum codigoProcesoPago) {
        this.cantidad = importeConfigurado;
        if (fechaHastaConfigurada == null) {
            this.rangoFechas = new RangoFechas(fechaDesdeConfigurada, FECHA_HASTA_DEFECTO.getTime());
        } else {
            this.rangoFechas = new RangoFechas(fechaDesdeConfigurada, fechaHastaConfigurada);
        }
        this.codigoProcesoPago = codigoProcesoPago;
    }

    @JsonIgnore
    public boolean esAplicable(RangoFechas rangoFechasFactura) {
        return rangoFechas.getfDesde() != null && rangoFechas.haySolapamiento(rangoFechasFactura);
    }

    public Double calculaImporteSobreTotalAPagar(Double totalPagar) {
        if (totalPagar < cantidad) {
            return totalPagar;
        }
        return cantidad;
    }

    public Double getCantidad() {
        return cantidad;
    }

    public RangoFechas getRangoFechas() {
        return rangoFechas;
    }

    public CodigoProcesoPagoEnum getCodigoProcesoPago() {
        return codigoProcesoPago;
    }
}
