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
import es.gossan.common.dto.app.pr.ServicioMasmovilExternalClientPRDTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.pr.business.IServicioMasmovilExternalClientPRBusiness;
import es.gossan.kernel.app.pr.mapper.ServicioMasmovilExternalClientPRMapper;
import springfox.documentation.annotations.ApiIgnore;

@RestController
@Scope(value = BeanDefinition.SCOPE_PROTOTYPE)
@RequestMapping(BEURI.PR.CONTROLLER_PR_SERVICIO_MASMOVIL_EXTERNAL_CLIENT)
public class ControllerPRServicioMasmovilExternalClient extends
        BasicController<ServicioMasmovilExternalClientPRDTO, ServicioMasmovilExternalClientPRMapper, IServicioMasmovilExternalClientPRBusiness> {

    private static final Logger logger = LoggerFactory.getLogger(ControllerPRServicioMasmovilExternalClient.class);

    @Override
    @Autowired
    public void setBusiness(IServicioMasmovilExternalClientPRBusiness servicioMasmovilExternalClientPRBusiness) {
        super.setBusiness(servicioMasmovilExternalClientPRBusiness);
    }

    @Override
    protected ServicioMasmovilExternalClientPRDTO getObjectFor(Long id) {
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
    public ServicioMasmovilExternalClientPRDTO obtenerPorID(Long id) {
        throw new ServiceUnavailableException();
    }

    // search

    // create

    @ApiIgnore
    @Override
    public ServicioMasmovilExternalClientPRDTO update(ServicioMasmovilExternalClientPRDTO modifyParam) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public void delete(Long id) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public ServicioMasmovilExternalClientPRDTO updatePatch(Long id, JsonMergePatch jsonMerge) {
        throw new ServiceUnavailableException();
    }

    // === Propios ===

    @DeleteMapping(path = "/{codPaquete}/{codServicio}/{packageId}")
    public void delete(@PathVariable Long codPaquete, @PathVariable Long codServicio, @PathVariable String packageId) {
        try {
            getBusiness().delete(new ServicioMasmovilExternalClientPRDTO(codPaquete, codServicio, packageId));
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }
}
