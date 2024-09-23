package es.gossan.be.app.ra.controller;

import java.util.List;

import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.kernel.app.ra.tarificacion.business.IPTarifDTarifServiciosRABusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.ra.tarificacion.PTarifDTarifServiciosRADTO;
import es.gossan.common.utils.BEURI;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.RA.CONTROLLER_RA_PTARIFDTARIFSERVICIOS)
public class ControllerRAPTarifDTarifServicios {

    private static Logger logger = LoggerFactory.getLogger(ControllerRAPTarifDTarifServicios.class);

    @Autowired
    private IPTarifDTarifServiciosRABusiness pTarifDTarifServiciosRABusiness;

    @GetMapping(path = "/")
    public List<PTarifDTarifServiciosRADTO> obtenerTodos() {

        List<PTarifDTarifServiciosRADTO> list = null;
        try {
            list = pTarifDTarifServiciosRABusiness.findAll(null);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
        return list;
    }

    @PostMapping(path = "/search")
    public List<PTarifDTarifServiciosRADTO> search(@RequestBody PTarifDTarifServiciosRADTO dto) {
        try {
            return pTarifDTarifServiciosRABusiness.find(dto);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @PostMapping(path = "/")
    public PTarifDTarifServiciosRADTO create(@RequestBody PTarifDTarifServiciosRADTO newParam) {
        try {
            return pTarifDTarifServiciosRABusiness.create(newParam);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @PutMapping(path = "/")
    public PTarifDTarifServiciosRADTO update(@RequestBody PTarifDTarifServiciosRADTO modifyParam) {
        try {
            return pTarifDTarifServiciosRABusiness.modify(modifyParam);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @DeleteMapping(path = "/")
    public void delete(@RequestBody PTarifDTarifServiciosRADTO dto) {
        try {
            pTarifDTarifServiciosRABusiness.delete(dto);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }
}
