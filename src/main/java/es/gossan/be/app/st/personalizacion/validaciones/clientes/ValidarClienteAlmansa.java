package es.gossan.be.app.st.personalizacion.validaciones.clientes;

import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.utils.UtilsEnum;

@Component("validarClienteAlmansa")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class ValidarClienteAlmansa extends ValidarClienteImpl {

    // será obligatorio usar el getDAo por probleams de dependencias circular;
    @Override
    public void validar(ClienteCCDTO dto) throws RuleException, BusinessException, ApiException {
        super.validar(dto);

        if (StringUtils.isBlank(dto.getTxtPasswordWeb())) {
            dto.setTxtPasswordWeb(UtilsEnum.instance.generarCadenaAleatoria(8));
        }

        if (dto.getId() != null && StringUtils.isBlank(dto.getTxtUsuarioWeb())) {
            dto.setTxtUsuarioWeb(dto.getTxtIndfiscal());
        }
    }

    @Override
    public void validarUsuarioWeb(ClienteCCDTO dto) throws RuleException, BusinessException {
        // NO quieren validarlo

    }

}
