package es.gossan.be.app.mk.controllers;

import java.util.List;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.app.mk.business.ICuadrantesDescuentoMKBusiness;
import es.gossan.be.app.mk.mapper.CuadrantesDescuentoMKMapper;
import es.gossan.be.core.BasicController;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.mk.comercial.CuadrantesDescuentoMKDTO;

@RestController
@Scope("prototype")
@RequestMapping("/app/mk/cuadrante-descuento")
public class ControllerMKCuadranteDescuento extends BasicController<CuadrantesDescuentoMKDTO, CuadrantesDescuentoMKMapper, ICuadrantesDescuentoMKBusiness> {

    private static Logger logger = Logger.getLogger(ControllerMKCuadranteDescuento.class);

    @Autowired
    @Override
    protected void setBusiness(ICuadrantesDescuentoMKBusiness cuadrantesDescuentoMKBusiness) {
        super.setBusiness(cuadrantesDescuentoMKBusiness);
    }

    @Override
    protected CuadrantesDescuentoMKDTO getObjectFor(Long id) {
        return new CuadrantesDescuentoMKDTO(id);
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

    @RequestMapping(path = "/obtenerPaqueteCuadrante/{id}", method = RequestMethod.GET)
    public List<String> obtenerPaqueteCuadrante(@PathVariable Long id) {
        try {

            return this.getBusiness().obtenerPaqueteCuadrante(new CuadrantesDescuentoMKDTO(id));
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @RequestMapping(path = "/obtenerAgrupacionCuadrante/{id}", method = RequestMethod.GET)
    public List<String> obtenerAgrupacionCuadrante(@PathVariable Long id) {
        try {
            return this.getBusiness().obtenerAgrupacionCuadrante(new CuadrantesDescuentoMKDTO(id));
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @RequestMapping(path = "/obtenerAgrupacionCuadrante/{id}/{codAgrupacion}", method = RequestMethod.GET)
    public List<String> obtenerAgrupacionCuadranteSinAgrupacion(@PathVariable Long id, @PathVariable Long codAgrupacion) {
        try {
            CuadrantesDescuentoMKDTO filtro = new CuadrantesDescuentoMKDTO(id);
            filtro.setCodAgrupacion(codAgrupacion);
            return this.getBusiness().obtenerAgrupacionCuadrante(filtro);
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

}
