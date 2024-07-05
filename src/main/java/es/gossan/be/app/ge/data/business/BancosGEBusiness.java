package es.gossan.be.app.ge.data.business;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.ge.data.mapper.BancosGEMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.common.dto.app.ge.BancosGEDTO;
import es.gossan.common.lang.FinalKeyPropertiesEnum;

@Component("bancosGEBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class BancosGEBusiness extends AdapterBasicBusiness<BancosGEDTO, BancosGEMapper> implements IBancosGEBusiness {
    /**
     * serial uid
     * 
     */
    private static final long serialVersionUID = -1165281877642835358L;

    @Override
    @Autowired(required = true)
    public void setDao(BancosGEMapper bancosGEDAO) {
        super.setDao(bancosGEDAO);
    }

    @Override
    public void init() {
    }

    @Override
    protected void beforeCreate(BancosGEDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);
        validarDatosBanco(dto);
    }

    @Override
    protected void beforeModify(BancosGEDTO dto) throws RuleException, BusinessException {
        if (dto == null || StringUtils.isBlank(dto.getCodBanco())) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan datos");
        }
        validarDatosBanco(dto);
    }

    @Override
    protected void beforeFindById(BancosGEDTO dto) throws RuleException, BusinessException {
        if (dto == null || StringUtils.isBlank(dto.getCodBanco())) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan datos");
        }
    }

    @Override
    protected void beforeDelete(BancosGEDTO dto) throws RuleException, BusinessException {
        if (dto == null || StringUtils.isBlank(dto.getCodBanco())) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan datos");
        }
    }

    /**
     * @param dto
     * @throws RuleException
     */
    private void validarDatosBanco(BancosGEDTO dto) throws RuleException {
        if (StringUtils.isBlank(dto.getCodBanco()) || StringUtils.length(dto.getCodBanco()) > 10) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_BANCO_GE_VREQ_COD_BANCO));
        }

        if (StringUtils.isBlank(dto.getName()) || StringUtils.length(dto.getName()) > 100) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_BANCO_GE_VREQ_DES_BANCO));
        }

        if (StringUtils.isBlank(dto.getTxtSWIFT()) || StringUtils.length(dto.getTxtSWIFT()) > 11) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_BANCO_GE_VREQ_SWIFT));
        }
    }

}