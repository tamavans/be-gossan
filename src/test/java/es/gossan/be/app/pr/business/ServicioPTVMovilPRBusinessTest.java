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

import es.gossan.kernel.app.pr.business.ServicioPTVMovilPRBusiness;
import es.gossan.kernel.app.pr.mapper.ServicioPTVMovilPRMapper;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.core.utils.IUtilsMessages;
import es.gossan.common.dto.app.pr.ServicioPTVMovilPRDTO;

@RunWith(MockitoJUnitRunner.class)
public class ServicioPTVMovilPRBusinessTest {
    @InjectMocks
    private ServicioPTVMovilPRBusiness servicioPTVMovilPRBusiness;

    @Mock
    private ServicioPTVMovilPRMapper dao;

    @Mock
    private IUtilsMessages UtilsMessagesEnum;

    @Test(expected = ApiException.class)
    public void shouldNotBeMissingParameter() throws BusinessException, RuleException, ApiException {
        // when
        servicioPTVMovilPRBusiness.create(null);
    }

    @Test(expected = RuleException.class)
    public void shouldNotBeNullCodService() throws BusinessException, RuleException, ApiException {
        // given
        ServicioPTVMovilPRDTO servicioPTVMovil = new ServicioPTVMovilPRDTO(null, "1", 1);
        // when
        servicioPTVMovilPRBusiness.create(servicioPTVMovil);
    }

    @Test(expected = RuleException.class)
    public void shouldNotBeZeroCodService() throws BusinessException, RuleException, ApiException {
        // given
        ServicioPTVMovilPRDTO servicioPTVMovil = new ServicioPTVMovilPRDTO(0l, "1", 1);
        // when
        servicioPTVMovilPRBusiness.create(servicioPTVMovil);
    }

    @Test(expected = RuleException.class)
    public void shouldNotBeNullIdPTV() throws BusinessException, RuleException, ApiException {
        // given
        ServicioPTVMovilPRDTO servicioPTVMovil = new ServicioPTVMovilPRDTO(1l, null, 1);
        // when
        servicioPTVMovilPRBusiness.create(servicioPTVMovil);
    }

    @Test(expected = RuleException.class)
    public void shouldNotBeZeroIdPTV() throws BusinessException, RuleException, ApiException {
        // given
        ServicioPTVMovilPRDTO servicioPTVMovil = new ServicioPTVMovilPRDTO(1l, "", 1);
        // when
        servicioPTVMovilPRBusiness.create(servicioPTVMovil);
    }

    @Test(expected = RuleException.class)
    public void shouldNotBeNullIndTipo() throws BusinessException, RuleException, ApiException {
        // given
        ServicioPTVMovilPRDTO servicioPTVMovil = new ServicioPTVMovilPRDTO(1l, "1", null);
        // when
        servicioPTVMovilPRBusiness.create(servicioPTVMovil);
    }

    @Test(expected = RuleException.class)
    public void shouldBeValidIndTipo() throws BusinessException, RuleException, ApiException {
        // given
        ServicioPTVMovilPRDTO servicioPTVMovil = new ServicioPTVMovilPRDTO(1l, "1", 100);
        // when
        servicioPTVMovilPRBusiness.create(servicioPTVMovil);
    }

    @Test(expected = RuleException.class)
    public void shouldNotCreateDuplicateInput() throws GossanMapperException, SQLException, BusinessException, RuleException, ApiException {
        // given
        ServicioPTVMovilPRDTO servicioPTVMovil = new ServicioPTVMovilPRDTO(1l, "1", 1);
        ServicioPTVMovilPRDTO servicioPTVMovilReturn = new ServicioPTVMovilPRDTO(1l, "1", 1);

        given(dao.find(any(ServicioPTVMovilPRDTO.class))).willReturn(Collections.singletonList(servicioPTVMovilReturn));

        // when
        servicioPTVMovilPRBusiness.create(servicioPTVMovil);
    }
}
