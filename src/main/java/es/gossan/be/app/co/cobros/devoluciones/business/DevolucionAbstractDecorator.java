package es.gossan.be.app.co.cobros.devoluciones.business;

import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.common.dto.app.bi.facturacion.ErroresRecepcionCSBDTO;
import es.gossan.common.dto.app.co.cobros.DevolucionDTO;

public abstract class DevolucionAbstractDecorator implements IDevolucionesBancarias {

    private IDevolucionesBancarias componenteDevolucion;

    protected void comprobarRequisitosDecorador(DevolucionDTO dto) throws RuleException {
    };

    protected abstract ErroresRecepcionCSBDTO aplicarDevolucionDecorador(DevolucionDTO dto) throws BusinessException, RuleException, ApiException;

    @Override
    public void comprobarRequisitos(DevolucionDTO dto) throws RuleException {
        this.componenteDevolucion.comprobarRequisitos(dto);
        comprobarRequisitosDecorador(dto);
    }

    @Override
    public ErroresRecepcionCSBDTO aplicarDevolucion(DevolucionDTO dto) throws BusinessException, RuleException, ApiException {
        ErroresRecepcionCSBDTO error = componenteDevolucion.aplicarDevolucion(dto);
        if (error == null) {
            error = aplicarDevolucionDecorador(dto);
        }
        return error;
    }

    public void setComponenteDevolucion(IDevolucionesBancarias componenteDevolucion) {
        this.componenteDevolucion = componenteDevolucion;
    }

}
