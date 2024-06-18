package es.gossan.be.it.tvup;

import java.util.List;

import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.common.dto.app.it.tvup.PlanTVPlusDTO;
import es.gossan.common.dto.app.it.tvup.UserTVPlusAbstractDTO;
import es.gossan.common.dto.app.it.tvup.UserTVPlusDTO;
import es.gossan.common.dto.app.it.tvup.UserTVPlusReadDTO;

public interface ITVPlusBusiness {

    UserTVPlusDTO createUser(UserTVPlusDTO dto) throws RuleException, BusinessException;

    UserTVPlusReadDTO updateUser(UserTVPlusDTO dto) throws RuleException, BusinessException;

    UserTVPlusReadDTO getUser(UserTVPlusAbstractDTO dto) throws BusinessException;

    List<PlanTVPlusDTO> getPlans() throws BusinessException;
}
