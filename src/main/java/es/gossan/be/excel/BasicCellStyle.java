package es.gossan.be.excel;

import org.apache.poi.hssf.usermodel.HSSFCell;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.hssf.util.HSSFColor;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Font;

import es.gossan.be.excel.estilos.EstilosConstantes;

public class BasicCellStyle {
    private Font basicFont;

    public BasicCellStyle(HSSFWorkbook book) {
        basicFont = book.createFont();
        basicFont.setFontName(EstilosConstantes.TIPO_FUENTE_VERDANA);
        basicFont.setFontHeightInPoints((short) 10);
        basicFont.setColor(HSSFColor.BLACK.index);
    }

    public void apply(HSSFCell cell) {
        CellStyle estilo = cell.getCellStyle();
        estilo.setAlignment(CellStyle.ALIGN_LEFT);
        estilo.setVerticalAlignment(CellStyle.VERTICAL_CENTER);

        estilo.setWrapText(true);

        estilo.setFont(basicFont);
        cell.setCellStyle(estilo);
    }
}
