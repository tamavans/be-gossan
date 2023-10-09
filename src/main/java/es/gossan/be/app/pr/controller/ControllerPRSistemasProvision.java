package es.gossan.be.app.pr.controller;

import java.util.List;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.app.pr.business.ISistemasProvisionPRBusiness;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.pr.aeat.SistemasProvisionPRDTO;

@RestController
@Scope("prototype")
@RequestMapping("/app/pr/sistemas-provision")
public class ControllerPRSistemasProvision {

    private static Logger logger = Logger.getLogger(ControllerPRSistemasProvision.class);

    @Autowired
    private ISistemasProvisionPRBusiness sistemasProvisionPRBusiness;

    @RequestMapping(path = "/{id}", method = RequestMethod.GET)
    public SistemasProvisionPRDTO obtenerPorID(@PathVariable Long id) {
        try {
            return sistemasProvisionPRBusiness.findById(new SistemasProvisionPRDTO(id));
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @RequestMapping(path = "/search", method = RequestMethod.POST)
    public List<SistemasProvisionPRDTO> search(@RequestBody SistemasProvisionPRDTO dto) {
        try {
            return sistemasProvisionPRBusiness.find(dto);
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