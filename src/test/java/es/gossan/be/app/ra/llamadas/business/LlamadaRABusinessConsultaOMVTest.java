package es.gossan.be.app.ra.llamadas.business;

import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;

import org.assertj.core.api.Assertions;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import es.gossan.kernel.app.bi.facturacion.business.IPeriodosBIBusiness;
import es.gossan.kernel.app.ra.llamadas.business.LlamadaRABusiness;
import es.gossan.kernel.app.ra.llamadas.mapper.LlamadaRAMapper;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.core.utils.IUtilsMessages;
import es.gossan.kernel.lang.FinalKeyPropertiesEnum;
import es.gossan.common.dto.app.ra.llamadas.LlamadaRADTO;
import es.gossan.common.dto.app.ra.llamadas.TipLlamadaRADTO;

@RunWith(MockitoJUnitRunner.class)
public class LlamadaRABusinessConsultaOMVTest {

    @InjectMocks
    private LlamadaRABusiness llamadaRABusiness;

    @Mock
    private IUtilsMessages utilsMessages;
    @Mock
    private LlamadaRAMapper llamadaRADAO;
    @Mock
    private IPeriodosBIBusiness periodosBIBusiness;

    @Test
    public void shouldRuleExceptionWhenNoCodAbonado() throws RuleException, BusinessException {
        // given
        final LlamadaRADTO llamadaFilter = new LlamadaRADTO();

        final String expectedMessage = "codAbonado";

        given(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, expectedMessage)).willReturn(expectedMessage);

        // when
        Assertions.assertThatThrownBy(() -> llamadaRABusiness.findOMV(llamadaFilter)).isInstanceOf(RuleException.class).hasMessage(expectedMessage);
    }

    @Test
    public void shouldRuleExceptionWhenNoFecIni() throws RuleException, BusinessException {
        // given
        final LlamadaRADTO query = new LlamadaRADTO();
        query.setCodAbonado(32l);

        final String expectedMessage = "fecInillamada";

        given(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, expectedMessage)).willReturn(expectedMessage);

        // when
        Assertions.assertThatThrownBy(() -> llamadaRABusiness.findOMV(query)).isInstanceOf(RuleException.class).hasMessage(expectedMessage);
    }

    @Test
    public void shouldRuleExceptionWhenNoFecHasta() throws RuleException, BusinessException {
        // given
        final LlamadaRADTO query = new LlamadaRADTO();
        query.setCodAbonado(32l);
        query.setFecInillamada(new Date());

        final String expectedMessage = "fecHastallam";

        given(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, expectedMessage)).willReturn(expectedMessage);

        // when
        Assertions.assertThatThrownBy(() -> llamadaRABusiness.findOMV(query)).isInstanceOf(RuleException.class).hasMessage(expectedMessage);
    }

    @Test
    public void shouldRuleExceptionWhenFecHastaIsBeforeIni() throws RuleException, BusinessException {
        // given
        final LlamadaRADTO query = new LlamadaRADTO();
        query.setCodAbonado(32l);
        query.setFecHastallam(Date.from(LocalDate.of(2019, 1, 1).atStartOfDay(ZoneId.systemDefault()).toInstant()));
        query.setFecInillamada(new Date());

        final String expectedMessage = "Fec Hasta < Fec Ini";

        given(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CMA_VALIDAR_FECHA_DESDE)).willReturn(expectedMessage);

        // when
        Assertions.assertThatThrownBy(() -> llamadaRABusiness.findOMV(query)).isInstanceOf(RuleException.class).hasMessage(expectedMessage);
    }

    @Test
    public void shouldGetNoTruncateDatesWhenSearchAnyDate() throws RuleException, BusinessException, SQLException, GossanMapperException {
        // given
        final LlamadaRADTO query = new LlamadaRADTO();
        query.setCodAbonado(32l);
        query.setFecInillamada(new Date());
        query.setFecHastallam(new Date(query.getFecInillamada().getTime() + 1000));

        given(llamadaRADAO.findOMV(query)).willReturn(Collections.emptyList());

        // when
        llamadaRABusiness.findOMV(query);

        ArgumentCaptor<LlamadaRADTO> queryCaptor = ArgumentCaptor.forClass(LlamadaRADTO.class);
        verify(llamadaRADAO).findOMV(queryCaptor.capture());

        Assertions.assertThat(queryCaptor.getValue().getFecInillamada()).isEqualTo(query.getFecInillamada());
        Assertions.assertThat(queryCaptor.getValue().getFecHastallam()).isEqualTo(query.getFecHastallam());

    }

    @Test
    public void shouldAddPeriodsWhenSearchAnyDate() throws RuleException, BusinessException, SQLException, GossanMapperException {
        // given
        final LlamadaRADTO query = new LlamadaRADTO();
        query.setCodAbonado(32l);
        query.setFecInillamada(new Date());
        query.setFecHastallam(new Date(query.getFecInillamada().getTime() + 1000));

        final List<Long> periodos = Collections.singletonList(1l);

        given(periodosBIBusiness.obtenerPeriodosRangoFechas(
                argThat(rango -> rango.getFecDesde().equals(query.getFecInillamada()) && rango.getFecHasta().equals(query.getFecHastallam()))))
                        .willReturn(periodos);

        given(llamadaRADAO.findOMV(query)).willReturn(Collections.emptyList());

        // when
        llamadaRABusiness.findOMV(query);

        ArgumentCaptor<LlamadaRADTO> queryCaptor = ArgumentCaptor.forClass(LlamadaRADTO.class);
        verify(llamadaRADAO).findOMV(queryCaptor.capture());

        Assertions.assertThat(queryCaptor.getValue().getFecInillamada()).isEqualTo(query.getFecInillamada());
        Assertions.assertThat(queryCaptor.getValue().getFecHastallam()).isEqualTo(query.getFecHastallam());
        Assertions.assertThat(queryCaptor.getValue().getPeriodosFiltrar().containsAll(periodos));
    }

    @Test
    public void shouldSortedListAgrupDataWhenHasSeveralDataInput() throws RuleException, BusinessException, SQLException, GossanMapperException {
        // given
        final LlamadaRADTO query = new LlamadaRADTO();
        query.setCodAbonado(32l);
        query.setFecInillamada(Date.from(LocalDate.of(2021, 1, 1).atStartOfDay(ZoneId.systemDefault()).toInstant()));
        query.setFecHastallam(Date.from(LocalDate.of(2021, 2, 1).atStartOfDay(ZoneId.systemDefault()).toInstant()));

        final long expectedDataType = 8;
        final int expectedSizeQueryCall = 2;
        final double expectedAcumData = 20;

        final List<LlamadaRADTO> storecalls = new ArrayList<>();
        LlamadaRADTO callDataInput = new LlamadaRADTO();
        callDataInput.setFecInillamada(Date.from(LocalDate.of(2021, 1, 1).atStartOfDay(ZoneId.systemDefault()).toInstant()));
        callDataInput.setTipoLlamada(new TipLlamadaRADTO(expectedDataType));
        callDataInput.setDurLlamada2(10d);
        storecalls.add(callDataInput);

        LlamadaRADTO callInput = new LlamadaRADTO();
        callInput.setFecInillamada(Date.from(LocalDate.of(2021, 1, 1).atStartOfDay(ZoneId.systemDefault()).toInstant()));
        callInput.setTipoLlamada(new TipLlamadaRADTO(2l));
        callInput.setDurLlamada2(10d);
        storecalls.add(callInput);

        callDataInput = new LlamadaRADTO();
        callDataInput.setFecInillamada(Date.from(LocalDate.of(2021, 1, 1).atStartOfDay(ZoneId.systemDefault()).toInstant()));
        callDataInput.setTipoLlamada(new TipLlamadaRADTO(expectedDataType));
        callDataInput.setDurLlamada2(10d);
        storecalls.add(callDataInput);

        given(llamadaRADAO.findOMV(query)).willReturn(storecalls);

        // when
        List<LlamadaRADTO> llamadas = llamadaRABusiness.findOMV(query);

        Assertions.assertThat(llamadas).isNotEmpty().size().isEqualTo(expectedSizeQueryCall);

        // acum must first occurence
        Assertions.assertThat(llamadas.get(0).getDurLlamada2()).isNotNull().isEqualTo(expectedAcumData);
        Assertions.assertThat(llamadas.get(0).getTipoLlamada().getId()).isNotNull().isEqualTo(expectedDataType);

        Assertions.assertThat(llamadas.get(1).getTipoLlamada().getId()).isNotNull().isNotEqualTo(expectedDataType);
        Assertions.assertThat(llamadas.get(1).getDurLlamada2()).isNotNull().isEqualTo(10d);

    }

    @Test
    public void shouldSortedListAgrupDataWhen_HasSeveralDataInternationalInput()
            throws RuleException, BusinessException, SQLException, GossanMapperException {
        // given
        final LlamadaRADTO query = new LlamadaRADTO();
        query.setCodAbonado(32l);
        query.setFecInillamada(Date.from(LocalDate.of(2021, 1, 1).atStartOfDay(ZoneId.systemDefault()).toInstant()));
        query.setFecHastallam(Date.from(LocalDate.of(2021, 2, 1).atStartOfDay(ZoneId.systemDefault()).toInstant()));

        final long expectedInternationalDataType = 10;
        final int expectedSizeQueryCall = 2;
        final double expectedAcumData = 20;

        final List<LlamadaRADTO> storecalls = new ArrayList<>();
        LlamadaRADTO callDataInput = new LlamadaRADTO();
        callDataInput.setFecInillamada(Date.from(LocalDate.of(2021, 1, 1).atStartOfDay(ZoneId.systemDefault()).toInstant()));
        callDataInput.setTipoLlamada(new TipLlamadaRADTO(expectedInternationalDataType));
        callDataInput.setDurLlamada2(10d);
        storecalls.add(callDataInput);

        LlamadaRADTO callInput = new LlamadaRADTO();
        callInput.setFecInillamada(Date.from(LocalDate.of(2021, 1, 1).atStartOfDay(ZoneId.systemDefault()).toInstant()));
        callInput.setTipoLlamada(new TipLlamadaRADTO(2l));
        callInput.setDurLlamada2(10d);
        storecalls.add(callInput);

        callDataInput = new LlamadaRADTO();
        callDataInput.setFecInillamada(Date.from(LocalDate.of(2021, 1, 1).atStartOfDay(ZoneId.systemDefault()).toInstant()));
        callDataInput.setTipoLlamada(new TipLlamadaRADTO(expectedInternationalDataType));
        callDataInput.setDurLlamada2(10d);
        storecalls.add(callDataInput);

        given(llamadaRADAO.findOMV(query)).willReturn(storecalls);

        // when
        List<LlamadaRADTO> llamadas = llamadaRABusiness.findOMV(query);

        Assertions.assertThat(llamadas).isNotEmpty().size().isEqualTo(expectedSizeQueryCall);

        // acum must first occurence
        Assertions.assertThat(llamadas.get(0).getDurLlamada2()).isNotNull().isEqualTo(expectedAcumData);
        Assertions.assertThat(llamadas.get(0).getTipoLlamada().getId()).isNotNull().isEqualTo(expectedInternationalDataType);

        Assertions.assertThat(llamadas.get(1).getTipoLlamada().getId()).isNotNull().isNotEqualTo(expectedInternationalDataType);
        Assertions.assertThat(llamadas.get(1).getDurLlamada2()).isNotNull().isEqualTo(10d);

    }

    @Test(timeout = 200)
    public void shouldGetResponseWithHeavyRecords() throws RuleException, BusinessException, SQLException, GossanMapperException {
        // given
        final LlamadaRADTO query = new LlamadaRADTO();
        query.setCodAbonado(32l);
        query.setFecInillamada(Date.from(LocalDate.of(2021, 1, 1).atStartOfDay(ZoneId.systemDefault()).toInstant()));
        query.setFecHastallam(Date.from(LocalDate.of(2021, 2, 1).atStartOfDay(ZoneId.systemDefault()).toInstant()));

        final long maxRecords = 9600; // mulitple 24
        final int expectedSizeQueryCall = (int) (maxRecords / 24) * 13;
        final long dataType = 8;
        final double expectedAcumData = 120;
        final double expectedAcumCall = 10;

        final List<LlamadaRADTO> storecalls = new ArrayList<>();

        LocalDateTime dateCall = LocalDateTime.of(2021, 1, 1, 0, 0, 0);
        for (int i = 0; i < maxRecords; i++) {
            LlamadaRADTO callDataInput = new LlamadaRADTO();
            callDataInput.setFecInillamada(Date.from(dateCall.atZone(ZoneId.systemDefault()).toInstant()));
            callDataInput.setTipoLlamada(new TipLlamadaRADTO((dateCall.getHour() % 2 == 0) ? dataType : 1l));
            callDataInput.setDurLlamada2(10d);
            storecalls.add(callDataInput);

            dateCall = dateCall.plus(60, ChronoUnit.MINUTES);
        }

        given(llamadaRADAO.findOMV(query)).willReturn(storecalls);

        // when
        List<LlamadaRADTO> llamadas = llamadaRABusiness.findOMV(query);

        Assertions.assertThat(llamadas).isNotEmpty().size().isEqualTo(expectedSizeQueryCall);

        LocalDateTime dataCallTime = LocalDateTime.of(2021, 1, 1, 0, 0, 0);
        for (LlamadaRADTO item : llamadas) {
            if (item.getFecInillamada().equals(Date.from(dataCallTime.atZone(ZoneId.systemDefault()).toInstant()))) {
                Assertions.assertThat(item.getDurLlamada2()).isNotNull().isEqualTo(expectedAcumData);
                Assertions.assertThat(item.getTipoLlamada().getId()).isNotNull().isEqualTo(dataType);
                dataCallTime = dataCallTime.plus(1, ChronoUnit.DAYS);
            } else {
                Assertions.assertThat(item.getTipoLlamada().getId()).isNotNull().isNotEqualTo(dataType);
                Assertions.assertThat(item.getDurLlamada2()).isNotNull().isEqualTo(expectedAcumCall);
            }
        }

    }
}
