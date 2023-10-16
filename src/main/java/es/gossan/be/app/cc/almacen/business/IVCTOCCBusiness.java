package es.gossan.be.app.cc.almacen.business;

import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.cc.almacen.mapper.IVCTOCCMapper;
import es.gossan.be.app.ge.direccion.business.IDireccionCCBusiness;
import es.gossan.be.core.AdapterBasicBusiness;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessErrorCode;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.BusinessInternalException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.error.management.ClassIdEnum;
import es.gossan.be.error.management.ErrorManagement;
import es.gossan.be.error.management.GenericErrorEnum;
import es.gossan.common.dto.app.cc.abonados.AbonadosCCDTO;
import es.gossan.common.dto.app.cc.almacen.IVCTOAbonadoCCDTO;
import es.gossan.common.dto.app.cc.almacen.IVCTOCCDTO;
import es.gossan.common.dto.app.cc.almacen.IVCTOModeloCCDTO;
import es.gossan.common.lang.FinalKeyPropertiesEnum;

@Component("ivCTOCCBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class IVCTOCCBusiness extends AdapterBasicBusiness<IVCTOCCDTO, IVCTOCCMapper> implements IIVCTOCCBusiness {

    /**
     * 
     */
    private static final long serialVersionUID = -812209852096755955L;

    private static final String TXT_REFERENCIA = "txtReferencia";
    private static final String MODELO = "modelo";
    private static final String MODELO_ID = "modelo.id";
    private static final String DIRECCION = "direccion";
    private static final String DIRECCION_LOCALIDAD = "direccion.localidad";
    private static final String DIRECCION_LOCALIDAD_ID = "direccion.localidad.id";
    private static final String TIPO_INSTALACION = "tipoInstalacion";
    private static final String TIPO_INSTALACION_ID = "tipoInstalacion.id";
    private static final String TXT_FIBRA = "txtFibra";

    private static final Logger logger = Logger.getLogger(IVCTOCCBusiness.class);

    @Autowired
    private IDireccionCCBusiness direccionCCBusiness;
    @Autowired
    private IIVCTOModeloCCBusiness ivCTOModeloCCBusiness;
    @Autowired
    private IIVCTOAbonadoCCBusiness ivCTOAbonadoCCBusiness;

    @Override
    @Autowired(required = true)
    public void setDao(IVCTOCCMapper ivCTOCCDAO) {
        super.setDao(ivCTOCCDAO);
    }

    @Override
    public void init() {
    }

    @Override
    protected void beforeCreate(IVCTOCCDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);
        validar(dto);

        direccionCCBusiness.create(dto.getDireccion());
    }

    @Override
    protected void afterCreate(IVCTOCCDTO dto, IVCTOCCDTO created) throws RuleException, BusinessException, ApiException {
        super.afterCreate(dto, created);

        IVCTOModeloCCDTO modelo = ivCTOModeloCCBusiness.findById(dto.getModelo());
        if (modelo == null) {
            throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0004.getDescription(), MODELO),
                    String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0004.getCode()));
        }
        IVCTOAbonadoCCDTO ctoAbonado = null;
        for (int i = 1; i <= modelo.getNumPuertos(); i++) {
            ctoAbonado = new IVCTOAbonadoCCDTO();
            ctoAbonado.setCto(created);
            ctoAbonado.setPuerto(i);
            ctoAbonado.setAbonado(new AbonadosCCDTO());
            ivCTOAbonadoCCBusiness.create(ctoAbonado);
        }
        ctoAbonado = null;
    }

    @Override
    protected void beforeModify(IVCTOCCDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeModify(dto);
        validar(dto);
        direccionCCBusiness.modify(dto.getDireccion());
    }

    @Override
    protected void beforeDelete(IVCTOCCDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeDelete(dto);
        try {
            if (getDao().enUso(dto) > 0)
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_CTO_EN_USO));
        } catch (RuleException re) {
            throw re;
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }

        ivCTOAbonadoCCBusiness.delete(new IVCTOAbonadoCCDTO(dto));
    }

    @Override
    public Integer equiposDisponibles() throws BusinessException {
        try {
            return getDao().equiposDisponibles();
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    private void validar(IVCTOCCDTO dto) throws RuleException, ApiException {
        if (StringUtils.isBlank(dto.getTxtReferencia())) {
            throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), TXT_REFERENCIA),
                    String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
        }
        if (dto.getModelo() == null) {
            throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), MODELO),
                    String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
        }
        if (dto.getModelo().getId() == null) {
            throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), MODELO_ID),
                    String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
        }
        if (dto.getDireccion() == null) {
            throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), DIRECCION),
                    String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
        }
        if (dto.getDireccion().getLocalidad() == null) {
            throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), DIRECCION_LOCALIDAD),
                    String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
        }
        if (dto.getDireccion().getLocalidad().getId() == null) {
            throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), DIRECCION_LOCALIDAD_ID),
                    String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
        }
        if (dto.getTipoInstalacion() == null) {
            throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), TIPO_INSTALACION),
                    String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
        }
        if (dto.getTipoInstalacion().getId() == null) {
            throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), TIPO_INSTALACION_ID),
                    String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
        }
        if (StringUtils.isBlank(dto.getTxtFibra())) {
            throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), TXT_FIBRA),
                    String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
        }

        try {
            if (getDao().consultaReferencia(dto) > 0) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_CTO_MODELO_REQ_REFERENCIA_UNICA));
            }
        } catch (RuleException re) {
            throw re;
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_CTO_MODELO_REQ_REFERENCIA_UNICA), ex);
        }
    }

    @Override
    public List<IVCTOCCDTO> findAvailable(IVCTOCCDTO dto) throws BusinessException {
        try {
            return getDao().findAvailable(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
    }

}