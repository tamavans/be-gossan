package es.gossan.be.app.cc.clientes.business;

import java.util.Date;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.cc.clientes.mapper.ClienteBloqueoCCMapper;
import es.gossan.be.app.cc.log.business.ILogCCBusiness;
import es.gossan.be.app.cc.log.business.LogCCBusiness;
import es.gossan.be.config.ContextApp;
import es.gossan.be.core.AdapterBasicBusiness;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessErrorCode;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.BusinessInternalException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.security.dto.GosUserDTO;
import es.gossan.common.dto.app.cc.clientes.ClienteBloqueoCCDTO;
import es.gossan.common.dto.app.cc.log.LogCCDTO;
import es.gossan.common.lang.FinalKeyPropertiesEnum;

@Component("clienteBloqueoCCBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class ClienteBloqueoCCBusiness extends AdapterBasicBusiness<ClienteBloqueoCCDTO, ClienteBloqueoCCMapper> implements IClienteBloqueoCCBusiness {
    /**
     * serial uid
     */
    private static final long serialVersionUID = -644435315195896567L;

    @Autowired
    private ILogCCBusiness logCCBusiness;

    @Autowired
    private ContextApp contextApp;

    @Override
    @Autowired(required = true)
    public void setDao(ClienteBloqueoCCMapper clienteBloqueoCCDAO) {
        super.setDao(clienteBloqueoCCDAO);
    }

    @Override
    public void init() {
    }

    @Override
    protected void beforeCreate(ClienteBloqueoCCDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);

        if (dto.getCodTipoBloqueo() == null || dto.getCodTipoBloqueo() < 0) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_CLIENTE_BLOQUEO_TIPO_BLOQUEO));
        }

        if (dto.getCodCliente() == null || dto.getCodCliente() < 0) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_CLIENTE_BLOQUEO_CLIENTE));
        }

        dto.setFecAlta(new Date());

        GosUserDTO gu = contextApp.getUser();
        if (gu != null) {
            dto.setUsuario(gu.getUsername());
        } else {
            dto.setUsuario("");
        }
    }

    @Override
    protected void afterCreate(ClienteBloqueoCCDTO dto, ClienteBloqueoCCDTO created) throws RuleException, BusinessException, ApiException {
        super.afterCreate(dto, created);
        LogCCDTO log = new LogCCDTO();
        log.setCodAbonado(null);
        log.setCodCliente(String.valueOf(dto.getId()));
        log.setDescription("Cliente [ id: " + String.valueOf(dto.getCodCliente()) + "] ");
        log.setTxtOperacion(LogCCBusiness.OPERACION.BLOQUEAR_CLIENTE.name());
        log.setClass(ClienteBloqueoCCBusiness.class);
        logCCBusiness.create(log);
    }

    @Override
    protected void afterDelete(ClienteBloqueoCCDTO dto) throws RuleException, BusinessException, ApiException {
        super.afterDelete(dto);
        LogCCDTO log = new LogCCDTO();
        log.setCodAbonado(null);
        log.setCodCliente(String.valueOf(dto.getId()));
        log.setDescription("Cliente [ id: " + String.valueOf(dto.getCodCliente()) + "] ");
        log.setTxtOperacion(LogCCBusiness.OPERACION.DESBLOQUEAR_CLIENTE.name());
        log.setClass(ClienteBloqueoCCBusiness.class);
        logCCBusiness.create(log);

    }

    @Override
    protected void beforeModify(ClienteBloqueoCCDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeModify(dto);

        if (dto.getCodTipoBloqueo() == null || dto.getCodTipoBloqueo() < 0) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_CLIENTE_BLOQUEO_TIPO_BLOQUEO));
        }

        if (dto.getCodCliente() == null || dto.getCodCliente() < 0) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_CLIENTE_BLOQUEO_CLIENTE));
        }

        dto.setFecAlta(new Date());

        GosUserDTO gu = contextApp.getUser();
        if (gu != null) {
            dto.setUsuario(gu.getUsername());
        } else {
            dto.setUsuario("");
        }
    }

    @Override
    protected void beforeDelete(ClienteBloqueoCCDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeDelete(dto);
        long value = 0;
        try {
            value = getDao().bloqueoPorFallecimiento(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
        if (value > 0) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_CLIENTE_BLOQUEO_FALLECIMIENTO));
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public long bloqueado(ClienteBloqueoCCDTO dto) throws BusinessException {
        if (dto == null || dto.getCodCliente() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parámetros");
        }
        try {
            return getDao().bloqueado(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void bloquearPorIncidencia(ClienteBloqueoCCDTO dto) throws BusinessException {
        if (dto == null || dto.getCodIncidencia() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parámetros");
        }
        try {
            Long existe = getDao().bloqueado(dto);

            if (existe == null || existe.longValue() <= 0) {
                dto.setCodTipoBloqueo(3l);
                getDao().guardarBloqueo(dto);
            }
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

}