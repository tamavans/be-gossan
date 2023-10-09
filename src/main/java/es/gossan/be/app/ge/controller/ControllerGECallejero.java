package es.gossan.be.app.ge.controller;

import java.util.List;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.app.ge.direccion.business.ICallejeroCCBusiness;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.ge.direccion.CallejeroCCDTO;

@RestController
@Scope("prototype")
@RequestMapping("/app/ge/direccion/callejero")
public class ControllerGECallejero {

    private static Logger logger = Logger.getLogger(ControllerGECallejero.class);

    @Autowired
    private ICallejeroCCBusiness callejeroCCBusiness;

    @RequestMapping(path = "/", method = RequestMethod.GET)
    public List<CallejeroCCDTO> obtenerTodos() {

        List<CallejeroCCDTO> list = null;
        try {
            list = callejeroCCBusiness.findAll(null);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
        return list;
    }

    @RequestMapping(path = "/{id}", method = RequestMethod.GET)
    public CallejeroCCDTO obtenerPorID(@PathVariable String id) {
        try {
            return callejeroCCBusiness.findById(new CallejeroCCDTO(id));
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
    public List<CallejeroCCDTO> search(@RequestBody CallejeroCCDTO dto) {
        try {
            return callejeroCCBusiness.find(dto);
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
