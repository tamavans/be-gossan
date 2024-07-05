package es.gossan.be.app.ra.tarificacion.business;

import java.util.Date;

import es.gossan.be.app.ra.tarificacion.mapper.VigenciaImportesRAMapper;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.common.dto.app.ra.tarificacion.VigenciaImportesRADTO;

/**
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface IVigenciaImportesRABusiness extends IBasicBusiness<VigenciaImportesRADTO, VigenciaImportesRAMapper> {

    Date findExportar(VigenciaImportesRADTO dto) throws BusinessException;
}