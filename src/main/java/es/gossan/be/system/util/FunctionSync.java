package es.gossan.be.system.util;

import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;

@FunctionalInterface
public interface FunctionSync<T, R> {
    R apply(T t) throws BusinessException, RuleException, ApiException;
}
