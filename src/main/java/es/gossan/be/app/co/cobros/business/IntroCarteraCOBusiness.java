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
import es.gossan.be.error.management.ClassIdEnum;
import es.gossan.be.error.management.GenericErrorEnum;
import es.gossan.common.dto.app.co.cobros.IntroCarteraCODTO;
import es.gossan.common.dto.security.DomainDTO;

@Component("introCarteraCOBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class IntroCarteraCOBusiness extends AdapterBasicBusiness<IntroCarteraCODTO, IntroCarteraCOMapper> implements IIntroCarteraCOBusiness {

    private static final long serialVersionUID = -2998582327430272502L;
    private static final Logger logger = Logger.getLogger(IntroCarteraCOBusiness.class);

    private static final String COD_INTRO_CARTERA = "codIntroCartera";
    private static final String COD_INCIDENCIA = "codIncidencia";
    private static final String IMP_IMPORTE = "impImporte";
    private static final String IND_REFINANCIACION = "indRefinanciacion";
    private static final String FACTURA = "factura";
    private static final String FACTURA_ID = "factura.id";
    private static final String FACTURA_NUM_FACTURA = "factura.numFactura";

    @Autowired
    private ContextApp contextApp;

    @Override
    @Autowired(required = true)
    public void setDao(IntroCarteraCOMapper introCarteraCODAO) {
        super.setDao(introCarteraCODAO);
    }

    @Override
    public void init() {
        // No hacemos hada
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
    protected void beforeFindById(IntroCarteraCODTO dto) throws RuleException, BusinessException, ApiException {

        if (dto == null)
            throw new ApiException(ClassIdEnum.CLASS_0015, GenericErrorEnum.ERROR_0001);

        if (dto.getCodIntroCartera() == null)
            throw new ApiException(ClassIdEnum.CLASS_0015, GenericErrorEnum.ERROR_0002, COD_INTRO_CARTERA);
    }

    @Override
    protected void beforeDelete(IntroCarteraCODTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeDelete(dto);

        if (dto.getCodIntroCartera() == null)
            throw new ApiException(ClassIdEnum.CLASS_0015, GenericErrorEnum.ERROR_0002, COD_INTRO_CARTERA);

        if (dto.getFactura() == null)
            throw new ApiException(ClassIdEnum.CLASS_0015, GenericErrorEnum.ERROR_0002, FACTURA);

        if (dto.getFactura().getId() == null)
            throw new ApiException(ClassIdEnum.CLASS_0015, GenericErrorEnum.ERROR_0002, FACTURA_ID);
    }

    @Override
    protected void beforeModify(IntroCarteraCODTO dto) throws RuleException, BusinessException, ApiException {

        if (dto == null)
            throw new ApiException(ClassIdEnum.CLASS_0015, GenericErrorEnum.ERROR_0001);

        if (dto.getCodIntroCartera() == null)
            throw new ApiException(ClassIdEnum.CLASS_0015, GenericErrorEnum.ERROR_0002, COD_INTRO_CARTERA);
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public List<IntroCarteraCODTO> obtenerCodIncidencias(IntroCarteraCODTO dto) throws BusinessException, ApiException {

        if (dto == null)
            throw new ApiException(ClassIdEnum.CLASS_0015, GenericErrorEnum.ERROR_0001);

        if (dto.getFactura() == null)
            throw new ApiException(ClassIdEnum.CLASS_0015, GenericErrorEnum.ERROR_0002, FACTURA);

        if (dto.getFactura().getId() == null)
            throw new ApiException(ClassIdEnum.CLASS_0015, GenericErrorEnum.ERROR_0002, FACTURA_ID);

        try {
            return getDao().obtenerCodIncidencias(dto);
        } catch (SQLException | GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT, e);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public List<IntroCarteraCODTO> obtenerDatosPago(IntroCarteraCODTO dto) throws BusinessException, ApiException {

        if (dto == null)
            throw new ApiException(ClassIdEnum.CLASS_0015, GenericErrorEnum.ERROR_0001);

        if (dto.getFactura() == null)
            throw new ApiException(ClassIdEnum.CLASS_0015, GenericErrorEnum.ERROR_0002, FACTURA);

        if (dto.getFactura().getId() == null)
            throw new ApiException(ClassIdEnum.CLASS_0015, GenericErrorEnum.ERROR_0002, FACTURA_ID);

        List<IntroCarteraCODTO> list = null;

        try {
            IntroCarteraCODTO intro = new IntroCarteraCODTO() {
                private static final long serialVersionUID = -2701584279550937147L;

                @SuppressWarnings("unused")
                public List<DomainDTO> getListadoDominio() {
                    return contextApp.getUser().getDominios();
                }
            };

            copiarPropiedades(dto, intro);
            list = getDao().obtenerDatosPago(intro);
        } catch (SQLException | GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT, e);
        }

        return list;
    }

    private void copiarPropiedades(IntroCarteraCODTO dto, IntroCarteraCODTO intro) {
        try {
            BeanUtils.copyProperties(intro, dto);
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public List<IntroCarteraCODTO> obtenerDatosDesaplicarPago(IntroCarteraCODTO dto) throws BusinessException, ApiException {

        if (dto == null)
            throw new ApiException(ClassIdEnum.CLASS_0015, GenericErrorEnum.ERROR_0001);

        if (dto.getFactura() == null)
            throw new ApiException(ClassIdEnum.CLASS_0015, GenericErrorEnum.ERROR_0002, FACTURA);

        if (dto.getFactura().getId() == null)
            throw new ApiException(ClassIdEnum.CLASS_0015, GenericErrorEnum.ERROR_0002, FACTURA_ID);

        List<IntroCarteraCODTO> list = null;

        try {
            list = getDao().obtenerDatosDesaplicarPago(dto);
        } catch (SQLException | GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT, e);
        }

        return list;
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void updateIncidencia(IntroCarteraCODTO dto) throws BusinessException, ApiException {

        if (dto == null)
            throw new ApiException(ClassIdEnum.CLASS_0015, GenericErrorEnum.ERROR_0001);

        if (dto.getCodIntroCartera() == null)
            throw new ApiException(ClassIdEnum.CLASS_0015, GenericErrorEnum.ERROR_0002, COD_INTRO_CARTERA);

        try {
            getDao().updateIncidencia(dto);
        } catch (SQLException | GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT, e);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void actualizarCaja(IntroCarteraCODTO dto) throws BusinessException, ApiException {

        if (dto == null)
            throw new ApiException(ClassIdEnum.CLASS_0015, GenericErrorEnum.ERROR_0001);

        if (dto.getCodIntroCartera() == null)
            throw new ApiException(ClassIdEnum.CLASS_0015, GenericErrorEnum.ERROR_0002, COD_INTRO_CARTERA);

        try {
            getDao().actualizarCaja(dto);
        } catch (SQLException | GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT, e);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public Long obtenerIndDesaplicado(IntroCarteraCODTO dto) throws BusinessException, ApiException {
        Long cod = null;

        if (dto == null)
            throw new ApiException(ClassIdEnum.CLASS_0015, GenericErrorEnum.ERROR_0001);

        if (dto.getCodIntroCartera() == null)
            throw new ApiException(ClassIdEnum.CLASS_0015, GenericErrorEnum.ERROR_0002, COD_INTRO_CARTERA);

        try {
            cod = getDao().obtenerIndDesaplicado(dto);
        } catch (SQLException | GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT, e);
        }
        return cod;
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void updateIntroCarteraDesplicar(IntroCarteraCODTO dto) throws BusinessException, ApiException {

        if (dto == null)
            throw new ApiException(ClassIdEnum.CLASS_0015, GenericErrorEnum.ERROR_0001);

        if (dto.getCodIntroCartera() == null)
            throw new ApiException(ClassIdEnum.CLASS_0015, GenericErrorEnum.ERROR_0002, COD_INTRO_CARTERA);

        try {
            getDao().updateIntroCarteraDesplicar(dto);
        } catch (SQLException | GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT, e);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public List<Double> obtenerImporteIncidencia(IntroCarteraCODTO dto) throws BusinessException, ApiException {

        if (dto == null)
            throw new ApiException(ClassIdEnum.CLASS_0015, GenericErrorEnum.ERROR_0001);

        if (dto.getCodIncidencia() == null)
            throw new ApiException(ClassIdEnum.CLASS_0015, GenericErrorEnum.ERROR_0002, COD_INCIDENCIA);

        try {
            return getDao().obtenerImporteIncidencia(dto);
        } catch (Exception be) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, be);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void updateCambioFactura(IntroCarteraCODTO dto) throws BusinessException, ApiException {

        if (dto == null)
            throw new ApiException(ClassIdEnum.CLASS_0015, GenericErrorEnum.ERROR_0001);

        if (dto.getFactura() == null)
            throw new ApiException(ClassIdEnum.CLASS_0015, GenericErrorEnum.ERROR_0002, FACTURA);

        if (dto.getFactura().getId() == null)
            throw new ApiException(ClassIdEnum.CLASS_0015, GenericErrorEnum.ERROR_0002, FACTURA_ID);

        if (StringUtils.isBlank(dto.getFactura().getNumFactura()))
            throw new ApiException(ClassIdEnum.CLASS_0015, GenericErrorEnum.ERROR_0002, FACTURA_NUM_FACTURA);

        try {
            getDao().updateCambioFactura(dto);
        } catch (Exception be) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, be);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void updateRefinanciacion(IntroCarteraCODTO dto) throws BusinessException, ApiException {

        if (dto == null)
            throw new ApiException(ClassIdEnum.CLASS_0015, GenericErrorEnum.ERROR_0001);

        if (dto.getCodIntroCartera() == null)
            throw new ApiException(ClassIdEnum.CLASS_0015, GenericErrorEnum.ERROR_0002, COD_INTRO_CARTERA);

        if (dto.getIndRefinanciacion() == null)
            throw new ApiException(ClassIdEnum.CLASS_0015, GenericErrorEnum.ERROR_0002, IND_REFINANCIACION);

        try {
            getDao().updateRefinanciacion(dto);
        } catch (Exception be) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, be);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void addCargo(IntroCarteraCODTO dto) throws BusinessException, ApiException {

        if (dto == null)
            throw new ApiException(ClassIdEnum.CLASS_0015, GenericErrorEnum.ERROR_0001);

        if (dto.getCodIntroCartera() == null)
            throw new ApiException(ClassIdEnum.CLASS_0015, GenericErrorEnum.ERROR_0002, COD_INTRO_CARTERA);

        if (dto.getImpImporte() == null)
            throw new ApiException(ClassIdEnum.CLASS_0015, GenericErrorEnum.ERROR_0002, IMP_IMPORTE);

        try {
            getDao().addCargo(dto);
        } catch (SQLException | GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT, e);
        }
    }

    // actualiza el campo observaciones
    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void fixTxtObsDesaplicado(IntroCarteraCODTO dto) throws BusinessException, ApiException {

        if (dto == null)
            throw new ApiException(ClassIdEnum.CLASS_0015, GenericErrorEnum.ERROR_0001);

        if (dto.getCodIntroCartera() == null)
            throw new ApiException(ClassIdEnum.CLASS_0015, GenericErrorEnum.ERROR_0002, COD_INTRO_CARTERA);

        try {
            getDao().fixTxtObsDesaplicado(dto);
        } catch (SQLException | GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT, e);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public Long totalMovimientos() throws BusinessException {
        try {
            return getDao().totalMovimientos();
        } catch (SQLException | GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT, e);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public List<IntroCarteraCODTO> findPagoRemesa(IntroCarteraCODTO dto) throws BusinessException, ApiException {

        if (dto == null)
            throw new ApiException(ClassIdEnum.CLASS_0015, GenericErrorEnum.ERROR_0001);

        if (dto.getCodIntroCartera() == null)
            throw new ApiException(ClassIdEnum.CLASS_0015, GenericErrorEnum.ERROR_0002, COD_INTRO_CARTERA);

        try {
            return getDao().findPagoRemesa(dto);
        } catch (SQLException | GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT, e);
        }
    }
}