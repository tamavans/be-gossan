package es.gossan.be.system.business;

import java.util.List;

import es.gossan.common.dto.app.ge.query.ResultadosQuery;
import es.gossan.common.dto.system.DiskDTO;
import es.gossan.common.dto.system.SystemInfoDTO;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;

public interface ISystemInfoBusiness {

    List<DiskDTO> diskData() throws BusinessException;

    List<DiskDTO> tableSpaceData() throws BusinessException;

    List<ResultadosQuery> querysInfoSystem() throws BusinessException;

    List<ResultadosQuery> llamadas() throws BusinessException, RuleException, ApiException;

    SystemInfoDTO obtenerInformacionSistema() throws BusinessException, RuleException, ApiException;

}
