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

import es.gossan.be.app.mk.business.IPaqueteIncidenciaMKBusiness;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.mk.comercial.PaqueteIncidenciaMKDTO;

@RestController
@Scope("prototype")
@RequestMapping("/app/mk/paquete-incidencia")
public class ControllerMKPaqueteIncidencia {

    private static Logger logger = Logger.getLogger(ControllerMKPaqueteIncidencia.class);

    @Autowired
    private IPaqueteIncidenciaMKBusiness paqueteServicioMKBusiness;

    @RequestMapping(path = "/", method = RequestMethod.GET)
    public List<PaqueteIncidenciaMKDTO> obtenerTodos() {

        List<PaqueteIncidenciaMKDTO> list = null;
        try {
            list = paqueteServicioMKBusiness.findAll(null);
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

    @RequestMapping(path = "/{codPaquete}", method = RequestMethod.GET)
    public PaqueteIncidenciaMKDTO obtenerPorID(@PathVariable Long codPaquete) {
        try {
            PaqueteIncidenciaMKDTO paqueteIncidencia = new PaqueteIncidenciaMKDTO();
            paqueteIncidencia.setId(codPaquete);
            return paqueteServicioMKBusiness.findById(paqueteIncidencia);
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
    public List<PaqueteIncidenciaMKDTO> search(@RequestBody PaqueteIncidenciaMKDTO dto) {
        try {
            return paqueteServicioMKBusiness.find(dto);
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
    public PaqueteIncidenciaMKDTO create(@RequestBody PaqueteIncidenciaMKDTO newParam) {
        try {
            return paqueteServicioMKBusiness.create(newParam);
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
    public PaqueteIncidenciaMKDTO update(@RequestBody PaqueteIncidenciaMKDTO modifyParam) {

        try {
            return paqueteServicioMKBusiness.modify(modifyParam);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @RequestMapping(path = "/{codPaquete}", method = RequestMethod.DELETE)
    public void delete(@PathVariable Long codPaquete) {
        try {
            PaqueteIncidenciaMKDTO paqueteIncidencia = new PaqueteIncidenciaMKDTO();
            paqueteIncidencia.setId(codPaquete);
            paqueteServicioMKBusiness.delete(paqueteIncidencia);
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
