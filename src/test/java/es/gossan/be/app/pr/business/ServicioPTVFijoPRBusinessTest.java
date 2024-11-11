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

import es.gossan.kernel.app.pr.business.ServicioPTVFijoPRBusiness;
import es.gossan.kernel.app.pr.mapper.ServicioPTVFijoPRMapper;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.core.utils.IUtilsMessages;
import es.gossan.common.dto.app.pr.ServicioPTVFijoPRDTO;

@RunWith(MockitoJUnitRunner.class)
public class ServicioPTVFijoPRBusinessTest {
    @InjectMocks
    private ServicioPTVFijoPRBusiness servicioPTVFijoPRBusiness;

    @Mock
    private ServicioPTVFijoPRMapper dao;

    @Mock
    private IUtilsMessages UtilsMessagesEnum;

    @Test(expected = ApiException.class)
    public void shouldNotBeMissingParameter() throws BusinessException, RuleException, ApiException {
        // when
        servicioPTVFijoPRBusiness.create(null);
    }

    @Test(expected = RuleException.class)
    public void shouldNotBeNullCodService() throws BusinessException, RuleException, ApiException {
        // given
        ServicioPTVFijoPRDTO servicioPTVFijo = new ServicioPTVFijoPRDTO(null);
        // when
        servicioPTVFijoPRBusiness.create(servicioPTVFijo);
    }

    @Test(expected = RuleException.class)
    public void shouldNotBeZeroCodService() throws BusinessException, RuleException, ApiException {
        // given
        ServicioPTVFijoPRDTO servicioPTVFijo = new ServicioPTVFijoPRDTO(0l);
        // when
        servicioPTVFijoPRBusiness.create(servicioPTVFijo);
    }

    @Test(expected = RuleException.class)
    public void shouldNotCreateDuplicateInput() throws GossanMapperException, SQLException, BusinessException, RuleException, ApiException {
        // given
        ServicioPTVFijoPRDTO servicioPTVFijo = new ServicioPTVFijoPRDTO(1l);
        ServicioPTVFijoPRDTO servicioPTVFijoReturn = new ServicioPTVFijoPRDTO(1l);

        given(dao.find(any(ServicioPTVFijoPRDTO.class))).willReturn(Collections.singletonList(servicioPTVFijoReturn));

        // when
        servicioPTVFijoPRBusiness.create(servicioPTVFijo);
    }
}
