package es.gossan.be.app.mk.controllers;

import java.util.List;

import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.github.fge.jsonpatch.mergepatch.JsonMergePatch;

import es.gossan.be.core.BasicController;
import es.gossan.be.core.exceptions.http.ServiceUnavailableException;
import es.gossan.common.dto.app.mk.comercial.GRPServicioBIDTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.mk.business.IGRPServicioBIBusiness;
import es.gossan.kernel.app.mk.mapper.GRPServicioBIMapper;
import springfox.documentation.annotations.ApiIgnore;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.MK.CONTROLLER_MK_GRPSERVICIO)
public class ControllerMKGRPServicio extends BasicController<GRPServicioBIDTO, GRPServicioBIMapper, IGRPServicioBIBusiness> {

    private static final Logger logger = LoggerFactory.getLogger(ControllerMKGRPServicio.class);

    @Override
    @Autowired
    public void setBusiness(IGRPServicioBIBusiness grpServicioBIBusiness) {
        super.setBusiness(grpServicioBIBusiness);
    }

    @Override
    protected GRPServicioBIDTO getObjectFor(Long id) {
        throw new ServiceUnavailableException();
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

    @ApiIgnore
    @Override
    @GetMapping(path = "/{id}")
    public GRPServicioBIDTO obtenerPorID(@PathVariable Long id) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    @PostMapping(path = "/search")
    public List<GRPServicioBIDTO> search(@RequestBody GRPServicioBIDTO dto) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    @PostMapping(path = "/")
    public GRPServicioBIDTO create(@RequestBody GRPServicioBIDTO newParam) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    @PutMapping(path = "/")
    public GRPServicioBIDTO update(@RequestBody GRPServicioBIDTO modifyParam) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    @DeleteMapping(path = "/{id}")
    public void delete(@PathVariable Long id) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    @PatchMapping(path = "/{id}", consumes = "application/merge-patch+json")
    public GRPServicioBIDTO updatePatch(Long id, JsonMergePatch jsonMerge) {
        throw new ServiceUnavailableException();
    }
}
