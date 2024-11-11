package es.gossan.be.app.pr.business;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;

import java.sql.SQLException;
import java.util.Collections;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import es.gossan.kernel.app.pr.business.ServicioPTVFtthPRBusiness;
import es.gossan.kernel.app.pr.mapper.ServicioPTVFtthPRMapper;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.core.utils.IUtilsMessages;
import es.gossan.common.dto.app.pr.ServicioPTVFtthPRDTO;

@RunWith(MockitoJUnitRunner.class)
public class ServicioPTVFtthPRBusinessTest {
    @InjectMocks
    private ServicioPTVFtthPRBusiness servicioPTVFtthPRBusiness;

    @Mock
    private ServicioPTVFtthPRMapper dao;

    @Mock
    private IUtilsMessages UtilsMessagesEnum;

    @Test(expected = ApiException.class)
    public void shouldNotBeMissingParameter() throws BusinessException, RuleException, ApiException {
        // when
        servicioPTVFtthPRBusiness.create(null);
    }

    @Test(expected = RuleException.class)
    public void shouldNotBeNullCodService() throws BusinessException, RuleException, ApiException {
        // given
        ServicioPTVFtthPRDTO servicioPTVFtth = new ServicioPTVFtthPRDTO(null, "1");
        // when
        servicioPTVFtthPRBusiness.create(servicioPTVFtth);
    }

    @Test(expected = RuleException.class)
    public void shouldNotBeZeroCodService() throws BusinessException, RuleException, ApiException {
        // given
        ServicioPTVFtthPRDTO servicioPTVFtth = new ServicioPTVFtthPRDTO(0l, "1");
        // when
        servicioPTVFtthPRBusiness.create(servicioPTVFtth);
    }

    @Test(expected = RuleException.class)
    public void shouldNotBeNullIdPTV() throws BusinessException, RuleException, ApiException {
        // given
        ServicioPTVFtthPRDTO servicioPTVFtth = new ServicioPTVFtthPRDTO(1l, null);
        // when
        servicioPTVFtthPRBusiness.create(servicioPTVFtth);
    }

    @Test(expected = RuleException.class)
    public void shouldNotBeZeroIdPTV() throws BusinessException, RuleException, ApiException {
        // given
        ServicioPTVFtthPRDTO servicioPTVFtth = new ServicioPTVFtthPRDTO(1l, "");
        // when
        servicioPTVFtthPRBusiness.create(servicioPTVFtth);
    }

    @Test(expected = RuleException.class)
    public void shouldNotCreateDuplicateInput() throws GossanMapperException, SQLException, BusinessException, RuleException, ApiException {
        // given
        ServicioPTVFtthPRDTO servicioPTVFtth = new ServicioPTVFtthPRDTO(1l, "1");
        ServicioPTVFtthPRDTO servicioPTVFtthReturn = new ServicioPTVFtthPRDTO(1l, "1");

        given(dao.find(any(ServicioPTVFtthPRDTO.class))).willReturn(Collections.singletonList(servicioPTVFtthReturn));

        // when
        servicioPTVFtthPRBusiness.create(servicioPTVFtth);
    }
}
