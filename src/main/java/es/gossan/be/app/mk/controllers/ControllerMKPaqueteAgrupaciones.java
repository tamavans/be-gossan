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
import es.gossan.common.dto.app.mk.comercial.AgrupacionesMKDTO;
import es.gossan.common.dto.app.mk.comercial.PaqueteAgrupacionesMKDTO;
import es.gossan.common.dto.app.mk.comercial.PaquetesMKDTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.mk.business.IPaqueteAgrupacionesMKBusiness;
import es.gossan.kernel.app.mk.mapper.PaqueteAgrupacionesMKMapper;
import springfox.documentation.annotations.ApiIgnore;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.MK.CONTROLLER_MK_PAQUETES_AGRUPACIONES)
public class ControllerMKPaqueteAgrupaciones
        extends BasicController<PaqueteAgrupacionesMKDTO, PaqueteAgrupacionesMKMapper, IPaqueteAgrupacionesMKBusiness> {

    private static Logger logger = LoggerFactory.getLogger(ControllerMKPaqueteAgrupaciones.class);

    @Autowired
    @Override
    protected void setBusiness(IPaqueteAgrupacionesMKBusiness paqueteAgrupacionesMKBusiness) {
        super.setBusiness(paqueteAgrupacionesMKBusiness);
    }

    @Override
    protected PaqueteAgrupacionesMKDTO getObjectFor(Long id) {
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
    public PaqueteAgrupacionesMKDTO obtenerPorID(@PathVariable Long id) {
        throw new ServiceUnavailableException();
    }

    // search

    // create

    // update

    @ApiIgnore
    @Override
    public void delete(@PathVariable Long id) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public PaqueteAgrupacionesMKDTO updatePatch(Long id, JsonMergePatch jsonMerge) {
        throw new ServiceUnavailableException();
    }

    // === Propios ===

    @GetMapping(path = "/{codPaquete}/{codAgrupacion}")
    public PaqueteAgrupacionesMKDTO obtenerPorCodPaqueteCodAgrupacion(@PathVariable Long codPaquete, @PathVariable Long codAgrupacion) {
        try {
            return getBusiness().findById(PaqueteAgrupacionesMKDTO.builder().paquete(new PaquetesMKDTO(codPaquete))
                    .agrupacion(AgrupacionesMKDTO.builder().id(codAgrupacion).build()).build());
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @DeleteMapping(path = "/{codPaquete}/{codAgrupacion}")
    public void deleteCodPaqueteCodAgrupacion(@PathVariable Long codPaquete, @PathVariable Long codAgrupacion) {
        try {
            getBusiness().delete(PaqueteAgrupacionesMKDTO.builder().paquete(new PaquetesMKDTO(codPaquete))
                    .agrupacion(AgrupacionesMKDTO.builder().id(codAgrupacion).build()).build());
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @DeleteMapping(path = "/borrarPorPaquete/{codPaquete}")
    public void borrarPorPaquete(@PathVariable Long codPaquete) {
        try {
            getBusiness().borrarPorPaquete(PaqueteAgrupacionesMKDTO.builder().paquete(new PaquetesMKDTO(codPaquete)).build());
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

}
