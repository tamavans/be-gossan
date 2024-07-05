package es.gossan.be.app.cc.almacen.business;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.cc.almacen.mapper.IVCTOModeloCCMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.common.dto.app.cc.almacen.IVCTOModeloCCDTO;
import es.gossan.common.lang.FinalKeyPropertiesEnum;

@Component("ivCTOModeloCCBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class IVCTOModeloCCBusiness extends AdapterBasicBusiness<IVCTOModeloCCDTO, IVCTOModeloCCMapper> implements IIVCTOModeloCCBusiness {
    /**
     * 
     */
    private static final long serialVersionUID = -6875703081940197365L;

    @Override
    @Autowired(required = true)
    public void setDao(IVCTOModeloCCMapper ivCTOModeloCCDAO) {
        super.setDao(ivCTOModeloCCDAO);
    }

    @Override
    public void init() {
    }

    @Override
    protected void beforeCreate(IVCTOModeloCCDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);
        validar(dto);
    }

    @Override
    protected void beforeModify(IVCTOModeloCCDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeModify(dto);
        validar(dto);
    }

    private void validar(IVCTOModeloCCDTO dto) throws RuleException {
        if (StringUtils.isBlank(dto.getName())) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_CTO_MODELO_REQ_NOMBRE));
        }
        if (dto.getNumPuertos() < 0) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_CTO_MODELO_REQ_PUERTO));
        }
    }
}