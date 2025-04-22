package es.gossan.be.excel;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.assertj.core.api.Assertions;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.MockitoAnnotations;

import es.gossan.be.excel.parser.ParserInformesConsultas;
import es.gossan.be.excel.request.RequestInformesConsultas;
import es.gossan.be.test.utils.ResultadosQueryTestDataHelper;
import es.gossan.common.dto.app.ge.query.ResultadosQuery;
import es.gossan.kernel.excel.dto.LibroExcelDTO;
import es.gossan.kernel.excel.estilos.TipoEstilo;
import es.gossan.kernel.excel.exception.ParserExcelException;

public class ParserResultadosQueryTest {

    @InjectMocks
    ParserInformesConsultas parserInformesConsultas;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void should_be_LibroExcelDTO_from_InformesConsultas() throws ParserExcelException {
        // given
        ResultadosQuery expected = ResultadosQueryTestDataHelper.BUILD.createValidResultadosQuery();
        RequestInformesConsultas request = new RequestInformesConsultas();
        request.setResults(expected);

        // when
        LibroExcelDTO result = parserInformesConsultas.parse(request);

        // then
        Assertions.assertThat(result).isNotNull();

        Set<Object> header = new HashSet<>();
        List<Object> values = new ArrayList<>();

        expected.getValue().forEach(value -> {
            header.addAll(value.keySet());
        });

        expected.getValue().forEach(value -> {
            values.addAll(value.values());
        });

        result.getListaHojas().forEach(hoja -> {
            hoja.getFilas().forEach(fila -> {
                fila.getCeldas().forEach(celda -> {
                    if (TipoEstilo.CABECERA == celda.getEstilo()) {
                        Assertions.assertThat(header).contains(celda.getValor());
                    } else {
                        if (celda.getValor() instanceof Long) {
                            Assertions.assertThat(values).contains(String.valueOf(celda.getValor()));
                        } else {
                            Assertions.assertThat(values).contains(celda.getValor());
                        }
                    }
                });
            });
        });
    }
}
