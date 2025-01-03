package es.gossan.be.app.pr.controller;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.github.fge.jsonpatch.mergepatch.JsonMergePatch;

import es.gossan.kernel.app.pr.business.IServicioPTVZapiPRBusiness;
import es.gossan.kernel.app.pr.mapper.ServicioPTVZapiPRMapper;
import es.gossan.be.core.BasicController;
import es.gossan.be.core.exceptions.http.ServiceUnavailableException;
import es.gossan.common.dto.app.pr.ServicioPTVZapiPRDTO;
import es.gossan.common.utils.BEURI;
import springfox.documentation.annotations.ApiIgnore;

@RestController
@Scope(value = BeanDefinition.SCOPE_PROTOTYPE)
@RequestMapping(BEURI.PR.CONTROLLER_PR_SERVICIO_PTV_ZAPI)
public class ControllerPRServicioPTVZapi extends BasicController<ServicioPTVZapiPRDTO, ServicioPTVZapiPRMapper, IServicioPTVZapiPRBusiness> {

    private static final Logger logger = LoggerFactory.getLogger(ControllerPRServicioPTVZapi.class);

    @Override
    @Autowired
    public void setBusiness(IServicioPTVZapiPRBusiness servicioPTVZapiPRBusiness) {
        super.setBusiness(servicioPTVZapiPRBusiness);
    }

    @Override
    protected ServicioPTVZapiPRDTO getObjectFor(Long id) {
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
    public ServicioPTVZapiPRDTO obtenerPorID(Long id) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public List<ServicioPTVZapiPRDTO> search(ServicioPTVZapiPRDTO dto) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public ServicioPTVZapiPRDTO create(ServicioPTVZapiPRDTO newParam) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public ServicioPTVZapiPRDTO update(ServicioPTVZapiPRDTO modifyParam) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public void delete(Long id) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public ServicioPTVZapiPRDTO updatePatch(Long id, JsonMergePatch jsonMerge) {
        throw new ServiceUnavailableException();
    }

    // === Propios ===

}
