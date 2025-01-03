package es.gossan.be.app.pr.controller;

import static org.junit.Assert.assertNotNull;
import static org.mockito.BDDMockito.given;

import java.util.Collections;
import java.util.List;

import org.assertj.core.api.Assertions;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import es.gossan.kernel.app.pr.business.IServicioPTVZapiPRBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.common.dto.app.pr.ServicioPTVZapiPRDTO;

@RunWith(MockitoJUnitRunner.class)
public class ControllerPRServicioPTVZapiTest {

    @InjectMocks
    private ControllerPRServicioPTVZapi controllerPRServicioPTVZapi;

    @Mock
    private IServicioPTVZapiPRBusiness servicioPTVZapiPRBusiness;

    @Test
    public void shouldListZapiTemplateWhenGetAll() throws BusinessException, RuleException, ApiException {
        // given
        final ServicioPTVZapiPRDTO serviceZapi = new ServicioPTVZapiPRDTO(9l, "TV_SERVICE");
        given(servicioPTVZapiPRBusiness.findAll(null)).willReturn(Collections.singletonList(serviceZapi));

        // when
        List<ServicioPTVZapiPRDTO> list = controllerPRServicioPTVZapi.obtenerTodos();

        // then
        assertNotNull(list);
        Assertions.assertThat(1).isEqualTo(list.size());

        ServicioPTVZapiPRDTO item = list.get(0);
        Assertions.assertThat(serviceZapi.getCodServicio()).isEqualTo(item.getCodServicio());
        Assertions.assertThat(serviceZapi.getZapiTemplate()).isEqualTo(item.getZapiTemplate());

    }

}
