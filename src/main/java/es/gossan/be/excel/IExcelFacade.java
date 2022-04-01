package es.gossan.be.excel;

import java.io.Serializable;

import es.gossan.common.dto.app.ge.query.ResultadosQuery;
import es.gossan.excel.exception.ExcelException;

public interface IExcelFacade extends Serializable {

    /**
     * Dado un cojunto de datos contenidos en un request genera un fichero excel
     * 
     * @param request
     * @return
     * @throws ExcelException
     */
    byte[] exportarExcel(ResultadosQuery request) throws ExcelException;

}
