package es.gossan.be.app.pr.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.github.fge.jsonpatch.mergepatch.JsonMergePatch;

import es.gossan.be.core.BasicController;
import es.gossan.be.core.exceptions.http.ServiceUnavailableException;
import es.gossan.common.dto.app.pr.ServicioMasMovilPRDTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.pr.business.IServicioMasMovilPRBusiness;
import es.gossan.kernel.app.pr.mapper.ServicioMasMovilPRMapper;
import springfox.documentation.annotations.ApiIgnore;

@RestController
@Scope(value = BeanDefinition.SCOPE_PROTOTYPE)
@RequestMapping(BEURI.PR.CONTROLLER_PR_SERVICIO_MASMOVIL)
public class ControllerPRServicioMasMovil extends BasicController<ServicioMasMovilPRDTO, ServicioMasMovilPRMapper, IServicioMasMovilPRBusiness> {

    private static final Logger logger = LoggerFactory.getLogger(ControllerPRServicioMasMovil.class);

    @Override
    @Autowired
    public void setBusiness(IServicioMasMovilPRBusiness servicioMasMovilPRBusiness) {
        super.setBusiness(servicioMasMovilPRBusiness);
    }

    @Override
    protected ServicioMasMovilPRDTO getObjectFor(Long id) {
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
    public ServicioMasMovilPRDTO obtenerPorID(Long id) {
        throw new ServiceUnavailableException();
    }

    // search

    // create

    @ApiIgnore
    @Override
    public ServicioMasMovilPRDTO update(ServicioMasMovilPRDTO modifyParam) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public void delete(Long id) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public ServicioMasMovilPRDTO updatePatch(Long id, JsonMergePatch jsonMerge) {
        throw new ServiceUnavailableException();
    }

    // === Propios ===

    @DeleteMapping(path = "/{codServicio}/{refMasMovil}/{indTarifa}")
    public void delete(@PathVariable Long codServicio, @PathVariable String refMasMovil, @PathVariable Integer indTarifa) {
        try {
            getBusiness().delete(new ServicioMasMovilPRDTO(codServicio, refMasMovil, indTarifa));
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }
}
