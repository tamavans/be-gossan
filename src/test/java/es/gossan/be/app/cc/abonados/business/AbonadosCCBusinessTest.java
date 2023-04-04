package es.gossan.be.app.cc.abonados.business;

import static org.mockito.BDDMockito.given;

import java.util.Calendar;

import org.assertj.core.api.Assertions;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import es.gossan.be.core.exceptions.ApiException;
import es.gossan.common.dto.app.cc.abonados.AbonadoObsCCDTO;
import es.gossan.common.dto.app.cc.abonados.AbonadosCCDTO;
import es.gossan.common.dto.app.ge.MotivosOperGEDTO;
import es.gossan.common.lang.FinalKeyPropertiesEnum;
import es.gossan.common.utils.IUtilsMessages;

@RunWith(MockitoJUnitRunner.class)
public class AbonadosCCBusinessTest {
    @InjectMocks
    private AbonadosCCBusiness abonadosCCBusiness;

    @Mock
    private IUtilsMessages utilsMessages;

    @Test
    public void rehabilitarAbonadoDtoObligatorio() {
        final AbonadosCCDTO abonado = null;
        final String expectedMessage = "rehabilitarAbonadoDtoObligatorio";

        given(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "DTO")).willReturn(expectedMessage);

        Throwable error = Assertions.catchThrowable(() -> abonadosCCBusiness.rehabilitarAbonado(abonado));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
    }

    @Test
    public void rehabilitarAbonadoId() {
        final AbonadosCCDTO abonado = new AbonadosCCDTO();

        final String expectedMessage = "rehabilitarAbonadoId";

        given(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "id")).willReturn(expectedMessage);

        Throwable error = Assertions.catchThrowable(() -> abonadosCCBusiness.rehabilitarAbonado(abonado));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
    }

    @Test
    public void rehabilitarAbonadoAbonadoObs() {
        final AbonadosCCDTO abonado = new AbonadosCCDTO(1l);

        final String expectedMessage = "rehabilitarAbonadoAbonadoObs";

        given(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "abonadoObs")).willReturn(expectedMessage);

        Throwable error = Assertions.catchThrowable(() -> abonadosCCBusiness.rehabilitarAbonado(abonado));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
    }

    @Test
    public void rehabilitarAbonadoAbonadoObsFecOperacion() {
        final AbonadosCCDTO abonado = new AbonadosCCDTO(1l);

        abonado.setAbonadoObs(new AbonadoObsCCDTO());

        final String expectedMessage = "rehabilitarAbonadoAbonadoObsFecOperacion";

        given(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "abonadoObs.fecOperacion"))
                .willReturn(expectedMessage);

        Throwable error = Assertions.catchThrowable(() -> abonadosCCBusiness.rehabilitarAbonado(abonado));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
    }

    @Test
    public void rehabilitarAbonadoAbonadoObsMotivo() {
        final AbonadosCCDTO abonado = new AbonadosCCDTO(1l);

        abonado.setAbonadoObs(new AbonadoObsCCDTO());
        abonado.getAbonadoObs().setFecOperacion(Calendar.getInstance().getTime());

        final String expectedMessage = "rehabilitarAbonadoAbonadoObsMotivo";

        given(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "abonadoObs.motivo")).willReturn(expectedMessage);

        Throwable error = Assertions.catchThrowable(() -> abonadosCCBusiness.rehabilitarAbonado(abonado));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
    }

    @Test
    public void rehabilitarAbonadoAbonadoObsMotivoId() {
        final AbonadosCCDTO abonado = new AbonadosCCDTO(1l);

        abonado.setAbonadoObs(new AbonadoObsCCDTO());
        abonado.getAbonadoObs().setFecOperacion(Calendar.getInstance().getTime());
        abonado.getAbonadoObs().setMotivo(new MotivosOperGEDTO());

        final String expectedMessage = "rehabilitarAbonadoAbonadoObsMotivoId";

        given(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "abonadoObs.motivo")).willReturn(expectedMessage);

        Throwable error = Assertions.catchThrowable(() -> abonadosCCBusiness.rehabilitarAbonado(abonado));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
    }
}
