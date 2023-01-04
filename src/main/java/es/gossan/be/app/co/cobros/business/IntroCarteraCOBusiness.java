package es.gossan.be.app.co.cobros.business;

import java.sql.SQLException;
import java.util.Date;
import java.util.List;

import org.apache.commons.beanutils.BeanUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.co.cobros.mapper.IntroCarteraCOMapper;
import es.gossan.be.config.ContextApp;
import es.gossan.be.core.AdapterBasicBusiness;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessErrorCode;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.BusinessInternalException;
import es.gossan.be.core.exceptions.GossanMapperException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.common.dto.app.co.cobros.IntroCarteraCODTO;
import es.gossan.common.dto.security.DomainDTO;

@Component("introCarteraCOBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class IntroCarteraCOBusiness extends AdapterBasicBusiness<IntroCarteraCODTO, IntroCarteraCOMapper> implements IIntroCarteraCOBusiness {
    /**
     * 
     */
    private static final long serialVersionUID = -2998582327430272502L;
    private static final Logger logger = Logger.getLogger(IntroCarteraCOBusiness.class);

    @Autowired
    private ContextApp contextApp;

    @Override
    @Autowired(required = true)
    public void setDao(IntroCarteraCOMapper introCarteraCODAO) {
        super.setDao(introCarteraCODAO);
    }

    @Override
    public void init() {
    }

    @Override
    protected void beforeCreate(IntroCarteraCODTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);

        if (dto.getCodAbonado() == null) {
            dto.setCodAbonado(0l);
        }
        if (StringUtils.isBlank(dto.getUsuario())) {
            dto.setUsuario(contextApp.getUser().getUsername());
        }
        if (dto.getFecIntro() == null) {
            dto.setFecIntro(new Date());
        }
        if (dto.getIndDesaplicado() == null) {
            dto.setIndDesaplicado(0l);
        }
        if (dto.getIndRefinanciacion() == null) {
            dto.setIndRefinanciacion(0l);
        }
    }

    @Override
    protected void beforeFindById(IntroCarteraCODTO dto) throws RuleException, BusinessException {
        if (dto == null || dto.getCodIntroCartera() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                    "No se informado el id en la consulta al dao: " + getDao().getClass().getName());
        }
    }

    @Override
    protected void beforeDelete(IntroCarteraCODTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeDelete(dto);

        if ((dto.getFactura() == null || dto.getFactura().getId() == null) && dto.getCodIntroCartera() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                    "No se informado el dto.id de entrada - dao: " + getDao().getClass().getName());
        }
    }

    @Override
    protected void beforeModify(IntroCarteraCODTO dto) throws RuleException, BusinessException {
        if (dto == null || dto.getCodIntroCartera() == null || dto.getCodIntroCartera().intValue() <= 0) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                    "No se informado el dto de entrada - dao: " + getDao().getClass().getName());
        }

    }

    @Transactional(rollbackFor = BusinessInternalException.class)
    public List<IntroCarteraCODTO> obtenerCodIncidencias(IntroCarteraCODTO dto) throws BusinessException {
        if (dto != null && dto.getFactura() != null && dto.getFactura().getId() != null) {
            try {
                return getDao().obtenerCodIncidencias(dto);
            } catch (GossanMapperException e) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
            } catch (SQLException e) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
            }
        } else {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), "Faltan parametros para realizar la consulta.");
        }

    }

    @Transactional(rollbackFor = BusinessInternalException.class)
    public List<IntroCarteraCODTO> obtenerDatosPago(IntroCarteraCODTO dto) throws BusinessException {
        List<IntroCarteraCODTO> list = null;

        if (dto == null || dto.getFactura() == null || dto.getFactura().getId() == null) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), "El código de factura es obligatorio.");
        } else {
            try {
                IntroCarteraCODTO intro = new IntroCarteraCODTO() {
                    private static final long serialVersionUID = -2701584279550937147L;

                    @SuppressWarnings("unused")
                    public List<DomainDTO> getListadoDominio() {
                        return contextApp.getUser().getDominios();
                    }
                };

                try {
                    BeanUtils.copyProperties(intro, dto);
                } catch (Exception e) {
                    logger.error(e.getMessage(), e);
                }
                list = getDao().obtenerDatosPago(intro);
            } catch (GossanMapperException e) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
            } catch (SQLException e) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
            }
        }

        return list;
    }

    @Transactional(rollbackFor = BusinessInternalException.class)
    public List<IntroCarteraCODTO> obtenerDatosDesaplicarPago(IntroCarteraCODTO dto) throws BusinessException {
        List<IntroCarteraCODTO> list = null;

        if (dto == null || dto.getFactura() == null || dto.getFactura().getId() == null) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), "El código de factura es obligatorio.");
        } else {
            try {
                list = getDao().obtenerDatosDesaplicarPago(dto);
            } catch (GossanMapperException e) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
            } catch (SQLException e) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
            }
        }

        return list;
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void updateIncidencia(IntroCarteraCODTO dto) throws BusinessException {
        if (dto == null || dto.getCodIntroCartera() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan Parámetros");
        }
        try {
            getDao().updateIncidencia(dto);
        } catch (SQLException e) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), e);
        } catch (GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), e);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void actualizarCaja(IntroCarteraCODTO dto) throws BusinessException {
        if (dto == null || dto.getCodIntroCartera() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan Parámetros");
        }
        try {
            getDao().actualizarCaja(dto);
        } catch (SQLException e) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), e);
        } catch (GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), e);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public Long obtenerIndDesaplicado(IntroCarteraCODTO dto) throws BusinessException {
        Long cod = null;
        if (dto == null || dto.getCodIntroCartera() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan Parámetros");
        }
        try {
            cod = getDao().obtenerIndDesaplicado(dto);
        } catch (SQLException e) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), e);
        } catch (GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), e);
        }
        return cod;
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void updateIntroCarteraDesplicar(IntroCarteraCODTO dto) throws BusinessException {
        if (dto == null || dto.getCodIntroCartera() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan Parámetros");
        }
        try {
            getDao().updateIntroCarteraDesplicar(dto);
        } catch (SQLException e) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), e);
        } catch (GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), e);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public List<Double> obtenerImporteIncidencia(IntroCarteraCODTO dto) throws BusinessException {
        if (dto == null || dto.getCodIncidencia() == null) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), "Faltan parámetros");
        }
        try {
            return getDao().obtenerImporteIncidencia(dto);
        } catch (Exception be) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), be);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void updateCambioFactura(IntroCarteraCODTO dto) throws BusinessException {
        if (dto == null || dto.getFactura() == null || dto.getFactura().getId() == null || StringUtils.isBlank(dto.getFactura().getNumFactura())) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), "Faltan parámetros");
        }
        try {
            getDao().updateCambioFactura(dto);
        } catch (Exception be) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), be);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void updateRefinanciacion(IntroCarteraCODTO dto) throws BusinessException {
        if (dto == null || dto.getCodIntroCartera() == null || dto.getIndRefinanciacion() == null) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), "Faltan parámetros");
        }
        try {
            getDao().updateRefinanciacion(dto);
        } catch (Exception be) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), be);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void addCargo(IntroCarteraCODTO dto) throws BusinessException {
        if (dto == null || dto.getCodIntroCartera() == null || dto.getImpImporte() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan Parámetros");
        }
        try {
            getDao().addCargo(dto);
        } catch (SQLException e) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), e);
        } catch (GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), e);
        }
    }

    // actualiza el campo observaciones
    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void fixTxtObsDesaplicado(IntroCarteraCODTO dto) throws BusinessException {
        if (dto == null || dto.getCodIntroCartera() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan Parámetros");
        }
        try {
            getDao().fixTxtObsDesaplicado(dto);
        } catch (SQLException e) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), e);
        } catch (GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), e);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public Long totalMovimientos() throws BusinessException {
        try {
            return getDao().totalMovimientos();
        } catch (SQLException e) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), e);
        } catch (GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), e);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public List<IntroCarteraCODTO> findPagoRemesa(IntroCarteraCODTO dto) throws BusinessException {

        if (dto == null || dto.getCodIntroCartera() == null) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), "Faltan Parámetros");
        }
        try {
            return getDao().findPagoRemesa(dto);
        } catch (SQLException e) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), e);
        } catch (GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), e);
        }
    }

}