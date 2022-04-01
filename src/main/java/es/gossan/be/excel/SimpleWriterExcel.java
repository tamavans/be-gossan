package es.gossan.be.excel;

import static org.apache.poi.ss.usermodel.Cell.CELL_TYPE_BLANK;
import static org.apache.poi.ss.usermodel.Cell.CELL_TYPE_STRING;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Date;

import org.apache.poi.hssf.usermodel.HSSFCell;
import org.apache.poi.hssf.usermodel.HSSFRow;
import org.apache.poi.hssf.usermodel.HSSFSheet;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.DateUtil;

import es.gossan.be.excel.dto.CeldaExcelDTO;
import es.gossan.be.excel.dto.FilaExcelDTO;
import es.gossan.be.excel.dto.HojaExcelDTO;
import es.gossan.be.excel.dto.LibroExcelDTO;
import es.gossan.be.excel.estilos.TipoEstilo;

public enum SimpleWriterExcel {
    INSTANCE;

    private static final String BOOLEAN_SI = "Si";
    private static final String BOOLEAN_NO = "No";

    private BasicCellStyle basicCellStyle;
    private HeaderCellStyle headerCellStyle;
    private DateCellStyle dateCellStyle;
    private NumberCellStyle numberCellStyle;

    public byte[] write(LibroExcelDTO libro) throws IOException {
        byte[] results = null;
        HSSFWorkbook workbook = new HSSFWorkbook();

        basicCellStyle = new BasicCellStyle(workbook);
        headerCellStyle = new HeaderCellStyle(workbook);
        numberCellStyle = new NumberCellStyle(workbook);
        dateCellStyle = new DateCellStyle(workbook);

        for (HojaExcelDTO hoja : libro.getListaHojas()) {
            HSSFSheet sheet = workbook.createSheet(hoja.getNombre());
            int rowCount = 0;
            for (FilaExcelDTO filas : hoja.getFilas()) {
                HSSFRow row = sheet.createRow(rowCount++);
                int columCount = 0;
                for (CeldaExcelDTO celda : filas.getCeldas()) {
                    HSSFCell cell = row.createCell(columCount++);
                    if (TipoEstilo.CABECERA == celda.getEstilo()) {
                        setCabecera(cell, celda.getValor());
                    } else {
                        setValue(cell, celda.getValor());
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

    private void setCabecera(HSSFCell cell, Object value) {
        cell.setCellValue((String) value);
        cell.setCellType(CELL_TYPE_STRING);
        headerCellStyle.apply(cell);
    }

    private void setValue(HSSFCell cell, Object value) {
        if (value == null) {
            cell.setCellType(CELL_TYPE_BLANK);
            basicCellStyle.apply(cell);
        } else {
            if (value instanceof Number) {
                cell.setCellValue(((Number) value).doubleValue());
                numberCellStyle.apply(cell);
            } else if (value instanceof Date) {
                cell.setCellValue(DateUtil.getExcelDate((Date) value));
                dateCellStyle.apply(cell);
            } else if (value instanceof String) {
                cell.setCellValue((String) value);
                cell.setCellType(CELL_TYPE_STRING);
                basicCellStyle.apply(cell);
            } else if (value instanceof Boolean) {
                if (((Boolean) value.equals(Boolean.TRUE)).booleanValue()) {
                    cell.setCellValue(BOOLEAN_SI);
                } else {
                    cell.setCellValue(BOOLEAN_NO);
                }
                cell.setCellType(CELL_TYPE_STRING);
                basicCellStyle.apply(cell);
            } else {
                cell.setCellValue(String.valueOf(value));
                cell.setCellType(CELL_TYPE_STRING);
                basicCellStyle.apply(cell);
            }
        }
    }

}
