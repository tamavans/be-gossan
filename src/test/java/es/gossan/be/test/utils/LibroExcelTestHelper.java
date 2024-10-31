package es.gossan.be.test.utils;

import java.util.Collections;
import java.util.Date;

import es.gossan.kernel.excel.dto.CeldaExcelDTO;
import es.gossan.kernel.excel.dto.FilaExcelDTO;
import es.gossan.kernel.excel.dto.HojaExcelDTO;
import es.gossan.kernel.excel.dto.LibroExcelDTO;
import es.gossan.kernel.excel.estilos.TipoEstilo;

public enum LibroExcelTestHelper {

    BUILD;

    public LibroExcelDTO createValidLibroExcel() {
        LibroExcelDTO libroExcel = new LibroExcelDTO();

        HojaExcelDTO hoja = new HojaExcelDTO();
        hoja.setNombre("Datos");
        libroExcel.setListaHojas(Collections.singletonList(hoja));
        FilaExcelDTO filaCabecera = new FilaExcelDTO();
        CeldaExcelDTO celdaCabecera1 = new CeldaExcelDTO("COD_PERIODO", TipoEstilo.CABECERA);
        CeldaExcelDTO celdaCabecera2 = new CeldaExcelDTO("TIPO_IMPORTE", TipoEstilo.CABECERA);
        CeldaExcelDTO celdaCabecera3 = new CeldaExcelDTO("IMPORTE", TipoEstilo.CABECERA);
        CeldaExcelDTO celdaCabecera4 = new CeldaExcelDTO("COD_FORMAPAGO", TipoEstilo.CABECERA);
        CeldaExcelDTO celdaCabecera5 = new CeldaExcelDTO("COD_CAT_CLIENTE", TipoEstilo.CABECERA);
        filaCabecera.addCelda(celdaCabecera1);
        filaCabecera.addCelda(celdaCabecera2);
        filaCabecera.addCelda(celdaCabecera3);
        filaCabecera.addCelda(celdaCabecera4);
        filaCabecera.addCelda(celdaCabecera5);
        hoja.addFila(filaCabecera);
        FilaExcelDTO fila = new FilaExcelDTO();
        hoja.addFila(fila);
        hoja.addFila(fila);
        fila.addCelda(new CeldaExcelDTO(45, TipoEstilo.DATOS));
        fila.addCelda(new CeldaExcelDTO(45.34d, TipoEstilo.DATOS));
        fila.addCelda(new CeldaExcelDTO("text", TipoEstilo.DATOS));
        fila.addCelda(new CeldaExcelDTO(new Date(), TipoEstilo.DATOS));
        fila.addCelda(new CeldaExcelDTO(true, TipoEstilo.DATOS));

        return libroExcel;
    }
}
