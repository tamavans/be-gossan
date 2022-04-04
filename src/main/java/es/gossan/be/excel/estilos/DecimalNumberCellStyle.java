package es.gossan.be.excel.estilos;

import org.apache.poi.hssf.usermodel.HSSFCell;
import org.apache.poi.hssf.usermodel.HSSFCellStyle;
import org.apache.poi.hssf.usermodel.HSSFDataFormat;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.hssf.util.HSSFColor;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Font;

public class DecimalNumberCellStyle implements IStyle {

    private static final String DECIMAL_FORMATTER = "#0.0#";

    private Font basicFont;
    private HSSFCellStyle styleDecimalNumber;

    public DecimalNumberCellStyle(HSSFWorkbook book) {
        styleDecimalNumber = book.createCellStyle();

        basicFont = book.createFont();
        basicFont.setFontName(EstilosConstantes.TIPO_FUENTE_VERDANA);
        basicFont.setFontHeightInPoints((short) 10);
        basicFont.setColor(HSSFColor.BLACK.index);

        styleDecimalNumber.setFont(basicFont);

        HSSFDataFormat format = book.createDataFormat();
        styleDecimalNumber.setDataFormat(format.getFormat(DECIMAL_FORMATTER));

        styleDecimalNumber.setAlignment(CellStyle.ALIGN_RIGHT);
        styleDecimalNumber.setVerticalAlignment(CellStyle.VERTICAL_CENTER);
        styleDecimalNumber.setWrapText(true);

    }

    public void apply(HSSFCell cell, Object value) {
        cell.setCellValue((Double) value);
        cell.setCellStyle(styleDecimalNumber);
        cell.setCellType(HSSFCell.CELL_TYPE_NUMERIC);
    }

}
