package es.gossan.be.excel.estilos;

import java.util.Date;

import org.apache.poi.hssf.usermodel.HSSFWorkbook;

public class StylesFactory {

    private StylesFactory() {
        super();
    }

    public static IStyle createStyle(Object value, HSSFWorkbook workbook) {
        if (value == null) {
            return new BasicCellStyle(workbook);
        } else {
            if (value instanceof Double) {
                return new DecimalNumberCellStyle(workbook);
            } else if (value instanceof Long) {
                return new NumberCellStyle(workbook);
            } else if (value instanceof Date) {
                return new DateCellStyle(workbook);
            } else if (value instanceof String) {
                return new BasicCellStyle(workbook);
            } else if (value instanceof Boolean) {
                return new BooleanCellStyle(workbook);
            } else {
                return new BasicCellStyle(workbook);
            }
        }
    }
}
