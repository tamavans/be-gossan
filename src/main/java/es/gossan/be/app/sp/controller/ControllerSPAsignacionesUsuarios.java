package es.gossan.be.app.sp.controller;

import java.util.List;

import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.github.fge.jsonpatch.mergepatch.JsonMergePatch;

import es.gossan.be.core.BasicController;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.be.core.exceptions.http.ServiceUnavailableException;
import es.gossan.common.dto.app.sp.incidencias.AsignacionesSPDTO;
import es.gossan.common.dto.app.sp.incidencias.AsignacionesUsuariosSPDTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.sp.data.business.IAsignacionesUsuariosSPBusiness;
import es.gossan.kernel.app.sp.data.mapper.AsignacionesUsuariosSPMapper;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.RuleException;
import springfox.documentation.annotations.ApiIgnore;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.SP.CONTROLLER_SP_ASIGNACIONESUSUARIOS)
public class ControllerSPAsignacionesUsuarios
        extends BasicController<AsignacionesUsuariosSPDTO, AsignacionesUsuariosSPMapper, IAsignacionesUsuariosSPBusiness> {

    private static Logger logger = LoggerFactory.getLogger(ControllerSPAsignacionesUsuarios.class);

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

    @ApiIgnore
    @Override
    @GetMapping(path = "/")
    public List<AsignacionesUsuariosSPDTO> obtenerTodos() {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    @GetMapping(path = "/{id}")
    public AsignacionesUsuariosSPDTO obtenerPorID(@PathVariable Long id) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    @PutMapping(path = "/")
    public AsignacionesUsuariosSPDTO update(@RequestBody AsignacionesUsuariosSPDTO modifyParam) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    @PatchMapping(path = "/{id}", consumes = "application/merge-patch+json")
    public AsignacionesUsuariosSPDTO updatePatch(Long id, JsonMergePatch jsonMerge) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    @DeleteMapping(path = "/{id}")
    public void delete(@PathVariable Long id) {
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
