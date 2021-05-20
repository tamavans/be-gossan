package es.gossan.be.app.pr.controller;

import java.util.List;

import org.apache.log4j.Logger;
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

import es.gossan.be.app.pr.business.IPaqueteServicioGolixPRBusiness;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.mk.comercial.PaquetesMKDTO;
import es.gossan.common.dto.app.mk.comercial.ServiciosMKDTO;
import es.gossan.common.dto.app.pr.PaqueteServicioGolixPRDTO;
import es.gossan.common.utils.BEURI;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.PR.CONTROLLER_PR_PAQUETE_SERVICIO_GOLIX)
public class ControllerPRPaqueteServicioGolix {

    private static Logger logger = Logger.getLogger(ControllerPRPaqueteServicioGolix.class);

    @Autowired
    private IPaqueteServicioGolixPRBusiness paqueteServicioGolixPRBusiness;

    @GetMapping(path = "/")
    public List<PaqueteServicioGolixPRDTO> obtenerTodos() {

        List<PaqueteServicioGolixPRDTO> list = null;
        try {
            list = paqueteServicioGolixPRBusiness.findAll(null);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
        return list;
    }

    @GetMapping(path = "/{codPaquete}/{codServicio}")
    public PaqueteServicioGolixPRDTO obtenerPorID(@PathVariable Long codPaquete, @PathVariable Long codServicio) {
        try {
            PaqueteServicioGolixPRDTO ps = new PaqueteServicioGolixPRDTO();
            ps.setPaquete(new PaquetesMKDTO(codPaquete));
            ps.setServicio(new ServiciosMKDTO(codServicio, null));
            return paqueteServicioGolixPRBusiness.findById(ps);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @PostMapping(path = "/search")
    public List<PaqueteServicioGolixPRDTO> search(@RequestBody PaqueteServicioGolixPRDTO dto) {
        try {
            return paqueteServicioGolixPRBusiness.find(dto);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @PostMapping(path = "/")
    public PaqueteServicioGolixPRDTO create(@RequestBody PaqueteServicioGolixPRDTO dto) {
        try {
            return paqueteServicioGolixPRBusiness.create(dto);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @PutMapping(path = "/")
    public PaqueteServicioGolixPRDTO update(@RequestBody PaqueteServicioGolixPRDTO dto) {
        try {
            return paqueteServicioGolixPRBusiness.modify(dto);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @DeleteMapping(path = "/{codPaquete}")
    public void delete(@PathVariable Long codPaquete) {
        try {
            PaqueteServicioGolixPRDTO psg = new PaqueteServicioGolixPRDTO();
            psg.setPaquete(new PaquetesMKDTO(codPaquete));
            paqueteServicioGolixPRBusiness.delete(psg);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @DeleteMapping(path = "/{codPaquete}/{codServicio}")
    public void delete(@PathVariable Long codPaquete, @PathVariable Long codServicio) {
        try {
            PaqueteServicioGolixPRDTO psg = new PaqueteServicioGolixPRDTO();
            psg.setPaquete(new PaquetesMKDTO(codPaquete));
            psg.setServicio(new ServiciosMKDTO(codServicio, null));
            paqueteServicioGolixPRBusiness.delete(psg);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @PostMapping(path = "/createAll")
    public void createAll(@RequestBody List<PaqueteServicioGolixPRDTO> dto) {
        try {
            paqueteServicioGolixPRBusiness.createAll(dto);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @PutMapping(path = "/modifyAll")
    public void modifyAll(@RequestBody List<PaqueteServicioGolixPRDTO> dto) {
        try {
            paqueteServicioGolixPRBusiness.modifyAll(dto);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }
}