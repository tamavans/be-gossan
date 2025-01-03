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

import es.gossan.kernel.app.pr.business.IServicioFinetworkPRBusiness;
import es.gossan.kernel.app.pr.mapper.ServicioFinetworkPRMapper;
import es.gossan.be.core.BasicController;
import es.gossan.be.core.exceptions.http.ServiceUnavailableException;
import es.gossan.common.dto.app.pr.ServicioFinetworkPRDTO;
import es.gossan.common.utils.BEURI;
import springfox.documentation.annotations.ApiIgnore;

@RestController
@Scope(value = BeanDefinition.SCOPE_PROTOTYPE)
@RequestMapping(BEURI.PR.CONTROLLER_PR_SERVICIO_FINETWORK)
public class ControllerPRServicioFinetwork extends BasicController<ServicioFinetworkPRDTO, ServicioFinetworkPRMapper, IServicioFinetworkPRBusiness> {

    private static final Logger logger = LoggerFactory.getLogger(ControllerPRServicioFinetwork.class);

    @Override
    @Autowired
    public void setBusiness(IServicioFinetworkPRBusiness servicioFinetworkPRBusiness) {
        super.setBusiness(servicioFinetworkPRBusiness);
    }

    @Override
    protected ServicioFinetworkPRDTO getObjectFor(Long id) {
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
    public ServicioFinetworkPRDTO obtenerPorID(Long id) {
        throw new ServiceUnavailableException();
    }

    // search

    // create

    @ApiIgnore
    @Override
    public ServicioFinetworkPRDTO update(ServicioFinetworkPRDTO modifyParam) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public void delete(Long id) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public ServicioFinetworkPRDTO updatePatch(Long id, JsonMergePatch jsonMerge) {
        throw new ServiceUnavailableException();
    }

    // === Propios ===

    @DeleteMapping(path = "/{codServicio}/{codFinetwork}")
    public void delete(@PathVariable Long codServicio, @PathVariable Integer codFinetwork) {
        try {
            getBusiness().delete(new ServicioFinetworkPRDTO(codServicio, codFinetwork));
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }
}
