package es.gossan.be.app.mk.controllers;

import java.util.Date;
import java.util.List;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.app.mk.business.IPaqueteServicioMKBusiness;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.mk.comercial.PaqueteServicioMKDTO;
import es.gossan.common.dto.app.mk.comercial.PaquetesMKDTO;
import es.gossan.common.dto.app.mk.comercial.ServiciosMKDTO;
import es.gossan.common.utils.BEURI;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.MK.CONTROLLER_MK_PAQUETESERVICIO)
public class ControllerMKPaqueteServicio {

    private static Logger logger = Logger.getLogger(ControllerMKPaqueteServicio.class);

    @Autowired
    private IPaqueteServicioMKBusiness paqueteServicioMKBusiness;

    @RequestMapping(path = "/", method = RequestMethod.GET)
    public List<PaqueteServicioMKDTO> obtenerTodos() {

        List<PaqueteServicioMKDTO> list = null;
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

    @RequestMapping(path = "/{codPaquete}/{codServicio}/{codSec}", method = RequestMethod.GET)
    public PaqueteServicioMKDTO obtenerPorID(@PathVariable Long codPaquete, @PathVariable Long codServicio, @PathVariable Long codSec) {
        try {

            PaqueteServicioMKDTO ps = new PaqueteServicioMKDTO();
            ps.setPaquete(new PaquetesMKDTO(codPaquete));
            ps.setServicio(new ServiciosMKDTO(codServicio, null));
            ps.setId(codSec);
            return paqueteServicioMKBusiness.findById(ps);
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
    public List<PaqueteServicioMKDTO> search(@RequestBody PaqueteServicioMKDTO dto) {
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
    public PaqueteServicioMKDTO create(@RequestBody PaqueteServicioMKDTO newParam) {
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
    public PaqueteServicioMKDTO update(@RequestBody PaqueteServicioMKDTO modifyParam) {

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

    // se usa en la gestión de paquetes
    @RequestMapping(path = "/{codPaquete}/{codServicio}/{codSec}", method = RequestMethod.DELETE)
    public void delete(@PathVariable Long codPaquete, @PathVariable Long codServicio, @PathVariable Long codSec) {
        try {
            PaqueteServicioMKDTO ps = new PaqueteServicioMKDTO();
            ps.setPaquete(new PaquetesMKDTO(codPaquete));
            ps.setServicio(new ServiciosMKDTO(codServicio, null));
            ps.setId(codSec);
            ps.setFecOperacion(new Date());
            paqueteServicioMKBusiness.delete(ps);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @RequestMapping(path = "/{codPaquete}/{codServicio}/{codSec}/{fecBaja}", method = RequestMethod.DELETE)
    public void delete(@PathVariable Long codPaquete, @PathVariable Long codServicio, @PathVariable Long codSec, @PathVariable Long fecBaja) {
        try {
            PaqueteServicioMKDTO ps = new PaqueteServicioMKDTO();
            ps.setPaquete(new PaquetesMKDTO(codPaquete));
            ps.setServicio(new ServiciosMKDTO(codServicio, null));
            ps.setId(codSec);
            ps.setFecOperacion(new Date(fecBaja));
            paqueteServicioMKBusiness.delete(ps);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @RequestMapping(path = "/createAll", method = RequestMethod.POST)
    public void createAll(@RequestBody List<PaqueteServicioMKDTO> newParam) {
        try {
            paqueteServicioMKBusiness.createAll(newParam);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @RequestMapping(path = "/modifyAll", method = RequestMethod.PUT)
    public void modifyAll(@RequestBody List<PaqueteServicioMKDTO> modifyParam) {

        try {
            paqueteServicioMKBusiness.modifyAll(modifyParam);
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
