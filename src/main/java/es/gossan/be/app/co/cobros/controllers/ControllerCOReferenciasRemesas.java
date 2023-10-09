package es.gossan.be.app.co.cobros.controllers;

import java.util.List;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.app.co.cobros.business.IReferenciasRemesaCOBusiness;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.co.cobros.ReferenciasRemesaCODTO;

@RestController
@Scope("prototype")
@RequestMapping("/app/co/referencias-remesas")
public class ControllerCOReferenciasRemesas {

    private static Logger logger = Logger.getLogger(ControllerCOReferenciasRemesas.class);

    @Autowired
    private IReferenciasRemesaCOBusiness referenciasRemesaCOBusiness;

    @RequestMapping(path = "/search", method = RequestMethod.POST)
    public List<ReferenciasRemesaCODTO> search(@RequestBody ReferenciasRemesaCODTO dto) {
        try {
            return referenciasRemesaCOBusiness.find(dto);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @PostMapping(path = "/establecer-mandato")
    public void establecerMandato(@RequestBody ReferenciasRemesaCODTO dto) {
        try {
            referenciasRemesaCOBusiness.establecerMandato(dto);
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
