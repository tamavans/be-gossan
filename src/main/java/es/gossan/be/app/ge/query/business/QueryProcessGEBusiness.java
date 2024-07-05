package es.gossan.be.app.ge.query.business;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.ge.query.mapper.QueryProcessGEMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.common.dto.app.ge.query.QueryProcessGEDTO;

@Component("queryProcessGEBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class QueryProcessGEBusiness extends AdapterBasicBusiness<QueryProcessGEDTO, QueryProcessGEMapper> implements IQueryProcessGEBusiness {

    /**
     * 
     */
    private static final long serialVersionUID = -7166332648909068489L;

    @Override
    @Autowired(required = true)
    public void setDao(QueryProcessGEMapper queryProcessGEDAO) {
        super.setDao(queryProcessGEDAO);
    }

    @Override
    public void init() {
    }
}