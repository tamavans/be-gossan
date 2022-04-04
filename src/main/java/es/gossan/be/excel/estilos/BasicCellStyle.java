package es.gossan.be.excel.estilos;

import static org.apache.poi.ss.usermodel.Cell.CELL_TYPE_BLANK;
import static org.apache.poi.ss.usermodel.Cell.CELL_TYPE_STRING;

import org.apache.poi.hssf.usermodel.HSSFCell;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.hssf.util.HSSFColor;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Font;

public class BasicCellStyle implements IStyle {
    private Font basicFont;

    public BasicCellStyle(HSSFWorkbook book) {
        basicFont = book.createFont();
        basicFont.setFontName(EstilosConstantes.TIPO_FUENTE_VERDANA);
        basicFont.setFontHeightInPoints((short) 10);
        basicFont.setColor(HSSFColor.BLACK.index);
    }

    public void apply(HSSFCell cell, Object value) {
        CellStyle estilo = cell.getCellStyle();
        estilo.setAlignment(CellStyle.ALIGN_LEFT);
        estilo.setVerticalAlignment(CellStyle.VERTICAL_CENTER);

        if (value == null) {
            cell.setCellType(CELL_TYPE_BLANK);
        } else {
            cell.setCellType(CELL_TYPE_STRING);
            cell.setCellValue(String.valueOf(value));
        }

        estilo.setWrapText(true);

        estilo.setFont(basicFont);
        cell.setCellStyle(estilo);
    }
}
