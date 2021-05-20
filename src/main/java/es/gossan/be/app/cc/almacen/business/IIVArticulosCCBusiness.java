package es.gossan.be.app.cc.almacen.business;

import java.util.List;

import es.gossan.be.app.cc.almacen.mapper.IVArticulosCCMapper;
import es.gossan.be.core.IBasicBusiness;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.common.dto.app.cc.almacen.IVArticulosCCDTO;

/**
 * Definición de las operaciones de negocio específicas sobre el dominio IVAlmacen.
 * 
 * @author jmsanchezmartagon
 * 
 */
public interface IIVArticulosCCBusiness extends IBasicBusiness<IVArticulosCCDTO, IVArticulosCCMapper> {
    /**
     * 
     * @return devuelve un listado de articulos con id y nombre.
     * @throws RuleException
     * @throws BusinessException
     */
    List<IVArticulosCCDTO> getComboArticulosCC() throws RuleException, BusinessException;

    IVArticulosCCDTO buscarPorConcepto(IVArticulosCCDTO dto) throws BusinessException;

    List<IVArticulosCCDTO> findArticuloMarcaModelo(IVArticulosCCDTO dto) throws BusinessException;

    IVArticulosCCDTO findByIdMin(IVArticulosCCDTO dto) throws BusinessException;
}
