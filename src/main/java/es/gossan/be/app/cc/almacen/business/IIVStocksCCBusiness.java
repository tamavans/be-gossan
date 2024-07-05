package es.gossan.be.app.cc.almacen.business;

import es.gossan.be.app.cc.almacen.mapper.IVStocksCCMapper;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.common.dto.app.cc.almacen.IVStocksCCDTO;

/**
 * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME.
 * 
 * @author jmsanchezmartagon
 * 
 */
public interface IIVStocksCCBusiness extends IBasicBusiness<IVStocksCCDTO, IVStocksCCMapper> {

    public Double calcularTotal(IVStocksCCDTO dto) throws BusinessException;

    /**
     * Devuelve el número total de equipos asignados.
     * 
     * @param dto
     * @return
     */
    public Double calcularAsignados(IVStocksCCDTO dto) throws BusinessException;

    /**
     * Devuelve el número total de equipos libres.
     * 
     * @param dto
     * @return
     */
    public Integer calcularLibres(IVStocksCCDTO dto) throws BusinessException;

    /**
     * Devuelve el número total de equipos sin referencia.
     * 
     * @param dto
     * @return
     */
    public Integer calcularSinReferencia(IVStocksCCDTO dto) throws BusinessException;
}
