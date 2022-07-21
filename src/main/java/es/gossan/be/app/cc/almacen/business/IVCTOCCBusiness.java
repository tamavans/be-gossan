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
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_CTO_MODELO_REQ_MODELO));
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

    private void validar(IVCTOCCDTO dto) throws RuleException {
        if (StringUtils.isBlank(dto.getTxtReferencia())) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_CTO_MODELO_REQ_REFERENCIA));
        }
        if (dto.getModelo() == null || dto.getModelo().getId() == null) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_CTO_MODELO_REQ_MODELO));
        }
        if (dto.getDireccion() == null || dto.getDireccion().getLocalidad() == null || dto.getDireccion().getLocalidad().getId() == null) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_CTO_MODELO_REQ_DIRECCION));
        }
        if (dto.getTipoInstalacion() == null || dto.getTipoInstalacion().getId() == null) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_CTO_MODELO_REQ_TIPO));
        }
        if (StringUtils.isBlank(dto.getTxtFibra())) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_CTO_MODELO_REQ_FIBRA));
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

    public List<IVCTOCCDTO> findAvailable(IVCTOCCDTO dto) throws BusinessException {
        try {
            return getDao().findAvailable(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
    }

}