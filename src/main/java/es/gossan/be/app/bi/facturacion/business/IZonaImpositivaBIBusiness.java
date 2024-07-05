package es.gossan.be.app.bi.facturacion.business;

import java.util.List;

import es.gossan.be.app.bi.facturacion.mapper.ZonaImpositivaBIMapper;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.common.dto.app.bi.facturacion.ZonaImpositivaBIDTO;

/** * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * * @author jmsanchezmartagon * */
public interface IZonaImpositivaBIBusiness extends IBasicBusiness<ZonaImpositivaBIDTO, ZonaImpositivaBIMapper> {

    List<ZonaImpositivaBIDTO> obtenerZonaImpositivaDefault() throws BusinessException;
}