package es.gossan.be.app.cc.clientes.business;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;

import java.sql.SQLException;
import java.util.Collections;
import java.util.UUID;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import es.gossan.be.app.cc.clientes.mapper.ClienteCCMapper;
import es.gossan.be.app.cl.business.IBlackListCLBusiness;
import es.gossan.be.app.co.cobros.business.IFormaPagoCOBusiness;
import es.gossan.be.app.it.intranet.business.IUserIntranetBusiness;
import es.gossan.be.app.st.personalizacion.validaciones.ValidarEntidades;
import es.gossan.be.config.ContextApp;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessErrorCode;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.GossanMapperException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.security.GosSecurity;
import es.gossan.be.system.param.business.IParamGSBusiness;
import es.gossan.be.test.utils.ClienteTestHelper;
import es.gossan.be.test.utils.DireccionesTestHelper;
import es.gossan.be.test.utils.UserTestHelper;
import es.gossan.common.dto.app.bi.facturacion.CatImpositivaBIDTO;
import es.gossan.common.dto.app.bi.facturacion.CiclosBIDTO;
import es.gossan.common.dto.app.cc.callcenter.BlackListCLDTO;
import es.gossan.common.dto.app.cc.clientes.CATClienteDTO;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.app.cc.clientes.DireccionClienteCCDTO;
import es.gossan.common.dto.app.cc.clientes.TipoIdentificacionEnum;
import es.gossan.common.dto.app.cc.clientes.TipoIdentificadorCCDTO;
import es.gossan.common.dto.app.co.cobros.FormaPagoCODTO;
import es.gossan.common.dto.app.ge.TipoImpresionGEDTO;
import es.gossan.common.dto.app.ge.direccion.PaisGEDTO;
import es.gossan.common.dto.app.ge.direccion.TipoDireccionEnum;
import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.app.it.intranet.UserIntranetDTO;
import es.gossan.common.dto.security.DomainDTO;
import es.gossan.common.utils.Constantes;
import es.gossan.common.utils.IUtilsMessages;
import es.gossan.common.utils.security.GosPermisosEnum;

@RunWith(MockitoJUnitRunner.class)
public class ValidarClienteCCBusinessTest {

    @InjectMocks
    private ValidarClienteCCBusinessImpl validarClienteCCBusinessImpl;

    @Mock
    private ContextApp contextApp;

    @Mock
    private ClienteCCMapper dao;

    @Mock
    private IUserIntranetBusiness userIntranetBusiness;

    @Mock
    private GosSecurity gosSecurity;

    @Mock
    private IUtilsMessages utilsMessages;

    @Mock
    private ValidarEntidades<ClienteCCDTO> validarEntidadesClientes;

    @Mock
    private IFormaPagoCOBusiness formaPagoCOBusiness;

    @Mock
    private IBlackListCLBusiness blackListCLBusiness;

    @Mock
    private IParamGSBusiness paramGSBusiness;

    @Before
    public void setUp() throws Exception {
        // when(contextApp.getUser()).thenReturn(UserTestHelper.build.user());
        final FormaPagoCODTO formaPago = new FormaPagoCODTO(1l);
        formaPago.setCodN19(0);
        when(formaPagoCOBusiness.findById(any(FormaPagoCODTO.class))).thenReturn(formaPago);

    }

    @Test(expected = RuleException.class)
    public void should_RuleException_When_CheckCliente_noName()
            throws RuleException, BusinessException, SQLException, GossanMapperException, ApiException {
        // given
        final ClienteCCDTO dto = ClienteTestHelper.build.createValid();
        dto.setTxtApellido(null);
        dto.setTxtNombre(null);
        dto.setTxtLastApellido(null);
        // when
        validarClienteCCBusinessImpl.checkCliente(dto);
    }

    @Test(expected = RuleException.class)
    public void should_RuleException_When_CheckCliente_noFiscalId()
            throws RuleException, BusinessException, SQLException, GossanMapperException, ApiException {
        // given
        final ClienteCCDTO dto = ClienteTestHelper.build.createValid();
        dto.setTxtIndfiscal(null);
        // when
        validarClienteCCBusinessImpl.checkCliente(dto);
    }

    @Test(expected = RuleException.class)
    public void should_RuleException_When_CheckCliente_noTypeFiscalId()
            throws RuleException, BusinessException, SQLException, GossanMapperException, ApiException {
        // given
        final ClienteCCDTO dto = ClienteTestHelper.build.createValid();
        dto.setTipoIdentificador(null);

        // when
        validarClienteCCBusinessImpl.checkCliente(dto);
    }

    @Test(expected = RuleException.class)
    public void should_RuleException_When_CheckCliente_NIFnoValidFiscalId()
            throws RuleException, BusinessException, SQLException, GossanMapperException, ApiException {
        // given
        final ClienteCCDTO dto = ClienteTestHelper.build.createValid();
        dto.setTxtIndfiscal("345678");
        dto.setTipoIdentificador(new TipoIdentificadorCCDTO(TipoIdentificacionEnum.NIF.getValue(), null));
        // when
        validarClienteCCBusinessImpl.checkCliente(dto);
    }

    @Test(expected = RuleException.class)
    public void should_RuleException_When_CheckCliente_NIF_sinNacionalidad()
            throws RuleException, BusinessException, SQLException, GossanMapperException, ApiException {
        // given
        final ClienteCCDTO dto = ClienteTestHelper.build.createValid();
        dto.setTxtIndfiscal("06841681D");
        dto.setNacionalidad(null);
        dto.setTipoIdentificador(new TipoIdentificadorCCDTO(TipoIdentificacionEnum.NIF.getValue(), null));
        // when
        validarClienteCCBusinessImpl.checkCliente(dto);
    }

    @Test(expected = RuleException.class)
    public void should_RuleException_When_CheckCliente_NIF_ConNacionalidadNOEsp()
            throws RuleException, BusinessException, SQLException, GossanMapperException, ApiException {
        // given
        final ClienteCCDTO dto = ClienteTestHelper.build.createValid();
        dto.setTxtIndfiscal("06841681D");
        dto.setNacionalidad(new PaisGEDTO(-999l));
        dto.setTipoIdentificador(new TipoIdentificadorCCDTO(TipoIdentificacionEnum.NIF.getValue(), null));
        // when
        validarClienteCCBusinessImpl.checkCliente(dto);
    }

    @Test(expected = RuleException.class)
    public void should_RuleException_When_CheckCliente_DNInoValidFiscalId()
            throws RuleException, BusinessException, SQLException, GossanMapperException, ApiException {
        // given
        final ClienteCCDTO dto = ClienteTestHelper.build.createValid();
        dto.setTxtIndfiscal("345678");
        dto.setTipoIdentificador(new TipoIdentificadorCCDTO(TipoIdentificacionEnum.DNI.getValue(), null));
        // when
        validarClienteCCBusinessImpl.checkCliente(dto);
    }

    @Test
    public void should_passValidation_When_CheckCliente_DNInoValidFiscalId_AndDisableActive()
            throws RuleException, BusinessException, SQLException, GossanMapperException, ApiException {
        // given
        final ClienteCCDTO dto = ClienteTestHelper.build.createValid();
        dto.setTxtIndfiscal("345678");
        dto.setTipoIdentificador(new TipoIdentificadorCCDTO(TipoIdentificacionEnum.DNI.getValue(), null));

        given(paramGSBusiness.obtenerValor(FinalParamGSEnum.BE_DESHABILITAR_VALIDACION_FISCAL)).willReturn(UUID.randomUUID().toString());

        // when
        validarClienteCCBusinessImpl.checkCliente(dto);
    }

    @Test(expected = RuleException.class)
    public void should_RuleException_When_CheckCliente_DNI_sinNacionalidad()
            throws RuleException, BusinessException, SQLException, GossanMapperException, ApiException {
        // given
        final ClienteCCDTO dto = ClienteTestHelper.build.createValid();
        dto.setTxtIndfiscal("06841681D");
        dto.setNacionalidad(null);
        dto.setTipoIdentificador(new TipoIdentificadorCCDTO(TipoIdentificacionEnum.DNI.getValue(), null));
        // when
        validarClienteCCBusinessImpl.checkCliente(dto);
    }

    @Test(expected = RuleException.class)
    public void should_RuleException_When_CheckCliente_DNI_ConNacionalidadNOEsp()
            throws RuleException, BusinessException, SQLException, GossanMapperException, ApiException {
        // given
        final ClienteCCDTO dto = ClienteTestHelper.build.createValid();
        dto.setTxtIndfiscal("06841681D");
        dto.setNacionalidad(new PaisGEDTO(-999l));
        dto.setTipoIdentificador(new TipoIdentificadorCCDTO(TipoIdentificacionEnum.DNI.getValue(), null));
        // when
        validarClienteCCBusinessImpl.checkCliente(dto);
    }

    @Test(expected = RuleException.class)
    public void should_RuleException_When_CheckCliente_CIFnoValidFiscalId()
            throws RuleException, BusinessException, SQLException, GossanMapperException, ApiException {
        // given
        final ClienteCCDTO dto = ClienteTestHelper.build.createValid();
        dto.setTxtIndfiscal("345678");
        dto.setTipoIdentificador(new TipoIdentificadorCCDTO(TipoIdentificacionEnum.CIF.getValue(), null));
        // when
        validarClienteCCBusinessImpl.checkCliente(dto);
    }

    @Test(expected = RuleException.class)
    public void should_RuleException_When_CheckCliente_CIF_sinNacionalidad()
            throws RuleException, BusinessException, SQLException, GossanMapperException, ApiException {
        // given
        final ClienteCCDTO dto = ClienteTestHelper.build.createValid();
        dto.setTxtIndfiscal("D81423691");
        dto.setNacionalidad(null);
        dto.setTipoIdentificador(new TipoIdentificadorCCDTO(TipoIdentificacionEnum.CIF.getValue(), null));
        // when
        validarClienteCCBusinessImpl.checkCliente(dto);
    }

    @Test(expected = RuleException.class)
    public void should_RuleException_When_CheckCliente_CIF_ConNacionalidadNOEsp()
            throws RuleException, BusinessException, SQLException, GossanMapperException, ApiException {
        // given
        final ClienteCCDTO dto = ClienteTestHelper.build.createValid();
        dto.setTxtIndfiscal("D81423691");
        dto.setNacionalidad(new PaisGEDTO(-999l));
        dto.setTipoIdentificador(new TipoIdentificadorCCDTO(TipoIdentificacionEnum.CIF.getValue(), null));
        // when
        validarClienteCCBusinessImpl.checkCliente(dto);
    }

    @Test(expected = RuleException.class)
    public void should_RuleException_When_CheckCliente_NIE_noValidFiscalId()
            throws RuleException, BusinessException, SQLException, GossanMapperException, ApiException {
        // given
        final ClienteCCDTO dto = ClienteTestHelper.build.createValid();
        dto.setTxtIndfiscal("345678");
        dto.setTipoIdentificador(new TipoIdentificadorCCDTO(TipoIdentificacionEnum.NIE.getValue(), null));
        // when
        validarClienteCCBusinessImpl.checkCliente(dto);
    }

    @Test(expected = RuleException.class)
    public void should_RuleException_When_CheckCliente_NIE_sinNacionalidad()
            throws RuleException, BusinessException, SQLException, GossanMapperException, ApiException {
        // given
        final ClienteCCDTO dto = ClienteTestHelper.build.createValid();
        dto.setTxtIndfiscal("X8628983G");
        dto.setNacionalidad(null);
        dto.setTipoIdentificador(new TipoIdentificadorCCDTO(TipoIdentificacionEnum.NIE.getValue(), null));
        // when
        validarClienteCCBusinessImpl.checkCliente(dto);
    }

    @Test(expected = RuleException.class)
    public void should_RuleException_When_CheckCliente_NIE_ConNacionalidadNOEsp()
            throws RuleException, BusinessException, SQLException, GossanMapperException, ApiException {
        // given
        final ClienteCCDTO dto = ClienteTestHelper.build.createValid();
        dto.setTxtIndfiscal("X8628983G");
        dto.setNacionalidad(new PaisGEDTO(Constantes.Direcciones.PAIS_ESP));
        dto.setTipoIdentificador(new TipoIdentificadorCCDTO(TipoIdentificacionEnum.NIE.getValue(), null));
        // when
        validarClienteCCBusinessImpl.checkCliente(dto);
    }

    @Test(expected = RuleException.class)
    public void should_RuleException_When_CheckCliente_CatClienteIsNull()
            throws RuleException, BusinessException, SQLException, GossanMapperException, ApiException {
        // given
        final ClienteCCDTO dto = ClienteTestHelper.build.createValid();
        dto.setCatCliente(null);
        // when
        validarClienteCCBusinessImpl.checkCliente(dto);
    }

    @Test(expected = RuleException.class)
    public void should_RuleException_When_CheckCliente_CatClienteIsEmpty()
            throws RuleException, BusinessException, SQLException, GossanMapperException, ApiException {
        // given
        final ClienteCCDTO dto = ClienteTestHelper.build.createValid();
        dto.setCatCliente(new CATClienteDTO(null));
        // when
        validarClienteCCBusinessImpl.checkCliente(dto);
    }

    @Test(expected = RuleException.class)
    public void should_RuleException_When_CheckCliente_ImpositiveIsNull()
            throws RuleException, BusinessException, SQLException, GossanMapperException, ApiException {
        // given
        final ClienteCCDTO dto = ClienteTestHelper.build.createValid();
        dto.setCatImpositiva(null);
        // when
        validarClienteCCBusinessImpl.checkCliente(dto);
    }

    @Test(expected = RuleException.class)
    public void should_RuleException_When_CheckCliente_ImpositiveIsEmpty()
            throws RuleException, BusinessException, SQLException, GossanMapperException, ApiException {
        // given
        final ClienteCCDTO dto = ClienteTestHelper.build.createValid();
        dto.setCatImpositiva(new CatImpositivaBIDTO());
        // when
        validarClienteCCBusinessImpl.checkCliente(dto);
    }

    @Test(expected = RuleException.class)
    public void should_RuleException_When_CheckCliente_TipoImprIsNull()
            throws RuleException, BusinessException, SQLException, GossanMapperException, ApiException {
        // given
        final ClienteCCDTO dto = ClienteTestHelper.build.createValid();
        dto.setTipoImpresion(null);
        // when
        validarClienteCCBusinessImpl.checkCliente(dto);
    }

    @Test(expected = RuleException.class)
    public void should_RuleException_When_CheckCliente_TipoImprIsEmpty()
            throws RuleException, BusinessException, SQLException, GossanMapperException, ApiException {
        // given
        final ClienteCCDTO dto = ClienteTestHelper.build.createValid();
        dto.setTipoImpresion(new TipoImpresionGEDTO(null));
        // when
        validarClienteCCBusinessImpl.checkCliente(dto);
    }

    @Test(expected = RuleException.class)
    public void should_RuleException_When_CheckCliente_cicloIsNull()
            throws RuleException, BusinessException, SQLException, GossanMapperException, ApiException {
        // given
        final ClienteCCDTO dto = ClienteTestHelper.build.createValid();
        dto.setCiclo(null);
        // when
        validarClienteCCBusinessImpl.checkCliente(dto);
    }

    @Test(expected = RuleException.class)
    public void should_RuleException_When_CheckCliente_cicloIsEmpty()
            throws RuleException, BusinessException, SQLException, GossanMapperException, ApiException {
        // given
        final ClienteCCDTO dto = ClienteTestHelper.build.createValid();
        dto.setCiclo(new CiclosBIDTO(null));
        // when
        validarClienteCCBusinessImpl.checkCliente(dto);
    }

    @Test(expected = RuleException.class)
    public void should_RuleException_When_CheckCliente_minNumDias()
            throws RuleException, BusinessException, SQLException, GossanMapperException, ApiException {
        // given
        final ClienteCCDTO dto = ClienteTestHelper.build.createValid();
        dto.setNumDiasvenc("0");
        // when
        validarClienteCCBusinessImpl.checkCliente(dto);
    }

    @Test(expected = RuleException.class)
    public void should_RuleException_When_CheckCliente_maxNumDias()
            throws RuleException, BusinessException, SQLException, GossanMapperException, ApiException {
        // given
        final ClienteCCDTO dto = ClienteTestHelper.build.createValid();
        dto.setNumDiasvenc("367");
        // when
        validarClienteCCBusinessImpl.checkCliente(dto);
    }

    @Test
    public void should_passValidation_When_CheckCliente_emptyNumDias()
            throws RuleException, BusinessException, SQLException, GossanMapperException, ApiException {
        // given
        final ClienteCCDTO dto = ClienteTestHelper.build.createValid();
        dto.setNumDiasvenc(null);
        // when
        validarClienteCCBusinessImpl.checkCliente(dto);

        dto.setNumDiasvenc(" ");
        // when
        validarClienteCCBusinessImpl.checkCliente(dto);
    }

    @Test(expected = RuleException.class)
    public void should_RuleException_When_CheckCliente_NIEYNacionalidadVacia()
            throws RuleException, BusinessException, SQLException, GossanMapperException, ApiException {
        // given
        final ClienteCCDTO dto = ClienteTestHelper.build.createValid();
        dto.setNacionalidad(null);
        dto.setTipoIdentificador(new TipoIdentificadorCCDTO(TipoIdentificacionEnum.NIE.getValue(), ""));
        // when
        validarClienteCCBusinessImpl.checkCliente(dto);

    }

    @Test(expected = RuleException.class)
    public void should_RuleException_When_CheckCliente_PasaporteYNacionalidadVacia()
            throws RuleException, BusinessException, SQLException, GossanMapperException, ApiException {
        // given
        final ClienteCCDTO dto = ClienteTestHelper.build.createValid();
        dto.setNacionalidad(null);
        dto.setTipoIdentificador(new TipoIdentificadorCCDTO(TipoIdentificacionEnum.PASAPORTE.getValue(), ""));
        // when
        validarClienteCCBusinessImpl.checkCliente(dto);

    }

    @Test(expected = RuleException.class)
    public void should_RuleException_When_CheckCliente_TarYNacionalidadNoEsp()
            throws RuleException, BusinessException, SQLException, GossanMapperException, ApiException {
        // given
        final ClienteCCDTO dto = ClienteTestHelper.build.createValid();
        dto.setNacionalidad(new PaisGEDTO(Constantes.Direcciones.PAIS_ESP));
        dto.setTipoIdentificador(new TipoIdentificadorCCDTO(TipoIdentificacionEnum.TARJETA_RESIDENCIA.getValue(), ""));
        // when
        validarClienteCCBusinessImpl.checkCliente(dto);

    }

    @Test
    public void should_passValidation_When_CheckCliente_TarYNacionalidadNoEsp()
            throws RuleException, BusinessException, SQLException, GossanMapperException, ApiException {
        // given
        final ClienteCCDTO dto = ClienteTestHelper.build.createValid();
        dto.setNacionalidad(new PaisGEDTO(34l));
        dto.setTipoIdentificador(new TipoIdentificadorCCDTO(TipoIdentificacionEnum.TARJETA_RESIDENCIA.getValue(), ""));
        // when
        validarClienteCCBusinessImpl.checkCliente(dto);

    }

    @Test(expected = RuleException.class)
    public void should_RuleException_When_CheckCliente_sinApellidoidFiscalDNI()
            throws RuleException, BusinessException, SQLException, GossanMapperException, ApiException {
        // given
        final ClienteCCDTO dto = ClienteTestHelper.build.createValid();
        dto.setTxtApellido(null);
        dto.setTipoIdentificador(new TipoIdentificadorCCDTO(TipoIdentificacionEnum.DNI.getValue(), ""));
        // when
        validarClienteCCBusinessImpl.checkCliente(dto);

    }

    @Test
    public void should_passValidation_When_CheckCliente_sinApellidoidFiscalDNI_AndDisableFiscalValidation()
            throws RuleException, BusinessException, SQLException, GossanMapperException, ApiException {
        // given
        final ClienteCCDTO dto = ClienteTestHelper.build.createValid();
        dto.setTxtApellido(null);
        dto.setTipoIdentificador(new TipoIdentificadorCCDTO(TipoIdentificacionEnum.DNI.getValue(), ""));

        given(paramGSBusiness.obtenerValor(FinalParamGSEnum.BE_DESHABILITAR_VALIDACION_FISCAL)).willReturn(UUID.randomUUID().toString());

        // when
        validarClienteCCBusinessImpl.checkCliente(dto);

    }

    @Test(expected = RuleException.class)
    public void should_RuleException_When_CheckCliente_sinApellidoidFiscalDNI_SIN_VALIDAR()
            throws RuleException, BusinessException, SQLException, GossanMapperException, ApiException {
        // given
        final ClienteCCDTO dto = ClienteTestHelper.build.createValid();
        dto.setTxtApellido(null);
        dto.setTipoIdentificador(new TipoIdentificadorCCDTO(TipoIdentificacionEnum.DNI_SIN_VALIDAR.getValue(), ""));
        // when
        validarClienteCCBusinessImpl.checkCliente(dto);

    }

    @Test(expected = RuleException.class)
    public void should_RuleException_When_CheckCliente_sinApellidoidFiscalNIF()
            throws RuleException, BusinessException, SQLException, GossanMapperException, ApiException {
        // given
        final ClienteCCDTO dto = ClienteTestHelper.build.createValid();
        dto.setTxtApellido(null);
        dto.setTipoIdentificador(new TipoIdentificadorCCDTO(TipoIdentificacionEnum.NIF.getValue(), ""));
        // when
        validarClienteCCBusinessImpl.checkCliente(dto);

    }

    @Test(expected = RuleException.class)
    public void should_RuleException_When_CheckCliente_sinApellidoidFiscalNIE()
            throws RuleException, BusinessException, SQLException, GossanMapperException, ApiException {
        // given
        final ClienteCCDTO dto = ClienteTestHelper.build.createValid();
        dto.setTxtApellido(null);
        dto.setNacionalidad(new PaisGEDTO(34l));
        dto.setTipoIdentificador(new TipoIdentificadorCCDTO(TipoIdentificacionEnum.NIE.getValue(), ""));
        // when
        validarClienteCCBusinessImpl.checkCliente(dto);

    }

    @Test(expected = RuleException.class)
    public void should_RuleException_When_CheckCliente_sinApellidoidFiscalPASAPORTE()
            throws RuleException, BusinessException, SQLException, GossanMapperException, ApiException {
        // given
        final ClienteCCDTO dto = ClienteTestHelper.build.createValid();
        dto.setNacionalidad(new PaisGEDTO(34l));
        dto.setTxtApellido(null);
        dto.setTipoIdentificador(new TipoIdentificadorCCDTO(TipoIdentificacionEnum.PASAPORTE.getValue(), ""));
        // when
        validarClienteCCBusinessImpl.checkCliente(dto);

    }

    @Test(expected = RuleException.class)
    public void should_RuleException_When_CheckCliente_NotValidEntidades()
            throws RuleException, BusinessException, SQLException, GossanMapperException, ApiException {
        // given
        final ClienteCCDTO dto = ClienteTestHelper.build.createValid();
        doThrow(new RuleException("Failed validar entidades")).when(validarEntidadesClientes).validar(dto);
        // when
        validarClienteCCBusinessImpl.checkCliente(dto);
    }

    @Test(expected = RuleException.class)
    public void should_validateCustomer_When_CheckCliente_BlackList()
            throws RuleException, BusinessException, SQLException, GossanMapperException, ApiException {
        // given
        final ClienteCCDTO dto = ClienteTestHelper.build.createValid();

        given(blackListCLBusiness.find(any(BlackListCLDTO.class))).willReturn(Collections.singletonList(new BlackListCLDTO()));
        // when
        validarClienteCCBusinessImpl.checkCliente(dto);
    }

    @Test(expected = RuleException.class)
    public void should_RuleException_When_CheckCliente_repeat_address_type()
            throws RuleException, BusinessException, SQLException, GossanMapperException, ApiException {
        // given
        final ClienteCCDTO dto = ClienteTestHelper.build.createValid();
        dto.getDirecciones().add(new DireccionClienteCCDTO(dto, DireccionesTestHelper.build.createValidAddress(TipoDireccionEnum.FACTURACION)));

        // when
        validarClienteCCBusinessImpl.checkForNew(dto);
    }

    @Test
    public void should_validateCustomer_When_CheckCldddiente()
            throws RuleException, BusinessException, SQLException, GossanMapperException, ApiException {
        // given
        final ClienteCCDTO dto = ClienteTestHelper.build.createValid();
        final FormaPagoCODTO formaPago = new FormaPagoCODTO(1l);
        formaPago.setCodN19(1);
        given(formaPagoCOBusiness.findById(any(FormaPagoCODTO.class))).willReturn(formaPago);
        dto.setFormapago(formaPago);
        dto.setTxtNumformatopago("92515801412115359082");
        // when
        validarClienteCCBusinessImpl.checkCliente(dto);
    }

    @Test
    public void should_validateCustomer_When_CheckCliente()
            throws RuleException, BusinessException, SQLException, GossanMapperException, ApiException {
        // given
        final ClienteCCDTO dto = ClienteTestHelper.build.createValid();
        // when
        validarClienteCCBusinessImpl.checkCliente(dto);
    }

    @Test(expected = RuleException.class)
    public void should_RuleException_When_CheckForNew_SettingIdNull() throws RuleException, BusinessException, ApiException {
        // given
        final ClienteCCDTO dto = ClienteTestHelper.build.createValid();
        dto.setModoCodigoCliente(Boolean.TRUE);

        // when
        validarClienteCCBusinessImpl.checkForNew(dto);
    }

    @Test(expected = RuleException.class)
    public void should_RuleException_When_CheckForNew_NewSettingNegativeId() throws RuleException, BusinessException, ApiException {
        // given
        final ClienteCCDTO dto = ClienteTestHelper.build.createValid();
        dto.setId(-1l);
        dto.setModoCodigoCliente(Boolean.TRUE);

        // when
        validarClienteCCBusinessImpl.checkForNew(dto);
    }

    @Test(expected = RuleException.class)
    public void should_RuleException_When_CheckForNew_NoExistsId()
            throws RuleException, BusinessException, SQLException, GossanMapperException, ApiException {
        // given
        final ClienteCCDTO dto = ClienteTestHelper.build.createValid();
        dto.setId(1l);
        dto.setModoCodigoCliente(Boolean.TRUE);
        given(dao.existe(any(ClienteCCDTO.class))).willReturn(1);

        // when
        validarClienteCCBusinessImpl.checkForNew(dto);
    }

    @Test(expected = BusinessException.class)
    public void should_BusinessException_When_CheckForNew_daoThrowsEx()
            throws RuleException, BusinessException, SQLException, GossanMapperException, ApiException {
        // given
        final ClienteCCDTO dto = ClienteTestHelper.build.createValid();
        dto.setId(1l);
        dto.setModoCodigoCliente(Boolean.TRUE);
        given(dao.existe(any(ClienteCCDTO.class))).willThrow(new SQLException());

        // when
        validarClienteCCBusinessImpl.checkForNew(dto);
    }

    @Test(expected = RuleException.class)
    public void should_RuleException_When_CheckForNew_noPermissionForSetDomain()
            throws RuleException, BusinessException, SQLException, GossanMapperException, ApiException {
        // given
        final ClienteCCDTO dto = ClienteTestHelper.build.createValid();
        dto.setDomain(45l);
        given(gosSecurity.tienePermiso(GosPermisosEnum.ASIGNAR_DOMINIOS_CLIENTES)).willReturn(false);
        given(contextApp.getUser()).willReturn(UserTestHelper.build.userWithDomain(Collections.singletonList(new DomainDTO(33l))));

        // when
        validarClienteCCBusinessImpl.checkForNew(dto);
    }

    @Test
    public void should_validateCustomer_When_CheckNew() throws RuleException, BusinessException, SQLException, GossanMapperException, ApiException {
        // given
        final ClienteCCDTO dto = ClienteTestHelper.build.createValid();
        // when
        validarClienteCCBusinessImpl.checkForNew(dto);
    }

    @Test(expected = RuleException.class)
    public void should_RuleEx_When_CheckForUpdate_originalIsNull()
            throws RuleException, BusinessException, SQLException, GossanMapperException, ApiException {
        // given
        final ClienteCCDTO dto = ClienteTestHelper.build.createValid();
        // when
        validarClienteCCBusinessImpl.checkForUpdate(dto, null);
    }

    @Test(expected = RuleException.class)
    public void should_RuleEx_When_CheckForUpdate_originalIsNoDomainEquals()
            throws RuleException, BusinessException, SQLException, GossanMapperException, ApiException {
        // given
        final ClienteCCDTO dto = ClienteTestHelper.build.createValid();
        dto.setId(3l);
        dto.setDomain(1l);
        final ClienteCCDTO original = ClienteTestHelper.build.createValid();
        original.setDomain(dto.getDomain() + 1);
        given(gosSecurity.tienePermiso(GosPermisosEnum.ASIGNAR_DOMINIOS_CLIENTES)).willReturn(false);

        // when
        validarClienteCCBusinessImpl.checkForUpdate(dto, original);
    }

    @Test // (expected = RuleException.class)
    public void should_RuleEx_When_CheckForUpdate_idNull()
            throws RuleException, BusinessException, SQLException, GossanMapperException, ApiException {
        // given
        final ClienteCCDTO dto = ClienteTestHelper.build.createValid();
        dto.setName(null);
        // when
        validarClienteCCBusinessImpl.checkForUpdate(dto, ClienteTestHelper.build.createValid());

        // Throwable error = Assertions.catchThrowable(() -> validarClienteCCBusinessImpl.checkForUpdate(dto, ClienteTestHelper.build.createValid()));
    }

    @Test(expected = BusinessException.class)
    public void should_BusinessException_When_CheckForUpdate_throwsBusinessExceptionUserIntranet()
            throws RuleException, BusinessException, SQLException, GossanMapperException, ApiException {
        // given
        final ClienteCCDTO dto = ClienteTestHelper.build.createValid();
        dto.setId(1l);
        dto.setCodPassToken(System.currentTimeMillis());
        given(dao.obtenerCodPassToken(dto)).willReturn(dto.getCodPassToken());
        given(contextApp.getUser()).willReturn(UserTestHelper.build.user());
        doThrow(new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Failed UserIntranet")).when(userIntranetBusiness)
                .checkForUpdate(any(UserIntranetDTO.class), any(UserIntranetDTO.class));

        // when
        validarClienteCCBusinessImpl.checkForUpdate(dto, dto);
    }

    @Test(expected = RuleException.class)
    public void should_RuleException_When_CheckForUpdate_throwsBusinessExceptionUserIntranet()
            throws RuleException, BusinessException, SQLException, GossanMapperException, ApiException {
        // given
        final ClienteCCDTO dto = ClienteTestHelper.build.createValid();
        dto.setId(1l);
        dto.setCodPassToken(System.currentTimeMillis());
        given(dao.obtenerCodPassToken(dto)).willReturn(dto.getCodPassToken());
        given(contextApp.getUser()).willReturn(UserTestHelper.build.user());
        doThrow(new RuleException("Failed UserIntranet")).when(userIntranetBusiness).checkForUpdate(any(UserIntranetDTO.class),
                any(UserIntranetDTO.class));

        // when
        validarClienteCCBusinessImpl.checkForUpdate(dto, dto);
    }

    @Test
    public void should_validateCustomer_When_CheckForUpdate()
            throws RuleException, BusinessException, SQLException, GossanMapperException, ApiException {
        // given
        final ClienteCCDTO dto = ClienteTestHelper.build.createValid();
        dto.setId(1l);
        dto.setCodPassToken(System.currentTimeMillis());
        given(dao.obtenerCodPassToken(dto)).willReturn(dto.getCodPassToken());
        given(contextApp.getUser()).willReturn(UserTestHelper.build.user());

        // when
        validarClienteCCBusinessImpl.checkForUpdate(dto, dto);

    }
}
