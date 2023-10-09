package es.gossan.be.app.st.personalizacion.validaciones;

import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;

public interface ValidarEntidades<E> {
    public void validar(E dto) throws RuleException, BusinessException, ApiException;
}
