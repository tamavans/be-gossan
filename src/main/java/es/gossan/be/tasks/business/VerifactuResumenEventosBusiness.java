package es.gossan.be.tasks.business;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.Date;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.it.verifactu.ICrearResumenEventos;
import es.gossan.common.dto.app.bi.facturacion.EmpresaBIDTO;
import es.gossan.common.dto.app.it.verifactu.EventoVFDTO;
import es.gossan.common.dto.app.it.verifactu.ExcepcionVFCriteriaDTO;
import es.gossan.common.dto.app.it.verifactu.ExcepcionVFDTO;
import es.gossan.common.dto.app.it.verifactu.ExcepcionVFTipoEnum;
import es.gossan.common.dto.app.it.verifactu.RegistroVFDTO;
import es.gossan.kernel.app.bi.facturacion.business.IEmpresaBIBusiness;
import es.gossan.kernel.app.it.verifactu.business.IEventosVFBusiness;
import es.gossan.kernel.app.it.verifactu.business.IExcepcionesVFBusiness;
import es.gossan.kernel.app.it.verifactu.business.IRegistrosVFBusiness;
import es.gossan.kernel.app.it.verifactu.business.ISettingsVFBusiness;
import es.gossan.kernel.config.IContextApp;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;

@Component
@RequestScope
public class VerifactuResumenEventosBusiness implements ITasksBusiness {

    private static final Logger logger = LoggerFactory.getLogger(VerifactuResumenEventosBusiness.class);

    private final IContextApp contextApp;
    private final IEmpresaBIBusiness empresaBIBusiness;
    private final IEventosVFBusiness eventosVFBusiness;
    private final IRegistrosVFBusiness registrosVFBusiness;
    private final IExcepcionesVFBusiness excepcionesVFBusiness;
    private final ICrearResumenEventos crearResumenEventos;
    private final ISettingsVFBusiness settingsVFBusiness;

    @Autowired
    public VerifactuResumenEventosBusiness(//
            IContextApp contextApp, //
            IEmpresaBIBusiness empresaBIBusiness, //
            IEventosVFBusiness eventosVFBusiness, //
            IRegistrosVFBusiness registrosVFBusiness, //
            IExcepcionesVFBusiness excepcionesVFBusiness, //
            ICrearResumenEventos crearResumenEventos, //
            ISettingsVFBusiness settingsVFBusiness) {
        super();

        this.contextApp = contextApp;
        this.empresaBIBusiness = empresaBIBusiness;
        this.eventosVFBusiness = eventosVFBusiness;
        this.registrosVFBusiness = registrosVFBusiness;
        this.excepcionesVFBusiness = excepcionesVFBusiness;
        this.crearResumenEventos = crearResumenEventos;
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

            excepcionesVFBusiness.notificarExcepciones(List.of(ExcepcionVFTipoEnum.ERROR_RESUMEN_EVENTOS));

            logger.info("Fin perfil {}.", contextApp.getProfile().name());
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }
    }

    private void doAction() throws BusinessException, RuleException, ApiException {

        logger.info("--- RESUMEN DE EVENTOS: INICIO del proceso de resumen de eventos ---");

        EmpresaBIDTO empresa = null;

        try {
            List<EmpresaBIDTO> listEmpresaAll = empresaBIBusiness.findAll(null);

            for (EmpresaBIDTO empresaLoop : listEmpresaAll) {
                empresa = empresaLoop;
                doActionEmpresa(empresa);
            }
        } catch (Exception e) {
            tratarException(e, empresa, ExcepcionVFTipoEnum.DESCONOCIDA);
        }
    }

    private void doActionEmpresa(EmpresaBIDTO empresa) {
        try {
            if (ejecucionBloqueada(empresa))
                return;

            EventoVFDTO filterEvento = new EventoVFDTO();
            filterEvento.setEmpresa(empresa);
            List<EventoVFDTO> listEventos = eventosVFBusiness.getEventosResumen(filterEvento);

            RegistroVFDTO filterRegistro = new RegistroVFDTO();
            filterRegistro.setEmpresa(empresa);
            List<RegistroVFDTO> listRegistros = registrosVFBusiness.getRegistrosResumen(filterRegistro);

            crearResumenEventos.doAction(empresa, listEventos, listRegistros);
        } catch (Exception e) {
            tratarException(e, empresa, ExcepcionVFTipoEnum.ERROR_RESUMEN_EVENTOS);
        }
    }

    /**
     * Verifica si es posible ejecutar el proceso atendiendo a las excepciones que existen en el sistema si resolver.
     * 
     * @return <code>true</code> ejecución bloqueada.<br>
     *         <code>false</code> ejecución no bloqueada.
     */
    private boolean ejecucionBloqueada(EmpresaBIDTO empresa) throws BusinessException, RuleException, ApiException {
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

    private void tratarException(Exception ex, EmpresaBIDTO empresa, ExcepcionVFTipoEnum tipo) {
        try {
            if (empresa == null) {
                logger.error(ex.getMessage(), ex);
            } else {
                // Convierte el stack trace a String
                StringWriter sw = new StringWriter();
                PrintWriter pw = new PrintWriter(sw);

                ex.printStackTrace(pw);

                ExcepcionVFDTO excepcion = new ExcepcionVFDTO();

                excepcion.setEmpresa(empresa);
                excepcion.setTipo(tipo);
                excepcion.setDescripcion(ex.getMessage());
                excepcion.setDetalle(sw.toString());
                excepcion.setNotificarSoporte(true);

                excepcionesVFBusiness.persistir(excepcion);
            }
        } catch (Exception e) {
            logger.error(ex.getMessage(), ex);
            logger.error(e.getMessage(), e);
        }
    }
}
