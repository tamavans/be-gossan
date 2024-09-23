package es.gossan.be.app.pr.business;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.pr.mapper.FelixPRMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.common.dto.app.pr.FelixPRDTO;
import es.gossan.common.lang.FinalKeyPropertiesEnum;

@Component("felixPRBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class FelixPRBusiness extends AdapterBasicBusiness<FelixPRDTO, FelixPRMapper> implements IFelixPRBusiness {

    /**
     * 
     */
    private static final long serialVersionUID = 7614313532415455276L;
    // private static final Logger logger = LoggerFactory.getLogger(FelixPRBusiness.class);

    @Override
    @Autowired(required = true)
    public void setDao(FelixPRMapper felixPRDAO) {
        super.setDao(felixPRDAO);
    }

    @Override
    public void init() {
    }

    @Override
    protected void beforeCreate(FelixPRDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);

        validate(dto);
    }

    @Override
    protected void beforeModify(FelixPRDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeModify(dto);

        validate(dto);
    }

    private void validate(FelixPRDTO dto) throws RuleException, BusinessException {
        if (StringUtils.isBlank(dto.getName())) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_FELIX_VAL_NOMBRE));
        }

        if (StringUtils.isBlank(dto.getUrl())) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_FELIX_VAL_URL));
        }

        if (StringUtils.isBlank(dto.getName())) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_FELIX_VAL_TOKEN));
        }
    }
}
