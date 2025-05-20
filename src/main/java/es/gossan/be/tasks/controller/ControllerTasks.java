package es.gossan.be.tasks.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.tasks.business.ITasksBusiness;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.config.IContextApp;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.TASKS.BASE)
public class ControllerTasks {

    private static Logger logger = LoggerFactory.getLogger(ControllerTasks.class);

    @Autowired
    private IContextApp contextApp;
    @Autowired
    private ITasksBusiness luceneIndexClienteBusiness;
    @Autowired
    private ITasksBusiness checkPointBusiness;
    @Autowired
    private ITasksBusiness avanzarIncidenciasBusiness;
    @Autowired
    private ITasksBusiness envioAlarmasRadeBusiness;
    @Autowired
    @Lazy
    private ITasksBusiness verifactuRegisterBusiness;
    @Autowired
    @Lazy
    private ITasksBusiness verifactuResumenEventosBusiness;
    @Autowired
    @Lazy
    private ITasksBusiness verifactuSummaryBusiness;

    @PostMapping(value = BEURI.TASKS.LUCENE_INDEX_CLIENTS)
    public void luceneIndexClients() {
        try {
            luceneIndexClienteBusiness.run();
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        }
    }

    @PostMapping(value = BEURI.TASKS.CHECK_POINT)
    public void checkPoint() {
        try {
            checkPointBusiness.run();
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        }
    }

    @PostMapping(value = BEURI.TASKS.AVANZAR_INCIDENCIAS)
    public void avanzarIncidencias() {
        try {
            avanzarIncidenciasBusiness.run();
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        }
    }

    @PostMapping(value = BEURI.TASKS.ENVIO_ALARMAS_RADE)
    public void envioAlarmasRade() {
        try {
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

            verifactuRegisterBusiness.run();
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        }
    }

    @PostMapping(value = BEURI.TASKS.VERIFACTU_RESUMEN_EVENTOS)
    public void verifactuResumenEventos() {
        try {
            if (!isValidConnectionProfile())
                return;

            verifactuResumenEventosBusiness.run();
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        }
    }

    @PostMapping(value = BEURI.TASKS.VERIFACTU_SUMMARY)
    public void verifactuSummary() {
        try {
            if (!isValidConnectionProfile())
                return;

            verifactuSummaryBusiness.run();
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
