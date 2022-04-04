package es.gossan.be.excel;

import java.io.Serializable;

import es.gossan.be.excel.dto.LibroExcelDTO;
import es.gossan.excel.exception.ExcelException;

public interface IExcelFacade extends Serializable {

    /**
     * Dado un cojunto de datos contenidos en un request genera un fichero excel
     * 
     * @param libroExcel
     * @return
     * @throws ExcelException
     */
    byte[] exportarExcel(LibroExcelDTO libroExcel) throws ExcelException;

}
