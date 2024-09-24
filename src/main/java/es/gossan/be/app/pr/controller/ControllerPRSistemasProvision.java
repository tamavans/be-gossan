package es.gossan.be.app.pr.controller;

import java.util.List;

import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.kernel.app.pr.business.ISistemasProvisionPRBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.pr.aeat.SistemasProvisionPRDTO;
import es.gossan.common.utils.BEURI;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.PR.CONTROLLER_PR_SISTEMASPROVISION)
public class ControllerPRSistemasProvision {

    private static Logger logger = LoggerFactory.getLogger(ControllerPRSistemasProvision.class);

    @Autowired
    private ISistemasProvisionPRBusiness sistemasProvisionPRBusiness;

    @GetMapping(path = "/{id}")
    public SistemasProvisionPRDTO obtenerPorID(@PathVariable Long id) {
        try {
            return sistemasProvisionPRBusiness.findById(new SistemasProvisionPRDTO(id));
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
    public List<SistemasProvisionPRDTO> search(@RequestBody SistemasProvisionPRDTO dto) {
        try {
            return sistemasProvisionPRBusiness.find(dto);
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