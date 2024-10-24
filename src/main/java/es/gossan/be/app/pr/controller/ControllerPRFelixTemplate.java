package es.gossan.be.app.pr.controller;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.github.fge.jsonpatch.mergepatch.JsonMergePatch;

import es.gossan.be.core.BasicController;
import es.gossan.be.core.exceptions.http.ServiceUnavailableException;
import es.gossan.common.dto.app.pr.FelixTemplatePRDTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.pr.business.IFelixTemplatePRBusiness;
import es.gossan.kernel.app.pr.mapper.FelixTemplatePRMapper;
import springfox.documentation.annotations.ApiIgnore;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.PR.CONTROLLER_PR_FELIXTEMPLATE)
public class ControllerPRFelixTemplate extends BasicController<FelixTemplatePRDTO, FelixTemplatePRMapper, IFelixTemplatePRBusiness> {

    private static Logger logger = LoggerFactory.getLogger(ControllerPRFelixTemplate.class);

    @Override
    @Autowired
    public void setBusiness(IFelixTemplatePRBusiness felixTemplatePRBusiness) {
        super.setBusiness(felixTemplatePRBusiness);
    }

    @Override
    protected FelixTemplatePRDTO getObjectFor(Long id) {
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
    public FelixTemplatePRDTO obtenerPorID(Long id) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public List<FelixTemplatePRDTO> search(FelixTemplatePRDTO dto) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public FelixTemplatePRDTO create(FelixTemplatePRDTO newParam) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public FelixTemplatePRDTO update(FelixTemplatePRDTO modifyParam) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public void delete(Long id) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public FelixTemplatePRDTO updatePatch(Long id, JsonMergePatch jsonMerge) {
        throw new ServiceUnavailableException();
    }

    // === Propios ===

    @PostMapping(path = "/save-all")
    public void save(@RequestBody List<FelixTemplatePRDTO> list) {
        try {
            getBusiness().saveAll(list);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

}
