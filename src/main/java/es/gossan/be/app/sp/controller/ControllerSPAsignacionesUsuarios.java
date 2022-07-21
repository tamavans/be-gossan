package es.gossan.be.app.sp.controller;

import java.util.List;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.app.sp.data.business.IAsignacionesUsuariosSPBusiness;
import es.gossan.be.app.sp.data.mapper.AsignacionesUsuariosSPMapper;
import es.gossan.be.core.BasicController;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.be.core.exceptions.http.ServiceUnavailableException;
import es.gossan.common.dto.app.sp.incidencias.AsignacionesSPDTO;
import es.gossan.common.dto.app.sp.incidencias.AsignacionesUsuariosSPDTO;

@RestController
@Scope("prototype")
@RequestMapping("/app/sp/asignaciones-usuarios")
public class ControllerSPAsignacionesUsuarios
        extends BasicController<AsignacionesUsuariosSPDTO, AsignacionesUsuariosSPMapper, IAsignacionesUsuariosSPBusiness> {

    private static Logger logger = Logger.getLogger(ControllerSPAsignacionesUsuarios.class);

    @Override
    @Autowired
    public void setBusiness(IAsignacionesUsuariosSPBusiness asignacionesUsuariosSPBusiness) {
        super.setBusiness(asignacionesUsuariosSPBusiness);
    }

    @Override
    protected AsignacionesUsuariosSPDTO getObjectFor(Long id) {
        AsignacionesUsuariosSPDTO filter = new AsignacionesUsuariosSPDTO();
        filter.setId(id);
        return filter;
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

    @RequestMapping(path = "/", method = RequestMethod.GET)
    public List<AsignacionesUsuariosSPDTO> obtenerTodos() {
        throw new ServiceUnavailableException();
    }

    @RequestMapping(path = "/{id}", method = RequestMethod.GET)
    public AsignacionesUsuariosSPDTO obtenerPorID(@PathVariable Long id) {
        throw new ServiceUnavailableException();
    }

    @RequestMapping(path = "/", method = RequestMethod.PUT)
    public AsignacionesUsuariosSPDTO update(@RequestBody AsignacionesUsuariosSPDTO modifyParam) {
        throw new ServiceUnavailableException();
    }

    @RequestMapping(path = "/{id}/{user}", method = RequestMethod.DELETE)
    public void delete(@PathVariable Long id, @PathVariable String user) {
        try {
            getBusiness().delete(new AsignacionesUsuariosSPDTO(new AsignacionesSPDTO(id), user));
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
