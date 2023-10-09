package es.gossan.be.app.pr.controller;

import java.util.List;

import org.apache.log4j.Logger;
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

import es.gossan.be.app.pr.business.IServicioMasmovilExternalClientPRBusiness;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.pr.ServicioMasmovilExternalClientPRDTO;
import es.gossan.common.utils.BEURI;

@RestController
@Scope(value = BeanDefinition.SCOPE_PROTOTYPE)
@RequestMapping(BEURI.PR.CONTROLLER_PR_SERVICIO_MASMOVIL_EXTERNAL_CLIENT)
public class ControllerPRServicioMasmovilExternalClient {

    private static final Logger logger = Logger.getLogger(ControllerPRServicioMasmovilExternalClient.class);

    @Autowired
    private IServicioMasmovilExternalClientPRBusiness servicioMasmovilExternalClientPRBusiness;

    @GetMapping(path = "/")
    public List<ServicioMasmovilExternalClientPRDTO> obtenerTodos() {

        List<ServicioMasmovilExternalClientPRDTO> list = null;
        try {
            list = servicioMasmovilExternalClientPRBusiness.findAll(null);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
        return list;
    }

    @PostMapping(path = "/search")
    public List<ServicioMasmovilExternalClientPRDTO> search(@RequestBody ServicioMasmovilExternalClientPRDTO dto) {
        try {
            return servicioMasmovilExternalClientPRBusiness.find(dto);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @PostMapping(path = "/")
    public ServicioMasmovilExternalClientPRDTO create(@RequestBody ServicioMasmovilExternalClientPRDTO newParam) {
        try {
            return servicioMasmovilExternalClientPRBusiness.create(newParam);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @DeleteMapping(path = "/{codPaquete}/{codServicio}/{packageId}")
    public void delete(@PathVariable Long codPaquete, @PathVariable Long codServicio, @PathVariable String packageId) {
        try {
            servicioMasmovilExternalClientPRBusiness.delete(new ServicioMasmovilExternalClientPRDTO(codPaquete, codServicio, packageId));
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }
}
