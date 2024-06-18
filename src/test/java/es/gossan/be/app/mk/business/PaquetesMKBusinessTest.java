package es.gossan.be.app.mk.business;

import static org.mockito.BDDMockito.given;

import java.util.Date;

import org.assertj.core.api.Assertions;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import es.gossan.be.app.mk.mapper.PaquetesMKMapper;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.common.dto.app.ge.ProductoGEDTO;
import es.gossan.common.dto.app.mk.comercial.PaquetesMKDTO;
import es.gossan.common.lang.FinalKeyPropertiesEnum;
import es.gossan.common.utils.IUtilsMessages;

@RunWith(MockitoJUnitRunner.class)
public class PaquetesMKBusinessTest {
    @InjectMocks
    private PaquetesMKBusiness paquetesMKBusiness;

    @Mock
    private IUtilsMessages utilsMessages;
    @Mock
    private PaquetesMKMapper paquetesMKDAO;

    @Test
    public void createNameObligatorio() {
        final PaquetesMKDTO paquete = new PaquetesMKDTO();
        final String expectedMessage = "createNameObligatorio";

        given(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "name")).willReturn(expectedMessage);

        Throwable error = Assertions.catchThrowable(() -> paquetesMKBusiness.create(paquete));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
    }

    @Test
    public void createFecDesdeObligatorio() {
        final PaquetesMKDTO paquete = new PaquetesMKDTO();
        paquete.setName("name");
        final String expectedMessage = "createFecDesdeObligatorio";

        given(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "fecDesde")).willReturn(expectedMessage);

        Throwable error = Assertions.catchThrowable(() -> paquetesMKBusiness.create(paquete));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
    }

    @Test
    public void createProductoObligatorio() {
        final PaquetesMKDTO paquete = new PaquetesMKDTO();
        paquete.setName("name");
        paquete.setFecDesde(new Date());
        final String expectedMessage = "createProductoObligatorio";

        given(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "producto")).willReturn(expectedMessage);

        Throwable error = Assertions.catchThrowable(() -> paquetesMKBusiness.create(paquete));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
    }

    @Test
    public void createProductoIdObligatorio() {
        final PaquetesMKDTO paquete = new PaquetesMKDTO();
        paquete.setName("name");
        paquete.setFecDesde(new Date());
        paquete.setProducto(new ProductoGEDTO());
        final String expectedMessage = "createProductoIdObligatorio";

        given(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "producto")).willReturn(expectedMessage);

        Throwable error = Assertions.catchThrowable(() -> paquetesMKBusiness.create(paquete));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
    }

    @Test
    public void modifyNameObligatorio() {
        final PaquetesMKDTO paquete = new PaquetesMKDTO(1l);
        final String expectedMessage = "modifyNameObligatorio";

        given(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "name")).willReturn(expectedMessage);

        Throwable error = Assertions.catchThrowable(() -> paquetesMKBusiness.modify(paquete));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
    }

    @Test
    public void modifyFecDesdeObligatorio() {
        final PaquetesMKDTO paquete = new PaquetesMKDTO(1l);
        paquete.setName("name");
        final String expectedMessage = "modifyFecDesdeObligatorio";

        given(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "fecDesde")).willReturn(expectedMessage);

        Throwable error = Assertions.catchThrowable(() -> paquetesMKBusiness.modify(paquete));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
    }

    @Test
    public void modifyProductoObligatorio() {
        final PaquetesMKDTO paquete = new PaquetesMKDTO(1l);
        paquete.setName("name");
        paquete.setFecDesde(new Date());
        final String expectedMessage = "modifyProductoObligatorio";

        given(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "producto")).willReturn(expectedMessage);

        Throwable error = Assertions.catchThrowable(() -> paquetesMKBusiness.modify(paquete));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
    }

    @Test
    public void modifyProductoIdObligatorio() {
        final PaquetesMKDTO paquete = new PaquetesMKDTO(1l);
        paquete.setName("name");
        paquete.setFecDesde(new Date());
        paquete.setProducto(new ProductoGEDTO());
        final String expectedMessage = "modifyProductoIdObligatorio";

        given(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "producto")).willReturn(expectedMessage);

        Throwable error = Assertions.catchThrowable(() -> paquetesMKBusiness.modify(paquete));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
    }
}
