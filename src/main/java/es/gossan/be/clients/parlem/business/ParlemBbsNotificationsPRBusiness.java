package es.gossan.be.clients.parlem.business;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.clients.parlem.dto.ParlemBbsNotificationPRDTO;
import es.gossan.be.clients.parlem.mapper.ParlemBbsNotificationsPRMapper;
import es.gossan.be.core.AdapterBasicBusiness;
import es.gossan.be.core.exceptions.BusinessInternalException;

@Component("parlemBbsNotificationsPRBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class ParlemBbsNotificationsPRBusiness extends AdapterBasicBusiness<ParlemBbsNotificationPRDTO, ParlemBbsNotificationsPRMapper>
        implements IParlemBbsNotificationsPRBusiness {

    /**
     * 
     */
    private static final long serialVersionUID = 8689509996107479104L;

    @Override
    @Autowired(required = true)
    public void setDao(ParlemBbsNotificationsPRMapper parlemBbsNotificationsPRDAO) {
        super.setDao(parlemBbsNotificationsPRDAO);
    }

    @PostConstruct
    @Override
    public void init() {
        // No es necesario hacera nada
    }
}