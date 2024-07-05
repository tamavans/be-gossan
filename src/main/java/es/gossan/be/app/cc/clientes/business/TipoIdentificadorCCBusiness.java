package es.gossan.be.app.cc.clientes.business;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.cc.clientes.mapper.TipoIdentificadorCCMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.common.dto.app.cc.clientes.TipoIdentificadorCCDTO;

@Component("tipoIdentificadorCCBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class TipoIdentificadorCCBusiness extends AdapterBasicBusiness<TipoIdentificadorCCDTO, TipoIdentificadorCCMapper>
        implements ITipoIdentificadorCCBusiness {

    /**
     * 
     */
    private static final long serialVersionUID = -6782199784980552796L;

    @Override
    public void init() {
    }

    @Override
    @Autowired(required = true)
    public void setDao(TipoIdentificadorCCMapper tipoIdentificadorCCDAO) {
        super.setDao(tipoIdentificadorCCDAO);
    }

    @Override
    protected void beforeCreate(TipoIdentificadorCCDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);
        throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "No se a implementado esta funcionalidad");
    }

    @Override
    protected void beforeDelete(TipoIdentificadorCCDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeDelete(dto);
        throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "No se a implementado esta funcionalidad");
    }

    @Override
    protected void beforeModify(TipoIdentificadorCCDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeModify(dto);
        throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "No se a implementado esta funcionalidad");
    }

}