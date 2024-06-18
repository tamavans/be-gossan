package es.gossan.be.app.st.personalizacion.acciones;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.common.dto.app.cc.abonados.AbonadosCCDTO;

@Component("accionGenericaAbonado")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class AccionGenericaAbonado implements AccionEntidades<AbonadosCCDTO> {

    @Override
    public void realizarAccion(AbonadosCCDTO dto) throws RuleException, BusinessException, ApiException {
    }

}
