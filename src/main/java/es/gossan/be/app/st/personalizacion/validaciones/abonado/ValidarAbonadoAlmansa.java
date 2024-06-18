package es.gossan.be.app.st.personalizacion.validaciones.abonado;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.st.personalizacion.validaciones.ValidarEntidades;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.common.dto.app.cc.abonados.AbonadosCCDTO;
import es.gossan.common.lang.FinalKeyPropertiesEnum;
import es.gossan.common.utils.IUtilsMessages;
import es.gossan.common.utils.UtilsEnum;
import es.gossan.common.utils.validate.ValidateCCCIBAN;

@Component("validarAbonadoAlmansa")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class ValidarAbonadoAlmansa implements ValidarEntidades<AbonadosCCDTO> {

    @Autowired
    protected IUtilsMessages utilsMessages;

    private long PAQUETE_TELEFONIA = 35;
    private long FORMA_PAGO_TRANSFERENCIA = 3;

    @Override
    public void validar(AbonadosCCDTO dto) throws RuleException {
        validarPaqueteConPlanTarifario(dto);

        if ((UtilsEnum.instance.esTelefonoFijo(dto.getTxtTerminal()) || UtilsEnum.instance.esTelefonoMovil(dto.getTxtTerminal()))
                && dto.getCliente().getFormapago().getId() != FORMA_PAGO_TRANSFERENCIA
                && (StringUtils.isBlank(dto.getCliente().getTxtNumformatopago())
                        || !ValidateCCCIBAN.instance.validarIBAN(dto.getCliente().getTxtNumformatopago()))) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_VALIDAR_ABONADO_NUM_CUENTA_OBLIGATORIO));
        }
    }

    private void validarPaqueteConPlanTarifario(AbonadosCCDTO dto) throws RuleException {
        if (dto.getPaquete() != null && dto.getPaquete().getId() != null && dto.getPaquete().getId().longValue() == PAQUETE_TELEFONIA
                && (dto.getPlanTarifario() == null || StringUtils.isBlank(dto.getPlanTarifario().getCodPlantarif()))) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_VALIDAR_ABONADO_ALMANSA_TELEFONIA));
        }
    }
}
