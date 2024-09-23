package es.gossan.be.app.pr.controller;

import java.util.List;

import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.kernel.app.pr.business.IServicioMasMovilPRBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.pr.ServicioMasMovilPRDTO;
import es.gossan.common.utils.BEURI;

@RestController
@Scope(value = BeanDefinition.SCOPE_PROTOTYPE)
@RequestMapping(BEURI.PR.CONTROLLER_PR_SERVICIO_MASMOVIL)
public class ControllerPRServicioMasMovil {

    private static final Logger logger = LoggerFactory.getLogger(ControllerPRServicioMasMovil.class);
    @Autowired
    private IServicioMasMovilPRBusiness servicioMasMovilPRBusiness;

    @GetMapping(path = "/")
    public List<ServicioMasMovilPRDTO> obtenerTodos() {

        List<ServicioMasMovilPRDTO> list = null;
        try {
            list = servicioMasMovilPRBusiness.findAll(null);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        }
        return list;
    }

    @PostMapping(path = "/search")
    public List<ServicioMasMovilPRDTO> search(@RequestBody ServicioMasMovilPRDTO dto) {
        try {
            return servicioMasMovilPRBusiness.find(dto);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }

    @PostMapping(path = "/")
    public ServicioMasMovilPRDTO create(@RequestBody ServicioMasMovilPRDTO newParam) {
        try {
            return servicioMasMovilPRBusiness.create(newParam);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }

    @DeleteMapping(path = "/{codServicio}/{refMasMovil}/{indTarifa}")
    public void delete(@PathVariable Long codServicio, @PathVariable String refMasMovil, @PathVariable Integer indTarifa) {
        try {
            servicioMasMovilPRBusiness.delete(new ServicioMasMovilPRDTO(codServicio, refMasMovil, indTarifa));
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }
}
