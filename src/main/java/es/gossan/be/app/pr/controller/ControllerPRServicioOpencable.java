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

import es.gossan.be.app.pr.business.IServicioOpencablePRBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.pr.ServicioOpencablePRDTO;
import es.gossan.common.utils.BEURI;

@RestController
@Scope(value = BeanDefinition.SCOPE_PROTOTYPE)
@RequestMapping(BEURI.PR.CONTROLLER_PR_SERVICIO_OPENCABLE)
public class ControllerPRServicioOpencable {

    private static final Logger logger = LoggerFactory.getLogger(ControllerPRServicioOpencable.class);
    @Autowired
    private IServicioOpencablePRBusiness servicioOpencablePRBusiness;

    @GetMapping(path = "/")
    public List<ServicioOpencablePRDTO> obtenerTodos() {

        List<ServicioOpencablePRDTO> list = null;
        try {
            list = servicioOpencablePRBusiness.findAll(null);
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
    public List<ServicioOpencablePRDTO> search(@RequestBody ServicioOpencablePRDTO dto) {
        try {
            return servicioOpencablePRBusiness.find(dto);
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
    public ServicioOpencablePRDTO create(@RequestBody ServicioOpencablePRDTO newParam) {
        try {
            return servicioOpencablePRBusiness.create(newParam);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }

    @DeleteMapping(path = "/{codServicio}/{indTipoServicioOpencable}/{idOpencable}")
    public void delete(@PathVariable Long codServicio, @PathVariable Integer indTipoServicioOpencable, @PathVariable Integer idOpencable) {
        try {
            servicioOpencablePRBusiness.delete(new ServicioOpencablePRDTO(codServicio, idOpencable, indTipoServicioOpencable));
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
