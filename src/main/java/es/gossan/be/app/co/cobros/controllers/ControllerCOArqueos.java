package es.gossan.be.app.co.cobros.controllers;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.github.fge.jsonpatch.mergepatch.JsonMergePatch;

import es.gossan.be.core.BasicController;
import es.gossan.be.core.exceptions.http.ServiceUnavailableException;
import es.gossan.common.dto.app.co.cajas.ArqueosCODTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.co.cajas.business.IArqueosCOBusiness;
import es.gossan.kernel.app.co.cajas.mapper.ArqueosCOMapper;
import springfox.documentation.annotations.ApiIgnore;

@ApiIgnore
@RestController
@Scope("prototype")
@RequestMapping(BEURI.CO.CONTROLLER_CO_ARQUEOS)
public class ControllerCOArqueos extends BasicController<ArqueosCODTO, ArqueosCOMapper, IArqueosCOBusiness> {

    private static final Logger logger = LoggerFactory.getLogger(ControllerCOArqueos.class);

    @Autowired
    @Override
    protected void setBusiness(IArqueosCOBusiness arqueosCOBusiness) {
        super.setBusiness(arqueosCOBusiness);
    }

    @Override
    protected ArqueosCODTO getObjectFor(Long id) {
        throw new IllegalStateException();
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

    // === Ignores ===

    @ApiIgnore
    @Override
    public List<ArqueosCODTO> obtenerTodos() {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public ArqueosCODTO obtenerPorID(@PathVariable Long id) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public List<ArqueosCODTO> search(@RequestBody ArqueosCODTO dto) {
        throw new ServiceUnavailableException();
    }

    // create

    @ApiIgnore
    @Override
    public ArqueosCODTO update(@RequestBody ArqueosCODTO modifyParam) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public void delete(@PathVariable Long id) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public ArqueosCODTO updatePatch(Long id, JsonMergePatch jsonMerge) {
        throw new ServiceUnavailableException();
    }
}
