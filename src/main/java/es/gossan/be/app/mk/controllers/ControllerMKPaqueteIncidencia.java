package es.gossan.be.app.mk.controllers;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.github.fge.jsonpatch.mergepatch.JsonMergePatch;

import es.gossan.be.core.BasicController;
import es.gossan.be.core.exceptions.http.ServiceUnavailableException;
import es.gossan.common.dto.app.mk.comercial.PaqueteIncidenciaMKDTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.mk.business.IPaqueteIncidenciaMKBusiness;
import es.gossan.kernel.app.mk.mapper.PaqueteIncidenciaMKMapper;
import springfox.documentation.annotations.ApiIgnore;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.MK.CONTROLLER_MK_PAQUETE_INCIDENCIA)
public class ControllerMKPaqueteIncidencia extends BasicController<PaqueteIncidenciaMKDTO, PaqueteIncidenciaMKMapper, IPaqueteIncidenciaMKBusiness> {

    private static Logger logger = LoggerFactory.getLogger(ControllerMKPaqueteIncidencia.class);

    @Override
    @Autowired
    public void setBusiness(IPaqueteIncidenciaMKBusiness paqueteServicioMKBusiness) {
        super.setBusiness(paqueteServicioMKBusiness);
    }

    @Override
    protected PaqueteIncidenciaMKDTO getObjectFor(Long id) {
        throw new IllegalStateException();
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

    // === Ignores ===

    // obtenerTodos

    @ApiIgnore
    @Override
    public PaqueteIncidenciaMKDTO obtenerPorID(Long id) {
        throw new ServiceUnavailableException();
    }

    // search

    // create

    // update

    @ApiIgnore
    @Override
    public void delete(Long id) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public PaqueteIncidenciaMKDTO updatePatch(Long id, JsonMergePatch jsonMerge) {
        throw new ServiceUnavailableException();
    }

    // === Propios ===

    @GetMapping(path = "/paquete/{codPaquete}")
    public PaqueteIncidenciaMKDTO obtenerPorPaquete(@PathVariable Long codPaquete) {
        try {
            PaqueteIncidenciaMKDTO paqueteIncidencia = new PaqueteIncidenciaMKDTO();
            paqueteIncidencia.setId(codPaquete);
            return getBusiness().findById(paqueteIncidencia);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @DeleteMapping(path = "/paquete/{codPaquete}")
    public void deletePorPaquete(@PathVariable Long codPaquete) {
        try {
            PaqueteIncidenciaMKDTO paqueteIncidencia = new PaqueteIncidenciaMKDTO();
            paqueteIncidencia.setId(codPaquete);
            getBusiness().delete(paqueteIncidencia);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

}
