package es.gossan.be.excel.parser;

import java.util.Arrays;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;

import es.gossan.be.excel.request.RequestInformesConsultas;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.excel.RequestExcel;
import es.gossan.kernel.excel.dto.CeldaExcelDTO;
import es.gossan.kernel.excel.dto.FilaExcelDTO;
import es.gossan.kernel.excel.dto.HojaExcelDTO;
import es.gossan.kernel.excel.dto.LibroExcelDTO;
import es.gossan.kernel.excel.dto.TipoHojaEnum;
import es.gossan.kernel.excel.estilos.TipoEstilo;
import es.gossan.kernel.excel.exception.ParserExcelException;
import es.gossan.kernel.excel.parser.IParser;
import es.gossan.kernel.excel.parser.ParserUtils;

public class ParserInformesConsultas implements IParser {

    private static final String NAME_HOJA = "Datos";
    public static final String TOKEN_STRING = "__STRING__";

    @Override
    public LibroExcelDTO parse(RequestExcel request) throws ParserExcelException {

        if (request instanceof RequestInformesConsultas requestInformesConsultas) {
            requestInformesConsultas = (RequestInformesConsultas) request;
        } else {
            throw new ParserExcelException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode());
        }

        LibroExcelDTO libro = new LibroExcelDTO();
        HojaExcelDTO hojaDatos = new HojaExcelDTO();

        if (requestInformesConsultas.getResults() != null //
                && requestInformesConsultas.getResults().getValue() != null //
                && !requestInformesConsultas.getResults().getValue().isEmpty() //
        ) {
            hojaDatos = volcarDatos(requestInformesConsultas);
        }

        libro.setTemplate(false);
        libro.setUrl(StringUtils.EMPTY);
        libro.setListaHojas(Arrays.asList(hojaDatos));
        return libro;
    }

    private HojaExcelDTO volcarDatos(RequestInformesConsultas request) {

        HojaExcelDTO hojaDatos = new HojaExcelDTO();

        hojaDatos.setTipo(TipoHojaEnum.DECORADOR_RESULTADOS);
        crearCabecera(hojaDatos, request);
        hojaDatos.setNombre(NAME_HOJA);

        for (Map<String, Object> item : request.getResults().getValue()) {

            FilaExcelDTO fila = new FilaExcelDTO();

            item.values().forEach(ele -> {

                String valor = (ele != null) ? ele.toString().trim() : "";

                try {
                    ParserUtils.instance.insertarCelda(fila, Long.parseLong(valor));
                } catch (Exception ex) {
                    try {
                        ParserUtils.instance.insertarCelda(fila, Double.parseDouble(valor));
                    } catch (Exception exc) {
                        ParserUtils.instance.insertarCelda(fila, StringUtils.replace(valor, TOKEN_STRING, ""));
                    }
                }
            });

            hojaDatos.addFila(fila);
        }

        return hojaDatos;
    }

    private void crearCabecera(HojaExcelDTO hojaDatos, RequestInformesConsultas request) {

        FilaExcelDTO fila = new FilaExcelDTO();

        Map<String, Object> field = request.getResults().getValue().get(0);

        field.keySet().forEach(key -> {
            fila.addCelda(new CeldaExcelDTO(key, TipoEstilo.CABECERA));
        });

        hojaDatos.addFila(fila);
    }
}
