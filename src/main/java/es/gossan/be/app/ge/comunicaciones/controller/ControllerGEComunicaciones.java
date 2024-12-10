package es.gossan.be.app.ge.comunicaciones.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.core.BasicController;
import es.gossan.common.dto.app.ge.comunicaciones.ComunicacionesDTO;
import es.gossan.common.dto.app.ge.comunicaciones.EnviarAlarmasDTO;
import es.gossan.common.dto.app.ge.comunicaciones.EnviarCorreosBuscadorDTO;
import es.gossan.common.dto.app.ge.comunicaciones.EnviarCorreosConsultaDTO;
import es.gossan.common.dto.app.ge.comunicaciones.EnviarSmsBuscadorDTO;
import es.gossan.common.dto.app.ge.comunicaciones.EnviarSmsConsultaDTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.ge.comunicaciones.business.IComunicacionesBusiness;
import es.gossan.kernel.core.utils.IUtilsMessages;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.GE.CONTROLLER_GE_COMUNICACIONES)
public class ControllerGEComunicaciones {

    private static Logger logger = LoggerFactory.getLogger(ControllerGEComunicaciones.class);

    @Autowired
    IComunicacionesBusiness comunicacionesBusiness;
    @Autowired
    protected IUtilsMessages utilsMessages;

    @PostMapping(path = "/generarComunicacionesDevoluciones")
    public Long generarComunicacionesDevoluciones() {
        try {
            return comunicacionesBusiness.generarComunicacionesDevoluciones();
        } catch (Exception e) {
            BasicController.managerException(e, logger, utilsMessages);

            throw new IllegalStateException();
        }
    }

    @PutMapping(path = "/avanzarIncidenciasEnBloque")
    public Long avanzarIncidenciasEnBloque(@RequestBody ComunicacionesDTO dto) {
        try {
            return comunicacionesBusiness.avanzarIncidenciasEnBloque(dto);
        } catch (Exception e) {
            BasicController.managerException(e, logger, utilsMessages);

            throw new IllegalStateException();
        }
    }

    @PostMapping(path = "/enviarAlarmas")
    public void enviarAlarmas(@RequestBody EnviarAlarmasDTO dto) {
        try {
            comunicacionesBusiness.enviarAlarmas(dto);
        } catch (Exception e) {
            BasicController.managerException(e, logger, utilsMessages);

            throw new IllegalStateException();
        }
    }

    @GetMapping(path = "/activeProcEnvioAlarmas")
    public boolean isActiveProcEnvioAlarmas() {
        try {
            return comunicacionesBusiness.isActiveProcEnvioAlarmas();
        } catch (Exception e) {
            BasicController.managerException(e, logger, utilsMessages);

            throw new IllegalStateException();
        }
    }

    @PostMapping(path = "/enviarCorreosConsulta")
    public void enviarCorreosConsulta(@RequestBody EnviarCorreosConsultaDTO dto) {
        try {
            comunicacionesBusiness.enviarCorreosConsulta(dto);
        } catch (Exception e) {
            BasicController.managerException(e, logger, utilsMessages);

            throw new IllegalStateException();
        }
    }

    @PostMapping(path = "/enviarSmsConsulta")
    public void enviarSmsConsulta(@RequestBody EnviarSmsConsultaDTO dto) {
        try {
            comunicacionesBusiness.enviarSmsConsulta(dto);
        } catch (Exception e) {
            BasicController.managerException(e, logger, utilsMessages);

            throw new IllegalStateException();
        }
    }

    @PostMapping(path = "/enviarCorreosBuscador")
    public void enviarCorreosBuscador(@RequestBody EnviarCorreosBuscadorDTO dto) {
        try {
            comunicacionesBusiness.enviarCorreosBuscador(dto);
        } catch (Exception e) {
            BasicController.managerException(e, logger, utilsMessages);

            throw new IllegalStateException();
        }
    }

    @PostMapping(path = "/enviarSmsBuscador")
    public void enviarSmsBuscador(@RequestBody EnviarSmsBuscadorDTO dto) {
        try {
            comunicacionesBusiness.enviarSmsBuscador(dto);
        } catch (Exception e) {
            BasicController.managerException(e, logger, utilsMessages);

            throw new IllegalStateException();
        }
    }
}
