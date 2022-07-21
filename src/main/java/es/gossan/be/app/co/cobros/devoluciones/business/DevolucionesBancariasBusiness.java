package es.gossan.be.app.co.cobros.devoluciones.business;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.BusinessInternalException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.common.dto.app.bi.facturacion.ErroresRecepcionCSBDTO;
import es.gossan.common.dto.app.co.cobros.DevolucionDTO;

@Component("devolucionesBancariasBusiness")
@Scope("prototype")
public class DevolucionesBancariasBusiness implements IDevolucionesBancariasBussines {

    @Autowired
    private IDevolucionesBancarias componenteDevoluciones;

    @Override
    @Transactional(propagation = Propagation.SUPPORTS, rollbackFor = BusinessInternalException.class)
    public void comprobarRequisitos(DevolucionDTO dto) throws RuleException {
        componenteDevoluciones.comprobarRequisitos(dto);
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = BusinessInternalException.class)
    public ErroresRecepcionCSBDTO aplicarDevolucion(DevolucionDTO dto) throws BusinessException, RuleException, ApiException {
        return componenteDevoluciones.aplicarDevolucion(dto);
    }

    public void setComponenteDevoluciones(IDevolucionesBancarias componenteDevoluciones) {
        this.componenteDevoluciones = componenteDevoluciones;
    }

}
