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
import es.gossan.common.dto.app.pr.ServicioPTVFijoPRDTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.pr.business.IServicioPTVFijoPRBusiness;
import es.gossan.kernel.app.pr.mapper.ServicioPTVFijoPRMapper;
import springfox.documentation.annotations.ApiIgnore;

@RestController
@Scope(value = BeanDefinition.SCOPE_PROTOTYPE)
@RequestMapping(BEURI.PR.CONTROLLER_PR_SERVICIO_PTV_FIJO)
public class ControllerPRServicioPTVFijo extends BasicController<ServicioPTVFijoPRDTO, ServicioPTVFijoPRMapper, IServicioPTVFijoPRBusiness> {

    private static final Logger logger = LoggerFactory.getLogger(ControllerPRServicioPTVFijo.class);

    @Override
    @Autowired
    public void setBusiness(IServicioPTVFijoPRBusiness servicioPTVFijoPRBusiness) {
        super.setBusiness(servicioPTVFijoPRBusiness);
    }

    @Override
    protected ServicioPTVFijoPRDTO getObjectFor(Long id) {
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
    public ServicioPTVFijoPRDTO obtenerPorID(Long id) {
        throw new ServiceUnavailableException();
    }

    // search

    // create

    @ApiIgnore
    @Override
    public ServicioPTVFijoPRDTO update(ServicioPTVFijoPRDTO modifyParam) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public void delete(Long id) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public ServicioPTVFijoPRDTO updatePatch(Long id, JsonMergePatch jsonMerge) {
        throw new ServiceUnavailableException();
    }

    // === Propios ===

    @DeleteMapping(path = "servicio/{codServicio}")
    public void deletePorServicio(@PathVariable Long codServicio) {
        try {
            getBusiness().delete(new ServicioPTVFijoPRDTO(codServicio));
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }
}
