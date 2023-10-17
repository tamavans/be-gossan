package es.gossan.be.app.cc.almacen.business;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.cc.almacen.mapper.IVCATArticulosCCMapper;
import es.gossan.be.core.AdapterBasicBusiness;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessErrorCode;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.BusinessInternalException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.error.management.ClassIdEnum;
import es.gossan.be.error.management.ErrorManagement;
import es.gossan.be.error.management.GenericErrorEnum;
import es.gossan.common.dto.app.cc.almacen.IVCATArticulosCCDTO;
import es.gossan.common.lang.FinalKeyPropertiesEnum;

@Component("ivCATArticulosCCBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class IVCATArticulosCCBusiness extends AdapterBasicBusiness<IVCATArticulosCCDTO, IVCATArticulosCCMapper> implements IIVCATArticulosCCBusiness {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -6996513674855617247L;

    private static final String NAME = "name";

    @Override
    public void init() {
    }

    @Override
    @Autowired(required = true)
    public void setDao(IVCATArticulosCCMapper ivCATArticulosCCDAO) {
        super.setDao(ivCATArticulosCCDAO);
    }

    @Override
    protected void beforeCreate(IVCATArticulosCCDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);
        validar(dto);
    }

    @Override
    protected void beforeModify(IVCATArticulosCCDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeModify(dto);
        validar(dto);
    }

    private void validar(IVCATArticulosCCDTO dto) throws ApiException, RuleException, BusinessException {
        if (StringUtils.isBlank(dto.getName())) {
            throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), NAME),
                    String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
        }

        Long count = null;
        try {
            count = getDao().exists(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }

        if (count != null && count.longValue() > 0) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_CAT_ARTICULO_NAME_EXISTS));
        }
    }

    @Override
    protected void beforeDelete(IVCATArticulosCCDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeDelete(dto);

        Long count = null;
        try {
            count = getDao().isUsed(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
        if (count != null && count.longValue() > 0) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_CAT_ARTICULO_DEL_IN_USE));
        }
    }
}
