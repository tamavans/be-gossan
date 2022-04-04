package es.gossan.be.excel;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Date;

import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.Workbook;
import org.assertj.core.api.Assertions;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

import es.gossan.be.excel.dto.CeldaExcelDTO;
import es.gossan.be.excel.dto.FilaExcelDTO;
import es.gossan.be.excel.dto.LibroExcelDTO;
import es.gossan.be.test.utils.LibroExcelTestHelper;
import es.gossan.excel.exception.ExcelException;

public class ExcelFacadeTest {

    private static final String BOOLEAN_SI = "Si";

    private ExcelFacade excelFacade;

    @Before
    public void init() {
        excelFacade = new ExcelFacade();
    }

    @Test(expected = ExcelException.class)
    public void should_be_exception_when_book_is_null() throws ExcelException {
        excelFacade.exportarExcel(null);
    }

    @Test(expected = ExcelException.class)
    public void should_be_exception_when_book_values_is_null() throws ExcelException {
        LibroExcelDTO libroExcelDTO = new LibroExcelDTO();
        excelFacade.exportarExcel(libroExcelDTO);
    }

    @Test
    public void should_be_export_excel() {
        // Given
        LibroExcelDTO libroExcel = LibroExcelTestHelper.BUILD.createValidLibroExcel();
        int hojas = libroExcel.getListaHojas().size();
        int filas = libroExcel.getListaHojas().get(0).getFilas().size();
        int celdas = libroExcel.getListaHojas().get(0).getFilas().get(0).getCeldas().size();

        try {
            // when
            byte[] result = excelFacade.exportarExcel(libroExcel);
            File tempFile = File.createTempFile("test", ".xls", null);
            FileOutputStream fos = new FileOutputStream(tempFile);
            fos.write(result);
            fos.close();

            // then
            FileInputStream inputStream = new FileInputStream(tempFile);
            Workbook workbook = new HSSFWorkbook(inputStream);
            inputStream.close();

            Assert.assertNotNull(result);
            Assert.assertEquals(hojas, workbook.getNumberOfSheets());
            Assert.assertEquals(filas, workbook.getSheetAt(0).getPhysicalNumberOfRows());
            Assert.assertEquals(celdas, workbook.getSheetAt(0).getRow(0).getLastCellNum());

            for (int fila = 0; fila < libroExcel.getListaHojas().get(0).getFilas().size(); fila++) {
                FilaExcelDTO filaExcel = libroExcel.getListaHojas().get(0).getFilas().get(fila);
                for (int column = 0; column < filaExcel.getCeldas().size(); column++) {
                    CeldaExcelDTO celda = filaExcel.getCeldas().get(column);
                    if (celda.getValor() instanceof String) {
                        Assert.assertEquals((String) celda.getValor(), workbook.getSheetAt(0).getRow(fila).getCell(column).getStringCellValue());
                    } else if (celda.getValor() instanceof Boolean) {
                        if (BOOLEAN_SI.equals(workbook.getSheetAt(0).getRow(fila).getCell(column).getStringCellValue())) {
                            Assertions.assertThat((Boolean) celda.getValor()).isTrue();
                        } else {
                            Assertions.assertThat((Boolean) celda.getValor()).isFalse();
                        }
                    } else if (celda.getValor() instanceof Double) {
                        Assertions.assertThat((Double) celda.getValor())
                                .isEqualTo(workbook.getSheetAt(0).getRow(fila).getCell(column).getNumericCellValue());
                    } else if (celda.getValor() instanceof Date) {
                        Assertions.assertThat((Date) celda.getValor())
                                .isEqualTo(workbook.getSheetAt(0).getRow(fila).getCell(column).getDateCellValue());
                    }
                }
            }

            tempFile.delete();
        } catch (ExcelException e) {
            Assert.fail();
        } catch (IOException e) {
            Assert.fail();
        }
    }
}
