package es.gossan.be.app.cl.controllers;

import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.core.BasicController;
import es.gossan.kernel.app.cl.business.IAsistenteAsignacionesCLBusiness;
import es.gossan.kernel.app.cl.mapper.AsistenteAsignacionesCLMapper;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.BadRequestException;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.cc.callcenter.AsistenteAsignacionesCLDTO;
import es.gossan.common.utils.BEURI;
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
        return null;// no disponible
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

    @Override
    @GetMapping(path = "/{id}")
    // TO-DO No extender para evitar lanzar excepciones sobre métodos mo implementados
    public AsistenteAsignacionesCLDTO obtenerPorID(@PathVariable Long id) {
        throw new BadRequestException();
    }

    @Override
    @DeleteMapping(path = "/{id}")
    public void delete(@PathVariable Long id) {
        throw new BadRequestException();
    }

    @GetMapping(path = "/{codAsistente}/{codAsignacion}")
    public AsistenteAsignacionesCLDTO obtenerPorIDCompuesto(@PathVariable Long codAsistente, @PathVariable Long codAsignacion) {
        try {
            return getBusiness().findById(new AsistenteAsignacionesCLDTO(codAsistente, codAsignacion));
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception e) {
            getLogger().error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }

    @DeleteMapping(path = "/{codAsistente}/{codAsignacion}")
    public void deleteIDCompuesto(@PathVariable Long codAsistente, @PathVariable Long codAsignacion) {
        try {
            getBusiness().delete(new AsistenteAsignacionesCLDTO(codAsistente, codAsignacion));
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
