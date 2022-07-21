package es.gossan.be.app.st.personalizacion.acciones.abonados;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.BusinessInternalException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.common.dto.app.cc.abonados.AbonadosCCDTO;
import es.gossan.common.dto.app.cc.abonados.STTipoAccionEnum;

@Component("granollersAccionBajaAbonado")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class GranollersAccionBajaAbonado extends BasicAccionBajaAbonado {

    public GranollersAccionBajaAbonado() {
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void realizarAccion(AbonadosCCDTO dto) throws RuleException, BusinessException, ApiException {
        super.realizarAccion(dto);
        super.realizarAccionGenerica(dto, STTipoAccionEnum.BAJA);
    }
}
