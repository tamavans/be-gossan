package es.gossan.be.excel.estilos;

import java.util.Date;

import org.apache.poi.hssf.usermodel.HSSFCell;
import org.apache.poi.hssf.usermodel.HSSFCellStyle;
import org.apache.poi.hssf.usermodel.HSSFDataFormat;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.hssf.util.HSSFColor;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.DateUtil;
import org.apache.poi.ss.usermodel.Font;

import es.gossan.common.utils.Constantes;

public class DateCellStyle implements IStyle {

    private static final String DATE_FORMATTER = Constantes.DateFormat.SHORT;

    private Font basicFont;
    private HSSFCellStyle styleDate;

    public DateCellStyle(HSSFWorkbook book) {
        styleDate = book.createCellStyle();

        basicFont = book.createFont();
        basicFont.setFontName(EstilosConstantes.TIPO_FUENTE_VERDANA);
        basicFont.setFontHeightInPoints((short) 10);
        basicFont.setColor(HSSFColor.BLACK.index);
        styleDate.setFont(basicFont);

        HSSFDataFormat format = book.createDataFormat();
        styleDate.setDataFormat(format.getFormat(DATE_FORMATTER));

        styleDate.setAlignment(CellStyle.ALIGN_LEFT);
        styleDate.setVerticalAlignment(CellStyle.VERTICAL_CENTER);
        styleDate.setWrapText(true);

    }

    public void apply(HSSFCell cell, Object value) {
        cell.setCellValue(DateUtil.getExcelDate((Date) value));
        cell.setCellStyle(styleDate);
        cell.setCellType(HSSFCell.CELL_TYPE_NUMERIC);
    }
}
