package es.gossan.be.app.co.cobros.business;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.co.cobros.mapper.DatosGeneralesCOMapper;
import es.gossan.be.core.AdapterBasicBusiness;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessErrorCode;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.BusinessInternalException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.common.dto.app.co.cobros.DatosGeneralesCODTO;

@Component("datosGeneralesCOBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class DatosGeneralesCOBusiness extends AdapterBasicBusiness<DatosGeneralesCODTO, DatosGeneralesCOMapper> implements IDatosGeneralesCOBusiness {

    private static final long serialVersionUID = 1041122238479333431L;

    @Override
    public void init() {
    }

    @Override
    @Autowired(required = true)
    public void setDao(DatosGeneralesCOMapper datosGeneralesCODAO) {
        super.setDao(datosGeneralesCODAO);
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public DatosGeneralesCODTO obtenerDatos() throws BusinessException, ApiException {
        try {
            List<DatosGeneralesCODTO> l = this.find(null);
            if (l != null && !l.isEmpty()) {
                return l.get(0);
            }
        } catch (RuleException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
        return null;
    }

}