package es.gossan.be.excel;

import static org.apache.poi.ss.usermodel.Cell.CELL_TYPE_STRING;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

import org.apache.poi.hssf.usermodel.HSSFCell;
import org.apache.poi.hssf.usermodel.HSSFRow;
import org.apache.poi.hssf.usermodel.HSSFSheet;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;

import es.gossan.be.excel.dto.CeldaExcelDTO;
import es.gossan.be.excel.dto.FilaExcelDTO;
import es.gossan.be.excel.dto.HojaExcelDTO;
import es.gossan.be.excel.dto.LibroExcelDTO;
import es.gossan.be.excel.estilos.HeaderCellStyle;
import es.gossan.be.excel.estilos.IStyle;
import es.gossan.be.excel.estilos.StylesFactory;
import es.gossan.be.excel.estilos.TipoEstilo;

public class SimpleWriterExcel {

    private HeaderCellStyle headerCellStyle;

    private HSSFWorkbook workbook;

    public SimpleWriterExcel() {
        workbook = new HSSFWorkbook();
        headerCellStyle = new HeaderCellStyle(workbook);
    }

    public byte[] write(LibroExcelDTO libro) throws IOException {
        byte[] results = null;

        for (HojaExcelDTO hoja : libro.getListaHojas()) {
            HSSFSheet sheet = workbook.createSheet(hoja.getNombre());
            int rowCount = 0;
            for (FilaExcelDTO filas : hoja.getFilas()) {
                HSSFRow row = sheet.createRow(rowCount++);
                int columCount = 0;
                for (CeldaExcelDTO celda : filas.getCeldas()) {
                    HSSFCell cell = row.createCell(columCount++);
                    if (TipoEstilo.CABECERA == celda.getEstilo()) {
                        setEstiloCabecera(cell, celda.getValor());
                    } else {
                        setEstiloValor(cell, celda.getValor());
                    }
                }
            }

            ajustarColumnas(sheet);

        }

        try (ByteArrayOutputStream bos = new ByteArrayOutputStream();) {
            workbook.write(bos);
            results = bos.toByteArray();
        }

        return results;

    }

    private void ajustarColumnas(HSSFSheet sheet) {
        for (int i = 0; i <= sheet.getRow(0).getPhysicalNumberOfCells(); i++) {
            int anchoActualColumna = sheet.getColumnWidth(i);
            sheet.autoSizeColumn(i);
            if (sheet.getColumnWidth(i) < anchoActualColumna) {
                sheet.setColumnWidth(i, anchoActualColumna);
            }

        }
    }

    private void setEstiloCabecera(HSSFCell cell, Object value) {
        cell.setCellValue((String) value);
        cell.setCellType(CELL_TYPE_STRING);
        headerCellStyle.apply(cell);
    }

    private void setEstiloValor(HSSFCell cell, Object value) {
        IStyle style = StylesFactory.createStyle(value, workbook);
        style.apply(cell, value);
    }

}
