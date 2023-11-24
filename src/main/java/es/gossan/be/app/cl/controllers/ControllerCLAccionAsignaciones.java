package es.gossan.be.app.cl.controllers;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.app.cl.business.IAccionAsignacionesCLBusiness;
import es.gossan.be.app.cl.mapper.AccionAsignacionesCLMapper;
import es.gossan.be.core.BasicController;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.BadRequestException;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.cc.callcenter.AccionAsignacionesCLDTO;
import springfox.documentation.annotations.ApiIgnore;

@ApiIgnore
@RestController
@Scope("prototype")
@RequestMapping("/app/cl/accion-asignaciones")
public class ControllerCLAccionAsignaciones
        extends BasicController<AccionAsignacionesCLDTO, AccionAsignacionesCLMapper, IAccionAsignacionesCLBusiness> {

    private static final Logger logger = Logger.getLogger(ControllerCLAccionAsignaciones.class);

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

    @Override
    @GetMapping(path = "/{id}")
    // TO-DO No extender para evitar lanzar excepciones sobre métodos mo implementados
    public AccionAsignacionesCLDTO obtenerPorID(@PathVariable Long id) {
        throw new BadRequestException();
    }

    @Override
    @DeleteMapping(path = "/{id}")
    public void delete(@PathVariable Long id) {
        throw new BadRequestException();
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
}
