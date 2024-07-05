package es.gossan.be.app.ge.query.business;

import java.util.List;

import es.gossan.be.app.ge.query.mapper.QueryGEMapper;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.common.dto.app.ge.query.QueryGEDTO;
import es.gossan.common.dto.app.ge.query.ResultadosQuery;
import es.gossan.common.dto.app.re.informes.FieldItemDTO;

/**
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface IQueryGEBusiness extends IBasicBusiness<QueryGEDTO, QueryGEMapper> {
    List<String> permisosQuerys() throws BusinessException;

    ResultadosQuery executeQuery(Long id) throws BusinessException, RuleException, ApiException;

    ResultadosQuery executeQuery(Long id, Long periodo) throws BusinessException, RuleException, ApiException;

    ResultadosQuery executeQuery(List<FieldItemDTO> filtros, Long id) throws BusinessException, RuleException, ApiException;

    byte[] getExcelExecuteQuery(List<FieldItemDTO> filtros, Long id) throws BusinessException, RuleException, ApiException;

    List<FieldItemDTO> params(Long id) throws BusinessException, RuleException, ApiException;
}