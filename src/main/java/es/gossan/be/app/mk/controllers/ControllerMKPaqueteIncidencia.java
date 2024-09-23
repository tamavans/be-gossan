package es.gossan.be.app.mk.controllers;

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

import es.gossan.kernel.app.mk.business.IPaqueteIncidenciaMKBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.mk.comercial.PaqueteIncidenciaMKDTO;

@RestController
@Scope("prototype")
@RequestMapping("/app/mk/paquete-incidencia")
public class ControllerMKPaqueteIncidencia {

    private static Logger logger = LoggerFactory.getLogger(ControllerMKPaqueteIncidencia.class);

    @Autowired
    private IPaqueteIncidenciaMKBusiness paqueteServicioMKBusiness;

    @GetMapping(path = "/")
    public List<PaqueteIncidenciaMKDTO> obtenerTodos() {

        List<PaqueteIncidenciaMKDTO> list = null;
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

    @GetMapping(path = "/{codPaquete}")
    public PaqueteIncidenciaMKDTO obtenerPorID(@PathVariable Long codPaquete) {
        try {
            PaqueteIncidenciaMKDTO paqueteIncidencia = new PaqueteIncidenciaMKDTO();
            paqueteIncidencia.setId(codPaquete);
            return paqueteServicioMKBusiness.findById(paqueteIncidencia);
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
    public List<PaqueteIncidenciaMKDTO> search(@RequestBody PaqueteIncidenciaMKDTO dto) {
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
    public PaqueteIncidenciaMKDTO create(@RequestBody PaqueteIncidenciaMKDTO newParam) {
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
    public PaqueteIncidenciaMKDTO update(@RequestBody PaqueteIncidenciaMKDTO modifyParam) {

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

    @DeleteMapping(path = "/{codPaquete}")
    public void delete(@PathVariable Long codPaquete) {
        try {
            PaqueteIncidenciaMKDTO paqueteIncidencia = new PaqueteIncidenciaMKDTO();
            paqueteIncidencia.setId(codPaquete);
            paqueteServicioMKBusiness.delete(paqueteIncidencia);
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
