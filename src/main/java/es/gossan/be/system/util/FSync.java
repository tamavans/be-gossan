package es.gossan.be.system.util;

import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;

public class FSync<D, T, R> extends Sync<D> {

    public R execute(D data, T t, FunctionSync<T, R> f) throws RuleException, BusinessException, ApiException {
        synchronized (getReference(data)) {
            try {
                return f.apply(t);
            } finally {
                removeReference(data);
            }
        }
    }
}
