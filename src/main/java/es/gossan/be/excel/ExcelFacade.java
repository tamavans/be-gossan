package es.gossan.be.excel;

import java.io.IOException;

import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.core.exceptions.BusinessErrorCode;
import es.gossan.be.excel.dto.LibroExcelDTO;
import es.gossan.common.dto.app.ge.query.ResultadosQuery;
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
    public byte[] exportarExcel(ResultadosQuery request) throws ExcelException {
        if (request == null) {
            throw new ExcelException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode());
        }

        try {
            LibroExcelDTO librosExcel = ParserResultadosQueryToLibroExcelDTOEnum.INSTANCE.toLibroExcelDTO(request);

            return SimpleWriterExcel.INSTANCE.write(librosExcel);
        } catch (IOException e) {
            throw new ExcelException("Error al crear excel ", e);
        }

    }

}
