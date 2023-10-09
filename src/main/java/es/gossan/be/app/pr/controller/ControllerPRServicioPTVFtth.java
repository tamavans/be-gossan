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

import es.gossan.be.app.pr.business.IServicioPTVFtthPRBusiness;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.pr.ServicioPTVFtthPRDTO;
import es.gossan.common.utils.BEURI;

@RestController
@Scope(value = BeanDefinition.SCOPE_PROTOTYPE)
@RequestMapping(BEURI.PR.CONTROLLER_PR_SERVICIO_PTV_FTTH)
public class ControllerPRServicioPTVFtth {

    private static final Logger logger = Logger.getLogger(ControllerPRServicioPTVFtth.class);
    @Autowired
    private IServicioPTVFtthPRBusiness servicioPTVFtthPRBusiness;

    @GetMapping(path = "/")
    public List<ServicioPTVFtthPRDTO> obtenerTodos() {

        List<ServicioPTVFtthPRDTO> list = null;
        try {
            list = servicioPTVFtthPRBusiness.findAll(null);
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
    public List<ServicioPTVFtthPRDTO> search(@RequestBody ServicioPTVFtthPRDTO dto) {
        try {
            return servicioPTVFtthPRBusiness.find(dto);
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
    public ServicioPTVFtthPRDTO create(@RequestBody ServicioPTVFtthPRDTO newParam) {
        try {
            return servicioPTVFtthPRBusiness.create(newParam);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @DeleteMapping(path = "/{codServicio}/{idPTV}")
    public void delete(@PathVariable Long codServicio, @PathVariable String idPTV) {
        try {
            servicioPTVFtthPRBusiness.delete(new ServicioPTVFtthPRDTO(codServicio, idPTV));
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
