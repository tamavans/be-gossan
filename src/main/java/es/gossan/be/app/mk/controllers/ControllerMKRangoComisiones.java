package es.gossan.be.app.mk.controllers;

import java.util.List;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.app.mk.business.IRangoComisionesMKBusiness;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.mk.comercial.RangoComisionesMKDTO;

@RestController
@Scope("prototype")
@RequestMapping("/app/mk/rango-comisiones")
public class ControllerMKRangoComisiones {

    private static Logger logger = Logger.getLogger(ControllerMKRangoComisiones.class);

    @Autowired
    private IRangoComisionesMKBusiness rangoComisionesMKBusiness;

    @RequestMapping(path = "/", method = RequestMethod.GET)
    public List<RangoComisionesMKDTO> obtenerTodos() {

        List<RangoComisionesMKDTO> list = null;
        try {
            list = rangoComisionesMKBusiness.findAll(null);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
        return list;
    }

    @RequestMapping(path = "/{codRango}", method = RequestMethod.GET)
    public RangoComisionesMKDTO obtenerPorID(@PathVariable Long codRango) {
        try {
            RangoComisionesMKDTO rangoComisiones = new RangoComisionesMKDTO();
            rangoComisiones.setId(codRango);
            return rangoComisionesMKBusiness.findById(rangoComisiones);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @RequestMapping(path = "/search", method = RequestMethod.POST)
    public List<RangoComisionesMKDTO> search(@RequestBody RangoComisionesMKDTO dto) {
        try {
            return rangoComisionesMKBusiness.find(dto);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @RequestMapping(path = "/", method = RequestMethod.POST)
    public RangoComisionesMKDTO create(@RequestBody RangoComisionesMKDTO newParam) {
        try {
            return rangoComisionesMKBusiness.create(newParam);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @RequestMapping(path = "/", method = RequestMethod.PUT)
    public RangoComisionesMKDTO update(@RequestBody RangoComisionesMKDTO modifyParam) {
        try {
            return rangoComisionesMKBusiness.modify(modifyParam);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @RequestMapping(path = "/{codRango}", method = RequestMethod.DELETE)
    public void delete(@PathVariable Long codRango) {
        try {
            RangoComisionesMKDTO rangoComisiones = new RangoComisionesMKDTO();
            rangoComisiones.setId(codRango);
            rangoComisionesMKBusiness.delete(rangoComisiones);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

}
