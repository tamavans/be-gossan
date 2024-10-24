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
import es.gossan.common.dto.app.mk.comercial.PaqueteGRPImpresionMKDTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.mk.business.IPaqueteGRPImpresionMKBusiness;
import es.gossan.kernel.app.mk.mapper.PaqueteGRPImpresionMKMapper;
import springfox.documentation.annotations.ApiIgnore;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.MK.CONTROLLER_MK_PAQUETES_GRP_IMPRESION)
public class ControllerMKPaqueteGRPImpresion
        extends BasicController<PaqueteGRPImpresionMKDTO, PaqueteGRPImpresionMKMapper, IPaqueteGRPImpresionMKBusiness> {

    private static Logger logger = LoggerFactory.getLogger(ControllerMKPaqueteGRPImpresion.class);

    @Autowired
    @Override
    protected void setBusiness(IPaqueteGRPImpresionMKBusiness paqueteGRPImpresionMKBusiness) {
        super.setBusiness(paqueteGRPImpresionMKBusiness);
    }

    @Override
    protected PaqueteGRPImpresionMKDTO getObjectFor(Long id) {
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
    public PaqueteGRPImpresionMKDTO obtenerPorID(@PathVariable Long id) {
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
    public PaqueteGRPImpresionMKDTO updatePatch(Long id, JsonMergePatch jsonMerge) {
        throw new ServiceUnavailableException();
    }

    // === Propios ===

    @GetMapping(path = "/{codPaquete}/{codGRPImpresion}")
    public PaqueteGRPImpresionMKDTO obtenerPorCodPaqueteCodGrpImpresion(@PathVariable Long codPaquete, @PathVariable Long codGRPImpresion) {
        try {
            return getBusiness().findById(new PaqueteGRPImpresionMKDTO(codPaquete, codGRPImpresion));
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @DeleteMapping(path = "/{codPaquete}/{codGRPImpresion}")
    public void deleteCodPaqueteCodGrpImpresion(@PathVariable Long codPaquete, @PathVariable Long codGRPImpresion) {
        try {
            getBusiness().delete(new PaqueteGRPImpresionMKDTO(codPaquete, codGRPImpresion));
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

}
