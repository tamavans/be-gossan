package es.gossan.be.app.it.intranet.business;

import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.common.dto.app.it.intranet.UserIntranetDTO;

public interface IUserIntranetBusiness {

    Boolean isActive();

    void create(UserIntranetDTO user) throws BusinessException, RuleException;

    void delete(UserIntranetDTO user) throws BusinessException, RuleException;

    void modify(UserIntranetDTO entity, UserIntranetDTO newUser) throws BusinessException, RuleException;

    void checkForNew(UserIntranetDTO newUser) throws RuleException, BusinessException;

    void checkForUpdate(UserIntranetDTO entity, UserIntranetDTO newUser) throws RuleException, BusinessException;

}
