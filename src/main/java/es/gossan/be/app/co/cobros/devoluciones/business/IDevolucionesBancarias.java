package es.gossan.be.app.co.cobros.devoluciones.business;

import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.common.dto.app.bi.facturacion.ErroresRecepcionCSBDTO;
import es.gossan.common.dto.app.co.cobros.DevolucionDTO;

/**
 * Define un componente de devolución
 * 
 * @author jmsanchez
 *
 */
public interface IDevolucionesBancarias {

    void comprobarRequisitos(DevolucionDTO dto) throws RuleException;

    ErroresRecepcionCSBDTO aplicarDevolucion(DevolucionDTO dto) throws BusinessException, RuleException, ApiException;
}
