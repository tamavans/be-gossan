package es.gossan.be.excel;

import static org.apache.poi.ss.usermodel.CellStyle.SOLID_FOREGROUND;

import org.apache.poi.hssf.usermodel.HSSFCell;
import org.apache.poi.hssf.usermodel.HSSFCellStyle;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.hssf.util.HSSFColor;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Font;

import es.gossan.be.excel.estilos.EstilosConstantes;

public class HeaderCellStyle {

    private Font headerFont;
    private HSSFCellStyle styleHeader;

    public HeaderCellStyle(HSSFWorkbook book) {
        styleHeader = book.createCellStyle();
        headerFont = book.createFont();
        headerFont.setFontName(EstilosConstantes.TIPO_FUENTE_VERDANA);
        headerFont.setFontHeightInPoints((short) 10);
        headerFont.setColor(HSSFColor.WHITE.index);
    }

    public HSSFCell apply(HSSFCell cell) {
        styleHeader.setAlignment(CellStyle.ALIGN_CENTER);
        styleHeader.setVerticalAlignment(CellStyle.VERTICAL_CENTER);
        styleHeader.setFillPattern(SOLID_FOREGROUND);

        cell.getSheet().getWorkbook().getCustomPalette().setColorAtIndex(HSSFColor.CORAL.index, (byte) 128, (byte) 128, (byte) 128);
        styleHeader.setFillForegroundColor(HSSFColor.CORAL.index);
        styleHeader.setFont(headerFont);
        cell.setCellStyle(styleHeader);
        return cell;
    }

}
