package es.gossan.be.app.sp.controller;

import java.util.List;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.app.sp.data.business.IAsignacionesUsuariosSPBusiness;
import es.gossan.be.app.sp.data.mapper.AsignacionesUsuariosSPMapper;
import es.gossan.be.core.BasicController;
import es.gossan.be.core.exceptions.ApiException;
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

    @Override
    @GetMapping(path = "/")
    // TO-DO no extender de la interfaz para evitar implemetar métodos vacíos
    public List<AsignacionesUsuariosSPDTO> obtenerTodos() {
        throw new ServiceUnavailableException();
    }

    @Override
    @GetMapping(path = "/{id}")
    // TO-DO no extender de la interfaz para evitar implemetar métodos vacíos
    public AsignacionesUsuariosSPDTO obtenerPorID(@PathVariable Long id) {
        throw new ServiceUnavailableException();
    }

    @Override
    @PutMapping(path = "/")
    // TO-DO no extender de la interfaz para evitar implemetar métodos vacíos
    public AsignacionesUsuariosSPDTO update(@RequestBody AsignacionesUsuariosSPDTO modifyParam) {
        throw new ServiceUnavailableException();
    }

    @DeleteMapping(path = "/{id}/{user}")
    public void delete(@PathVariable Long id, @PathVariable String user) {
        try {
            getBusiness().delete(new AsignacionesUsuariosSPDTO(new AsignacionesSPDTO(id), user));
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
