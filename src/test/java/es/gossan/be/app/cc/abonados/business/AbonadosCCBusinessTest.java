package es.gossan.be.app.cc.abonados.business;

import java.util.Calendar;
import java.util.Date;

import org.assertj.core.api.Assertions;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.be.error.management.ClassIdEnum;
import es.gossan.kernel.error.management.ErrorManagement;
import es.gossan.kernel.error.management.GenericErrorEnum;
import es.gossan.common.dto.app.cc.abonados.AbonadoObsCCDTO;
import es.gossan.common.dto.app.cc.abonados.AbonadosCCDTO;
import es.gossan.common.dto.app.ge.MotivosOperGEDTO;
import es.gossan.common.utils.IUtilsMessages;

@RunWith(MockitoJUnitRunner.class)
public class AbonadosCCBusinessTest {
    @InjectMocks
    private AbonadosCCBusiness abonadosCCBusiness;

    @Mock
    private IUtilsMessages utilsMessages;

    private static final String ID = "id";
    private static final String FEC_BAJA = "fecBaja";
    private static final String ABONADO_OBS = "abonadoObs";
    private static final String ABONADO_OBS_FEC_OPERACION = "abonadoObs.fecOperacion";
    private static final String ABONADO_OBS_MOTIVO = "abonadoObs.motivo";
    private static final String ABONADO_OBS_MOTIVO_ID = "abonadoObs.motivo.id";

    @Test
    public void rehabilitarAbonadoDtoObligatorio() {
        final AbonadosCCDTO abonado = null;
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0001);

        Throwable error = Assertions.catchThrowable(() -> abonadosCCBusiness.rehabilitarAbonado(abonado));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0011.getCode(), GenericErrorEnum.ERROR_0001.getCode()));
    }

    @Test
    public void rehabilitarAbonadoId() {
        final AbonadosCCDTO abonado = new AbonadosCCDTO();

        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002, ID);

        Throwable error = Assertions.catchThrowable(() -> abonadosCCBusiness.rehabilitarAbonado(abonado));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0011.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void rehabilitarAbonadoAbonadoObsFecBaja() {
        final AbonadosCCDTO abonado = new AbonadosCCDTO(1l);

        abonado.setAbonadoObs(new AbonadoObsCCDTO());

        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002, FEC_BAJA);

        Throwable error = Assertions.catchThrowable(() -> abonadosCCBusiness.rehabilitarAbonado(abonado));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0011.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void rehabilitarAbonadoAbonadoObs() {
        final AbonadosCCDTO abonado = new AbonadosCCDTO(1l);
        abonado.setFecBaja(new Date());

        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002, ABONADO_OBS);

        Throwable error = Assertions.catchThrowable(() -> abonadosCCBusiness.rehabilitarAbonado(abonado));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0011.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void rehabilitarAbonadoAbonadoObsFecOperacion() {
        final AbonadosCCDTO abonado = new AbonadosCCDTO(1l);

        abonado.setAbonadoObs(new AbonadoObsCCDTO());
        abonado.setFecBaja(new Date());

        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002, ABONADO_OBS_FEC_OPERACION);

        Throwable error = Assertions.catchThrowable(() -> abonadosCCBusiness.rehabilitarAbonado(abonado));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0011.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void rehabilitarAbonadoAbonadoObsMotivo() {
        final AbonadosCCDTO abonado = new AbonadosCCDTO(1l);

        abonado.setAbonadoObs(new AbonadoObsCCDTO());
        abonado.setFecBaja(new Date());
        abonado.getAbonadoObs().setFecOperacion(Calendar.getInstance().getTime());

        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002, ABONADO_OBS_MOTIVO);

        Throwable error = Assertions.catchThrowable(() -> abonadosCCBusiness.rehabilitarAbonado(abonado));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0011.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void rehabilitarAbonadoAbonadoObsMotivoId() {
        final AbonadosCCDTO abonado = new AbonadosCCDTO(1l);

        abonado.setAbonadoObs(new AbonadoObsCCDTO());
        abonado.setFecBaja(new Date());
        abonado.getAbonadoObs().setFecOperacion(Calendar.getInstance().getTime());
        abonado.getAbonadoObs().setMotivo(new MotivosOperGEDTO());

        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002, ABONADO_OBS_MOTIVO_ID);

        Throwable error = Assertions.catchThrowable(() -> abonadosCCBusiness.rehabilitarAbonado(abonado));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0011.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }
}
