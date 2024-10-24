package es.gossan.be.app.cc.controllers;

import java.util.List;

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
import es.gossan.be.core.exceptions.http.ServiceUnavailableException;
import es.gossan.common.dto.app.cc.almacen.IVCTOAbonadoCCDTO;
import es.gossan.common.dto.app.cc.almacen.IVCTOCCDTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.cc.almacen.business.IIVCTOAbonadoCCBusiness;
import es.gossan.kernel.app.cc.almacen.mapper.IVCTOAbonadoCCMapper;
import springfox.documentation.annotations.ApiIgnore;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.CC.CONTROLLER_CC_IVCTOABONADO)
public class ControllerCCIVCTOAbonado extends BasicController<IVCTOAbonadoCCDTO, IVCTOAbonadoCCMapper, IIVCTOAbonadoCCBusiness> {

    private static Logger logger = LoggerFactory.getLogger(ControllerCCIVCTOAbonado.class);

    @Override
    @Autowired
    public void setBusiness(IIVCTOAbonadoCCBusiness ivCTOAbonadoCCBusiness) {
        super.setBusiness(ivCTOAbonadoCCBusiness);
    }

    @Override
    protected IVCTOAbonadoCCDTO getObjectFor(Long id) {
        throw new IllegalStateException();
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

    // === Ignores ===

    @ApiIgnore
    @Override
    public List<IVCTOAbonadoCCDTO> obtenerTodos() {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public IVCTOAbonadoCCDTO obtenerPorID(Long id) {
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
    public IVCTOAbonadoCCDTO updatePatch(Long id, JsonMergePatch jsonMerge) {
        throw new ServiceUnavailableException();
    }

    // === Propios ===

    @GetMapping(path = "/{cto}/{puerto}")
    public IVCTOAbonadoCCDTO obtenerPorCtoPuerto(@PathVariable Long cto, @PathVariable Integer puerto) {
        try {
            IVCTOAbonadoCCDTO dto = new IVCTOAbonadoCCDTO();
            dto.setCto(new IVCTOCCDTO(cto));
            dto.setPuerto(puerto);
            return getBusiness().findById(dto);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @PostMapping(path = "/saveAll")
    public void createAll(@RequestBody List<IVCTOAbonadoCCDTO> newParam) {
        try {
            getBusiness().saveAll(newParam);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @DeleteMapping(path = "/{cto}/{puerto}")
    public void deleteCtoPuerto(@PathVariable Long cto, @PathVariable Integer puerto) {
        try {
            IVCTOAbonadoCCDTO dto = new IVCTOAbonadoCCDTO();
            dto.setCto(new IVCTOCCDTO(cto));
            dto.setPuerto(puerto);
            getBusiness().delete(dto);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

}
