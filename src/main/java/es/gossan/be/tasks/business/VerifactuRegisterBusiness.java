package es.gossan.be.tasks.business;

import java.io.IOException;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.cert.CertificateException;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Objects;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.it.verifactu.IProcesarRespuestaBusiness;
import es.gossan.be.app.it.verifactu.IRegistrarAltaRemitirComunicacioneBusiness;
import es.gossan.be.app.it.verifactu.IRegistrarBusiness;
import es.gossan.be.app.it.verifactu.IRemitirComunicacionBusiness.Response;
import es.gossan.be.app.it.verifactu.IVerifactuModosTrabajoEventosVFBusiness;
import es.gossan.be.app.it.verifactu.RegistrarAltaBusiness.RegistrarAltaDTO;
import es.gossan.common.dto.app.bi.facturacion.EmpresaBIDTO;
import es.gossan.common.dto.app.it.verifactu.ComunicacionVFCriteriaDTO;
import es.gossan.common.dto.app.it.verifactu.ComunicacionVFDTO;
import es.gossan.common.dto.app.it.verifactu.ExcepcionVFCriteriaDTO;
import es.gossan.common.dto.app.it.verifactu.ExcepcionVFDTO;
import es.gossan.common.dto.app.it.verifactu.ExcepcionVFTipoEnum;
import es.gossan.common.dto.app.it.verifactu.VerifactuProcesoEnum;
import es.gossan.common.utils.UtilsEnum;
import es.gossan.helpers.cert.CertUtils;
import es.gossan.it.aeat.verifactu.service.ServiceException;
import es.gossan.kernel.app.bi.facturacion.business.IEmpresaBIBusiness;
import es.gossan.kernel.app.it.verifactu.business.IComunicacionesVFBusiness;
import es.gossan.kernel.app.it.verifactu.business.IExcepcionesVFBusiness;
import es.gossan.kernel.app.it.verifactu.business.IModosTrabajoVFBusiness;
import es.gossan.kernel.app.it.verifactu.business.ISettingsVFBusiness;
import es.gossan.kernel.app.it.verifactu.exceptions.TrazabilidadException;
import es.gossan.kernel.config.IContextApp;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.core.utils.IUtilsMessages;

@Component
@RequestScope
public class VerifactuRegisterBusiness implements ITasksBusiness {

    private static final String EMPRESA_ID = "empresa.id";
    private static final String EMPRESA = "empresa";

    private static final Logger logger = LoggerFactory.getLogger(VerifactuRegisterBusiness.class);

    private final IContextApp contextApp;
    private final IRegistrarBusiness registrarAltaBusiness;
    private final IProcesarRespuestaBusiness procesarRespuestaBusiness;
    private final IExcepcionesVFBusiness excepcionesVFBusiness;
    private final IComunicacionesVFBusiness comunicacionesVFBusiness;
    private final IEmpresaBIBusiness empresaBIBusiness;
    private final IUtilsMessages utilsMessages;
    private final IRegistrarAltaRemitirComunicacioneBusiness registrarAltaRemitirComunicacioneBusiness;
    private final IVerifactuModosTrabajoEventosVFBusiness verifactuModosTrabajoEventosVFBusiness;
    private final IModosTrabajoVFBusiness modosTrabajoVFBusiness;
    private final ISettingsVFBusiness settingsVFBusiness;

    @Autowired
    public VerifactuRegisterBusiness(//
            IContextApp contextApp, //
            IRegistrarBusiness registrarAltaBusiness, //
            IProcesarRespuestaBusiness procesarRespuestaBusiness, //
            IExcepcionesVFBusiness excepcionesVFBusiness, //
            IComunicacionesVFBusiness comunicacionesVFBusiness, //
            IEmpresaBIBusiness empresaBIBusiness, //
            IUtilsMessages utilsMessages, //
            IRegistrarAltaRemitirComunicacioneBusiness registrarAltaRemitirComunicacioneBusiness, //
            IVerifactuModosTrabajoEventosVFBusiness verifactuModosTrabajoEventosVFBusiness, //
            IModosTrabajoVFBusiness modosTrabajoVFBusiness, //
            ISettingsVFBusiness settingsVFBusiness //
    ) {
        super();

        this.contextApp = contextApp;
        this.registrarAltaBusiness = registrarAltaBusiness;
        this.procesarRespuestaBusiness = procesarRespuestaBusiness;
        this.excepcionesVFBusiness = excepcionesVFBusiness;
        this.comunicacionesVFBusiness = comunicacionesVFBusiness;
        this.empresaBIBusiness = empresaBIBusiness;
        this.utilsMessages = utilsMessages;
        this.registrarAltaRemitirComunicacioneBusiness = registrarAltaRemitirComunicacioneBusiness;
        this.verifactuModosTrabajoEventosVFBusiness = verifactuModosTrabajoEventosVFBusiness;
        this.modosTrabajoVFBusiness = modosTrabajoVFBusiness;
        this.settingsVFBusiness = settingsVFBusiness;
    }

    @Override
    public void run() {
        try {
            if (!contextApp.isValidConnectionProfile()) {
                logger.info("Perfil de conexión no válido {}", contextApp.getProfile());
                return;
            }

            // Solo realizamos la tarea si la fecha actual es mayor o igual a la fecha inicio de VeriFactu
            if (new Date().compareTo(settingsVFBusiness.recuperar().getFechaInicio()) < 0)
                return;

            logger.info("Inicio perfil {}.", contextApp.getProfile().name());

            doAction();

            excepcionesVFBusiness.notificarExcepciones(new ArrayList<>());

            logger.info("Fin perfil {}.", contextApp.getProfile().name());
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }
    }

    private void doAction() {
        EmpresaBIDTO empresa = null;

        try {
            List<EmpresaBIDTO> listEmpresaAll = empresaBIBusiness.findAll(null);

            for (EmpresaBIDTO empresaLoop : listEmpresaAll) {
                empresa = empresaLoop;
                doActionEmpresa(empresa);
            }

        } catch (Exception e) {
            tratarException(e, empresa);
        }
    }

    private void generarExcepcionTrazabilidad(EmpresaBIDTO empresa, TrazabilidadException trazabilidadException)
            throws RuleException, BusinessException, ApiException {

        Objects.requireNonNull(empresa, EMPRESA);
        Objects.requireNonNull(empresa.getId(), EMPRESA_ID);
        Objects.requireNonNull(trazabilidadException, "trazabilidadException");

        ExcepcionVFDTO excepcion = new ExcepcionVFDTO();

        excepcion.setEmpresa(empresa);
        excepcion.setTipo(ExcepcionVFTipoEnum.TRAZABILIDAD);
        excepcion.setDescripcion(trazabilidadException.getMessage());
        excepcion.setDetalle(trazabilidadException.getDetalle());
        excepcion.setNotificarSoporte(true);

        excepcionesVFBusiness.persistir(excepcion);
    }

    private void generarExcepcionConexion(EmpresaBIDTO empresa, ServiceException serviceException)
            throws BusinessException, RuleException, ApiException {

        Objects.requireNonNull(empresa, EMPRESA);
        Objects.requireNonNull(empresa.getId(), EMPRESA_ID);
        Objects.requireNonNull(serviceException, "serviceException");

        ExcepcionVFDTO excepcion = new ExcepcionVFDTO();

        excepcion.setTipo(ExcepcionVFTipoEnum.CONEXION);
        excepcion.setDescripcion(ExcepcionVFTipoEnum.CONEXION.getDescripcion());
        excepcion.setDetalle(String.format("StackTrace: %s%n%nRequest: %s%n%nResponse: %s", //
                UtilsEnum.instance.stackTraceToString(serviceException), //
                serviceException.getLogEventOutSender() != null ? serviceException.getLogEventOutSender().getPayload() : null, //
                serviceException.getLogEventInSender() != null ? serviceException.getLogEventInSender().getPayload() : null));
        excepcion.setEmpresa(empresa);
        excepcion.setNotificarSoporte(true);

        excepcionesVFBusiness.persistir(excepcion);
    }

    private void resolverExcepcionVFConexion(EmpresaBIDTO empresa) throws BusinessException, RuleException, ApiException {
        Objects.requireNonNull(empresa, EMPRESA);
        Objects.requireNonNull(empresa.getId(), EMPRESA_ID);

        ExcepcionVFCriteriaDTO excepcionFilter = new ExcepcionVFCriteriaDTO();

        excepcionFilter.setEmpresa(empresa);
        excepcionFilter.setTipo(ExcepcionVFTipoEnum.CONEXION);
        excepcionFilter.setResuelta(false);

        List<ExcepcionVFDTO> listExcepcion = excepcionesVFBusiness.find(excepcionFilter);

        for (ExcepcionVFDTO excepcionLoop : listExcepcion) {
            excepcionLoop.setResuelta(true);

            excepcionesVFBusiness.modify(excepcionLoop);
        }
    }

    private void tratarException(Exception exception, @Nullable EmpresaBIDTO empresa) {
        try {
            Objects.requireNonNull(exception, "exception");

            if (empresa == null) {
                logger.error(exception.getMessage(), exception);
            } else {
                Objects.requireNonNull(empresa.getId(), EMPRESA_ID);

                ExcepcionVFDTO excepcion = new ExcepcionVFDTO();

                excepcion.setEmpresa(empresa);
                excepcion.setTipo(ExcepcionVFTipoEnum.DESCONOCIDA);
                excepcion.setDescripcion(utilsMessages.getError(BusinessErrorCode.ERROR_FATAL.getCode()));
                excepcion.setDetalle(UtilsEnum.instance.stackTraceToString(exception));
                excepcion.setNotificarSoporte(true);

                excepcionesVFBusiness.persistir(excepcion);
            }
        } catch (Exception e1) {
            if (exception != null)
                logger.error(exception.getMessage(), exception);

            logger.error(e1.getMessage(), e1);
        }
    }

    /**
     * Verifica si es posible ejecutar el proceso atendiendo a las excepciones que existen en el sistema si resolver.
     * 
     * @return <code>true</code> ejecución bloqueada.<br>
     *         <code>false</code> ejecución no bloqueada.
     */
    private boolean ejecucionBloqueada(EmpresaBIDTO empresa) throws BusinessException, RuleException, ApiException {
        Objects.requireNonNull(empresa, EMPRESA);
        Objects.requireNonNull(empresa.getId(), EMPRESA_ID);

        ExcepcionVFCriteriaDTO excepcionFilter = new ExcepcionVFCriteriaDTO();

        excepcionFilter.setEmpresa(empresa);
        excepcionFilter.setResuelta(false);

        List<ExcepcionVFDTO> listExcepcion = excepcionesVFBusiness.find(excepcionFilter);

        for (ExcepcionVFDTO excepcionLoop : listExcepcion) {
            if (excepcionLoop.getTipo() == ExcepcionVFTipoEnum.DESCONOCIDA //
                    || excepcionLoop.getTipo() == ExcepcionVFTipoEnum.COMUNICACION_INCORRECTA //
                    || excepcionLoop.getTipo() == ExcepcionVFTipoEnum.TRAZABILIDAD //
                    || excepcionLoop.getTipo() == ExcepcionVFTipoEnum.CERTIFICADO //
                    || excepcionLoop.getTipo() == ExcepcionVFTipoEnum.ERROR_RESUMEN_EVENTOS) {
                return true;
            }
        }

        return false;
    }

    private void procesarRespuestasComunicaciones(EmpresaBIDTO empresa) throws BusinessException, RuleException, ApiException {
        Objects.requireNonNull(empresa, EMPRESA);

        ComunicacionVFCriteriaDTO comunicacionCriteria = new ComunicacionVFCriteriaDTO();

        comunicacionCriteria.setEmpresa(empresa);
        comunicacionCriteria.setRespuestaProcesada(false);

        List<ComunicacionVFDTO> listComunicacionForProcesar = comunicacionesVFBusiness.find(comunicacionCriteria);

        listComunicacionForProcesar.sort((item1, item2) -> item1.getId().compareTo(item2.getId()));

        for (ComunicacionVFDTO comunicacionForProcesarLoop : listComunicacionForProcesar) {
            procesarRespuestaBusiness.doAction(comunicacionForProcesarLoop);
        }
    }

    /**
     * Realiza valicaciones sobre el certificado de una empresa
     * 
     * @param empresa
     *            Empresa a validar el certificado.
     * @return <code>true</code> validaciones superadas.<br>
     *         <code>false</code> al menos una validación no ha sido superada.
     */
    private boolean validarCertificados(EmpresaBIDTO empresa)
            throws BusinessException, RuleException, ApiException, KeyStoreException, NoSuchAlgorithmException, CertificateException, IOException {

        Objects.requireNonNull(empresa, EMPRESA);
        Objects.requireNonNull(empresa.getName(), "empresa.name");

        boolean ok = true;

        // Verificamos si la empresa tiene asociado un certificado.
        if (StringUtils.isBlank(empresa.getCertificadoNombre()) || StringUtils.isBlank(empresa.getCertificadoPass())) {
            ok = false;

            ExcepcionVFDTO excepcion = ExcepcionVFDTO.builder().empresa(empresa).tipo(ExcepcionVFTipoEnum.CERTIFICADO).build();

            excepcion.setDescripcion(String.format("La empresa %s no tiene certificado", empresa.getName()));
            excepcion.setNotificarSoporte(true);

            excepcionesVFBusiness.persistir(excepcion);
        }

        // Verificados si el certificado es válido.
        if (ok && !CertUtils.validatePKCS12(empresaBIBusiness.getCertificadoRuta(empresa).toString(), empresa.getCertificadoPass())) {
            ok = false;

            ExcepcionVFDTO excepcion = ExcepcionVFDTO.builder().empresa(empresa).tipo(ExcepcionVFTipoEnum.CERTIFICADO).build();

            excepcion.setDescripcion(String.format("El certificado de la empresa %s no es válido", empresa.getName()));
            excepcion.setNotificarSoporte(true);

            excepcionesVFBusiness.persistir(excepcion);
        }

        if (ok) {
            // Damos por resuelta la excepción si hubiese alguna activa en el sistema.
            excepcionesVFBusiness.rosolver(ExcepcionVFDTO.builder().empresa(empresa).tipo(ExcepcionVFTipoEnum.CERTIFICADO).build());

            // Verificaciones sobre la fecha del certificado.
            Date fechaExpiracion = CertUtils.getExpiryDatePKCS12(empresaBIBusiness.getCertificadoRuta(empresa).toString(),
                    empresa.getCertificadoPass());

            if (fechaExpiracion == null)
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT,
                        "No se ha podido obtener la fecha de expiración de un certificado válido");

            // Verificamos si el certificado expira en 15 o menos días.
            Calendar calendarFechaExpiracion = Calendar.getInstance();
            calendarFechaExpiracion.setTime(fechaExpiracion);
            calendarFechaExpiracion.add(Calendar.DAY_OF_MONTH, -15);

            Calendar calendarNow = Calendar.getInstance();
            if (calendarFechaExpiracion.compareTo(calendarNow) <= 0) {
                ExcepcionVFDTO excepcion = ExcepcionVFDTO.builder().empresa(empresa).tipo(ExcepcionVFTipoEnum.CERTIFICADO_EXPIRY_DATE_15).build();

                excepcion.setDescripcion(String.format("El certificado de la empresa %s caduca en 15 días", empresa.getName()));
                excepcion.setNotificarSoporte(true);

                excepcionesVFBusiness.persistir(excepcion);
            } else {
                // Damos por resuelta la excepción si hubiese alguna activa en el sistema.
                excepcionesVFBusiness
                        .rosolver(ExcepcionVFDTO.builder().empresa(empresa).tipo(ExcepcionVFTipoEnum.CERTIFICADO_EXPIRY_DATE_15).build());

                // Verificamos si el certificado expira en 45 o menos días.
                calendarFechaExpiracion.add(Calendar.DAY_OF_MONTH, -45);

                if (calendarFechaExpiracion.compareTo(calendarNow) <= 0) {
                    ExcepcionVFDTO excepcion = ExcepcionVFDTO.builder().empresa(empresa).tipo(ExcepcionVFTipoEnum.CERTIFICADO_EXPIRY_DATE_45).build();

                    excepcion.setDescripcion(String.format("El certificado de la empresa %s caduca en 60 días", empresa.getName()));

                    excepcionesVFBusiness.persistir(excepcion);
                } else {
                    // Damos por resuelta la excepción si hubiese alguna activa en el sistema.
                    excepcionesVFBusiness
                            .rosolver(ExcepcionVFDTO.builder().empresa(empresa).tipo(ExcepcionVFTipoEnum.CERTIFICADO_EXPIRY_DATE_45).build());
                }
            }
        }

        return ok;
    }

    private void doActionEmpresa(EmpresaBIDTO empresa)
            throws BusinessException, RuleException, ApiException, KeyStoreException, NoSuchAlgorithmException, CertificateException, IOException {
        try {
            Objects.requireNonNull(empresa, EMPRESA);

            // Si no existe ningún modo de trabajo, el sistema no está trabajando con VeriFactu actualmente
            if (modosTrabajoVFBusiness.modoTrabajoParaFecha(empresa, new Date()) == null) {
                logger.info("No existe un modo de trabajo VeriFactu para la empresa {}", empresa);
                return;
            }

            // Verificamos el estado del certificado de cada empresa
            if (!validarCertificados(empresa)) {
                logger.info("Certificado no válido para la empresa {}", empresa);
                return;
            }

            if (ejecucionBloqueada(empresa)) {
                logger.info("Ejecución bloqueada para la empresa {}", empresa);
                return;
            }

            verifactuModosTrabajoEventosVFBusiness.crearEvento(empresa);

            RegistrarAltaDTO registrarAltaDto;

            do {
                registrarAltaDto = registrarAltaBusiness.doAction(empresa, VerifactuProcesoEnum.REGISTRO);
            } while (!registrarAltaDto.getRegistros().isEmpty());

            List<Response> listResponse;

            do {
                listResponse = registrarAltaRemitirComunicacioneBusiness.doAction(empresa, VerifactuProcesoEnum.REMISION);
            } while (!listResponse.isEmpty());

            do {
                listResponse = registrarAltaRemitirComunicacioneBusiness.doAction(empresa, VerifactuProcesoEnum.REQUERIMIENTO);
            } while (!listResponse.isEmpty());

            // Procesamos las respuestas de las comunicaciones sin procesar.
            procesarRespuestasComunicaciones(empresa);

            resolverExcepcionVFConexion(empresa);
        } catch (TrazabilidadException e) {
            generarExcepcionTrazabilidad(empresa, e);
        } catch (ServiceException e) {
            generarExcepcionConexion(empresa, e);
        }
    }

}
