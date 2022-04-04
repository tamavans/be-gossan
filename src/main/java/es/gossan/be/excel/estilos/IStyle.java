package es.gossan.be.excel.estilos;

import org.apache.poi.hssf.usermodel.HSSFCell;

public interface IStyle {

    void apply(HSSFCell cell, Object value);
}
