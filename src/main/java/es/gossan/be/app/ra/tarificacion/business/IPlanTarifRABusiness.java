package es.gossan.be.app.ra.tarificacion.business;

import java.util.List;

import es.gossan.be.app.ra.tarificacion.mapper.PlanTarifRAMapper;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.common.dto.app.ra.tarificacion.PlanTarifRADTO;
import es.gossan.common.dto.app.re.informes.PlanTarifExportDTO;
import es.gossan.common.dto.core.StreamDTO;

/**
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface IPlanTarifRABusiness extends IBasicBusiness<PlanTarifRADTO, PlanTarifRAMapper> {

    StreamDTO exportarPlanTarifarioCSV(PlanTarifRADTO dto) throws BusinessException, ApiException;

    List<PlanTarifExportDTO> exportarPlanTarifario(PlanTarifRADTO dto) throws BusinessException, ApiException;
}