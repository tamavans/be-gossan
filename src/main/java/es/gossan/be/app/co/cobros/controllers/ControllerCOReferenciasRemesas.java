package es.gossan.be.app.co.cobros.controllers;

import java.util.List;

import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.app.co.cobros.business.IReferenciasRemesaCOBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.co.cobros.ReferenciasRemesaCODTO;
import es.gossan.common.utils.BEURI;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.CO.CONTROLLER_CO_RE_FERENCIASREMESAS)
public class ControllerCOReferenciasRemesas {

    private static Logger logger = LoggerFactory.getLogger(ControllerCOReferenciasRemesas.class);

    @Autowired
    private IReferenciasRemesaCOBusiness referenciasRemesaCOBusiness;

    @PostMapping(path = "/search")
    public List<ReferenciasRemesaCODTO> search(@RequestBody ReferenciasRemesaCODTO dto) {
        try {
            return referenciasRemesaCOBusiness.find(dto);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @PostMapping(path = "/establecer-mandato")
    public void establecerMandato(@RequestBody ReferenciasRemesaCODTO dto) {
        try {
            referenciasRemesaCOBusiness.establecerMandato(dto);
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
