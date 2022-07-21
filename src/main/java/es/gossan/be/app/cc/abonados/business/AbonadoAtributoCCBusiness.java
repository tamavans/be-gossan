package es.gossan.be.app.cc.abonados.business;

import java.sql.SQLException;
import java.util.Date;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.cc.abonados.mapper.AbonadoAtributoCCMapper;
import es.gossan.be.config.ContextApp;
import es.gossan.be.core.AdapterBasicBusiness;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessErrorCode;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.BusinessInternalException;
import es.gossan.be.core.exceptions.GossanMapperException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.security.dto.GosUserDTO;
import es.gossan.common.dto.app.cc.abonados.AbonadoAtributoCCDTO;
import es.gossan.common.dto.app.cc.clientes.AtributosDTO;
import es.gossan.common.lang.FinalKeyPropertiesEnum;
import es.gossan.common.utils.Constantes;

@Component("abonadoAtributoCCBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class AbonadoAtributoCCBusiness extends AdapterBasicBusiness<AbonadoAtributoCCDTO, AbonadoAtributoCCMapper>
        implements IAbonadoAtributoCCBusiness {
    private static final int MAX_LENGTH_VALUE = 100;

    /**
     * serial uid
     */
    private static final long serialVersionUID = -1783810353215145464L;

    private static final Logger logger = Logger.getLogger(AbonadoAtributoCCBusiness.class);

    @Autowired
    private ContextApp contextApp;

    @Override
    @Autowired(required = true)
    public void setDao(AbonadoAtributoCCMapper abonadoAtributoCCDAO) {
        super.setDao(abonadoAtributoCCDAO);
    }

    @Override
    public void init() {
    }

    /**
     * {@inheritDoc}
     * 
     * @throws ApiException
     */
    @Transactional(rollbackFor = BusinessInternalException.class)
    public AbonadoAtributoCCDTO persistir(AbonadoAtributoCCDTO dto) throws BusinessException, RuleException, ApiException {
        if (dto.getAtributo() != null) {
            // comprobar si existe
            // obtener la secuencia máxima. --> exists (codCliente, y codAtributo)
            //
            long sec = -1;
            try {
                logger.debug(
                        "------------------------------------------ Añadiendo Atributo ----------------------------------------------------------");
                logger.debug("##>>> Abonado " + String.valueOf(dto.getAbonado().getId()));
                logger.debug("##>>> Atributo " + String.valueOf(dto.getAtributo().getId()));
                sec = getDao().exists(dto);
                logger.debug("##>>> SECUENCIA " + String.valueOf(sec));

                if (sec <= 0) {
                    dto.setId(1l);
                    this.create(dto);
                } else {
                    if (dto.getAtributo().getHistorico() != null && dto.getAtributo().getHistorico().intValue() == 1) {
                        // crear
                        dto.setId(sec + 1l);
                        this.create(dto);
                    } else {
                        // TODO eliminar cuando solo exista una versión, se hace por compatibilidad
                        if (dto.getId() == null) {
                            dto.setId(sec);
                        }
                        // modificar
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

    @Override
    protected void beforeCreate(AbonadoAtributoCCDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);
        GosUserDTO user = contextApp.getUser();
        if (user != null)
            dto.setUsername(user.getUsername());

        if (dto.getId() == null)
            dto.setId(1l);
        if (!StringUtils.isBlank(dto.getValue()))
            if (dto.getValue().length() > MAX_LENGTH_VALUE) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_ATRIBUTOS_MAX_LENGTH,
                        (StringUtils.isBlank(dto.getAtributo().getName()) ? String.valueOf(dto.getAtributo().getId()) : dto.getAtributo().getName()),
                        String.valueOf(MAX_LENGTH_VALUE)));
            }
        dto.setFecSistema(new Date());
    }

    @Override
    protected void beforeModify(AbonadoAtributoCCDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeModify(dto);
        GosUserDTO user = contextApp.getUser();
        if (user != null)
            dto.setUsername(user.getUsername());

        dto.setFecSistema(new Date());
    }

    @Override
    protected void beforeFindById(AbonadoAtributoCCDTO dto) throws RuleException, BusinessException {
    }

    @Override
    protected void afterFindById(AbonadoAtributoCCDTO dto) throws RuleException, BusinessException {
    }

    /**
     * {@inheritDoc}
     */
    @Transactional(rollbackFor = BusinessInternalException.class)
    public List<AbonadoAtributoCCDTO> obtenerAtributosAbonado(AbonadoAtributoCCDTO dto) throws BusinessException, RuleException {
        List<AbonadoAtributoCCDTO> resultado = null;
        try {
            if (dto.getAbonado() == null || dto.getAbonado().getId() == null || dto.getAbonado().getId() <= 0) {
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(),
                        new Exception("obtenerAtributosCliente(AbonadoAtributoCCDTO dto): no id cliente"));
            }

            resultado = getDao().obtenerAtributosAbonado(dto);
        } catch (SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        } catch (GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
        return resultado;
    }

    /**
     * {@inheritDoc}
     */
    @Transactional(rollbackFor = BusinessInternalException.class)
    public List<AbonadoAtributoCCDTO> obtenerHistoricoAtributosAbonado(AbonadoAtributoCCDTO dto) throws BusinessException {
        List<AbonadoAtributoCCDTO> list = null;

        if (dto == null || dto.getAtributo() == null || dto.getAtributo().getId() == null || dto.getAbonado() == null
                || dto.getAbonado().getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan Paramaetros");
        }
        try {
            list = getDao().obtenerHistoricoAtributosAbonado(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex.getMessage());
        }
        return list;
    }

    @Override
    protected void beforeDelete(AbonadoAtributoCCDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeDelete(dto);

        if (dto.getAbonado() == null || dto.getAbonado().getId() == null || dto.getAbonado().getId() <= 0 || dto.getAtributo() == null
                || dto.getAtributo().getId() == null) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(),
                    new Exception("obtenerAtributosCliente(AbonadoAtributoCCDTO dto): no id cliente"));
        }

    }

    @Override
    public List<AbonadoAtributoCCDTO> obtenerContratosPortabilidadesMasMovil() throws BusinessException {
        AbonadoAtributoCCDTO dto = new AbonadoAtributoCCDTO();
        dto.setId(Constantes.Atributos.MASMOVIL_CONTRATO_PORTABILIDAD); // usamos el id para filtrar atributos de tipo contrato.
        dto.setAtributo(new AtributosDTO(Constantes.Atributos.MASMOVIL_PORTABILIDAD_EN_CURSO));
        try {
            return getDao().obtenerContratosPortabilidadesMasMovil(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex.getMessage());
        }
    }
}