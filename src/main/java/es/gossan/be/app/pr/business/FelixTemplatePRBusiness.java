package es.gossan.be.app.pr.business;

import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.pr.mapper.FelixTemplatePRMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.common.dto.app.pr.FelixTemplatePRDTO;

@Component("felixTemplatePRBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class FelixTemplatePRBusiness extends AdapterBasicBusiness<FelixTemplatePRDTO, FelixTemplatePRMapper> implements IFelixTemplatePRBusiness {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 6758421450468727469L;

    @Override
    public void init() {
    }

    @Override
    protected void beforeCreate(FelixTemplatePRDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);
        validar(dto);
    }

    @Override
    protected void beforeModify(FelixTemplatePRDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeModify(dto);
        validar(dto);
    }

    @Override
    public void saveAll(List<FelixTemplatePRDTO> list) throws BusinessException, RuleException {
        // validamos
        if (list != null) {
            for (FelixTemplatePRDTO d : list) {
                validar(d);
            }
        }

        // borramos
        try {
            getDao().deleteAll(null);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e.getMessage());
        }

        // creamos
        if (list != null) {
            for (FelixTemplatePRDTO d : list) {
                try {
                    doCreate(d);
                } catch (BusinessInternalException e) {
                    throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e.getMessage());
                }
            }
        }
    }

    private void validar(FelixTemplatePRDTO dto) throws RuleException {
        if (dto.getId() == null) {
            throw new RuleException("Es obligatorio informar el código de la plantilla");
        }
        if (StringUtils.isBlank(dto.getFelixName())) {
            throw new RuleException("Es obligatorio informar el nombre de la plantilla en felix");
        }
    }
}
