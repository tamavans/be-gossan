package es.gossan.be.app.sp.pda.business;

import java.util.Date;
import java.util.List;

import es.gossan.be.app.sp.pda.mapper.GeoPositionPDASPMapper;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.common.dto.app.sp.pda.GeoPositionPDASPDTO;

/**
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * * @author jmsanchezmartagon *
 */
public interface IGeoPositionPDASPBusiness extends IBasicBusiness<GeoPositionPDASPDTO, GeoPositionPDASPMapper> {

    List<Date> comboFecha(GeoPositionPDASPDTO dto) throws BusinessException;

    List<GeoPositionPDASPDTO> obtenerPosicionTecnicos() throws BusinessException;
}