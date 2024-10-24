package es.gossan.be.app.mk.controllers;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.github.fge.jsonpatch.mergepatch.JsonMergePatch;

import es.gossan.be.core.BasicController;
import es.gossan.be.core.exceptions.http.ServiceUnavailableException;
import es.gossan.common.dto.app.mk.comercial.RangoComisionesMKDTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.mk.business.IRangoComisionesMKBusiness;
import es.gossan.kernel.app.mk.mapper.RangoComisionesMKMapper;
import springfox.documentation.annotations.ApiIgnore;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.MK.CONTROLLER_MK_RANGO_COMISIONES)
public class ControllerMKRangoComisiones extends BasicController<RangoComisionesMKDTO, RangoComisionesMKMapper, IRangoComisionesMKBusiness> {

    private static Logger logger = LoggerFactory.getLogger(ControllerMKRangoComisiones.class);

    @Override
    @Autowired
    public void setBusiness(IRangoComisionesMKBusiness rangoComisionesMKBusiness) {
        super.setBusiness(rangoComisionesMKBusiness);
    }

    @Override
    protected RangoComisionesMKDTO getObjectFor(Long id) {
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
    public RangoComisionesMKDTO obtenerPorID(Long id) {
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
    public RangoComisionesMKDTO updatePatch(Long id, JsonMergePatch jsonMerge) {
        throw new ServiceUnavailableException();
    }

    // === Propios ===

    @GetMapping(path = "rangoComisiones/{id}")
    public RangoComisionesMKDTO obtenerPorRangoComisiones(@PathVariable Long id) {
        try {
            RangoComisionesMKDTO rangoComisiones = new RangoComisionesMKDTO();
            rangoComisiones.setId(id);
            return getBusiness().findById(rangoComisiones);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @DeleteMapping(path = "rangoComisiones/{id}")
    public void deletePorRangoComisiones(@PathVariable Long id) {
        try {
            RangoComisionesMKDTO rangoComisiones = new RangoComisionesMKDTO();
            rangoComisiones.setId(id);
            getBusiness().delete(rangoComisiones);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

}
