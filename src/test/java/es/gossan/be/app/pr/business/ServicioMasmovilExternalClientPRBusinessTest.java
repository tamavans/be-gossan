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

import es.gossan.common.dto.app.pr.ServicioMasmovilExternalClientPRDTO;
import es.gossan.common.dto.app.pr.ServicioMasmovilExternalClientPackageTypeEnum;
import es.gossan.kernel.app.pr.business.ServicioMasmovilExternalClientPRBusiness;
import es.gossan.kernel.app.pr.mapper.ServicioMasmovilExternalClientPRMapper;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.core.utils.IUtilsMessages;

@RunWith(MockitoJUnitRunner.class)
public class ServicioMasmovilExternalClientPRBusinessTest {
    @InjectMocks
    private ServicioMasmovilExternalClientPRBusiness servicioMasmovilExternalClientExternalClientPRBusiness;

    @Mock
    private ServicioMasmovilExternalClientPRMapper dao;
    @Mock
    private IUtilsMessages utilsMessages;

    @Test(expected = ApiException.class)
    public void shouldNotBeMissingParameter() throws BusinessException, RuleException, ApiException {
        // when
        servicioMasmovilExternalClientExternalClientPRBusiness.create(null);
    }

    @Test(expected = RuleException.class)
    public void shouldNotBeNullCodService() throws BusinessException, RuleException, ApiException {
        // given
        ServicioMasmovilExternalClientPRDTO servicioMasmovilExternalClientExternalClient = new ServicioMasmovilExternalClientPRDTO(1l, null, "P1",
                ServicioMasmovilExternalClientPackageTypeEnum.RECURRENT);
        // when
        servicioMasmovilExternalClientExternalClientPRBusiness.create(servicioMasmovilExternalClientExternalClient);
    }

    @Test(expected = RuleException.class)
    public void shouldNotBeZeroCodService() throws BusinessException, RuleException, ApiException {
        // given
        ServicioMasmovilExternalClientPRDTO servicioMasmovilExternalClientExternalClient = new ServicioMasmovilExternalClientPRDTO(1l, 0l, "P1",
                ServicioMasmovilExternalClientPackageTypeEnum.RECURRENT);
        // when
        servicioMasmovilExternalClientExternalClientPRBusiness.create(servicioMasmovilExternalClientExternalClient);
    }

    @Test(expected = RuleException.class)
    public void shouldNotBeNullCodPaquete() throws BusinessException, RuleException, ApiException {
        // given
        ServicioMasmovilExternalClientPRDTO servicioMasmovilExternalClientExternalClient = new ServicioMasmovilExternalClientPRDTO(null, 1l, "P1",
                ServicioMasmovilExternalClientPackageTypeEnum.RECURRENT);
        // when
        servicioMasmovilExternalClientExternalClientPRBusiness.create(servicioMasmovilExternalClientExternalClient);
    }

    @Test(expected = RuleException.class)
    public void shouldNotBeZeroCodPaquete() throws BusinessException, RuleException, ApiException {
        // given
        ServicioMasmovilExternalClientPRDTO servicioMasmovilExternalClientExternalClient = new ServicioMasmovilExternalClientPRDTO(0l, 1l, "P1",
                ServicioMasmovilExternalClientPackageTypeEnum.RECURRENT);
        // when
        servicioMasmovilExternalClientExternalClientPRBusiness.create(servicioMasmovilExternalClientExternalClient);
    }

    @Test(expected = RuleException.class)
    public void shouldNotBeNullPackageId() throws BusinessException, RuleException, ApiException {
        // given
        ServicioMasmovilExternalClientPRDTO servicioMasmovilExternalClient = new ServicioMasmovilExternalClientPRDTO(1l, 1l, null,
                ServicioMasmovilExternalClientPackageTypeEnum.RECURRENT);
        // when
        servicioMasmovilExternalClientExternalClientPRBusiness.create(servicioMasmovilExternalClient);
    }

    @Test(expected = RuleException.class)
    public void shouldNotBeEmptyPackageId() throws BusinessException, RuleException, ApiException {
        // given
        ServicioMasmovilExternalClientPRDTO servicioMasmovilExternalClient = new ServicioMasmovilExternalClientPRDTO(1l, 1l, "",
                ServicioMasmovilExternalClientPackageTypeEnum.RECURRENT);
        // when
        servicioMasmovilExternalClientExternalClientPRBusiness.create(servicioMasmovilExternalClient);
    }

    @Test(expected = RuleException.class)
    public void shouldNotBeNullPackageType() throws BusinessException, RuleException, ApiException {
        // given
        ServicioMasmovilExternalClientPRDTO servicioMasmovilExternalClient = new ServicioMasmovilExternalClientPRDTO(1l, 1l, null, null);
        // when
        servicioMasmovilExternalClientExternalClientPRBusiness.create(servicioMasmovilExternalClient);
    }

    @Test(expected = RuleException.class)
    public void shouldNotCreateDuplicateInput() throws GossanMapperException, SQLException, BusinessException, RuleException, ApiException {
        // given
        ServicioMasmovilExternalClientPRDTO servicioMasmovilExternalClient = new ServicioMasmovilExternalClientPRDTO(1l, 1l, "P1",
                ServicioMasmovilExternalClientPackageTypeEnum.RECURRENT);
        ServicioMasmovilExternalClientPRDTO servicioMasmovilExternalClientReturn = new ServicioMasmovilExternalClientPRDTO(1l, 1l, "P1",
                ServicioMasmovilExternalClientPackageTypeEnum.RECURRENT);

        given(dao.find(any(ServicioMasmovilExternalClientPRDTO.class))).willReturn(Collections.singletonList(servicioMasmovilExternalClientReturn));

        // when
        servicioMasmovilExternalClientExternalClientPRBusiness.create(servicioMasmovilExternalClient);
    }
}
