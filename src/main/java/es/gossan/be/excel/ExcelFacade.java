package es.gossan.be.excel;

import java.io.IOException;

import org.apache.commons.collections.CollectionUtils;
import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.core.exceptions.BusinessErrorCode;
import es.gossan.be.excel.dto.LibroExcelDTO;
import es.gossan.excel.exception.ExcelException;

@Component("excelFacade")
@RequestScope
public class ExcelFacade implements IExcelFacade {

    /**
     * 
     */
    private static final long serialVersionUID = 6245513583993374655L;

    /**
     * {@inheritDoc}
     */
    public byte[] exportarExcel(LibroExcelDTO libroExcel) throws ExcelException {
        if (libroExcel == null || CollectionUtils.isEmpty(libroExcel.getListaHojas())) {
            throw new ExcelException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode());
        }

        try {
            SimpleWriterExcel simpleWriterExcel = new SimpleWriterExcel();
            return simpleWriterExcel.write(libroExcel);
        } catch (IOException e) {
            throw new ExcelException("Error al crear excel ", e);
        }

    }

}
