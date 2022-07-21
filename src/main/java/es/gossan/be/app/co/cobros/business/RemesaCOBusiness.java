package es.gossan.be.app.co.cobros.business;

import java.util.Date;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.co.cobros.mapper.RemesaCOMapper;
import es.gossan.be.config.ContextApp;
import es.gossan.be.core.AdapterBasicBusiness;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessErrorCode;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.BusinessInternalException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.common.dto.app.co.cobros.RemesaCODTO;

@Component("remesaCOBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class RemesaCOBusiness extends AdapterBasicBusiness<RemesaCODTO, RemesaCOMapper> implements IRemesaCOBusiness {

    /**
     * 
     */
    private static final long serialVersionUID = 619343849775829162L;

    @Autowired
    private ContextApp contextApp;

    @Override
    @Autowired(required = true)
    public void setDao(RemesaCOMapper remesaCODAO) {
        super.setDao(remesaCODAO);
    }

    @Override
    public void init() {
    }

    @Override
    protected void beforeCreate(RemesaCODTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);
        dto.setFecRemesa(new Date());
        dto.setFecSistema(new Date());
        if (StringUtils.isBlank(dto.getUsuario()))
            dto.setUsuario(contextApp.getUser().getUsername());
    }

    @Override
    public void updateRemesaTratada(RemesaCODTO remesa) throws BusinessException {
        try {
            getDao().updateRemesaTratada(remesa);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }

    }
}