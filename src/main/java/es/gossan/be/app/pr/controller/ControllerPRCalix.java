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
import es.gossan.common.dto.app.pr.CalixPRDTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.pr.business.ICalixPRBusiness;
import es.gossan.kernel.app.pr.mapper.CalixPRMapper;
import springfox.documentation.annotations.ApiIgnore;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.PR.CONTROLLER_PR_CALIX)
public class ControllerPRCalix extends BasicController<CalixPRDTO, CalixPRMapper, ICalixPRBusiness> {

    private static Logger logger = LoggerFactory.getLogger(ControllerPRCalix.class);

    @Override
    @Autowired
    public void setBusiness(ICalixPRBusiness calixPRBusiness) {
        super.setBusiness(calixPRBusiness);
    }

    @Override
    protected CalixPRDTO getObjectFor(Long id) {
        return new CalixPRDTO(id);
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

    // === Ignores ===

    @ApiIgnore
    @Override
    public List<CalixPRDTO> obtenerTodos() {
        throw new ServiceUnavailableException();
    }

    // obtenerPorID

    // search

    @ApiIgnore
    @Override
    public CalixPRDTO create(CalixPRDTO newParam) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public CalixPRDTO update(CalixPRDTO modifyParam) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public void delete(Long id) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public CalixPRDTO updatePatch(Long id, JsonMergePatch jsonMerge) {
        throw new ServiceUnavailableException();
    }

    // === Propios ===

    @GetMapping(path = "/search/localidad/{localidad}")
    public List<CalixPRDTO> obtenerPorLocalidad(@PathVariable Long localidad) {
        try {
            return getBusiness().findByLocalidad(localidad);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }
}
