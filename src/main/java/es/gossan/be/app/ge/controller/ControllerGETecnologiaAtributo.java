package es.gossan.be.app.ge.controller;

import java.util.List;

import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.github.fge.jsonpatch.mergepatch.JsonMergePatch;

import es.gossan.be.core.BasicController;
import es.gossan.be.core.exceptions.http.ServiceUnavailableException;
import es.gossan.common.dto.app.ge.TecnologiaAtributoGEDTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.ge.data.business.ITecnologiaAtributoGEBusiness;
import es.gossan.kernel.app.ge.data.mapper.TecnologiaAtributoGEMapper;
import springfox.documentation.annotations.ApiIgnore;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.GE.CONTROLLER_GE_TECNOLOGIAATRIBUTO)
public class ControllerGETecnologiaAtributo
        extends BasicController<TecnologiaAtributoGEDTO, TecnologiaAtributoGEMapper, ITecnologiaAtributoGEBusiness> {

    private static Logger logger = LoggerFactory.getLogger(ControllerGETecnologiaAtributo.class);

    @Autowired
    @Override
    protected void setBusiness(ITecnologiaAtributoGEBusiness tecnologiaAtributoGEBusiness) {
        super.setBusiness(tecnologiaAtributoGEBusiness);
    }

    @Override
    protected TecnologiaAtributoGEDTO getObjectFor(Long id) {
        return new TecnologiaAtributoGEDTO(id, null); // delete by tecnología
    }

    @ApiIgnore
    @Override
    @GetMapping(path = "/")
    public List<TecnologiaAtributoGEDTO> obtenerTodos() {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    @GetMapping(path = "/{id}")
    public TecnologiaAtributoGEDTO obtenerPorID(@PathVariable Long id) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    @PutMapping(path = "/")
    public TecnologiaAtributoGEDTO update(@RequestBody TecnologiaAtributoGEDTO modifyParam) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    @PatchMapping(path = "/{id}", consumes = "application/merge-patch+json")
    public TecnologiaAtributoGEDTO updatePatch(Long id, JsonMergePatch jsonMerge) {
        throw new ServiceUnavailableException();
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }
}
