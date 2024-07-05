package es.gossan.be.app.cc.log.business;

import java.util.Date;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.cc.log.mapper.LogNotificacionCCMapper;
import es.gossan.be.config.ContextApp;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.security.dto.GosUserDTO;
import es.gossan.common.dto.app.cc.log.LogNotificacionCCDTO;
import es.gossan.common.dto.app.cc.log.LogNotificacionCCDTO.ESTADO;
import es.gossan.common.dto.app.cc.log.LogNotificacionCCDTO.TIPO_ENVIO;

@Component("logFacturaCCBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class LogNotificacionCCBusiness extends AdapterBasicBusiness<LogNotificacionCCDTO, LogNotificacionCCMapper>
        implements ILogNotificacionCCBusiness {

    /**
     * 
     */
    private static final long serialVersionUID = 7931494525838340184L;

    @Autowired
    private ContextApp contextApp;

    @Override
    @Autowired(required = true)
    public void setDao(LogNotificacionCCMapper logFacturaCCMapper) {
        super.setDao(logFacturaCCMapper);
    }

    @Override
    public void init() {
    }

    @Override
    protected void beforeCreate(LogNotificacionCCDTO dto) throws RuleException, BusinessException {
        dto.setFecIntro(new Date());
        if (StringUtils.isBlank(dto.getUsuario())) {
            GosUserDTO user = contextApp.getUser();
            if (user != null) {
                dto.setUsuario(user.getUsername());
            } else {
                dto.setUsuario("NO INFORMADO");
            }
        }
        if (dto.getIndEstado() == null)
            dto.setIndEstado(ESTADO.NO_DEF.ID);

        if (dto.getIntTipo() == null)
            dto.setIntTipo(TIPO_ENVIO.NO_DEF.ID);

        if (dto.getCodCliente() == null) {
            dto.setCodCliente(0l);
        }
    }

    @Override
    protected void beforeModify(LogNotificacionCCDTO dto) throws RuleException, BusinessException {
        throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Operacion no disponible");
    }
}
