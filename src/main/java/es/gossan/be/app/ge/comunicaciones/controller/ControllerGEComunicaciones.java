package es.gossan.be.app.ge.comunicaciones.controller;

import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.app.ge.comunicaciones.business.IComunicacionesBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.ge.comunicaciones.ComunicacionesDTO;
import es.gossan.common.dto.app.ge.comunicaciones.EnviarAlarmasDTO;
import es.gossan.common.dto.app.ge.comunicaciones.EnviarCorreosBuscadorDTO;
import es.gossan.common.dto.app.ge.comunicaciones.EnviarCorreosConsultaDTO;
import es.gossan.common.dto.app.ge.comunicaciones.EnviarSmsBuscadorDTO;
import es.gossan.common.dto.app.ge.comunicaciones.EnviarSmsConsultaDTO;
import es.gossan.common.utils.BEURI;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.GE.CONTROLLER_GE_COMUNICACIONES)
public class ControllerGEComunicaciones {

    private static Logger logger = LoggerFactory.getLogger(ControllerGEComunicaciones.class);

    @Autowired
    IComunicacionesBusiness comunicacionesBusiness;

    @PostMapping(path = "/generarComunicacionesDevoluciones")
    public Long generarComunicacionesDevoluciones() {
        try {
            return comunicacionesBusiness.generarComunicacionesDevoluciones();
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }

    @PutMapping(path = "/avanzarIncidenciasEnBloque")
    public Long avanzarIncidenciasEnBloque(@RequestBody ComunicacionesDTO dto) {
        try {
            return comunicacionesBusiness.avanzarIncidenciasEnBloque(dto);
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }

    @PostMapping(path = "/enviarAlarmas")
    public void enviarAlarmas(@RequestBody EnviarAlarmasDTO dto) {
        comunicacionesBusiness.enviarAlarmas(dto);
    }

    @GetMapping(path = "/activeProcEnvioAlarmas")
    public boolean isActiveProcEnvioAlarmas() {
        return comunicacionesBusiness.isActiveProcEnvioAlarmas();
    }

    @PostMapping(path = "/enviarCorreosConsulta")
    public void enviarCorreosConsulta(@RequestBody EnviarCorreosConsultaDTO dto) {
        comunicacionesBusiness.enviarCorreosConsulta(dto);
    }

    @PostMapping(path = "/enviarSmsConsulta")
    public void enviarSmsConsulta(@RequestBody EnviarSmsConsultaDTO dto) {
        comunicacionesBusiness.enviarSmsConsulta(dto);
    }

    @PostMapping(path = "/enviarCorreosBuscador")
    public void enviarCorreosBuscador(@RequestBody EnviarCorreosBuscadorDTO dto) {
        comunicacionesBusiness.enviarCorreosBuscador(dto);
    }

    @PostMapping(path = "/enviarSmsBuscador")
    public void enviarSmsBuscador(@RequestBody EnviarSmsBuscadorDTO dto) {
        comunicacionesBusiness.enviarSmsBuscador(dto);
    }
}
