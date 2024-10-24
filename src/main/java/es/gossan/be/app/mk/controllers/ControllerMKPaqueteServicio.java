package es.gossan.be.app.mk.controllers;

import java.util.Date;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.github.fge.jsonpatch.mergepatch.JsonMergePatch;

import es.gossan.be.core.BasicController;
import es.gossan.be.core.exceptions.http.ServiceUnavailableException;
import es.gossan.common.dto.app.mk.comercial.PaqueteServicioMKDTO;
import es.gossan.common.dto.app.mk.comercial.PaquetesMKDTO;
import es.gossan.common.dto.app.mk.comercial.ServiciosMKDTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.mk.business.IPaqueteServicioMKBusiness;
import es.gossan.kernel.app.mk.mapper.PaqueteServicioMKMapper;
import springfox.documentation.annotations.ApiIgnore;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.MK.CONTROLLER_MK_PAQUETESERVICIO)
public class ControllerMKPaqueteServicio extends BasicController<PaqueteServicioMKDTO, PaqueteServicioMKMapper, IPaqueteServicioMKBusiness> {

    private static Logger logger = LoggerFactory.getLogger(ControllerMKPaqueteServicio.class);

    @Override
    @Autowired
    public void setBusiness(IPaqueteServicioMKBusiness paqueteServicioMKBusiness) {
        super.setBusiness(paqueteServicioMKBusiness);
    }

    @Override
    protected PaqueteServicioMKDTO getObjectFor(Long id) {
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
    public PaqueteServicioMKDTO obtenerPorID(Long id) {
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
    public PaqueteServicioMKDTO updatePatch(Long id, JsonMergePatch jsonMerge) {
        throw new ServiceUnavailableException();
    }

    // === Propios ===

    @GetMapping(path = "/{codPaquete}/{codServicio}/{codSec}")
    public PaqueteServicioMKDTO obtenerPorCodPaqueteCodServicioCodSec(@PathVariable Long codPaquete, @PathVariable Long codServicio,
            @PathVariable Long codSec) {
        try {
            PaqueteServicioMKDTO ps = new PaqueteServicioMKDTO();
            ps.setPaquete(new PaquetesMKDTO(codPaquete));
            ps.setServicio(new ServiciosMKDTO(codServicio, null));
            ps.setId(codSec);
            return getBusiness().findById(ps);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @DeleteMapping(path = "/{codPaquete}/{codServicio}/{codSec}")
    public void deleteCodPaqueteCodServicioCodSec(@PathVariable Long codPaquete, @PathVariable Long codServicio, @PathVariable Long codSec) {
        try {
            PaqueteServicioMKDTO ps = new PaqueteServicioMKDTO();
            ps.setPaquete(new PaquetesMKDTO(codPaquete));
            ps.setServicio(new ServiciosMKDTO(codServicio, null));
            ps.setId(codSec);
            ps.setFecOperacion(new Date());
            getBusiness().delete(ps);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @DeleteMapping(path = "/{codPaquete}/{codServicio}/{codSec}/{fecBaja}")
    public void deleteCodPaqueteCodServicioCodSecFecBaja(@PathVariable Long codPaquete, @PathVariable Long codServicio, @PathVariable Long codSec,
            @PathVariable Long fecBaja) {
        try {
            PaqueteServicioMKDTO ps = new PaqueteServicioMKDTO();
            ps.setPaquete(new PaquetesMKDTO(codPaquete));
            ps.setServicio(new ServiciosMKDTO(codServicio, null));
            ps.setId(codSec);
            ps.setFecOperacion(new Date(fecBaja));
            getBusiness().delete(ps);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @PostMapping(path = "/createAll")
    public void createAll(@RequestBody List<PaqueteServicioMKDTO> newParam) {
        try {
            getBusiness().createAll(newParam);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @PutMapping(path = "/modifyAll")
    public void modifyAll(@RequestBody List<PaqueteServicioMKDTO> modifyParam) {
        try {
            getBusiness().modifyAll(modifyParam);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }
}
