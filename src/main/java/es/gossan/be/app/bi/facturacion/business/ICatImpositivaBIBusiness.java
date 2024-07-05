package es.gossan.be.app.bi.facturacion.business;

import es.gossan.be.app.bi.facturacion.mapper.CatImpositivaBIMapper;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.common.dto.app.bi.facturacion.CatImpositivaBIDTO;

/**
 * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME.
 * 
 * @author jmsanchezmartagon
 * 
 */
public interface ICatImpositivaBIBusiness extends IBasicBusiness<CatImpositivaBIDTO, CatImpositivaBIMapper> {

    final long EXENTO_IVA = 2;
}
