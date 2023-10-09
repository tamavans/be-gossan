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

import es.gossan.be.app.pr.business.ICalixPRBusiness;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.pr.CalixPRDTO;

@RestController
@Scope("prototype")
@RequestMapping("/app/pr/calix")
public class ControllerPRCalix {

    private static Logger logger = Logger.getLogger(ControllerPRCalix.class);

    @Autowired
    private ICalixPRBusiness calixPRBusiness;

    @RequestMapping(path = "/{id}", method = RequestMethod.GET)
    public CalixPRDTO obtenerPorID(@PathVariable Long id) {
        try {
            return calixPRBusiness.findById(new CalixPRDTO(id));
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
    public List<CalixPRDTO> search(@RequestBody CalixPRDTO dto) {
        try {
            return calixPRBusiness.find(dto);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @RequestMapping(path = "/search/localidad/{localidad}", method = RequestMethod.GET)
    public List<CalixPRDTO> obtenerTodos(@PathVariable Long localidad) {

        List<CalixPRDTO> list = null;
        try {
            list = calixPRBusiness.findByLocalidad(localidad);
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        }
        return list;
    }
}
