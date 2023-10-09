package es.gossan.be.core;

import java.io.Serializable;
import java.util.List;

import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.common.dto.core.BasicDTO;

/**
 * 
 * @author jmsanchezmartagon
 * 
 * @param <E>
 * @param <DAO>
 */
public interface IBasicBusiness<E extends BasicDTO, DAO extends BaseMapperInterface<E>> extends Serializable {

    void init();

    E create(E entity) throws BusinessException, RuleException, ApiException;

    void delete(E entity) throws BusinessException, RuleException, ApiException;

    E modify(E entity) throws BusinessException, RuleException, ApiException;

    E findById(E dto) throws BusinessException, RuleException, ApiException;

    List<E> findAll(E dto) throws BusinessException, RuleException, ApiException;

    List<E> find(E dto) throws BusinessException, RuleException, ApiException;
}