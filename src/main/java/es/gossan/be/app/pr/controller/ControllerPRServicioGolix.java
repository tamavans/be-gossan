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

import es.gossan.be.app.pr.business.IServicioGolixPRBusiness;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.mk.comercial.ServiciosMKDTO;
import es.gossan.common.dto.app.pr.ServicioGolixPRDTO;
import es.gossan.common.utils.BEURI;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.PR.CONTROLLER_PR_SERVICIO_GOLIX)
public class ControllerPRServicioGolix {

    private static Logger logger = Logger.getLogger(ControllerPRServicioGolix.class);

    @Autowired
    private IServicioGolixPRBusiness servicioGolixPRBusiness;

    @GetMapping(path = "/")
    public List<ServicioGolixPRDTO> obtenerTodos() {

        List<ServicioGolixPRDTO> list = null;
        try {
            list = servicioGolixPRBusiness.findAll(null);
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

    @GetMapping(path = "/{codServicio}")
    public ServicioGolixPRDTO obtenerPorID(@PathVariable Long codServicio) {
        try {
            ServicioGolixPRDTO ps = new ServicioGolixPRDTO();
            ps.setServicio(new ServiciosMKDTO(codServicio, null));
            return servicioGolixPRBusiness.findById(ps);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @PostMapping(path = "/search")
    public List<ServicioGolixPRDTO> search(@RequestBody ServicioGolixPRDTO dto) {
        try {
            return servicioGolixPRBusiness.find(dto);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @PostMapping(path = "/")
    public ServicioGolixPRDTO create(@RequestBody ServicioGolixPRDTO dto) {
        try {
            return servicioGolixPRBusiness.create(dto);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @PutMapping(path = "/")
    public ServicioGolixPRDTO update(@RequestBody ServicioGolixPRDTO dto) {
        try {
            return servicioGolixPRBusiness.modify(dto);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @DeleteMapping(path = "/{codServicio}")
    public void delete(@PathVariable Long codPaquete, @PathVariable Long codServicio) {
        try {
            ServicioGolixPRDTO psg = new ServicioGolixPRDTO();
            psg.setServicio(new ServiciosMKDTO(codServicio, null));
            servicioGolixPRBusiness.delete(psg);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @PostMapping(path = "/createAll")
    public void createAll(@RequestBody List<ServicioGolixPRDTO> dto) {
        try {
            servicioGolixPRBusiness.createAll(dto);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @PutMapping(path = "/modifyAll")
    public void modifyAll(@RequestBody List<ServicioGolixPRDTO> dto) {
        try {
            servicioGolixPRBusiness.modifyAll(dto);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @DeleteMapping(path = "/deleteAll")
    public void deleteAll(@RequestBody List<ServicioGolixPRDTO> dto) {
        try {
            servicioGolixPRBusiness.deleteAll(dto);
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