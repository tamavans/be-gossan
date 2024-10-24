package es.gossan.be.app.pr.controller;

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
import es.gossan.common.dto.app.mk.comercial.ServiciosMKDTO;
import es.gossan.common.dto.app.pr.ServicioGolixPRDTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.pr.business.IServicioGolixPRBusiness;
import es.gossan.kernel.app.pr.mapper.ServicioGolixPRMapper;
import springfox.documentation.annotations.ApiIgnore;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.PR.CONTROLLER_PR_SERVICIO_GOLIX)
public class ControllerPRServicioGolix extends BasicController<ServicioGolixPRDTO, ServicioGolixPRMapper, IServicioGolixPRBusiness> {

    private static Logger logger = LoggerFactory.getLogger(ControllerPRServicioGolix.class);

    @Override
    @Autowired
    public void setBusiness(IServicioGolixPRBusiness servicioGolixPRBusiness) {
        super.setBusiness(servicioGolixPRBusiness);
    }

    @Override
    protected ServicioGolixPRDTO getObjectFor(Long id) {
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
    public ServicioGolixPRDTO obtenerPorID(Long id) {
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
    public ServicioGolixPRDTO updatePatch(Long id, JsonMergePatch jsonMerge) {
        throw new ServiceUnavailableException();
    }

    // === Propios ===

    @GetMapping(path = "servicio/{codServicio}")
    public ServicioGolixPRDTO obtenerPorServicio(@PathVariable Long codServicio) {
        try {
            ServicioGolixPRDTO ps = new ServicioGolixPRDTO();
            ps.setServicio(new ServiciosMKDTO(codServicio, null));
            return getBusiness().findById(ps);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @DeleteMapping(path = "servicio/{codServicio}")
    public void deletePorServicio(@PathVariable Long codServicio) {
        try {
            ServicioGolixPRDTO psg = new ServicioGolixPRDTO();
            psg.setServicio(new ServiciosMKDTO(codServicio, null));
            getBusiness().delete(psg);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @PostMapping(path = "/createAll")
    public void createAll(@RequestBody List<ServicioGolixPRDTO> dto) {
        try {
            getBusiness().createAll(dto);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @PutMapping(path = "/modifyAll")
    public void modifyAll(@RequestBody List<ServicioGolixPRDTO> dto) {
        try {
            getBusiness().modifyAll(dto);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @DeleteMapping(path = "/deleteAll")
    public void deleteAll(@RequestBody List<ServicioGolixPRDTO> dto) {
        try {
            getBusiness().deleteAll(dto);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }
}