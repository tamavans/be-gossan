package es.gossan.be.app.mk.controllers;

import java.util.Date;
import java.util.List;

import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.kernel.app.mk.business.IPaqueteServicioMKBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.RuleException;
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

    private static Logger logger = LoggerFactory.getLogger(ControllerMKPaqueteServicio.class);

    @Autowired
    private IPaqueteServicioMKBusiness paqueteServicioMKBusiness;

    @GetMapping(path = "/")
    public List<PaqueteServicioMKDTO> obtenerTodos() {

        List<PaqueteServicioMKDTO> list = null;
        try {
            list = paqueteServicioMKBusiness.findAll(null);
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

    @GetMapping(path = "/{codPaquete}/{codServicio}/{codSec}")
    public PaqueteServicioMKDTO obtenerPorID(@PathVariable Long codPaquete, @PathVariable Long codServicio, @PathVariable Long codSec) {
        try {
            PaqueteServicioMKDTO ps = new PaqueteServicioMKDTO();
            ps.setPaquete(new PaquetesMKDTO(codPaquete));
            ps.setServicio(new ServiciosMKDTO(codServicio, null));
            ps.setId(codSec);
            return paqueteServicioMKBusiness.findById(ps);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @PostMapping(path = "/search")
    public List<PaqueteServicioMKDTO> search(@RequestBody PaqueteServicioMKDTO dto) {
        try {
            return paqueteServicioMKBusiness.find(dto);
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
    public PaqueteServicioMKDTO create(@RequestBody PaqueteServicioMKDTO newParam) {
        try {
            return paqueteServicioMKBusiness.create(newParam);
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
    public PaqueteServicioMKDTO update(@RequestBody PaqueteServicioMKDTO modifyParam) {

        try {
            return paqueteServicioMKBusiness.modify(modifyParam);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    // se usa en la gestión de paquetes
    @DeleteMapping(path = "/{codPaquete}/{codServicio}/{codSec}")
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
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @DeleteMapping(path = "/{codPaquete}/{codServicio}/{codSec}/{fecBaja}")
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
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @PostMapping(path = "/createAll")
    public void createAll(@RequestBody List<PaqueteServicioMKDTO> newParam) {
        try {
            paqueteServicioMKBusiness.createAll(newParam);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @PutMapping(path = "/modifyAll")
    public void modifyAll(@RequestBody List<PaqueteServicioMKDTO> modifyParam) {

        try {
            paqueteServicioMKBusiness.modifyAll(modifyParam);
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
