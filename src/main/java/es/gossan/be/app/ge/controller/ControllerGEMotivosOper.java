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

import es.gossan.be.app.ge.data.business.IMotivosOperGEBusiness;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.ge.MotivosOperGEDTO;

@RestController
@Scope("prototype")
@RequestMapping("/app/ge/motivos-oper")
public class ControllerGEMotivosOper {

    private static Logger logger = Logger.getLogger(ControllerGEMotivosOper.class);

    @Autowired
    private IMotivosOperGEBusiness motivosOperGEBusiness;

    @RequestMapping(path = "/", method = RequestMethod.GET)
    public List<MotivosOperGEDTO> obtenerTodos() {

        List<MotivosOperGEDTO> list = null;
        try {
            list = motivosOperGEBusiness.findAll(null);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
        return list;
    }

    @RequestMapping(path = "/{id}", method = RequestMethod.GET)
    public MotivosOperGEDTO obtenerPorID(@PathVariable Long id) {
        try {
            return motivosOperGEBusiness.findById(new MotivosOperGEDTO(id));
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @RequestMapping(path = "/search", method = RequestMethod.POST)
    public List<MotivosOperGEDTO> search(@RequestBody MotivosOperGEDTO dto) {
        try {
            return motivosOperGEBusiness.find(dto);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }
}
