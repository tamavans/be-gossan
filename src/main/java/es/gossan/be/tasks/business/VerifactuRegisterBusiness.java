package es.gossan.be.tasks.business;

import java.util.Calendar;
import java.util.Date;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.it.verifactu.GenerarComunicacionesBusiness;
import es.gossan.be.app.it.verifactu.IComunicarBusiness;
import es.gossan.be.app.it.verifactu.IComunicarBusiness.Response;
import es.gossan.be.app.it.verifactu.IProcesarRespuestaBusiness;
import es.gossan.be.app.it.verifactu.IRegistrarBusiness;
import es.gossan.be.app.it.verifactu.RemitirComunicacionBusiness;
import es.gossan.common.dto.app.bi.facturacion.FacturaBIDTO;
import es.gossan.common.dto.app.bi.facturacion.FacturaVerifactuComunicacionEstadoEnum;
import es.gossan.common.dto.app.bi.facturacion.FacturaVerifactuRegistroEstadoEnum;
import es.gossan.common.dto.app.it.verifactu.ComunicacionVFDTO;
import es.gossan.common.dto.app.it.verifactu.ComunicacionVFEstadoEnum;
import es.gossan.common.dto.app.it.verifactu.ExcepcionVFDTO;
import es.gossan.common.dto.app.it.verifactu.ExcepcionVFTipoEnum;
import es.gossan.common.dto.app.it.verifactu.SettingVFDTO;
import es.gossan.common.dto.app.it.verifactu.VerifactuProcesoEnum;
import es.gossan.common.utils.Constantes;
import es.gossan.common.utils.UtilsEnum;
import es.gossan.common.utils.conn.ConnectionProfileEnum;
import es.gossan.kernel.app.bi.facturacion.business.IFacturaBIBusiness;
import es.gossan.kernel.app.it.verifactu.business.IComunicacionesVFBusiness;
import es.gossan.kernel.app.it.verifactu.business.IExcepcionesVFBusiness;
import es.gossan.kernel.app.it.verifactu.business.ISettingsVFBusiness;
import es.gossan.kernel.app.it.verifactu.exceptions.TrazabilidadException;
import es.gossan.kernel.config.IContextApp;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.system.util.FSync;

@Component("verifactuRegisterBusiness")
@RequestScope
public class VerifactuRegisterBusiness implements ITasksBusiness {

    private static final Logger logger = LoggerFactory.getLogger(VerifactuRegisterBusiness.class);

    @Autowired
    private IContextApp contextApp;
    @Autowired
    @Qualifier("registrarAltaBusiness")
    private IRegistrarBusiness registrarAltaBusiness;
    @Autowired
    private IFacturaBIBusiness facturaBIBusiness;
    @Autowired
    private ISettingsVFBusiness settingsVFBusiness;
    @Autowired
    private IComunicarBusiness comunicarBusiness;
    @Autowired
    private IProcesarRespuestaBusiness procesarRespuestaBusiness;
    @Autowired
    private IExcepcionesVFBusiness excepcionesVFBusiness;
    @Autowired
    private GenerarComunicacionesBusiness generarComunicacionesBusiness;
    @Autowired
    private RemitirComunicacionBusiness remitirComunicacionBusiness;
    @Autowired
    private IComunicacionesVFBusiness comunicacionesVFBusiness;

    private static final FSync<ConnectionProfileEnum, ConnectionProfileEnum, Object> runSync = new FSync<>();
    private static Date proximaHoraEnvio;

    static {
        proximaHoraEnvio = Calendar.getInstance().getTime(); // TODO Tiene que ser por perfil.
    }

    @Override
    public void run() {
        try {
            if (!contextApp.isValidConnectionProfile()) {
                logger.info("Perfil de conexión no válido {}", contextApp.getProfile());
                return;
            }

            runSync.execute(contextApp.getProfile(), contextApp.getProfile(), connectionProfile -> {

                logger.info("Inicio perfil {}.", connectionProfile.name());

                doAction();

                logger.info("Fin perfil {}.", connectionProfile.name());

                return null;
            });
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }
    }

    private void doAction() {
        try {
            // TODO Verificamos el estado del certificado de cada idEmisorFactura.

            if (ejecucionBloqueada())
                return;

            // TODO Remitimos comunicaciones que no hayan podido comunicarse por un error de comunicación con Verifactu, tendrán el estado a null.

            registrarFacturacionAltas(VerifactuProcesoEnum.REGISTRO);

            registrarFacturacionAltas(VerifactuProcesoEnum.REMISION);

            registrarFacturacionAltas(VerifactuProcesoEnum.REQUERIMIENTO);

            generarComunicaciones();

            remitirComunicaciones();

            // TODO Informamos a Soporte de la excepciones.
        } catch (TrazabilidadException e) {
            generarExcepcionVFAnomaliaTrazabilidad(e);
        } catch (Exception e) {
            tratarException(e);
        }
    }

    private void generarExcepcionVFAnomaliaTrazabilidad(TrazabilidadException e) {
        try {
            ExcepcionVFDTO excepcion = new ExcepcionVFDTO();

            excepcion.setTipo(ExcepcionVFTipoEnum.ANOMALIA_TRAZABILIDAD);
            excepcion.setDescripcion(e.getMessage());
            excepcion.setDetalle(e.getDetalle());

            excepcionesVFBusiness.create(excepcion);
        } catch (Exception e1) {
            logger.error(e.getMessage(), e);
            logger.error(e1.getMessage(), e1);
        }
    }

    private void registrarFacturacionAltas(VerifactuProcesoEnum proceso)
            throws BusinessException, RuleException, ApiException, TrazabilidadException {

        FacturaBIDTO facturaFilter = new FacturaBIDTO();

        switch (proceso) {
            case REGISTRO:
                facturaFilter.setVerifactuRegistroEstado(FacturaVerifactuRegistroEstadoEnum.PENDIENTE_REGISTRAR);
                break;
            case REQUERIMIENTO:
                facturaFilter.setVerifactuRequerimientoEstado(FacturaVerifactuComunicacionEstadoEnum.PENDIENTE_REGISTRAR);
                break;
            case REMISION:
                facturaFilter.setVerifactuRemisionEstado(FacturaVerifactuComunicacionEstadoEnum.PENDIENTE_REGISTRAR);
                break;
            default:
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT,
                        String.format(Constantes.BusinessExceptionCause.VALOR_X_NO_VALIDO, proceso));
        }

        List<FacturaBIDTO> listFacturaPedienteRegistrar = facturaBIBusiness.find(facturaFilter);

        for (FacturaBIDTO facturaLoop : listFacturaPedienteRegistrar) {
            registrarAltaBusiness.doAction(facturaLoop, proceso);
        }
    }

    private void remitirComunicaciones() throws BusinessException, RuleException, ApiException {

        List<ComunicacionVFDTO> listComunicacionForComunicar = comunicacionesVFBusiness.forComunicar();

        boolean test = true; // TODO Se tendrá que obtener consultando gs_param.

        for (ComunicacionVFDTO comunicacionForComunicarLoop : listComunicacionForComunicar) {

            esperarProximaHoraEnvio();

            Response response = remitirComunicacionBusiness.doAction(comunicacionForComunicarLoop, test);

            if (response.getComunicacion().getException() == null) {
                actualizarProximaHoraEnvio(response.getTiempoEsperaEnvio());

                if (response.getComunicacion().getEstado() == ComunicacionVFEstadoEnum.INCORRECTO) {
                    generarExcepcionForComunicacion(response.getComunicacion(), ExcepcionVFTipoEnum.ERROR_COMUNICACION_INCORRECTA);

                    // Detenemos el proceso de remisión.
                    break;
                } else {
                    resolverExcepcionForComunicacion(comunicacionForComunicarLoop);
                }
            } else {
                generarExcepcionForComunicacion(response.getComunicacion(), ExcepcionVFTipoEnum.ERROR_COMUNICACION);

                // Detenemos el proceso de remisión.
                break;
            }
        }
    }

    private void resolverExcepcionForComunicacion(ComunicacionVFDTO comunicacion) throws BusinessException, RuleException, ApiException {

        ExcepcionVFDTO excepcionFilter = new ExcepcionVFDTO();

        excepcionFilter.setComunicacion(comunicacion);

        List<ExcepcionVFDTO> listExcepcion = excepcionesVFBusiness.find(excepcionFilter);

        for (ExcepcionVFDTO excepcionLoop : listExcepcion) {
            excepcionLoop.setResuelta(true);

            excepcionesVFBusiness.modify(excepcionFilter);
        }
    }

    private void generarExcepcionForComunicacion(ComunicacionVFDTO comunicacion, ExcepcionVFTipoEnum tipo)
            throws BusinessException, RuleException, ApiException {
        ExcepcionVFDTO excepcion = new ExcepcionVFDTO();

        excepcion.setTipo(tipo);
        excepcion.setDescripcion(tipo.getDescripcion());
        excepcion.setComunicacion(comunicacion);
        excepcion.setDetalle(comunicacion.getException());

        excepcionesVFBusiness.create(excepcion);
    }

    private static void actualizarProximaHoraEnvio(String tiempoEsperaEnvio) {
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.SECOND, Integer.parseInt(tiempoEsperaEnvio));
        proximaHoraEnvio = calendar.getTime();
    }

    private static void esperarProximaHoraEnvio() {
        Calendar calendar = Calendar.getInstance();

        if (calendar.getTime().compareTo(proximaHoraEnvio) < 0)
            UtilsEnum.instance.sleep(proximaHoraEnvio.getTime() - calendar.getTimeInMillis());
    }

    private void tratarException(Exception e) {
        try {
            ExcepcionVFDTO excepcion = new ExcepcionVFDTO();

            excepcion.setTipo(ExcepcionVFTipoEnum.ERROR);
            excepcion.setDescripcion(e.getMessage());
            excepcion.setDetalle(e.toString());

            excepcionesVFBusiness.create(excepcion);
        } catch (Exception e1) {
            logger.error(e.getMessage(), e);
            logger.error(e1.getMessage(), e1);
        }
    }

    /**
     * Verifica si es posible ejecutar el proceso atendiendo a las excepciones que existen en el sistema si resolver.
     */
    private boolean ejecucionBloqueada() throws BusinessException, RuleException, ApiException {
        ExcepcionVFDTO excepcionFilter = new ExcepcionVFDTO();

        excepcionFilter.setResuelta(false);

        List<ExcepcionVFDTO> listExcepcion = excepcionesVFBusiness.find(excepcionFilter);

        for (ExcepcionVFDTO excepcionLoop : listExcepcion) {
            if (excepcionLoop.getTipo() == ExcepcionVFTipoEnum.ERROR //
                    || excepcionLoop.getTipo() == ExcepcionVFTipoEnum.ERROR_COMUNICACION_INCORRECTA //
                    || excepcionLoop.getTipo() == ExcepcionVFTipoEnum.ANOMALIA_TRAZABILIDAD //
                    || excepcionLoop.getTipo() == ExcepcionVFTipoEnum.CERTIFICADO_CADUCADO) {
                return true;
            }
        }

        return false;
    }

    private void generarComunicaciones() throws BusinessException, RuleException, ApiException {
        List<SettingVFDTO> listSettingDistincIdEmisorFactura = settingsVFBusiness.getDistinctIdEmisorFactura();

        for (SettingVFDTO settingLoop : listSettingDistincIdEmisorFactura) {
            generarComunicacionesBusiness.doAction(settingLoop.getIdEmisorFactura(), VerifactuProcesoEnum.REMISION);

            generarComunicacionesBusiness.doAction(settingLoop.getIdEmisorFactura(), VerifactuProcesoEnum.REQUERIMIENTO);
        }
    }
}
