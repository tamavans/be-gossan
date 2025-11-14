package es.gossan.be.tasks.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Lazy;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.tasks.business.ITasksBusiness;
import es.gossan.common.utils.BEURI;
import es.gossan.common.utils.conn.ConnectionProfileEnum;
import es.gossan.kernel.config.IContextApp;
import es.gossan.kernel.system.util.FSync;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.TASKS.BASE)
public class ControllerTasks {

    private static Logger logger = LoggerFactory.getLogger(ControllerTasks.class);

    private final IContextApp contextApp;
    private final ITasksBusiness luceneIndexClienteBusiness;
    private final ITasksBusiness checkPointBusiness;
    private final ITasksBusiness avanzarIncidenciasBusiness;
    private final ITasksBusiness envioAlarmasRadeBusiness;
    private final ITasksBusiness verifactuRegisterBusiness;
    private final ITasksBusiness verifactuResumenEventosBusiness;

    // Las tareas de VeriFactu no se pueden solapar
    private static final FSync<ConnectionProfileEnum, ConnectionProfileEnum, Object> verifactuRunSync = new FSync<>();

    @Autowired
    public ControllerTasks(//
            IContextApp contextApp, //
            @Lazy @Qualifier("luceneIndexClienteBusiness") ITasksBusiness luceneIndexClienteBusiness, //
            @Lazy @Qualifier("checkPointBusiness") ITasksBusiness checkPointBusiness, //
            @Lazy @Qualifier("avanzarIncidenciasBusiness") ITasksBusiness avanzarIncidenciasBusiness, //
            @Lazy @Qualifier("envioAlarmasRadeBusiness") ITasksBusiness envioAlarmasRadeBusiness, //
            @Lazy @Qualifier("verifactuRegisterBusiness") ITasksBusiness verifactuRegisterBusiness, //
            @Lazy @Qualifier("verifactuResumenEventosBusiness") ITasksBusiness verifactuResumenEventosBusiness //
    ) {
        super();
        this.contextApp = contextApp;
        this.luceneIndexClienteBusiness = luceneIndexClienteBusiness;
        this.checkPointBusiness = checkPointBusiness;
        this.avanzarIncidenciasBusiness = avanzarIncidenciasBusiness;
        this.envioAlarmasRadeBusiness = envioAlarmasRadeBusiness;
        this.verifactuRegisterBusiness = verifactuRegisterBusiness;
        this.verifactuResumenEventosBusiness = verifactuResumenEventosBusiness;
    }

    @PostMapping(value = BEURI.TASKS.LUCENE_INDEX_CLIENTS)
    public void luceneIndexClients() {
        try {
            if (!isValidConnectionProfile())
                return;

            luceneIndexClienteBusiness.run();
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        }
    }

    @PostMapping(value = BEURI.TASKS.CHECK_POINT)
    public void checkPoint() {
        try {
            if (!isValidConnectionProfile())
                return;

            checkPointBusiness.run();
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        }
    }

    @PostMapping(value = BEURI.TASKS.AVANZAR_INCIDENCIAS)
    public void avanzarIncidencias() {
        try {
            if (!isValidConnectionProfile())
                return;

            avanzarIncidenciasBusiness.run();
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        }
    }

    @PostMapping(value = BEURI.TASKS.ENVIO_ALARMAS_RADE)
    public void envioAlarmasRade() {
        try {
            if (!isValidConnectionProfile())
                return;

            envioAlarmasRadeBusiness.run();
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        }
    }

    @PostMapping(value = BEURI.TASKS.VERIFACTU_REGISTER)
    public void verifactuRegister() {
        try {
            if (!isValidConnectionProfile())
                return;

            verifactuRunSync.execute(contextApp.getProfile(), contextApp.getProfile(), connectionProfile -> {

                verifactuRegisterBusiness.run();

                return null;
            });
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        }
    }

    @PostMapping(value = BEURI.TASKS.VERIFACTU_RESUMEN_EVENTOS)
    public void verifactuResumenEventos() {
        try {
            if (!isValidConnectionProfile())
                return;

            verifactuRunSync.execute(contextApp.getProfile(), contextApp.getProfile(), connectionProfile -> {

                verifactuResumenEventosBusiness.run();

                return null;
            });
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        }
    }

    private boolean isValidConnectionProfile() {
        if (contextApp.isValidConnectionProfile()) {
            return true;
        } else {
            logger.info("Perfil de conexión no válido {}", contextApp.getProfile());
            return false;
        }
    }
}
