package es.gossan.be.app.ge.direccion.business;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.ge.direccion.mapper.CodigoPostalGEMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.common.dto.app.ge.direccion.CodigoPostalGEDTO;
import es.gossan.common.dto.app.ge.direccion.LocalidadGEDTO;
import es.gossan.common.lang.FinalKeyPropertiesEnum;

@Component("codigoPostalGEBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class CodigoPostalGEBusiness extends AdapterBasicBusiness<CodigoPostalGEDTO, CodigoPostalGEMapper> implements ICodigoPostalGEBusiness {

    /**
     * 
     */
    private static final long serialVersionUID = 1027306240093385186L;
    // private static final Logger logger = Logger.getLogger(CodigoPostalGEBusiness.class);

    @Autowired
    private ILocalidadGEBusiness localidadGEBusiness;

    @Override
    @Autowired(required = true)
    public void setDao(CodigoPostalGEMapper codigoPostalGEDAO) {
        super.setDao(codigoPostalGEDAO);
    }

    @Override
    public void init() {

    }

    @Override
    protected void beforeCreate(CodigoPostalGEDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);

        validate(dto);
    }

    @Override
    protected void beforeModify(CodigoPostalGEDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeModify(dto);

        validate(dto);
    }

    private void validate(CodigoPostalGEDTO dto) throws RuleException, BusinessException, ApiException {
        if (StringUtils.isBlank(dto.getCodPostal())) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CODIGO_POSTAL_VAL_COD_POSTAL));
        }

        if (dto.getLocalidadGEDTO() == null || dto.getLocalidadGEDTO().getId() == null || dto.getLocalidadGEDTO().getId() <= 0) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CODIGO_POSTAL_VAL_LOCALIDAD));
        }

        LocalidadGEDTO localidad = localidadGEBusiness.findById(dto.getLocalidadGEDTO());
        if (localidad == null) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_TOWN_VAL_NOT_EXISTS));
        }
    }
}
