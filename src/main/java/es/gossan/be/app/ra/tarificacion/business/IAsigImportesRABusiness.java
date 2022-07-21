package es.gossan.be.app.ra.tarificacion.business;

import java.util.List;

import es.gossan.be.app.ra.tarificacion.mapper.AsigImportesRAMapper;
import es.gossan.be.core.IBasicBusiness;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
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