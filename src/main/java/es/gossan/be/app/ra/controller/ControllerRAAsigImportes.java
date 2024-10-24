package es.gossan.be.app.ra.controller;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.github.fge.jsonpatch.mergepatch.JsonMergePatch;

import es.gossan.be.core.BasicController;
import es.gossan.be.core.exceptions.http.ServiceUnavailableException;
import es.gossan.common.dto.app.ra.tarificacion.AsigImportesRADTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.ra.tarificacion.business.IAsigImportesRABusiness;
import es.gossan.kernel.app.ra.tarificacion.mapper.AsigImportesRAMapper;
import springfox.documentation.annotations.ApiIgnore;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.RA.CONTROLLER_RA_ASIG_IMPORTES)
public class ControllerRAAsigImportes extends BasicController<AsigImportesRADTO, AsigImportesRAMapper, IAsigImportesRABusiness> {

    private static Logger logger = LoggerFactory.getLogger(ControllerRAAsigImportes.class);

    @Override
    @Autowired
    public void setBusiness(IAsigImportesRABusiness asigImportesRABusiness) {
        super.setBusiness(asigImportesRABusiness);
    }

    @Override
    protected AsigImportesRADTO getObjectFor(Long id) {
        throw new IllegalStateException();
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

    // === Ignores ===

    @ApiIgnore
    @Override
    public List<AsigImportesRADTO> obtenerTodos() {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public AsigImportesRADTO obtenerPorID(@PathVariable Long id) {
        throw new ServiceUnavailableException();
    }

    // search

    @ApiIgnore
    @Override
    public AsigImportesRADTO create(@RequestBody AsigImportesRADTO newParam) {
        throw new ServiceUnavailableException();
    }

    // update

    @ApiIgnore
    @Override
    public void delete(@PathVariable Long id) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public AsigImportesRADTO updatePatch(Long id, JsonMergePatch jsonMerge) {
        throw new ServiceUnavailableException();
    }

    // === Propios ===

    @PostMapping(path = "/findExportar")
    public List<AsigImportesRADTO> findExportar(@RequestBody AsigImportesRADTO dto) {
        try {
            return getBusiness().findExportar(dto);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @PutMapping(path = "/modifyAll")
    public void modifyAll(@RequestBody List<AsigImportesRADTO> dtoList) {
        try {
            getBusiness().modifyAll(dtoList);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

}
