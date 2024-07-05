package es.gossan.be.app.co.cajas.business;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.co.cajas.mapper.ArqueosCOMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.common.dto.app.co.cajas.ArqueosCODTO;

@Component("arqueosCOBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class ArqueosCOBusiness extends AdapterBasicBusiness<ArqueosCODTO, ArqueosCOMapper> implements IArqueosCOBusiness {
    /**
     * serial uid
     */
    private static final long serialVersionUID = 5695417577274722621L;

    @Override
    @Autowired(required = true)
    public void setDao(ArqueosCOMapper arqueosCODAO) {
        super.setDao(arqueosCODAO);
    }

    @Override
    public void init() {
    }

    public List<ArqueosCODTO> obtenerMonedasArqueo() throws BusinessException {
        try {
            return getDao().obtenerMonedasArqueo();
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }
}