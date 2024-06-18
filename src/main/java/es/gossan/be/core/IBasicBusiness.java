package es.gossan.be.core;

import java.io.Serializable;
import java.util.List;

import es.gossan.common.dto.core.BasicDTO;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;

/**
 * Unificación de código: Esta clase se eliminará cuando se haya finalizado el proceso.
 * 
 * @deprecated
 */
@Deprecated(forRemoval = true, since = "2024-06-17")
public interface IBasicBusiness<E extends BasicDTO, DAO extends BaseMapperInterface<E>> extends Serializable {

    void init();

    E create(E entity) throws BusinessException, RuleException, ApiException;

    void delete(E entity) throws BusinessException, RuleException, ApiException;

    E modify(E entity) throws BusinessException, RuleException, ApiException;

    E findById(E dto) throws BusinessException, RuleException, ApiException;

    List<E> findAll(E dto) throws BusinessException, RuleException, ApiException;

    List<E> find(E dto) throws BusinessException, RuleException, ApiException;
}