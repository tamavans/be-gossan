package es.gossan.be.app.cc.almacen.business;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.assertj.core.api.Assertions;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import es.gossan.be.app.cc.almacen.business.IVOrdenesCCBusiness.ClassErrorEnum;
import es.gossan.be.app.cc.clientes.business.IClienteCCBusiness;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.error.management.ClassIdEnum;
import es.gossan.be.error.management.ErrorManagement;
import es.gossan.be.error.management.GenericErrorEnum;
import es.gossan.be.security.GosSecurity;
import es.gossan.common.dto.app.cc.almacen.IVOrdenListaCCDTO;
import es.gossan.common.dto.app.cc.almacen.IVOrdenesCCDTO;

@RunWith(MockitoJUnitRunner.class)
public class IVOrdenesCCBusinessTest {

    @InjectMocks
    private IVOrdenesCCBusiness iVOrdenesCCBusiness;

    @Mock
    private GosSecurity gosSecurity;

    @Mock
    private IIVAlmacenCCBusiness ivAlmacenCCBusiness;

    @Mock
    private IIVProveedorCCBusiness ivProveedorCCBusiness;

    @Mock
    private IIVOrdenListaCCBusiness ivOrdenListaCCBusiness;

    @Mock
    private IClienteCCBusiness clienteCCBusiness;

    @Mock
    private IIVStocksCCBusiness ivStocksCCBusiness;

    @Mock
    private IIVArticulosCCBusiness ivArticulosCCBusiness;

    private static final String NAME = "name";
    private static final String IND_ORDEN = "indOrden";
    private static final String ID = "id";

    private List<IVOrdenListaCCDTO> listaArticulos = new ArrayList<>();
    private IVOrdenListaCCDTO articulo = new IVOrdenListaCCDTO();

    // beforeCreate
    @Test
    public void beforeCreateThrowApiExceptionWhenDtoIsNull() {
        final IVOrdenesCCDTO dto = null;
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0001.getDescription());

        Throwable error = Assertions.catchThrowable(() -> iVOrdenesCCBusiness.beforeCreate(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0001.getCode()));
    }

    @Test
    public void beforeCreateThrowApiExceptionWhenNameIsBlank() {
        final IVOrdenesCCDTO dto = new IVOrdenesCCDTO();

        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), NAME);

        Throwable error = Assertions.catchThrowable(() -> iVOrdenesCCBusiness.beforeCreate(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0002.getCode(), NAME));
    }

    @Test
    public void beforeCreateThrowApiExceptionWhenIndOrdenIsNull() {
        final IVOrdenesCCDTO dto = new IVOrdenesCCDTO();
        dto.setName(NAME);

        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), IND_ORDEN);

        Throwable error = Assertions.catchThrowable(() -> iVOrdenesCCBusiness.beforeCreate(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0002.getCode(), IND_ORDEN));
    }

    @Test
    public void beforeCreateThrowApiExceptionWhenFecFinIsNull() {
        final IVOrdenesCCDTO dto = new IVOrdenesCCDTO();
        dto.setName(NAME);
        dto.setIndOrden(3);
        dto.setArticulos(listaArticulos);
        dto.getArticulos().add(articulo);
        dto.getArticulos().get(0).setFecFin(null);

        final String expectedMessage = ErrorManagement.exceptionMessage(ClassErrorEnum.ERROR_0001.getDescription());

        Throwable error = Assertions.catchThrowable(() -> iVOrdenesCCBusiness.beforeCreate(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0002.getCode(), ClassErrorEnum.ERROR_0001.getCode()));
    }

    // afterCreate
    @Test
    public void afterCreateThrowApiExceptionWhenArticulosIsNull() {
        final IVOrdenesCCDTO dto = new IVOrdenesCCDTO();
        final String expectedMessage = ErrorManagement.exceptionMessage(ClassErrorEnum.ERROR_0003.getDescription());

        Throwable error = Assertions.catchThrowable(() -> iVOrdenesCCBusiness.afterCreate(dto, dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0002.getCode(), ClassErrorEnum.ERROR_0003.getCode()));
    }

    // beforeModify
    @Test
    public void beforeModifyThrowApiExceptionWhenDtoIsNull() {
        final IVOrdenesCCDTO dto = null;
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0001.getDescription());

        Throwable error = Assertions.catchThrowable(() -> iVOrdenesCCBusiness.beforeModify(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0001.getCode()));
    }

    @Test
    public void beforeModifyThrowApiExceptionWhenIdIsBlank() {
        final IVOrdenesCCDTO dto = new IVOrdenesCCDTO();

        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), ID);

        Throwable error = Assertions.catchThrowable(() -> iVOrdenesCCBusiness.beforeModify(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0002.getCode(), NAME));
    }

    @Test
    public void beforeModifyThrowApiExceptionWhenNameIsBlank() {
        final IVOrdenesCCDTO dto = new IVOrdenesCCDTO();
        dto.setId(1L);

        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), NAME);

        Throwable error = Assertions.catchThrowable(() -> iVOrdenesCCBusiness.beforeModify(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0002.getCode(), NAME));
    }

    @Test
    public void beforeModifyThrowApiExceptionWhenIndOrdenIsNull() {
        final IVOrdenesCCDTO dto = new IVOrdenesCCDTO();
        dto.setId(1L);
        dto.setName(NAME);

        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), IND_ORDEN);

        Throwable error = Assertions.catchThrowable(() -> iVOrdenesCCBusiness.beforeModify(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0002.getCode(), IND_ORDEN));
    }

    @Test
    public void beforeModifyThrowApiExceptionWhenFecFinIsNotNull() {
        final IVOrdenesCCDTO dto = new IVOrdenesCCDTO();
        dto.setId(1L);
        dto.setName(NAME);
        dto.setIndOrden(1);
        dto.setFecFin(new Date());

        final String expectedMessage = ErrorManagement.exceptionMessage(ClassErrorEnum.ERROR_0002.getDescription());

        Throwable error = Assertions.catchThrowable(() -> iVOrdenesCCBusiness.beforeModify(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0002.getCode(), ClassErrorEnum.ERROR_0002.getCode()));
    }
}
