package es.gossan.be.app.st.personalizacion.acciones.abonados;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.kernel.core.exceptions.BusinessInternalException;

@Component("promecomAccionAltaAbonado")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class PromecomAccionAltaAbonado extends BasicAccionAltaAbonado {

    public PromecomAccionAltaAbonado() {
    }

}
