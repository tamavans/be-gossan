package es.gossan.be.excel;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.apache.commons.collections.CollectionUtils;

import es.gossan.be.excel.dto.CeldaExcelDTO;
import es.gossan.be.excel.dto.FilaExcelDTO;
import es.gossan.be.excel.dto.HojaExcelDTO;
import es.gossan.be.excel.dto.LibroExcelDTO;
import es.gossan.be.excel.estilos.TipoEstilo;
import es.gossan.common.dto.app.ge.query.ResultadosQuery;

public enum ParserResultadosQueryToLibroExcelDTOEnum {
    INSTANCE;

    private static final String NAME_HOJA = "Datos";

    public LibroExcelDTO toLibroExcelDTO(ResultadosQuery from) {
        LibroExcelDTO result = new LibroExcelDTO();

        if (from != null && CollectionUtils.isNotEmpty(from.getValue())) {
            List<HojaExcelDTO> hojas = new ArrayList<>();
            HojaExcelDTO hojaExcelDTO = new HojaExcelDTO();
            hojaExcelDTO.setNombre(NAME_HOJA);
            hojaExcelDTO.addFila(crearCabecera(from.getValue().get(0)));
            from.getValue().forEach(value -> hojaExcelDTO.addFila(volcarDatos(value)));
            hojas.add(hojaExcelDTO);
            result.setListaHojas(hojas);
        }

        return result;
    }

    private FilaExcelDTO crearCabecera(Map<String, Object> value) {
        FilaExcelDTO filaCabeceraExcelDTO = new FilaExcelDTO();
        value.keySet().forEach(key -> {
            CeldaExcelDTO celdaCabeceraExcelDTO = new CeldaExcelDTO(key, TipoEstilo.CABECERA);
            filaCabeceraExcelDTO.addCelda(celdaCabeceraExcelDTO);
        });
        return filaCabeceraExcelDTO;
    }

    private FilaExcelDTO volcarDatos(Map<String, Object> value) {
        FilaExcelDTO filaValoresExcelDTO = new FilaExcelDTO();
        value.values().forEach(val -> {

            Object valor = null;
            try {
                valor = Long.parseLong((String) val);
            } catch (Exception ex) {
                try {
                    valor = Double.parseDouble((String) val);
                } catch (Exception exc) {
                    valor = val;
                }
            }

            CeldaExcelDTO celdaValorExcelDTO = new CeldaExcelDTO(valor, TipoEstilo.DATOS);
            filaValoresExcelDTO.addCelda(celdaValorExcelDTO);
        });
        return filaValoresExcelDTO;
    }

}
