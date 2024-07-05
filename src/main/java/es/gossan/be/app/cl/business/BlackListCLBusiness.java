package es.gossan.be.app.cl.business;

import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.cl.mapper.BlackListCLMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.common.dto.app.cc.callcenter.BlackListCLDTO;
import es.gossan.common.lang.FinalKeyPropertiesEnum;

@Component("blackListCLBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class BlackListCLBusiness extends AdapterBasicBusiness<BlackListCLDTO, BlackListCLMapper> implements IBlackListCLBusiness {
    /**
     * 
     */
    private static final long serialVersionUID = -8127905305134378509L;

    @Override
    @Autowired(required = true)
    public void setDao(BlackListCLMapper blackListCLDAO) {
        super.setDao(blackListCLDAO);
    }

    @Override
    public void init() {
    }

    private boolean identificacionFiscalUnica(BlackListCLDTO dto) throws BusinessException {
        try {
            return !getDao().identificacionFiscalUnica(dto).isEmpty();
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    private void validatedBefore(BlackListCLDTO dto) throws RuleException, BusinessException {
        if (StringUtils.isBlank(dto.getTxtNombre())) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_BLACK_LIST_OBLIGATORIO_NOMBRE));
        }

        if (StringUtils.isBlank(dto.getTxtIdentificadorFiscal())) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_BLACK_LIST_OBLIGATORIO_IDENTIFICACION_FISCAL));
        }

        dto.setTxtIdentificadorFiscal(StringUtils.trim(dto.getTxtIdentificadorFiscal()));

        if (identificacionFiscalUnica(dto)) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_BLACK_LIST_IDENTIFICACION_FISCAL_DUPLICADA));
        }
    }

    protected void beforeCreate(BlackListCLDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);

        validatedBefore(dto);
    };

    @Override
    protected void beforeModify(BlackListCLDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeModify(dto);

        validatedBefore(dto);
    }

    public List<BlackListCLDTO> findOR(BlackListCLDTO dto) throws BusinessException {
        if (dto == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan datos");
        }
        try {
            return getDao().findOR(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }
}