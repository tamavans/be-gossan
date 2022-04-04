package es.gossan.be.excel.estilos;

import org.apache.poi.hssf.usermodel.HSSFCell;
import org.apache.poi.hssf.usermodel.HSSFCellStyle;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.hssf.util.HSSFColor;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Font;

public class NumberCellStyle implements IStyle {

    private Font basicFont;
    private HSSFCellStyle styleNumber;

    public NumberCellStyle(HSSFWorkbook book) {
        styleNumber = book.createCellStyle();

        basicFont = book.createFont();
        basicFont.setFontName(EstilosConstantes.TIPO_FUENTE_VERDANA);
        basicFont.setFontHeightInPoints((short) 10);
        basicFont.setColor(HSSFColor.BLACK.index);

        styleNumber.setFont(basicFont);

        styleNumber.setAlignment(CellStyle.ALIGN_RIGHT);
        styleNumber.setVerticalAlignment(CellStyle.VERTICAL_CENTER);
        styleNumber.setWrapText(true);

    }

    @Override
    public void apply(HSSFCell cell, Object value) {
        cell.setCellValue((Long) value);
        cell.setCellStyle(styleNumber);
        cell.setCellType(HSSFCell.CELL_TYPE_NUMERIC);
    }

}
