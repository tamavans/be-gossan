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
import es.gossan.common.dto.app.pr.ServicioPTVMovilPRDTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.pr.business.IServicioPTVMovilPRBusiness;
import es.gossan.kernel.app.pr.mapper.ServicioPTVMovilPRMapper;
import springfox.documentation.annotations.ApiIgnore;

@RestController
@Scope(value = BeanDefinition.SCOPE_PROTOTYPE)
@RequestMapping(BEURI.PR.CONTROLLER_PR_SERVICIO_PTV_MOVIL)
public class ControllerPRServicioPTVMovil extends BasicController<ServicioPTVMovilPRDTO, ServicioPTVMovilPRMapper, IServicioPTVMovilPRBusiness> {

    private static final Logger logger = LoggerFactory.getLogger(ControllerPRServicioPTVMovil.class);

    @Override
    @Autowired
    public void setBusiness(IServicioPTVMovilPRBusiness servicioPTVMovilPRBusiness) {
        super.setBusiness(servicioPTVMovilPRBusiness);
    }

    @Override
    protected ServicioPTVMovilPRDTO getObjectFor(Long id) {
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
    public ServicioPTVMovilPRDTO obtenerPorID(Long id) {
        throw new ServiceUnavailableException();
    }

    // search

    // create

    @ApiIgnore
    @Override
    public ServicioPTVMovilPRDTO update(ServicioPTVMovilPRDTO modifyParam) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public void delete(Long id) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public ServicioPTVMovilPRDTO updatePatch(Long id, JsonMergePatch jsonMerge) {
        throw new ServiceUnavailableException();
    }

    // === Propios ===

    @DeleteMapping(path = "/{codServicio}/{idPTV}/{indTipo}")
    public void delete(@PathVariable Long codServicio, @PathVariable String idPTV, @PathVariable Integer indTipo) {
        try {
            getBusiness().delete(new ServicioPTVMovilPRDTO(codServicio, idPTV, indTipo));
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }
}
