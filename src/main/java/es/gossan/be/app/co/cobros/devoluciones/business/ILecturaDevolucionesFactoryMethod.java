package es.gossan.be.app.co.cobros.devoluciones.business;

import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.common.dto.app.bi.facturacion.TipoFicheroDevolucion;

public interface ILecturaDevolucionesFactoryMethod {

    ILecturaDevolucionesTemplate crearLector(TipoFicheroDevolucion tipo) throws BusinessException, ApiException;
}
