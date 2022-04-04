package es.gossan.be.excel.estilos;

import static org.apache.poi.ss.usermodel.Cell.CELL_TYPE_STRING;

import org.apache.poi.hssf.usermodel.HSSFCell;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.hssf.util.HSSFColor;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Font;

public class BooleanCellStyle implements IStyle {

    private static final String BOOLEAN_SI = "Si";
    private static final String BOOLEAN_NO = "No";

    private Font basicFont;

    public BooleanCellStyle(HSSFWorkbook book) {
        basicFont = book.createFont();
        basicFont.setFontName(EstilosConstantes.TIPO_FUENTE_VERDANA);
        basicFont.setFontHeightInPoints((short) 10);
        basicFont.setColor(HSSFColor.BLACK.index);
    }

    public void apply(HSSFCell cell, Object value) {
        CellStyle estilo = cell.getCellStyle();
        estilo.setAlignment(CellStyle.ALIGN_LEFT);
        estilo.setVerticalAlignment(CellStyle.VERTICAL_CENTER);

        if (((Boolean) value.equals(Boolean.TRUE)).booleanValue()) {
            cell.setCellValue(BOOLEAN_SI);
        } else {
            cell.setCellValue(BOOLEAN_NO);
        }
        cell.setCellType(CELL_TYPE_STRING);

        estilo.setWrapText(true);

        estilo.setFont(basicFont);
        cell.setCellStyle(estilo);
    }
}
