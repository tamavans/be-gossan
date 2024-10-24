package es.gossan.be.app.cl.controllers;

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
import es.gossan.common.dto.app.cc.callcenter.AsistenteAsignacionesCLDTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.cl.business.IAsistenteAsignacionesCLBusiness;
import es.gossan.kernel.app.cl.mapper.AsistenteAsignacionesCLMapper;
import springfox.documentation.annotations.ApiIgnore;

@ApiIgnore
@RestController
@Scope("prototype")
@RequestMapping(BEURI.CL.CONTROLLER_CL_ASISTENTEASIGNACIONES)
public class ControllerCLAsistenteAsignaciones
        extends BasicController<AsistenteAsignacionesCLDTO, AsistenteAsignacionesCLMapper, IAsistenteAsignacionesCLBusiness> {

    private static final Logger logger = LoggerFactory.getLogger(ControllerCLAsistenteAsignaciones.class);

    @Override
    @Autowired
    public void setBusiness(IAsistenteAsignacionesCLBusiness asistenteAsignacionesCLBusiness) {
        super.setBusiness(asistenteAsignacionesCLBusiness);
    }

    @Override
    protected AsistenteAsignacionesCLDTO getObjectFor(Long id) {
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
    public AsistenteAsignacionesCLDTO obtenerPorID(@PathVariable Long id) {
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
    public AsistenteAsignacionesCLDTO updatePatch(Long id, JsonMergePatch jsonMerge) {
        throw new ServiceUnavailableException();
    }

    // === Propios ===

    @GetMapping(path = "/{codAsistente}/{codAsignacion}")
    public AsistenteAsignacionesCLDTO obtenerPorCodAsistenteCodAsignacion(@PathVariable Long codAsistente, @PathVariable Long codAsignacion) {
        try {
            return getBusiness().findById(new AsistenteAsignacionesCLDTO(codAsistente, codAsignacion));
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @DeleteMapping(path = "/{codAsistente}/{codAsignacion}")
    public void deleteCodAsistentesCodAsignacion(@PathVariable Long codAsistente, @PathVariable Long codAsignacion) {
        try {
            getBusiness().delete(new AsistenteAsignacionesCLDTO(codAsistente, codAsignacion));
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }
}
