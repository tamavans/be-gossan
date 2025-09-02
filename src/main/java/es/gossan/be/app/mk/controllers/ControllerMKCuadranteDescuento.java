package es.gossan.be.app.mk.controllers;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.fge.jsonpatch.mergepatch.JsonMergePatch;

import es.gossan.be.core.exceptions.http.ServiceUnavailableException;
import es.gossan.be.core.v2.BasicController;
import es.gossan.common.dto.app.mk.comercial.CuadrantesDescuentoMKDTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.mk.business.ICuadrantesDescuentoMKBusiness;
import es.gossan.kernel.core.utils.IUtilsMessages;
import springfox.documentation.annotations.ApiIgnore;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.MK.CONTROLLER_MK_CUADRANTE_DESCUENTO)
public class ControllerMKCuadranteDescuento
        extends BasicController<CuadrantesDescuentoMKDTO, CuadrantesDescuentoMKDTO, ICuadrantesDescuentoMKBusiness> {

    private static Logger logger = LoggerFactory.getLogger(ControllerMKCuadranteDescuento.class);

    @Autowired
    public ControllerMKCuadranteDescuento(//
            ICuadrantesDescuentoMKBusiness business, //
            ObjectMapper objectMapper, //
            IUtilsMessages utilsMessages //
    ) {
        super(business, objectMapper, utilsMessages);
    }

    @Override
    protected CuadrantesDescuentoMKDTO getObjectFor(Long id) {
        throw new IllegalStateException();
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

    // === Ignores ===

    @ApiIgnore
    @Override
    public List<CuadrantesDescuentoMKDTO> obtenerTodos() {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public CuadrantesDescuentoMKDTO obtenerPorID(Long id) {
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
    public CuadrantesDescuentoMKDTO updatePatch(Long id, JsonMergePatch jsonMerge) {
        throw new ServiceUnavailableException();
    }

    // === Propios ===

    @GetMapping(path = "/obtenerPaqueteCuadrante/{id}")
    public List<String> obtenerPaqueteCuadrante(@PathVariable Long id) {
        try {
            return getBusiness().obtenerPaqueteCuadrante(CuadrantesDescuentoMKDTO.builder().id(id).build());
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @GetMapping(path = "/obtenerAgrupacionCuadrante/{id}")
    public List<String> obtenerAgrupacionCuadrante(@PathVariable Long id) {
        try {
            return getBusiness().obtenerAgrupacionCuadrante(CuadrantesDescuentoMKDTO.builder().id(id).build());
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @GetMapping(path = "/obtenerAgrupacionCuadrante/{id}/{codAgrupacion}")
    public List<String> obtenerAgrupacionCuadranteSinAgrupacion(@PathVariable Long id, @PathVariable Long codAgrupacion) {
        try {
            return getBusiness().obtenerAgrupacionCuadrante(CuadrantesDescuentoMKDTO.builder().id(id).codAgrupacion(codAgrupacion).build());
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

}
