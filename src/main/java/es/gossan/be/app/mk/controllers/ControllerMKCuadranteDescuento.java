package es.gossan.be.app.mk.controllers;

import java.util.List;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.app.mk.business.ICuadrantesDescuentoMKBusiness;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.mk.comercial.CuadrantesDescuentoMKDTO;
import es.gossan.common.utils.BEURI;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.MK.CONTROLLER_MK_CUADRANTE_DESCUENTO)
public class ControllerMKCuadranteDescuento {

    private static Logger logger = Logger.getLogger(ControllerMKCuadranteDescuento.class);

    @Autowired
    ICuadrantesDescuentoMKBusiness cuadrantesDescuentoMKBusiness;

    @PostMapping(path = "/search")
    public List<CuadrantesDescuentoMKDTO> search(@RequestBody CuadrantesDescuentoMKDTO dto) {
        try {
            return cuadrantesDescuentoMKBusiness.find(dto);
        } catch (RuleException re) {
            logger.warn(re.getMessage(), re);
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @PostMapping(path = "/")
    public CuadrantesDescuentoMKDTO create(@RequestBody CuadrantesDescuentoMKDTO newParam) {
        try {
            return cuadrantesDescuentoMKBusiness.create(newParam);
        } catch (RuleException re) {
            logger.warn(re.getMessage(), re);
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @PutMapping(path = "/")
    public CuadrantesDescuentoMKDTO update(@RequestBody CuadrantesDescuentoMKDTO modifyParam) {

        try {
            return cuadrantesDescuentoMKBusiness.modify(modifyParam);
        } catch (RuleException re) {
            logger.warn(re.getMessage(), re);
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @GetMapping(path = "/obtenerPaqueteCuadrante/{id}")
    public List<String> obtenerPaqueteCuadrante(@PathVariable Long id) {
        try {

            return this.cuadrantesDescuentoMKBusiness.obtenerPaqueteCuadrante(new CuadrantesDescuentoMKDTO(id));
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @GetMapping(path = "/obtenerAgrupacionCuadrante/{id}")
    public List<String> obtenerAgrupacionCuadrante(@PathVariable Long id) {
        try {
            return this.cuadrantesDescuentoMKBusiness.obtenerAgrupacionCuadrante(new CuadrantesDescuentoMKDTO(id));
        } catch (BusinessException ex) {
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
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

}
