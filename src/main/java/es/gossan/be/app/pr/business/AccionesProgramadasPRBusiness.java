package es.gossan.be.app.pr.business;

import java.util.Date;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.pr.mapper.AccionesProgramadasPRMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.common.dto.app.pr.AccionesProgramadasPRDTO;

@Component("accionesProgramadasPRBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class AccionesProgramadasPRBusiness extends AdapterBasicBusiness<AccionesProgramadasPRDTO, AccionesProgramadasPRMapper>
        implements IAccionesProgramadasPRBusiness {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -4946769645247439766L;

    @Override
    @Autowired(required = true)
    public void setDao(AccionesProgramadasPRMapper accionesProgramadasPRDAO) {
        super.setDao(accionesProgramadasPRDAO);
    }

    @Override
    public void init() {
    }

    @Override
    protected void beforeCreate(AccionesProgramadasPRDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);
        if (dto.getFecIntro() == null) {
            dto.setFecIntro(new Date());
        }
    }
}