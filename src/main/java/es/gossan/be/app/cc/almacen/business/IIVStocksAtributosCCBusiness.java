package es.gossan.be.app.cc.almacen.business;

import java.util.List;

import es.gossan.be.app.cc.almacen.mapper.IVStocksAtributosCCMapper;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.common.dto.app.cc.almacen.IVStocksAtributosCCDTO;

/**
 * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME.
 * 
 * @author jmsanchezmartagon
 * 
 */
public interface IIVStocksAtributosCCBusiness extends IBasicBusiness<IVStocksAtributosCCDTO, IVStocksAtributosCCMapper> {

    void modifyAll(List<IVStocksAtributosCCDTO> entities) throws BusinessException, RuleException;

    List<IVStocksAtributosCCDTO> findByArticulo(IVStocksAtributosCCDTO dto) throws BusinessException, RuleException, ApiException;

    void actualizarAlmacen2Almacen(IVStocksAtributosCCDTO dto) throws BusinessException, RuleException, ApiException;

    List<IVStocksAtributosCCDTO> findWithAbonado(IVStocksAtributosCCDTO dto) throws BusinessException, RuleException, ApiException;

    List<IVStocksAtributosCCDTO> obtenerTelefonos(IVStocksAtributosCCDTO dto) throws BusinessException, ApiException;

    List<IVStocksAtributosCCDTO> updateCodAbonado(IVStocksAtributosCCDTO filtro, Long codAbonado) throws BusinessException, ApiException;

    IVStocksAtributosCCDTO updateTxtAtributo(IVStocksAtributosCCDTO filtro, String txtAtributo) throws BusinessException, ApiException, RuleException;
}
