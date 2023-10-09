package es.gossan.be.app.ra.controller;

import java.util.List;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.app.ra.tarificacion.business.IPTarifDTarifServiciosRABusiness;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.ra.tarificacion.PTarifDTarifServiciosRADTO;

@RestController
@Scope("prototype")
@RequestMapping("/app/ra/ptarif-dtarif-servicios")
public class ControllerRAPTarifDTarifServicios {

    private static Logger logger = Logger.getLogger(ControllerRAPTarifDTarifServicios.class);

    @Autowired
    private IPTarifDTarifServiciosRABusiness pTarifDTarifServiciosRABusiness;

    @RequestMapping(path = "/", method = RequestMethod.GET)
    public List<PTarifDTarifServiciosRADTO> obtenerTodos() {

        List<PTarifDTarifServiciosRADTO> list = null;
        try {
            list = pTarifDTarifServiciosRABusiness.findAll(null);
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

    @RequestMapping(path = "/search", method = RequestMethod.POST)
    public List<PTarifDTarifServiciosRADTO> search(@RequestBody PTarifDTarifServiciosRADTO dto) {
        try {
            return pTarifDTarifServiciosRABusiness.find(dto);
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
    public PTarifDTarifServiciosRADTO create(@RequestBody PTarifDTarifServiciosRADTO newParam) {
        try {
            return pTarifDTarifServiciosRABusiness.create(newParam);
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
    public PTarifDTarifServiciosRADTO update(@RequestBody PTarifDTarifServiciosRADTO modifyParam) {
        try {
            return pTarifDTarifServiciosRABusiness.modify(modifyParam);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @RequestMapping(path = "/", method = RequestMethod.DELETE)
    public void delete(@RequestBody PTarifDTarifServiciosRADTO dto) {
        try {
            pTarifDTarifServiciosRABusiness.delete(dto);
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
