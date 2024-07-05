package es.gossan.be.app.bi.facturacion.business;

import es.gossan.be.app.bi.facturacion.mapper.ImpuestoBIMapper;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.common.dto.app.bi.facturacion.ImpuestoBIDTO;

/**
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface IImpuestoBIBusiness extends IBasicBusiness<ImpuestoBIDTO, ImpuestoBIMapper> {

    ImpuestoBIDTO obtenerImpuestoConcepto(ImpuestoBIDTO dto) throws BusinessException;

    Double obtenerImpuestoServicio(ImpuestoBIDTO dto) throws BusinessException;
}