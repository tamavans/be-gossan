package es.gossan.be.app.cc.clientes.business;

import java.sql.SQLException;
import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.cc.clientes.mapper.ClienteAtributoCCMapper;
import es.gossan.be.config.ContextApp;
import es.gossan.be.core.AdapterBasicBusiness;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessErrorCode;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.BusinessInternalException;
import es.gossan.be.core.exceptions.GossanMapperException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.security.dto.GosUserDTO;
import es.gossan.common.dto.app.cc.clientes.ClienteAtributoCCDTO;

@Component("clienteAtributoCCBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class ClienteAtributoCCBusiness extends AdapterBasicBusiness<ClienteAtributoCCDTO, ClienteAtributoCCMapper>
        implements IClienteAtributoCCBusiness {
    /**
     * serial uid
     */
    private static final long serialVersionUID = -5705437809522537611L;

    @Autowired
    private ContextApp contextApp;

    @Override
    public void init() {
    }

    @Override
    @Autowired(required = true)
    public void setDao(ClienteAtributoCCMapper clienteAtributoCCDAO) {
        super.setDao(clienteAtributoCCDAO);
    }

    @Override
    protected void beforeCreate(ClienteAtributoCCDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);
        dto.setFecSistema(new Date());

        GosUserDTO user = contextApp.getUser();
        if (user != null) {
            dto.setUsername(user.getUsername());
        }
    }

    @Override
    protected void beforeModify(ClienteAtributoCCDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeModify(dto);
        dto.setFecSistema(new Date());
        GosUserDTO user = contextApp.getUser();
        if (user != null) {
            dto.setUsername(user.getUsername());
        }
    }

    /**
     * {@inheritDoc}
     * 
     * @throws ApiException
     */
    @Transactional(rollbackFor = BusinessInternalException.class)
    public ClienteAtributoCCDTO persistir(ClienteAtributoCCDTO dto) throws BusinessException, RuleException, ApiException {
        if (dto.getAtributo() != null) {
            // comprobar si existe
            // obtener la secuencia máxima. --> exists (codCliente, y codAtributo)
            //
            int sec;
            try {
                sec = getDao().exists(dto);

                if (sec <= 0) {
                    dto.setId(1l);
                    this.create(dto);
                } else {
                    if (dto.getAtributo().getHistorico() != null && dto.getAtributo().getHistorico().intValue() == 1) {
                        // crear
                        dto.setId(sec + 1l);
                        this.create(dto);
                    } else {
                        // modificar
                        if (dto.getId() == null)
                            dto.setId(new Long(sec));
                        this.modify(dto);
                    }
                }

            } catch (SQLException e) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
            } catch (GossanMapperException e) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
            }
        }
        return dto;
    }

    /**
     * {@inheritDoc}
     */
    @Transactional(rollbackFor = BusinessInternalException.class)
    public List<ClienteAtributoCCDTO> obtenerAtributosCliente(ClienteAtributoCCDTO dto) throws BusinessException, RuleException {
        List<ClienteAtributoCCDTO> resultado = null;
        try {
            if (dto.getCliente() == null || dto.getCliente().getId() == null || dto.getCliente().getId() <= 0) {
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(),
                        new Exception("obtenerAtributosCliente(ClienteAtributoCCDTO dto): no id cliente"));
            }

            resultado = getDao().obtenerAtributosCliente(dto);
        } catch (SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        } catch (GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
        return resultado;
    }

    @Override
    protected void afterFindById(ClienteAtributoCCDTO dto) throws RuleException, BusinessException {
    }

    /**
     * {@inheritDoc}
     */
    @Transactional(rollbackFor = BusinessInternalException.class)
    public List<ClienteAtributoCCDTO> obtenerHistoricoAtributosCliente(ClienteAtributoCCDTO dto) throws BusinessException {
        List<ClienteAtributoCCDTO> list = null;

        if (dto == null || dto.getAtributo() == null || dto.getAtributo().getId() == null || dto.getCliente() == null
                || dto.getCliente().getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan Paramaetros");
        }
        try {
            list = getDao().obtenerHistoricoAtributosCliente(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex.getMessage());
        }
        return list;
    }

    @Override
    protected void beforeFindById(ClienteAtributoCCDTO dto) throws RuleException, BusinessException {
        if (dto == null || dto.getCliente() == null || dto.getCliente().getId() == null || dto.getAtributo() == null
                || dto.getAtributo().getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                    "No se informado el id en la consulta al dao: " + getDao().getClass().getName());
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public String findMaxValue(ClienteAtributoCCDTO dto) throws BusinessException {
        if (dto == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan Paramaetros");
        }
        try {
            return getDao().findMaxValue(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex.getMessage());
        }
    }
}