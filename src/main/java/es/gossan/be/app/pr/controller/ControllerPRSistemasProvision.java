package es.gossan.be.app.pr.controller;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.github.fge.jsonpatch.mergepatch.JsonMergePatch;

import es.gossan.be.core.BasicController;
import es.gossan.be.core.exceptions.http.ServiceUnavailableException;
import es.gossan.common.dto.app.pr.aeat.SistemasProvisionPRDTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.pr.business.ISistemasProvisionPRBusiness;
import es.gossan.kernel.app.pr.mapper.SistemasProvisionPRMapper;
import springfox.documentation.annotations.ApiIgnore;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.PR.CONTROLLER_PR_SISTEMASPROVISION)
public class ControllerPRSistemasProvision extends BasicController<SistemasProvisionPRDTO, SistemasProvisionPRMapper, ISistemasProvisionPRBusiness> {

    private static Logger logger = LoggerFactory.getLogger(ControllerPRSistemasProvision.class);

    @Override
    @Autowired
    public void setBusiness(ISistemasProvisionPRBusiness sistemasProvisionPRBusiness) {
        super.setBusiness(sistemasProvisionPRBusiness);
    }

    @Override
    protected SistemasProvisionPRDTO getObjectFor(Long id) {
        return new SistemasProvisionPRDTO(id);
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

    // === Ignores ===

    @ApiIgnore
    @Override
    public List<SistemasProvisionPRDTO> obtenerTodos() {
        throw new ServiceUnavailableException();
    }

    // obtenerPorID

    // search

    @ApiIgnore
    @Override
    public SistemasProvisionPRDTO create(SistemasProvisionPRDTO newParam) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public SistemasProvisionPRDTO update(SistemasProvisionPRDTO modifyParam) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public void delete(Long id) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public SistemasProvisionPRDTO updatePatch(Long id, JsonMergePatch jsonMerge) {
        throw new ServiceUnavailableException();
    }

}