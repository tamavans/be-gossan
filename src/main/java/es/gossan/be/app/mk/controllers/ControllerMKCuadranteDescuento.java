package es.gossan.be.app.mk.controllers;

import java.util.List;

import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.kernel.app.mk.business.ICuadrantesDescuentoMKBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.mk.comercial.CuadrantesDescuentoMKDTO;
import es.gossan.common.utils.BEURI;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.MK.CONTROLLER_MK_CUADRANTE_DESCUENTO)
public class ControllerMKCuadranteDescuento {

    private static Logger logger = LoggerFactory.getLogger(ControllerMKCuadranteDescuento.class);

    @Autowired
    ICuadrantesDescuentoMKBusiness cuadrantesDescuentoMKBusiness;

    @PostMapping(path = "/search")
    public List<CuadrantesDescuentoMKDTO> search(@RequestBody CuadrantesDescuentoMKDTO dto) {
        try {
            return cuadrantesDescuentoMKBusiness.find(dto);
        } catch (RuleException re) {
            logger.warn(re.getMessage(), re);
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }

    @PostMapping(path = "/")
    public CuadrantesDescuentoMKDTO create(@RequestBody CuadrantesDescuentoMKDTO newParam) {
        try {
            return cuadrantesDescuentoMKBusiness.create(newParam);
        } catch (RuleException re) {
            logger.warn(re.getMessage(), re);
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }

    @PutMapping(path = "/")
    public CuadrantesDescuentoMKDTO update(@RequestBody CuadrantesDescuentoMKDTO modifyParam) {

        try {
            return cuadrantesDescuentoMKBusiness.modify(modifyParam);
        } catch (RuleException re) {
            logger.warn(re.getMessage(), re);
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }

    @GetMapping(path = "/obtenerPaqueteCuadrante/{id}")
    public List<String> obtenerPaqueteCuadrante(@PathVariable Long id) {
        try {

            return this.cuadrantesDescuentoMKBusiness.obtenerPaqueteCuadrante(new CuadrantesDescuentoMKDTO(id));
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @GetMapping(path = "/obtenerAgrupacionCuadrante/{id}")
    public List<String> obtenerAgrupacionCuadrante(@PathVariable Long id) {
        try {
            return this.cuadrantesDescuentoMKBusiness.obtenerAgrupacionCuadrante(new CuadrantesDescuentoMKDTO(id));
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @GetMapping(path = "/obtenerAgrupacionCuadrante/{id}/{codAgrupacion}")
    public List<String> obtenerAgrupacionCuadranteSinAgrupacion(@PathVariable Long id, @PathVariable Long codAgrupacion) {
        try {
            CuadrantesDescuentoMKDTO filtro = new CuadrantesDescuentoMKDTO(id);
            filtro.setCodAgrupacion(codAgrupacion);
            return this.cuadrantesDescuentoMKBusiness.obtenerAgrupacionCuadrante(filtro);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

}
