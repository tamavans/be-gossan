package es.gossan.be.app.it.verifactu;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.common.dto.app.bi.facturacion.EmpresaBIDTO;
import es.gossan.common.dto.app.it.verifactu.ComunicacionVFDTO;
import es.gossan.common.dto.app.it.verifactu.ComunicacionVFEstadoEnum;
import es.gossan.common.dto.app.it.verifactu.ExcepcionVFCriteriaDTO;
import es.gossan.common.dto.app.it.verifactu.ExcepcionVFDTO;
import es.gossan.common.dto.app.it.verifactu.ExcepcionVFTipoEnum;
import es.gossan.common.dto.app.it.verifactu.RegistroVFCriteriaDTO;
import es.gossan.common.dto.app.it.verifactu.RegistroVFDTO;
import es.gossan.common.dto.app.it.verifactu.RegistroVFTipoEnum;
import es.gossan.common.dto.app.it.verifactu.SettingVFDTO;
import es.gossan.common.dto.app.it.verifactu.VerifactuProcesoEnum;
import es.gossan.common.utils.Constantes;
import es.gossan.common.utils.UtilsEnum;
import es.gossan.common.utils.conn.ConnectionProfileEnum;
import es.gossan.helpers.validations.ValidationUtils;
import es.gossan.helpers.xml.XMLUtils;
import es.gossan.it.aeat.verifactu.ServiceVerifactu;
import es.gossan.it.aeat.verifactu.service.ServiceException;
import es.gossan.it.aeat.verifactu.service.ServiceResponseDTO;
import es.gossan.it.aeat.verifactu.service.ServiceResquestDTO;
import es.gossan.it.aeat.verifactu.suministroinformacion.CabeceraType;
import es.gossan.it.aeat.verifactu.suministroinformacion.CabeceraType.RemisionRequerimiento;
import es.gossan.it.aeat.verifactu.suministroinformacion.CabeceraType.RemisionVoluntaria;
import es.gossan.it.aeat.verifactu.suministroinformacion.FinRequerimientoType;
import es.gossan.it.aeat.verifactu.suministroinformacion.PersonaFisicaJuridicaESType;
import es.gossan.it.aeat.verifactu.suministrolr.RegistroFacturaType;
import es.gossan.it.aeat.verifactu.wrapper.RegistroFacturacionAltaTypeWrapper;
import es.gossan.it.aeat.verifactu.wrapper.RegistroFacturacionAnulacionTypeWrapper;
import es.gossan.kernel.app.bi.facturacion.business.IEmpresaBIBusiness;
import es.gossan.kernel.app.it.verifactu.business.IComunicacionesVFBusiness;
import es.gossan.kernel.app.it.verifactu.business.IExcepcionesVFBusiness;
import es.gossan.kernel.app.it.verifactu.business.IModosTrabajoVFBusiness;
import es.gossan.kernel.app.it.verifactu.business.IRegistrosVFBusiness;
import es.gossan.kernel.app.it.verifactu.business.ISettingsVFBusiness;
import es.gossan.kernel.config.IContextApp;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;
import jakarta.xml.bind.JAXBException;

@Component
@RequestScope
@Transactional(rollbackFor = { BusinessInternalException.class, ServiceException.class }, propagation = Propagation.REQUIRED)
public class RemitirComunicacionBusiness implements IRemitirComunicacionBusiness {

    private static final String KEY_VALUE = "%s=%s";
    private static final String EMPRESA = "empresa";
    private static final String COMUNICACION = "comunicacion";

    private final IComunicacionesVFBusiness comunicacionesVFBusiness;
    private final IRegistrosVFBusiness registrosVFBusiness;
    private final ISettingsVFBusiness settingsVFBusiness;
    private final IContextApp contextApp;
    private final IExcepcionesVFBusiness excepcionesVFBusiness;
    private final IModosTrabajoVFBusiness modosTrabajoVFBusiness;
    private final IEmpresaBIBusiness empresaBIBusiness;

    private static Map<ConnectionProfileEnum, Date> mapProfileProximaHoraEnvio;

    static {
        mapProfileProximaHoraEnvio = new ConcurrentHashMap<>();
    }

    @Autowired
    public RemitirComunicacionBusiness(//
            IComunicacionesVFBusiness comunicacionesVFBusiness, //
            IRegistrosVFBusiness registrosVFBusiness, //
            ISettingsVFBusiness settingsVFBusiness, //
            IContextApp contextApp, //
            IExcepcionesVFBusiness excepcionesVFBusiness, //
            IModosTrabajoVFBusiness modosTrabajoVFBusiness, //
            IEmpresaBIBusiness empresaBIBusiness //
    ) {
        this.comunicacionesVFBusiness = comunicacionesVFBusiness;
        this.registrosVFBusiness = registrosVFBusiness;
        this.settingsVFBusiness = settingsVFBusiness;
        this.contextApp = contextApp;
        this.excepcionesVFBusiness = excepcionesVFBusiness;
        this.modosTrabajoVFBusiness = modosTrabajoVFBusiness;
        this.empresaBIBusiness = empresaBIBusiness;
    }

    /**
     * Remite una comunicación VeriFactu a AET.
     */
    @Override
    @Nullable
    public Response doAction(ComunicacionVFDTO comunicacion) throws BusinessException, RuleException, ApiException, ServiceException {
        try {
            Objects.requireNonNull(comunicacion, COMUNICACION);
            Objects.requireNonNull(comunicacion.getProceso(), "comunicacion.proceso");
            Objects.requireNonNull(comunicacion.getEmpresa(), "comunicacion.empresa");
            Objects.requireNonNull(comunicacion.getEmpresa().getCertificadoNombre(), "comunicacion.empresa.certificadoNombre");
            Objects.requireNonNull(comunicacion.getEmpresa().getCertificadoPass(), "comunicacion.empresa.certificadoPass");

            if (existeExcepcionVFComunicacionIncorrectaSinResolver(comunicacion.getEmpresa()))
                return null;

            esperarProximaHoraEnvio(contextApp);

            ServiceResquestDTO serviceResquest = generarServiceResquest(comunicacion);

            SettingVFDTO setting = settingsVFBusiness.recuperar();

            ServiceVerifactu serviceVerifactu = new ServiceVerifactu("PKCS12",
                    empresaBIBusiness.getCertificadoRuta(comunicacion.getEmpresa()).toString(), comunicacion.getEmpresa().getCertificadoPass(),
                    setting.isEntornoPruebas());

            ServiceResponseDTO serviceResponse;

            switch (comunicacion.getProceso()) {
                case REMISION:
                    serviceResponse = serviceVerifactu.remision(serviceResquest);
                    break;
                case REQUERIMIENTO:
                    serviceResponse = serviceVerifactu.requerimiento(serviceResquest);
                    break;
                default:
                    throw new IllegalArgumentException(String.format(KEY_VALUE, VerifactuProcesoEnum.class, comunicacion.getProceso()));
            }

            comunicacion.setAddress(serviceResponse.getLogEventInSender().getAddress());
            comunicacion.setCsv(serviceResponse.getCsv());
            comunicacion.setEstado(ComunicacionVFEstadoEnum.fromValue(serviceResponse.getEstadoEnvio().value()));
            comunicacion.setRequest(serviceResponse.getLogEventOutSender().getPayload());
            comunicacion.setResponse(serviceResponse.getLogEventInSender().getPayload());

            comunicacionesVFBusiness.modify(comunicacion);

            actualizarProximaHoraEnvio(contextApp, serviceResponse.getTiempoEsperaEnvio());

            if (comunicacion.getEstado() == ComunicacionVFEstadoEnum.INCORRECTO)
                generarExcepcionVFComunicacionIncorrecta(comunicacion.getEmpresa(), comunicacion);

            return Response.builder().comunicacion(comunicacion).respuestaLinea(serviceResponse.getRespuestaLinea()).build();
        } catch (JAXBException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    private ServiceResquestDTO generarServiceResquest(ComunicacionVFDTO comunicacion)
            throws BusinessException, RuleException, ApiException, JAXBException {

        Objects.requireNonNull(comunicacion, COMUNICACION);
        Objects.requireNonNull(comunicacion.getId(), "comunicacion.id");

        RegistroVFCriteriaDTO registroFilter = new RegistroVFCriteriaDTO();

        registroFilter.setComunicacion(comunicacion);

        List<RegistroVFDTO> listRegistroComunicacion = registrosVFBusiness.find(registroFilter);

        ServiceResquestDTO serviceResquest = null;

        if (listRegistroComunicacion.isEmpty())
            throw new IllegalStateException(String.format("No existen registros asociados a la comunicacón %s", comunicacion.getId()));

        serviceResquest = new ServiceResquestDTO();

        serviceResquest.setListRegistroFactura(new ArrayList<>());

        for (RegistroVFDTO registroLoop : listRegistroComunicacion) {
            RegistroFacturaType registroFacturaType = new RegistroFacturaType();

            switch (registroLoop.getTipo()) {
                case ALTA:
                    registroFacturaType
                            .setRegistroAlta(XMLUtils.convertStringToObject(registroLoop.getXml(), RegistroFacturacionAltaTypeWrapper.class));
                    break;
                case ANULACION:
                    registroFacturaType.setRegistroAnulacion(
                            XMLUtils.convertStringToObject(registroLoop.getXml(), RegistroFacturacionAnulacionTypeWrapper.class));
                    break;
                default:
                    throw new IllegalArgumentException(String.format(KEY_VALUE, RegistroVFTipoEnum.class, registroLoop.getTipo()));
            }

            serviceResquest.getListRegistroFactura().add(registroFacturaType);
        }

        serviceResquest.setCabecera(generarCabecera(comunicacion));

        return serviceResquest;
    }

    private CabeceraType generarCabecera(ComunicacionVFDTO comunicacion) throws BusinessException, RuleException, ApiException {
        Objects.requireNonNull(comunicacion, COMUNICACION);
        Objects.requireNonNull(comunicacion.getProceso(), "comunicacion.proceso");
        Objects.requireNonNull(comunicacion.getEmpresa(), "comunicacion.empresa");
        Objects.requireNonNull(comunicacion.getEmpresa().getName(), "comunicacion.empresa.name");

        if (comunicacion.getProceso() == VerifactuProcesoEnum.REQUERIMIENTO) {
            ValidationUtils.requireNonBlank(comunicacion.getRefRequerimiento(), "comunicacion.refRequerimiento");
            Objects.requireNonNull(comunicacion.getFinRequerimiento(), "comunicacion.finRequerimiento");
        }

        CabeceraType cabecera = new CabeceraType();

        cabecera.setObligadoEmision(new PersonaFisicaJuridicaESType());
        cabecera.getObligadoEmision().setNombreRazon(comunicacion.getEmpresa().getName());
        cabecera.getObligadoEmision().setNIF(getIdEmisorFacturaFromEmpresa(comunicacion.getEmpresa()));

        switch (comunicacion.getProceso()) {
            case REMISION:
                Date fechaFinRemisionVoluntaria = modosTrabajoVFBusiness.nextFechaFinRemisionVoluntaria();

                if (fechaFinRemisionVoluntaria != null) {
                    cabecera.setRemisionVoluntaria(new RemisionVoluntaria());
                    cabecera.getRemisionVoluntaria()
                            .setFechaFinVeriFactu(new SimpleDateFormat(Constantes.DateFormat.EU_DATE).format(fechaFinRemisionVoluntaria));
                }
                break;
            case REQUERIMIENTO:
                cabecera.setRemisionRequerimiento(new RemisionRequerimiento());
                cabecera.getRemisionRequerimiento().setRefRequerimiento(comunicacion.getRefRequerimiento());
                cabecera.getRemisionRequerimiento()
                        .setFinRequerimiento(comunicacion.getFinRequerimiento().equals(true) ? FinRequerimientoType.S : FinRequerimientoType.N);
                break;
            default:
                throw new IllegalArgumentException(String.format(KEY_VALUE, VerifactuProcesoEnum.class, comunicacion.getProceso()));
        }

        return cabecera;
    }

    /**
     * Obtiene el ID del emisor de una factura a partir del CIF de una empresa.
     *
     * Esta función asume que el CIF de una empresa española comienza con "ES". Si es así, se elimina el prefijo "ES" y se devuelve el resto del CIF
     * como ID del emisor. En caso contrario, se devuelve el CIF completo.
     *
     * @param empresa
     *            Empresa de la que se quiere obtener el IdEmisorFactura
     * @return El ID del emisor de la factura.
     */
    private String getIdEmisorFacturaFromEmpresa(EmpresaBIDTO empresa) {
        Objects.requireNonNull(empresa, EMPRESA);
        Objects.requireNonNull(empresa.getCif(), "empresa.cif");

        if (StringUtils.startsWithIgnoreCase(empresa.getCif(), "ES"))
            return StringUtils.substring(empresa.getCif(), 2);
        else
            return empresa.getCif();
    }

    private static void esperarProximaHoraEnvio(IContextApp contextApp) {
        Objects.requireNonNull(contextApp, "contextApp");

        Calendar calendar = Calendar.getInstance();

        Date proximaHoraEnvio = mapProfileProximaHoraEnvio.computeIfAbsent(contextApp.getProfile(), key -> Calendar.getInstance().getTime());

        if (calendar.getTime().compareTo(proximaHoraEnvio) < 0)
            UtilsEnum.instance.sleep(proximaHoraEnvio.getTime() - calendar.getTimeInMillis());
    }

    private static void actualizarProximaHoraEnvio(IContextApp contextApp, String tiempoEsperaEnvio) {
        Objects.requireNonNull(contextApp, "contextApp");
        ValidationUtils.requireNumeric(tiempoEsperaEnvio, "tiempoEsperaEnvio");

        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.SECOND, Integer.parseInt(tiempoEsperaEnvio));
        mapProfileProximaHoraEnvio.put(contextApp.getProfile(), calendar.getTime());
    }

    private void generarExcepcionVFComunicacionIncorrecta(EmpresaBIDTO empresa, ComunicacionVFDTO comunicacion)
            throws BusinessException, RuleException, ApiException {

        Objects.requireNonNull(empresa, EMPRESA);
        Objects.requireNonNull(empresa.getId(), "empresa.id");
        Objects.requireNonNull(comunicacion, COMUNICACION);
        Objects.requireNonNull(comunicacion.getId(), "comunicacion.id");

        ExcepcionVFDTO excepcion = new ExcepcionVFDTO();

        excepcion.setTipo(ExcepcionVFTipoEnum.COMUNICACION_INCORRECTA);
        excepcion.setDescripcion(ExcepcionVFTipoEnum.COMUNICACION_INCORRECTA.getDescripcion());
        excepcion.setComunicacion(comunicacion);
        excepcion.setEmpresa(empresa);
        excepcion.setNotificarSoporte(true);

        excepcionesVFBusiness.persistir(excepcion);
    }

    /**
     * @return <code>true</code> si existe una excepción por comunicación incorrecta sin resolver.<br>
     *         <code>false</code> en caso contrario.
     */
    private boolean existeExcepcionVFComunicacionIncorrectaSinResolver(EmpresaBIDTO empresa) throws BusinessException, RuleException, ApiException {
        Objects.requireNonNull(empresa, EMPRESA);
        Objects.requireNonNull(empresa.getId(), "empresa.id");

        ExcepcionVFCriteriaDTO excepcionFilter = new ExcepcionVFCriteriaDTO();

        excepcionFilter.setEmpresa(empresa);
        excepcionFilter.setResuelta(false);

        List<ExcepcionVFDTO> listExcepcion = excepcionesVFBusiness.find(excepcionFilter);

        for (ExcepcionVFDTO excepcionLoop : listExcepcion) {
            if (excepcionLoop.getTipo() == ExcepcionVFTipoEnum.COMUNICACION_INCORRECTA)
                return true;
        }

        return false;
    }
}
