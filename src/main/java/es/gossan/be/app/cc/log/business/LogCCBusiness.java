package es.gossan.be.app.cc.log.business;

import java.util.Date;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.cc.log.mapper.LogCCMapper;
import es.gossan.be.config.ContextApp;
import es.gossan.be.core.AdapterBasicBusiness;
import es.gossan.be.core.exceptions.BusinessErrorCode;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.BusinessInternalException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.security.dto.GosUserDTO;
import es.gossan.common.dto.app.cc.abonados.AbonadosCCDTO;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.app.cc.log.LogCCDTO;

@Component("logCCBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class LogCCBusiness extends AdapterBasicBusiness<LogCCDTO, LogCCMapper> implements ILogCCBusiness {

    /**
     * 
     */
    private static final long serialVersionUID = 6109629746744852803L;
    public static final String TOKEN = " # ";

    @Autowired
    private ContextApp contextApp;

    @Override
    @Autowired(required = true)
    public void setDao(LogCCMapper logCCDAO) {
        super.setDao(logCCDAO);
    }

    @Override
    public void init() {
    }

    @Override
    protected void beforeCreate(LogCCDTO dto) throws RuleException, BusinessException {
        GosUserDTO user = contextApp.getUser();
        dto.setFecOperacion(new Date());
        if (user != null) {
            dto.setTxtUsuario(user.getUsername());
        } else {
            dto.setTxtUsuario("SISTEMA");
        }

        if (StringUtils.isBlank(dto.getTxtOperacion()) || StringUtils.isBlank(dto.getClase()) || StringUtils.isBlank(dto.getDescription())) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                    "CC_LOG: Faltan datos los campos TxtOperacion, Class  y Description son datos obligatorios");
        }
        dto.setTxtOperacion(dto.getTxtOperacion() + TOKEN + "[ " + dto.getClase() + " ]: " + TOKEN + dto.getDescription());
        dto.setTxtOperacion(StringUtils.substring(dto.getTxtOperacion(), 0, 1900));
        dto.setTxtDetalle(StringUtils.substring(dto.getTxtDetalle(), 0, 3000));
    }

    public static final LogCCDTO getClienteASLogCCBusiness(ClienteCCDTO dto) {

        LogCCDTO logDTO = new LogCCDTO();
        logDTO.setCodAbonado(null);
        logDTO.setCodCliente(String.valueOf(dto.getId()));
        logDTO.setDescription("Cliente [id: " + String.valueOf(dto.getId()) + " sec: " + String.valueOf(dto.getCodSec()) + "] ");
        return logDTO;
    }

    public static final LogCCDTO getAbonadoASLogCCBusiness(AbonadosCCDTO dto) {
        LogCCDTO logDTO = new LogCCDTO();
        logDTO.setCodAbonado(String.valueOf(dto.getId()));
        if (dto.getCliente() != null) {
            logDTO.setCodCliente(String.valueOf(dto.getCliente().getId()));
        } else {
            logDTO.setCodCliente(null);
        }
        logDTO.setDescription("Abonado [id: " + String.valueOf(dto.getId()) + " sec: " + String.valueOf(dto.getCodSec()) + "] ");
        return logDTO;
    }
}
