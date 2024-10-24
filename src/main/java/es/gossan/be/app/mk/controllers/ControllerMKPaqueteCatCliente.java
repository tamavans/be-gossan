package es.gossan.be.app.mk.controllers;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.github.fge.jsonpatch.mergepatch.JsonMergePatch;

import es.gossan.be.core.BasicController;
import es.gossan.be.core.exceptions.http.ServiceUnavailableException;
import es.gossan.common.dto.app.mk.comercial.PaqueteCategoriaClienteMKDTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.mk.business.IPaqueteCategoriaClienteMKBusiness;
import es.gossan.kernel.app.mk.mapper.PaqueteCategoriaClienteMKMapper;
import springfox.documentation.annotations.ApiIgnore;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.MK.CONTROLLER_MK_PAQUETECATCL_IENTE)
public class ControllerMKPaqueteCatCliente
        extends BasicController<PaqueteCategoriaClienteMKDTO, PaqueteCategoriaClienteMKMapper, IPaqueteCategoriaClienteMKBusiness> {

    private static Logger logger = LoggerFactory.getLogger(ControllerMKPaqueteCatCliente.class);

    @Autowired
    @Override
    protected void setBusiness(IPaqueteCategoriaClienteMKBusiness paqueteCategoriaClienteMKBusiness) {
        super.setBusiness(paqueteCategoriaClienteMKBusiness);
    }

    @Override
    protected PaqueteCategoriaClienteMKDTO getObjectFor(Long id) {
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
    public PaqueteCategoriaClienteMKDTO obtenerPorID(@PathVariable Long id) {
        throw new ServiceUnavailableException();
    }

    // search

    // create

    // update

    @ApiIgnore
    @Override
    public void delete(@PathVariable Long id) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public PaqueteCategoriaClienteMKDTO updatePatch(Long id, JsonMergePatch jsonMerge) {
        throw new ServiceUnavailableException();
    }

    // === Propios ===

    @GetMapping(path = "/{codPaquete}/{catCliente}")
    public PaqueteCategoriaClienteMKDTO obtenerPorCodPaqueteCatCliente(@PathVariable Long codPaquete, @PathVariable Long catCliente) {
        try {
            return getBusiness().findById(new PaqueteCategoriaClienteMKDTO(codPaquete, catCliente));
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @DeleteMapping(path = "/{codPaquete}/{catCliente}")
    public void deleteCodPaqueteCatCliente(@PathVariable Long codPaquete, @PathVariable Long catCliente) {
        try {
            getBusiness().delete(new PaqueteCategoriaClienteMKDTO(codPaquete, catCliente));
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

}
