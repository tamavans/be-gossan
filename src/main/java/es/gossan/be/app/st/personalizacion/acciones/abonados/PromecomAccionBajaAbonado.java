package es.gossan.be.app.st.personalizacion.acciones.abonados;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.co.cobros.business.ICarteraCOBusiness;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.BusinessInternalException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.common.dto.app.cc.abonados.AbonadosCCDTO;
import es.gossan.common.dto.app.cc.abonados.STTipoAccionEnum;
import es.gossan.common.dto.app.co.cobros.CarteraCODTO;

@Component("promecomAccionBajaAbonado")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class PromecomAccionBajaAbonado extends BasicAccionBajaAbonado {

    @Autowired
    private ICarteraCOBusiness carteraCOBusiness;

    public PromecomAccionBajaAbonado() {
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void realizarAccion(AbonadosCCDTO dto) throws RuleException, BusinessException, ApiException {
        super.realizarAccion(dto);
        Double d = carteraCOBusiness.deudaTotalCliente(new CarteraCODTO().setCodClienteObject(dto.getCliente().getId()));
        super.realizarAccionGenerica(dto, d != null && d.doubleValue() > 0 ? STTipoAccionEnum.BAJA_CON_DEUDA : STTipoAccionEnum.BAJA_SIN_DEUDA);
    }

}
