package es.gossan.be.app.cc.almacen.business;

import static org.mockito.Mockito.when;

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
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.error.management.ClassIdEnum;
import es.gossan.be.error.management.ErrorManagement;
import es.gossan.be.error.management.GenericErrorEnum;
import es.gossan.be.security.GosSecurity;
import es.gossan.common.dto.app.cc.almacen.IVAlmacenCCDTO;
import es.gossan.common.dto.app.cc.almacen.IVArticulosCCDTO;
import es.gossan.common.dto.app.cc.almacen.IVOrdenListaCCDTO;
import es.gossan.common.dto.app.cc.almacen.IVOrdenesCCDTO;
import es.gossan.common.dto.app.cc.almacen.IVProveedorCCDTO;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;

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
    private static final String ARTICULOS = "articulos";
    private static final String COD_ORIGEN = "codOrigen";
    private static final String COD_DESTINO = "codDestino";

    private static final String PROVEEDOR = "proveedor";
    private static final String ALMACEN = "almacen";
    private static final String CLIENTE = "cliente";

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
    public void beforeCreateThrowApiExceptionWhenCodOrigenIsNull() {
        final IVOrdenesCCDTO dto = new IVOrdenesCCDTO();
        dto.setName(NAME);
        dto.setIndOrden(3);

        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), COD_ORIGEN);

        Throwable error = Assertions.catchThrowable(() -> iVOrdenesCCBusiness.beforeCreate(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0002.getCode(), COD_ORIGEN));
    }

    @Test
    public void beforeCreateThrowApiExceptionWhenCodDestinoIsNull() {
        final IVOrdenesCCDTO dto = new IVOrdenesCCDTO();
        dto.setName(NAME);
        dto.setIndOrden(3);
        dto.setCodOrigen(3L);

        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), COD_DESTINO);

        Throwable error = Assertions.catchThrowable(() -> iVOrdenesCCBusiness.beforeCreate(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0002.getCode(), COD_DESTINO));
    }

    @Test
    public void beforeCreateThrowApiExceptionWhenListaOrdenFecFinIsNull() throws BusinessException, RuleException, ApiException {
        final IVOrdenesCCDTO dto = new IVOrdenesCCDTO();
        dto.setName(NAME);
        dto.setIndOrden(3);
        dto.setCodOrigen(3L);
        dto.setCodDestino(3L);
        dto.setArticulos(listaArticulos);
        dto.getArticulos().add(articulo);
        dto.getArticulos().get(0).setFecFin(null);

        when(ivAlmacenCCBusiness.findById(new IVAlmacenCCDTO(dto.getCodOrigen()))).thenReturn(new IVAlmacenCCDTO());

        final String expectedMessage = ErrorManagement.exceptionMessage(ClassErrorEnum.ERROR_0001.getDescription());

        Throwable error = Assertions.catchThrowable(() -> iVOrdenesCCBusiness.beforeCreate(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0002.getCode(), ClassErrorEnum.ERROR_0001.getCode()));
    }

    @Test
    public void beforeCreateProveedorAlmacenThrowApiExceptionWhenCodOrigenNotFound() throws BusinessException, RuleException, ApiException {
        final IVOrdenesCCDTO dto = new IVOrdenesCCDTO();
        dto.setName(NAME);
        dto.setIndOrden(1);
        dto.setCodOrigen(3L);
        dto.setCodDestino(3L);
        dto.setArticulos(listaArticulos);
        dto.getArticulos().add(articulo);
        dto.getArticulos().get(0).setId(1L);
        dto.getArticulos().get(0).setFecFin(null);

        when(ivProveedorCCBusiness.findById(new IVProveedorCCDTO(dto.getCodOrigen()))).thenReturn(null);

        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0004.getDescription(), PROVEEDOR);

        Throwable error = Assertions.catchThrowable(() -> iVOrdenesCCBusiness.beforeCreate(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0004.getCode(), PROVEEDOR));
    }

    public void beforeCreateProveedorAlmacenThrowApiExceptionWhenCodDestinoNotFound() throws BusinessException, RuleException, ApiException {
        final IVOrdenesCCDTO dto = new IVOrdenesCCDTO();
        dto.setName(NAME);
        dto.setIndOrden(1);
        dto.setCodOrigen(3L);
        dto.setCodDestino(3L);
        dto.setArticulos(listaArticulos);
        dto.getArticulos().add(articulo);
        dto.getArticulos().get(0).setId(1L);
        dto.getArticulos().get(0).setFecFin(null);

        when(ivProveedorCCBusiness.findById(new IVProveedorCCDTO(dto.getCodOrigen()))).thenReturn(new IVProveedorCCDTO());
        when(ivAlmacenCCBusiness.findById(new IVAlmacenCCDTO(dto.getCodDestino()))).thenReturn(null);

        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0004.getDescription(), ALMACEN);

        Throwable error = Assertions.catchThrowable(() -> iVOrdenesCCBusiness.beforeCreate(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0004.getCode(), ALMACEN));
    }

    @Test
    public void beforeCreateAlmacenAlmacenThrowApiExceptionWhenCodOrigenNotFound() throws BusinessException, RuleException, ApiException {
        final IVOrdenesCCDTO dto = new IVOrdenesCCDTO();
        dto.setName(NAME);
        dto.setIndOrden(3);
        dto.setCodOrigen(3L);
        dto.setCodDestino(3L);
        dto.setArticulos(listaArticulos);
        dto.getArticulos().add(articulo);
        dto.getArticulos().get(0).setId(1L);
        dto.getArticulos().get(0).setFecFin(new Date());
        dto.getArticulos().get(0).setArticulo(new IVArticulosCCDTO());
        dto.getArticulos().get(0).getArticulo().setId(1L);
        dto.getArticulos().get(0).setNumUnidades(1.0);

        when(ivAlmacenCCBusiness.findById(new IVAlmacenCCDTO(dto.getCodOrigen()))).thenReturn(null);

        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0004.getDescription(), ALMACEN);

        Throwable error = Assertions.catchThrowable(() -> iVOrdenesCCBusiness.beforeCreate(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0004.getCode(), ALMACEN));
    }

    @Test
    public void beforeCreateAlmacenAlmacenThrowApiExceptionWhenCodDestinoNotFound() throws BusinessException, RuleException, ApiException {
        final IVOrdenesCCDTO dto = new IVOrdenesCCDTO();
        dto.setName(NAME);
        dto.setIndOrden(3);
        dto.setCodOrigen(3L);
        dto.setCodDestino(3L);
        dto.setArticulos(listaArticulos);
        dto.getArticulos().add(articulo);
        dto.getArticulos().get(0).setId(1L);
        dto.getArticulos().get(0).setFecFin(new Date());

        when(ivAlmacenCCBusiness.findById(new IVAlmacenCCDTO(dto.getCodOrigen()))).thenReturn(new IVAlmacenCCDTO());
        when(ivAlmacenCCBusiness.findById(new IVAlmacenCCDTO(dto.getCodDestino()))).thenReturn(null);

        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0004.getDescription(), ALMACEN);

        Throwable error = Assertions.catchThrowable(() -> iVOrdenesCCBusiness.beforeCreate(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0004.getCode(), ALMACEN));
    }

    @Test
    public void beforeCreateAlmacenClienteThrowApiExceptionWhenCodOrigenNotFound() throws BusinessException, RuleException, ApiException {
        final IVOrdenesCCDTO dto = new IVOrdenesCCDTO();
        dto.setName(NAME);
        dto.setIndOrden(2);
        dto.setCodOrigen(3L);
        dto.setCodDestino(3L);
        dto.setArticulos(listaArticulos);
        dto.getArticulos().add(articulo);
        dto.getArticulos().get(0).setId(1L);
        dto.getArticulos().get(0).setFecFin(null);

        when(ivAlmacenCCBusiness.findById(new IVAlmacenCCDTO(dto.getCodOrigen()))).thenReturn(null);

        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0004.getDescription(), ALMACEN);

        Throwable error = Assertions.catchThrowable(() -> iVOrdenesCCBusiness.beforeCreate(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0004.getCode(), ALMACEN));
    }

    @Test
    public void beforeCreateAlmacenClienteThrowApiExceptionWhenCodDestinoNotFound() throws BusinessException, RuleException, ApiException {
        final IVOrdenesCCDTO dto = new IVOrdenesCCDTO();
        dto.setName(NAME);
        dto.setIndOrden(2);
        dto.setCodOrigen(3L);
        dto.setCodDestino(3L);
        dto.setArticulos(listaArticulos);
        dto.getArticulos().add(articulo);
        dto.getArticulos().get(0).setId(1L);
        dto.getArticulos().get(0).setFecFin(new Date());

        when(ivAlmacenCCBusiness.findById(new IVAlmacenCCDTO(dto.getCodOrigen()))).thenReturn(new IVAlmacenCCDTO());
        when(clienteCCBusiness.findById(new ClienteCCDTO(dto.getCodDestino()))).thenReturn(null);

        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0004.getDescription(), CLIENTE);

        Throwable error = Assertions.catchThrowable(() -> iVOrdenesCCBusiness.beforeCreate(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0004.getCode(), CLIENTE));
    }

    @Test
    public void beforeCreateClienteAlmacenThrowApiExceptionWhenCodOrigenNotFound() throws BusinessException, RuleException, ApiException {
        final IVOrdenesCCDTO dto = new IVOrdenesCCDTO();
        dto.setName(NAME);
        dto.setIndOrden(5);
        dto.setCodOrigen(3L);
        dto.setCodDestino(3L);
        dto.setArticulos(listaArticulos);
        dto.getArticulos().add(articulo);
        dto.getArticulos().get(0).setId(1L);
        dto.getArticulos().get(0).setFecFin(null);

        when(clienteCCBusiness.findById(new ClienteCCDTO(dto.getCodOrigen()))).thenReturn(null);

        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0004.getDescription(), CLIENTE);

        Throwable error = Assertions.catchThrowable(() -> iVOrdenesCCBusiness.beforeCreate(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0004.getCode(), CLIENTE));
    }

    @Test
    public void beforeCreateClienteAlmacenThrowApiExceptionWhenCodDestinoNotFound() throws BusinessException, RuleException, ApiException {
        final IVOrdenesCCDTO dto = new IVOrdenesCCDTO();
        dto.setName(NAME);
        dto.setIndOrden(5);
        dto.setCodOrigen(3L);
        dto.setCodDestino(3L);
        dto.setArticulos(listaArticulos);
        dto.getArticulos().add(articulo);
        dto.getArticulos().get(0).setId(1L);
        dto.getArticulos().get(0).setFecFin(null);

        when(clienteCCBusiness.findById(new ClienteCCDTO(dto.getCodOrigen()))).thenReturn(new ClienteCCDTO());
        when(ivAlmacenCCBusiness.findById(new IVAlmacenCCDTO(dto.getCodDestino()))).thenReturn(null);

        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0004.getDescription(), ALMACEN);

        Throwable error = Assertions.catchThrowable(() -> iVOrdenesCCBusiness.beforeCreate(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0004.getCode(), ALMACEN));
    }

    @Test
    public void beforeCreateAlmacenBasuraThrowApiExceptionWhenCodOrigenNotFound() throws BusinessException, RuleException, ApiException {
        final IVOrdenesCCDTO dto = new IVOrdenesCCDTO();
        dto.setName(NAME);
        dto.setIndOrden(4);
        dto.setCodOrigen(3L);
        dto.setCodDestino(3L);
        dto.setArticulos(listaArticulos);
        dto.getArticulos().add(articulo);
        dto.getArticulos().get(0).setId(1L);
        dto.getArticulos().get(0).setFecFin(null);

        when(ivAlmacenCCBusiness.findById(new IVAlmacenCCDTO(dto.getCodOrigen()))).thenReturn(null);

        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0004.getDescription(), ALMACEN);

        Throwable error = Assertions.catchThrowable(() -> iVOrdenesCCBusiness.beforeCreate(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0004.getCode(), ALMACEN));
    }

    // afterCreate
    @Test
    public void afterCreateThrowApiExceptionWhenListaOrdenArticulosIsNull() {
        final IVOrdenesCCDTO dto = new IVOrdenesCCDTO();
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), ARTICULOS);

        Throwable error = Assertions.catchThrowable(() -> iVOrdenesCCBusiness.afterCreate(dto, dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0002.getCode(), ARTICULOS));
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
