package es.gossan.be.app.re.informes.business;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.re.informes.mapper.BKInformesREMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.common.dto.app.re.informes.BKInformesREDTO;

@Component("bkInformesREBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class BKInformesREBusiness extends AdapterBasicBusiness<BKInformesREDTO, BKInformesREMapper> implements IBKInformesREBusiness {

    /**
     * serail uid
     */
    private static final long serialVersionUID = 7644467019367713436L;

    @Override
    @Autowired(required = true)
    public void setDao(BKInformesREMapper bkInformesREDAO) {
        super.setDao(bkInformesREDAO);
    }

    @Override
    public void init() {
        // TODO Auto-generated method stub
    }

}
