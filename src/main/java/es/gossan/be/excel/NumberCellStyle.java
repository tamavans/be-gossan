package es.gossan.be.excel;

import org.apache.poi.hssf.usermodel.HSSFCell;
import org.apache.poi.hssf.usermodel.HSSFCellStyle;
import org.apache.poi.hssf.usermodel.HSSFDataFormat;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.hssf.util.HSSFColor;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Font;

import es.gossan.be.excel.estilos.EstilosConstantes;

public class NumberCellStyle {

    private static final String DECIMAL_FORMATTER = "#0.0#";

    private Font basicFont;
    private HSSFCellStyle styleNumber;

    public NumberCellStyle(HSSFWorkbook book) {
        styleNumber = book.createCellStyle();

        basicFont = book.createFont();
        basicFont.setFontName(EstilosConstantes.TIPO_FUENTE_VERDANA);
        basicFont.setFontHeightInPoints((short) 10);
        basicFont.setColor(HSSFColor.BLACK.index);

        styleNumber.setFont(basicFont);

        HSSFDataFormat format = book.createDataFormat();
        styleNumber.setDataFormat(format.getFormat(DECIMAL_FORMATTER));

        styleNumber.setAlignment(CellStyle.ALIGN_RIGHT);
        styleNumber.setVerticalAlignment(CellStyle.VERTICAL_CENTER);
        styleNumber.setWrapText(true);

    }

    public void apply(HSSFCell cell) {
        cell.setCellStyle(styleNumber);
        cell.setCellType(HSSFCell.CELL_TYPE_NUMERIC);

    }
}
