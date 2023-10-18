package es.gossan.be.app.cc.almacen.business;

import org.assertj.core.api.Assertions;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import es.gossan.be.app.cc.almacen.mapper.IVOrdenListaCCMapper;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.error.management.ClassIdEnum;
import es.gossan.be.error.management.ErrorManagement;
import es.gossan.be.error.management.GenericErrorEnum;
import es.gossan.common.dto.app.cc.almacen.IVArticulosCCDTO;
import es.gossan.common.dto.app.cc.almacen.IVOrdenListaCCDTO;

@RunWith(MockitoJUnitRunner.class)
public class IVOrdenListaCCBusinessTest {

    @InjectMocks
    private IVOrdenListaCCBusiness iVOrdenListaCCBusiness;

    @Mock
    private IIVStocksCCBusiness ivStocksCCBusiness;

    @Mock
    private IVOrdenListaCCMapper ivOrdenListaCCMapper;

    private static final String ARTICULO = "articulo";
    private static final String ARTICULO_ID = "articulo.id";
    private static final String COD_SEQ = "CodSeq";

    private IVArticulosCCDTO articulo = new IVArticulosCCDTO();

    // beforeCreate
    @Test
    public void beforeCreateThrowApiExceptionWhenDtoIsNull() {
        final IVOrdenListaCCDTO dto = null;
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0001.getDescription());

        Throwable error = Assertions.catchThrowable(() -> iVOrdenListaCCBusiness.beforeCreate(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0001.getCode()));
    }

    @Test
    public void beforeCreateThrowApiExceptionWhenArticuloIsNull() {
        final IVOrdenListaCCDTO dto = new IVOrdenListaCCDTO();

        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), ARTICULO);

        Throwable error = Assertions.catchThrowable(() -> iVOrdenListaCCBusiness.beforeCreate(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0002.getCode(), ARTICULO));
    }

    @Test
    public void beforeCreateThrowApiExceptionWhenArticuloIdIsNull() {
        final IVOrdenListaCCDTO dto = new IVOrdenListaCCDTO();
        dto.setArticulo(articulo);

        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), ARTICULO_ID);

        Throwable error = Assertions.catchThrowable(() -> iVOrdenListaCCBusiness.beforeCreate(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0002.getCode(), ARTICULO_ID));
    }

    // beforeModify
    @Test
    public void beforeModifyThrowApiExceptionWhenDtoIsNull() {
        final IVOrdenListaCCDTO dto = null;
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0001.getDescription());

        Throwable error = Assertions.catchThrowable(() -> iVOrdenListaCCBusiness.beforeModify(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0001.getCode()));
    }

    @Test
    public void beforeModifyThrowApiExceptionWhenCodSeqIsNull() {
        final IVOrdenListaCCDTO dto = new IVOrdenListaCCDTO();

        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), COD_SEQ);

        Throwable error = Assertions.catchThrowable(() -> iVOrdenListaCCBusiness.beforeModify(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0002.getCode(), COD_SEQ));
    }
}
