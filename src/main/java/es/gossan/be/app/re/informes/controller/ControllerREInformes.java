package es.gossan.be.app.re.informes.controller;

import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.github.fge.jsonpatch.mergepatch.JsonMergePatch;

import es.gossan.be.core.BasicController;
import es.gossan.be.core.exceptions.http.BadRequestException;
import es.gossan.be.core.exceptions.http.ServiceUnavailableException;
import es.gossan.common.dto.app.re.informes.InformesREDTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.re.informes.business.IInformesREBusiness;
import es.gossan.kernel.app.re.informes.mapper.InformesREMapper;
import springfox.documentation.annotations.ApiIgnore;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.RE.CONTROLLER_RE_INFORMES)
public class ControllerREInformes extends BasicController<InformesREDTO, InformesREMapper, IInformesREBusiness> {

    private static Logger logger = LoggerFactory.getLogger(ControllerREInformes.class);

    @Override
    @Autowired
    public void setBusiness(IInformesREBusiness informeREBusiness) {
        super.setBusiness(informeREBusiness);
    }

    @Override
    protected InformesREDTO getObjectFor(Long id) {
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
    public InformesREDTO obtenerPorID(Long id) {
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
    public InformesREDTO updatePatch(Long id, JsonMergePatch jsonMerge) {
        throw new ServiceUnavailableException();
    }

    // === Propios ===

    @PostMapping(path = "/search-id")
    public InformesREDTO obtenerPorID(@RequestBody InformesREDTO dto) {
        try {
            if (dto == null || StringUtils.isBlank(dto.getFichero())) {
                throw new BadRequestException();
            }
            return getBusiness().findById(dto);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    /*
     * Establezco el parametro del fichero como {fichero:.+} para que nos devuelva también la extensión del fichero
     */
    @DeleteMapping(path = "/{fichero:.+}")
    public void delete(@PathVariable String fichero) {
        try {
            getBusiness().delete(getBusiness().findById(new InformesREDTO(fichero, null)));
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @PostMapping(path = "/anadirPermiso")
    public void anadirPermiso(@RequestBody InformesREDTO dto) {
        try {
            getBusiness().anadirPermiso(dto);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @DeleteMapping(path = "/eliminarPermiso")
    public void eliminarPermiso(@RequestBody InformesREDTO dto) {
        try {
            getBusiness().eliminarPermiso(dto);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @GetMapping(path = "/listarPermisos")
    public List<String> listarPermisos() {
        try {
            return getBusiness().listarPermisos();
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }
}
