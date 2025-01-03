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

import es.gossan.kernel.app.pr.business.IServicioOpencablePRBusiness;
import es.gossan.kernel.app.pr.mapper.ServicioOpencablePRMapper;
import es.gossan.be.core.BasicController;
import es.gossan.be.core.exceptions.http.ServiceUnavailableException;
import es.gossan.common.dto.app.pr.ServicioOpencablePRDTO;
import es.gossan.common.utils.BEURI;
import springfox.documentation.annotations.ApiIgnore;

@RestController
@Scope(value = BeanDefinition.SCOPE_PROTOTYPE)
@RequestMapping(BEURI.PR.CONTROLLER_PR_SERVICIO_OPENCABLE)
public class ControllerPRServicioOpencable extends BasicController<ServicioOpencablePRDTO, ServicioOpencablePRMapper, IServicioOpencablePRBusiness> {

    private static final Logger logger = LoggerFactory.getLogger(ControllerPRServicioOpencable.class);

    @Override
    @Autowired
    public void setBusiness(IServicioOpencablePRBusiness servicioOpencablePRBusiness) {
        super.setBusiness(servicioOpencablePRBusiness);
    }

    @Override
    protected ServicioOpencablePRDTO getObjectFor(Long id) {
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
    public ServicioOpencablePRDTO obtenerPorID(Long id) {
        throw new ServiceUnavailableException();
    }

    // search

    // create

    @ApiIgnore
    @Override
    public ServicioOpencablePRDTO update(ServicioOpencablePRDTO modifyParam) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public void delete(Long id) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public ServicioOpencablePRDTO updatePatch(Long id, JsonMergePatch jsonMerge) {
        throw new ServiceUnavailableException();
    }

    // === Propios ===

    @DeleteMapping(path = "/{codServicio}/{indTipoServicioOpencable}/{idOpencable}")
    public void delete(@PathVariable Long codServicio, @PathVariable Integer indTipoServicioOpencable, @PathVariable Integer idOpencable) {
        try {
            getBusiness().delete(new ServicioOpencablePRDTO(codServicio, idOpencable, indTipoServicioOpencable));
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }
}
