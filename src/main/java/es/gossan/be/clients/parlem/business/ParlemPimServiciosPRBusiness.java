package es.gossan.be.clients.parlem.business;

import jakarta.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.clients.parlem.dto.ParlemPimServiciosPRDTO;
import es.gossan.be.clients.parlem.mapper.ParlemPimServiciosPRMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessInternalException;

@Component("parlemPimServiciosPRBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class ParlemPimServiciosPRBusiness extends AdapterBasicBusiness<ParlemPimServiciosPRDTO, ParlemPimServiciosPRMapper>
        implements IParlemPimServiciosPRBusiness {

    /**
     * 
     */
    private static final long serialVersionUID = 6551983985282663077L;

    @Override
    @Autowired(required = true)
    public void setDao(ParlemPimServiciosPRMapper createParlemPimServiciosPRDAO) {
        super.setDao(createParlemPimServiciosPRDAO);
    }

    @PostConstruct
    @Override
    public void init() {
        // TODO Auto-generated method stub

    }

}
