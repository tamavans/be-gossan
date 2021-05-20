package es.gossan.be.app.ra.llamadas.business;

import java.util.Date;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.ra.llamadas.mapper.LlamadaCableMovilRAMapper;
import es.gossan.be.core.AdapterBasicBusiness;
import es.gossan.be.core.exceptions.BusinessErrorCode;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.BusinessInternalException;
import es.gossan.common.dto.app.ra.llamadas.LlamadaCableMovilRADTO;

@Component("llamadaCableMovilRABusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class LlamadaCableMovilRABusiness extends AdapterBasicBusiness<LlamadaCableMovilRADTO, LlamadaCableMovilRAMapper>
        implements ILlamadaCableMovilRABusiness {
    /**
     * serial uid
     */
    private static final long serialVersionUID = -3661387950665208315L;

    @Override
    @Autowired(required = true)
    public void setDao(LlamadaCableMovilRAMapper llamadaCableMovilRADAO) {
        super.setDao(llamadaCableMovilRADAO);
    }

    @Override
    public void init() {
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public Date findIniLlamada(LlamadaCableMovilRADTO dto) throws BusinessException {
        if (dto == null || StringUtils.isBlank(dto.getNumLlamante())) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parametros");
        }
        try {
            return getDao().findIniLlamada(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
    }

}