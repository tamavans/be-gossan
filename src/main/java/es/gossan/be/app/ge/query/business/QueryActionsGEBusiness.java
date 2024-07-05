package es.gossan.be.app.ge.query.business;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.ge.query.mapper.QueryActionsGEMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.common.dto.app.ge.query.QueryActionsGEDTO;

@Component("queryActionsGEBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class QueryActionsGEBusiness extends AdapterBasicBusiness<QueryActionsGEDTO, QueryActionsGEMapper> implements IQueryActionsGEBusiness {

    /**
     * 
     */
    private static final long serialVersionUID = -1622226987395754582L;

    @Override
    @Autowired(required = true)
    public void setDao(QueryActionsGEMapper queryActionsGEDAO) {
        super.setDao(queryActionsGEDAO);
    }

    @Override
    public void init() {
    }

}