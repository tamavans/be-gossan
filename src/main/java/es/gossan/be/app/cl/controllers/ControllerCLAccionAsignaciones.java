package es.gossan.be.app.cl.controllers;

import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.github.fge.jsonpatch.mergepatch.JsonMergePatch;

import es.gossan.be.core.BasicController;
import es.gossan.kernel.app.cl.business.IAccionAsignacionesCLBusiness;
import es.gossan.kernel.app.cl.mapper.AccionAsignacionesCLMapper;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.be.core.exceptions.http.ServiceUnavailableException;
import es.gossan.common.dto.app.cc.callcenter.AccionAsignacionesCLDTO;
import es.gossan.common.utils.BEURI;
import springfox.documentation.annotations.ApiIgnore;

@ApiIgnore
@RestController
@Scope("prototype")
@RequestMapping(BEURI.CL.CONTROLLER_CL_ACC_IONASIGNACIONES)
public class ControllerCLAccionAsignaciones
        extends BasicController<AccionAsignacionesCLDTO, AccionAsignacionesCLMapper, IAccionAsignacionesCLBusiness> {

    private static final Logger logger = LoggerFactory.getLogger(ControllerCLAccionAsignaciones.class);

    @Override
    @Autowired
    public void setBusiness(IAccionAsignacionesCLBusiness accionAsignacionesCLBusiness) {
        super.setBusiness(accionAsignacionesCLBusiness);
    }

    @Override
    protected AccionAsignacionesCLDTO getObjectFor(Long id) {
        return null;// no disponible
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

    @ApiIgnore
    @Override
    @GetMapping(path = "/{id}")
    public AccionAsignacionesCLDTO obtenerPorID(@PathVariable Long id) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    @DeleteMapping(path = "/{id}")
    public void delete(@PathVariable Long id) {
        throw new ServiceUnavailableException();
    }

    @GetMapping(path = "/{codAccion}/{codAsignacion}")
    public AccionAsignacionesCLDTO obtenerPorIDCompuesto(@PathVariable Long codAccion, @PathVariable Long codAsignacion) {
        try {
            return getBusiness().findById(new AccionAsignacionesCLDTO(codAccion, codAsignacion));
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception e) {
            getLogger().error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }

    @DeleteMapping(path = "/{codAccion}/{codAsignacion}")
    public void deleteIDCompuesto(@PathVariable Long codAccion, @PathVariable Long codAsignacion) {
        try {
            getBusiness().delete(new AccionAsignacionesCLDTO(codAccion, codAsignacion));
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception e) {
            getLogger().error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }

    @ApiIgnore
    @Override
    @PatchMapping(path = "/{id}", consumes = "application/merge-patch+json")
    public AccionAsignacionesCLDTO updatePatch(Long id, JsonMergePatch jsonMerge) {
        throw new ServiceUnavailableException();
    }
}
