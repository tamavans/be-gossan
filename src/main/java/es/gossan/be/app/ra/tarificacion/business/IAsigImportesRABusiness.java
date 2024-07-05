package es.gossan.be.app.ra.tarificacion.business;

import java.util.List;

import es.gossan.be.app.ra.tarificacion.mapper.AsigImportesRAMapper;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.common.dto.app.ra.tarificacion.AsigImportesRADTO;

/**
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface IAsigImportesRABusiness extends IBasicBusiness<AsigImportesRADTO, AsigImportesRAMapper> {

    List<AsigImportesRADTO> findExportar(AsigImportesRADTO dto) throws BusinessException;

    void modifyAll(List<AsigImportesRADTO> dtoList) throws BusinessException, RuleException, ApiException;
}