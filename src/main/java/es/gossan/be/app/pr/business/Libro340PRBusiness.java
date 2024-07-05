package es.gossan.be.app.pr.business;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.pr.mapper.Libro340PRMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.common.dto.app.pr.aeat.Libro340PRDTO;

@Component("libro340PRBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class Libro340PRBusiness extends AdapterBasicBusiness<Libro340PRDTO, Libro340PRMapper> implements ILibro340PRBusiness {

    /**
     * 
     */
    private static final long serialVersionUID = 1772641254481507376L;

    @Override
    @Autowired(required = true)
    public void setDao(Libro340PRMapper libro340PRDAO) {
        super.setDao(libro340PRDAO);
    }

    @Override
    public void init() {
    }

    @Override
    protected void beforeCreate(Libro340PRDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);
    }

    @Override
    protected void beforeModify(Libro340PRDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeModify(dto);
    }

    @Override
    public Integer consultaSecuencia(Libro340PRDTO dto) throws BusinessException {
        if (dto == null || dto.getEjercicio() == null || dto.getPeriodo() == null || dto.getEjercicio().intValue() <= 0
                || dto.getPeriodo().intValue() <= 0) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan Parametros");
        }
        try {
            return getDao().consultaSecuencia(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
    }
}