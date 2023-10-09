package es.gossan.be.app.cl.controllers;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.app.cl.business.IAsistenteAsignacionesCLBusiness;
import es.gossan.be.app.cl.mapper.AsistenteAsignacionesCLMapper;
import es.gossan.be.core.BasicController;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.BadRequestException;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.cc.callcenter.AsistenteAsignacionesCLDTO;
import springfox.documentation.annotations.ApiIgnore;

@ApiIgnore
@RestController
@Scope("prototype")
@RequestMapping("/app/cl/asistente-asignaciones")
public class ControllerCLAsistenteAsignaciones
        extends BasicController<AsistenteAsignacionesCLDTO, AsistenteAsignacionesCLMapper, IAsistenteAsignacionesCLBusiness> {

    private static final Logger logger = Logger.getLogger(ControllerCLAsistenteAsignaciones.class);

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
    @RequestMapping(path = "/{id}", method = RequestMethod.GET)
    public AsistenteAsignacionesCLDTO obtenerPorID(@PathVariable Long id) {
        throw new BadRequestException();
    }

    @Override
    @RequestMapping(path = "/{id}", method = RequestMethod.DELETE)
    public void delete(@PathVariable Long id) {
        throw new BadRequestException();
    }

    @RequestMapping(path = "/{codAsistente}/{codAsignacion}", method = RequestMethod.GET)
    public AsistenteAsignacionesCLDTO obtenerPorIDCompuesto(@PathVariable Long codAsistente, @PathVariable Long codAsignacion) {
        try {
            return getBusiness().findById(new AsistenteAsignacionesCLDTO(codAsistente, codAsignacion));
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException e) {
            getLogger().error(e.getMessage(), e);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @RequestMapping(path = "/{codAsistente}/{codAsignacion}", method = RequestMethod.DELETE)
    public void deleteIDCompuesto(@PathVariable Long codAsistente, @PathVariable Long codAsignacion) {
        try {
            getBusiness().delete(new AsistenteAsignacionesCLDTO(codAsistente, codAsignacion));
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException e) {
            getLogger().error(e.getMessage(), e);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }
}
