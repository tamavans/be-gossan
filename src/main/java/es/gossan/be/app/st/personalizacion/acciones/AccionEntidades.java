package es.gossan.be.app.st.personalizacion.acciones;

import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;

public interface AccionEntidades<E> {
    public void realizarAccion(E dto) throws RuleException, BusinessException, ApiException;
}
