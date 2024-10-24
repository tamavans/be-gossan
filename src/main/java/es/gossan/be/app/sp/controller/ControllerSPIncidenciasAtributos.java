package es.gossan.be.app.sp.controller;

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
import es.gossan.common.dto.app.sp.incidencias.IncidenciasAtributosMastSPDTO;
import es.gossan.common.dto.app.sp.incidencias.IncidenciasAtributosSPDTO;
import es.gossan.common.dto.app.sp.incidencias.IncidenciasSPDTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.sp.incidencias.business.IIncidenciasAtributosSPBusiness;
import es.gossan.kernel.app.sp.incidencias.mapper.IncidenciasAtributosSPMapper;
import springfox.documentation.annotations.ApiIgnore;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.SP.CONTROLLER_SP_INCIDENCIASATRIBUTOS)
public class ControllerSPIncidenciasAtributos
        extends BasicController<IncidenciasAtributosSPDTO, IncidenciasAtributosSPMapper, IIncidenciasAtributosSPBusiness> {

    private static final Logger logger = LoggerFactory.getLogger(ControllerSPIncidenciasAtributos.class);

    @Override
    @Autowired
    public void setBusiness(IIncidenciasAtributosSPBusiness incidenciasAtributosSPBusiness) {
        super.setBusiness(incidenciasAtributosSPBusiness);
    }

    @Override
    protected IncidenciasAtributosSPDTO getObjectFor(Long id) {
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
    public IncidenciasAtributosSPDTO obtenerPorID(Long id) {
        throw new ServiceUnavailableException();
    }

    // search

    // create

    // update

    @ApiIgnore
    @Override
    public void delete(Long id) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public IncidenciasAtributosSPDTO updatePatch(Long id, JsonMergePatch jsonMerge) {
        throw new ServiceUnavailableException();
    }

    // === Propios ===

    @GetMapping(path = "/{incidencia}/{atributo}")
    public IncidenciasAtributosSPDTO obtenerPorIncidenciaAtributo(@PathVariable Long incidencia, @PathVariable Long atributo) {
        try {
            return getBusiness().findById(new IncidenciasAtributosSPDTO().setAtributoObject(new IncidenciasAtributosMastSPDTO(atributo))
                    .setIncidenciaObject(new IncidenciasSPDTO(incidencia)));
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @DeleteMapping(path = "/{incidencia}/{atributo}")
    public void deletePorIncidenciaAtributo(@PathVariable Long incidencia, @PathVariable Long atributo) {
        try {
            getBusiness().delete(new IncidenciasAtributosSPDTO().setAtributoObject(new IncidenciasAtributosMastSPDTO(atributo))
                    .setIncidenciaObject(new IncidenciasSPDTO(incidencia)));
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }
}
