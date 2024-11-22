package es.gossan.be.app.pr.controller;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.github.fge.jsonpatch.mergepatch.JsonMergePatch;

import es.gossan.be.core.BasicController;
import es.gossan.be.core.exceptions.http.ServiceUnavailableException;
import es.gossan.common.dto.app.pr.aeat.SIILogManualPRDTO;
import es.gossan.common.dto.core.StreamDTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.pr.business.ISIILogManualPRBusiness;
import es.gossan.kernel.app.pr.mapper.SIILogManualPRMapper;
import springfox.documentation.annotations.ApiIgnore;

@ApiIgnore
@RestController
@Scope("prototype")
@RequestMapping(BEURI.PR.CONTROLLER_PR_SIILOGMANUAL)
public class ControllerPRSIILogManual extends BasicController<SIILogManualPRDTO, SIILogManualPRMapper, ISIILogManualPRBusiness> {

    private static Logger logger = LoggerFactory.getLogger(ControllerPRSIILogManual.class);

    @Override
    @Autowired
    public void setBusiness(ISIILogManualPRBusiness siiLogManualPRBusiness) {
        super.setBusiness(siiLogManualPRBusiness);
    }

    @Override
    protected SIILogManualPRDTO getObjectFor(Long id) {
        return new SIILogManualPRDTO(id);
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

    // === Ignores ===

    @ApiIgnore
    @Override
    public List<SIILogManualPRDTO> obtenerTodos() {
        throw new ServiceUnavailableException();
    }

    // obtenerPorID

    // search

    @ApiIgnore
    @Override
    public SIILogManualPRDTO create(SIILogManualPRDTO newParam) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public SIILogManualPRDTO update(SIILogManualPRDTO modifyParam) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public void delete(Long id) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public SIILogManualPRDTO updatePatch(Long id, JsonMergePatch jsonMerge) {
        throw new ServiceUnavailableException();
    }

    // === Propios ===

    @GetMapping(path = "/file/{id}")
    public StreamDTO downloadFile(@PathVariable Long id) {
        try {
            return getBusiness().recoverFile(new SIILogManualPRDTO(id));
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }
}
