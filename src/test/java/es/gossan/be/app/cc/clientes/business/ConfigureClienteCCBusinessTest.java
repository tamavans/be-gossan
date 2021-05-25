package es.gossan.be.app.cc.clientes.business;

import static org.junit.Assert.assertNotNull;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.when;

import java.sql.SQLException;
import java.util.Collections;
import java.util.Date;

import org.apache.commons.lang3.StringUtils;
import org.assertj.core.api.Assertions;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import es.gossan.be.app.cc.clientes.mapper.ClienteCCMapper;
import es.gossan.be.config.ContextApp;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.GossanMapperException;
import es.gossan.be.security.GosSecurity;
import es.gossan.be.system.param.business.IParamGSBusiness;
import es.gossan.be.test.utils.UserTestHelper;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.app.cc.clientes.DireccionClienteCCDTO;
import es.gossan.common.dto.app.cc.clientes.TipoCliente;
import es.gossan.common.dto.app.co.cobros.FormaPagoCODTO;
import es.gossan.common.dto.app.ge.direccion.DireccionCCDTO;
import es.gossan.common.dto.app.ge.direccion.TipoDireccionCCDTO;
import es.gossan.common.dto.app.ge.direccion.TipoDireccionEnum;
import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.app.gs.param.ParamGSDTO;
import es.gossan.common.dto.security.DomainDTO;
import es.gossan.common.utils.Constantes;
import es.gossan.common.utils.security.GosPermisosEnum;

@RunWith(MockitoJUnitRunner.class)
public class ConfigureClienteCCBusinessTest {

    private static final long CUSTOMER_ID = 1l;
    private static final long CUSTOMER_COD_SEQ = 1l;

    @InjectMocks
    private ConfigureClienteCCBusinessImpl configureClienteCCBusinessImpl;

    @Mock
    private GosSecurity gosSecurity;

    @Mock
    private ContextApp contextApp;

    @Mock
    private ClienteCCMapper clienteCCDAO;
    @Mock
    private IParamGSBusiness paramGSBusiness;

    
    @Before
    public void setUp() {
        when(contextApp.getUser()).thenReturn(UserTestHelper.build.user());
    }

    @Test
    public void should_setDefault_When_setupNew() throws BusinessException, SQLException, GossanMapperException {
        // given
        final ClienteCCDTO dto = new ClienteCCDTO();
        given(clienteCCDAO.nextId()).willReturn(CUSTOMER_ID);

        // when
        configureClienteCCBusinessImpl.setUpForNew(dto);

        // then
        Assertions.assertThat(dto.getId()).isEqualTo(CUSTOMER_ID);
        Assertions.assertThat(dto.getCodSec()).isEqualTo(CUSTOMER_COD_SEQ);

        assertNotNull(dto.getFecAlta());
        assertNotNull(dto.getFecDesde());

        Assertions.assertThat(dto.getIndActuacion()).isEqualTo(0);
        Assertions.assertThat(dto.getIndAlta()).isEqualTo(0);

        Assertions.assertThat(dto.getIndFacturable()).isEqualTo(1);
        Assertions.assertThat(dto.getCodTipcliente()).isEqualTo(TipoCliente.SIN_HIJOS.getValue());

        Assertions.assertThat(dto.getNumDiasvenc()).isEqualTo("1");
        assertNotNull(dto.getCodPassTokenSave());

        dto.setTxtIndfiscal(StringUtils.upperCase(StringUtils.trim(dto.getTxtIndfiscal())));

    }

    @Test
    public void should_setDefaultNacionalidad_When_setupNew() throws BusinessException, SQLException, GossanMapperException {
        // given
        final ClienteCCDTO dto = new ClienteCCDTO();
        dto.setNacionalidad(null);
        
        given(clienteCCDAO.nextId()).willReturn(CUSTOMER_ID);

        // when
        configureClienteCCBusinessImpl.setUpForNew(dto);

        // then
        assertNotNull(dto.getNacionalidad());
        Assertions.assertThat(dto.getNacionalidad().getId()).isEqualTo(Constantes.Direcciones.PAIS_ESP);
    }

    @Test(expected = BusinessException.class)
    public void should_throwBusiness_When_setupNewWithDaoGossanMapperEx() throws BusinessException, SQLException, GossanMapperException {
        // given
        final ClienteCCDTO dto = new ClienteCCDTO();

        // when
        when(clienteCCDAO.nextId()).thenThrow(new GossanMapperException());

        configureClienteCCBusinessImpl.setUpForNew(dto);
    }

    @Test(expected = BusinessException.class)
    public void should_throwBusiness_When_setupNewWithDaoSQLException() throws BusinessException, SQLException, GossanMapperException {
        // given
        final ClienteCCDTO dto = new ClienteCCDTO();
        
        // when
        when(clienteCCDAO.nextId()).thenThrow(new SQLException());

        configureClienteCCBusinessImpl.setUpForNew(dto);
    }

    @Test
    public void should_cleanNumFormaPago_When_setupNewWithDashN19() throws BusinessException, SQLException, GossanMapperException {
        // given
        final ClienteCCDTO dto = new ClienteCCDTO();
        dto.setId(CUSTOMER_ID);
        dto.setFormapago(new FormaPagoCODTO());
        dto.getFormapago().setCodN19(22);
        dto.setTxtNumformatopago("3936-8280-62-7074393189");
        final String expected = "39368280627074393189";

        configureClienteCCBusinessImpl.setUpForNew(dto);

        // then
        Assertions.assertThat(dto.getTxtNumformatopago()).isEqualTo(expected);

    }

    @Test
    public void should_setExpected_When_setupNewWithId() throws BusinessException, SQLException, GossanMapperException {
        // given
        final long expected = 34l;
        final ClienteCCDTO dto = new ClienteCCDTO(expected);
        dto.setModoCodigoCliente(Boolean.TRUE);
        // when
        configureClienteCCBusinessImpl.setUpForNew(dto);
        // then
        Assertions.assertThat(dto.getId()).isEqualTo(expected);

    }

    @Test
    public void should_setDefult_When_setupNewWithIdModoCodeOff() throws BusinessException, SQLException, GossanMapperException {
        // given
        final long id = 34l;
        final ClienteCCDTO dto = new ClienteCCDTO(id);
        dto.setModoCodigoCliente(Boolean.FALSE);
        given(clienteCCDAO.nextId()).willReturn(CUSTOMER_ID);

        // when
        configureClienteCCBusinessImpl.setUpForNew(dto);

        // then
        Assertions.assertThat(dto.getId()).isEqualTo(CUSTOMER_ID);

    }
    
    @Test
    public void should_setSecuenceId_When_setupNewWithIdModoCodeOffAndSecuenceIsActive() throws BusinessException, SQLException, GossanMapperException {
        // given
        final long id = 34l;
        final ClienteCCDTO dto = new ClienteCCDTO(id);
        dto.setModoCodigoCliente(Boolean.FALSE);
        given(clienteCCDAO.secuenceId()).willReturn(CUSTOMER_ID);
        ParamGSDTO param = new ParamGSDTO();
        param.setValor("1");
        given(paramGSBusiness.obtenerParametro(FinalParamGSEnum.CC_CLIENTE_SECUENCE)).willReturn(param);

        // when
        configureClienteCCBusinessImpl.setUpForNew(dto);

        // then
        Assertions.assertThat(dto.getId()).isEqualTo(CUSTOMER_ID);

    }

    @Test
    public void should_respect_When_setupNewIndFacturable() throws BusinessException, SQLException, GossanMapperException {
        // given
        final ClienteCCDTO dto = new ClienteCCDTO();
        dto.setIndFacturable(0);
        given(clienteCCDAO.nextId()).willReturn(CUSTOMER_ID);

        // when
        configureClienteCCBusinessImpl.setUpForNew(dto);

        // then
        Assertions.assertThat(dto.getIndFacturable()).isEqualTo(0);

    }

    @Test
    public void should_withChild_When_setupNewWithChild() throws BusinessException, SQLException, GossanMapperException {
        // given
        final ClienteCCDTO dto = new ClienteCCDTO();
        dto.setCodTipcliente(TipoCliente.CON_HIJOS.getValue());
        given(clienteCCDAO.nextId()).willReturn(CUSTOMER_ID);

        // when
        configureClienteCCBusinessImpl.setUpForNew(dto);

        // then
        Assertions.assertThat(dto.getCodTipcliente()).isEqualTo(TipoCliente.CON_HIJOS.getValue());

    }

    @Test
    public void should_getSetDomian_When_setupNew() throws BusinessException, SQLException, GossanMapperException {
        // given
        final ClienteCCDTO dto = new ClienteCCDTO();
        dto.setDomain(33l);
        final long expected = 33l;
        given(clienteCCDAO.nextId()).willReturn(CUSTOMER_ID);

        // when
        configureClienteCCBusinessImpl.setUpForNew(dto);

        // then
        Assertions.assertThat(dto.getDomain()).isEqualTo(expected);
    }

    @Test
    public void should_getFirstDomian_When_setupNewNoDefaultDomain() throws BusinessException, SQLException, GossanMapperException {
        // given
        final ClienteCCDTO dto = new ClienteCCDTO();
        final DomainDTO dominio1 = new DomainDTO();
        dominio1.setId(33l);
        final DomainDTO dominio2 = new DomainDTO();
        dominio2.setId(2l);
        given(clienteCCDAO.nextId()).willReturn(CUSTOMER_ID);

        // when
        when(contextApp.getUser()).thenReturn(UserTestHelper.build.userWithDomain(java.util.Arrays.asList(dominio1, dominio2)));
        configureClienteCCBusinessImpl.setUpForNew(dto);

        // then
        Assertions.assertThat(dto.getDomain()).isEqualTo(dominio1.getId());
    }

    @Test
    public void should_getUserDomian_When_setupNewDefaultDomain() throws BusinessException, SQLException, GossanMapperException {
        // given
        final ClienteCCDTO dto = new ClienteCCDTO();
        final DomainDTO dominio = new DomainDTO();
        dominio.setId(33l);
        dominio.setDf(1);
        given(clienteCCDAO.nextId()).willReturn(CUSTOMER_ID);

        // when
        when(contextApp.getUser()).thenReturn(UserTestHelper.build.userWithDomain(Collections.singletonList(dominio)));
        configureClienteCCBusinessImpl.setUpForNew(dto);

        // then
        Assertions.assertThat(dto.getDomain()).isEqualTo(dominio.getId());
    }

    @Test
    public void should_cleanField_When_setupNewWithSpaces() throws BusinessException, SQLException, GossanMapperException {
        // given
        final String badField = "      ";
        final ClienteCCDTO dto = new ClienteCCDTO();
        dto.setTxtNombre(badField);
        dto.setTxtApellido(badField);
        dto.setTxtLastApellido(badField);
        dto.setTxtEmail(badField);
        dto.setTxtIndfiscal(" 12345678z ");
        final String expectedIdFiscal = "12345678Z";

        given(clienteCCDAO.nextId()).willReturn(CUSTOMER_ID);

        // when
        configureClienteCCBusinessImpl.setUpForNew(dto);

        // then
        Assertions.assertThat(dto.getTxtNombre()).isBlank();
        Assertions.assertThat(dto.getTxtApellido()).isBlank();
        Assertions.assertThat(dto.getTxtLastApellido()).isBlank();
        Assertions.assertThat(dto.getTxtEmail()).isBlank();
        Assertions.assertThat(dto.getTxtIndfiscal()).isEqualTo(expectedIdFiscal);
    }

    @Test
    public void should_cleanField_When_setupUpdateWithSpaces() throws BusinessException, SQLException, GossanMapperException {
        // given
        given(gosSecurity.tienePermiso(GosPermisosEnum.VER_CCC)).willReturn(true);

        final String badField = "      ";
        final ClienteCCDTO dto = new ClienteCCDTO();
        dto.setTxtNombre(badField);
        dto.setTxtApellido(badField);
        dto.setTxtLastApellido(badField);
        dto.setTxtEmail(badField);
        dto.setTxtIndfiscal(" 12345678z ");
        final String expectedIdFiscal = "12345678Z";

        // when
        configureClienteCCBusinessImpl.setUpForUpdate(dto, dto);

        // then
        Assertions.assertThat(dto.getTxtNombre()).isBlank();
        Assertions.assertThat(dto.getTxtApellido()).isBlank();
        Assertions.assertThat(dto.getTxtLastApellido()).isBlank();
        Assertions.assertThat(dto.getTxtEmail()).isBlank();
        Assertions.assertThat(dto.getTxtIndfiscal()).isEqualTo(expectedIdFiscal);
    }

    @Test
    public void should_cleanNumFormaPago_When_setupUpdateWithDashN19() throws BusinessException, SQLException, GossanMapperException {
        // given
        given(gosSecurity.tienePermiso(GosPermisosEnum.VER_CCC)).willReturn(true);

        final ClienteCCDTO dto = new ClienteCCDTO();
        dto.setId(CUSTOMER_ID);
        dto.setFormapago(new FormaPagoCODTO());
        dto.getFormapago().setCodN19(22);
        dto.setTxtNumformatopago("3936-8280-62-7074393189");
        final String expected = "39368280627074393189";

        configureClienteCCBusinessImpl.setUpForUpdate(dto, dto);

        // then
        Assertions.assertThat(dto.getTxtNumformatopago()).isEqualTo(expected);

    }

    @Test
    public void should_invoiceAddress_When_setupUpdateWithAddress() throws BusinessException, SQLException, GossanMapperException {
        // given
        given(gosSecurity.tienePermiso(GosPermisosEnum.VER_CCC)).willReturn(true);

        final ClienteCCDTO dto = new ClienteCCDTO();
        dto.setId(CUSTOMER_ID);
        final DireccionCCDTO dirFacturacion = new DireccionCCDTO(56l);
        dirFacturacion.setTipoDireccion(new TipoDireccionCCDTO(TipoDireccionEnum.FACTURACION.getValor()));
        final DireccionCCDTO dirInstalacion = new DireccionCCDTO(34l);
        dirInstalacion.setTipoDireccion(new TipoDireccionCCDTO(TipoDireccionEnum.INSTALACION.getValor()));

        dto.setDirecciones(java.util.Arrays.asList(new DireccionClienteCCDTO(dto, dirFacturacion), new DireccionClienteCCDTO(dto, dirInstalacion)));

        configureClienteCCBusinessImpl.setUpForUpdate(dto, dto);

        // then
        Assertions.assertThat(dto.getDireccion().getId()).isEqualTo(dirFacturacion.getId());

    }

    @Test
    public void should_sameTipCliente_When_setupUpdateWithEntity() throws BusinessException, SQLException, GossanMapperException {
        // given
        final ClienteCCDTO dto = new ClienteCCDTO();
        dto.setId(CUSTOMER_ID);
        dto.setCodTipcliente(null);

        given(gosSecurity.tienePermiso(GosPermisosEnum.VER_CCC)).willReturn(true);

        final ClienteCCDTO entity = new ClienteCCDTO();
        entity.setCodTipcliente(1l);

        configureClienteCCBusinessImpl.setUpForUpdate(dto, entity);

        // then
        Assertions.assertThat(entity.getCodTipcliente()).isEqualTo(dto.getCodTipcliente());
    }

    @Test
    public void should_overrideIBAN_When_setupUpdateWithEntityWithinPermission() throws BusinessException, SQLException, GossanMapperException {
        // given
        final ClienteCCDTO dto = new ClienteCCDTO();
        dto.setId(CUSTOMER_ID);
        given(gosSecurity.tienePermiso(GosPermisosEnum.VER_CCC)).willReturn(false);

        final ClienteCCDTO entity = new ClienteCCDTO();
        entity.setTxtNumformatopago("ES7515581212017108622711");
        entity.setFecHastaNumFormatoPago(new Date());

        configureClienteCCBusinessImpl.setUpForUpdate(dto, entity);

        // then
        Assertions.assertThat(dto.getTxtNumformatopago()).isEqualTo(entity.getTxtNumformatopago());
        Assertions.assertThat(dto.getFecHastaNumFormatoPago()).isEqualTo(entity.getFecHastaNumFormatoPago());
    }
}
