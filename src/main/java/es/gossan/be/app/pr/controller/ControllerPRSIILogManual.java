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

import es.gossan.be.app.pr.business.ISIILogManualPRBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.pr.aeat.SIILogManualPRDTO;
import es.gossan.common.dto.core.StreamDTO;
import es.gossan.common.utils.BEURI;
import springfox.documentation.annotations.ApiIgnore;

@ApiIgnore
@RestController
@Scope("prototype")
@RequestMapping(BEURI.PR.CONTROLLER_PR_SIILOGMANUAL)
public class ControllerPRSIILogManual {

    private static Logger logger = LoggerFactory.getLogger(ControllerPRSIILogManual.class);

    @Autowired
    private ISIILogManualPRBusiness siiLogManualPRBusiness;

    @GetMapping(path = "/{id}")
    public SIILogManualPRDTO obtenerPorID(@PathVariable Long id) {
        try {
            return siiLogManualPRBusiness.findById(new SIILogManualPRDTO(id));
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }

    @PostMapping(path = "/search")
    public List<SIILogManualPRDTO> search(@RequestBody SIILogManualPRDTO dto) {
        try {
            return siiLogManualPRBusiness.find(dto);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }

    @GetMapping(path = "/file/{id}")
    public StreamDTO downloadFile(@PathVariable Long id) {
        try {
            return siiLogManualPRBusiness.recoverFile(new SIILogManualPRDTO(id));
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
