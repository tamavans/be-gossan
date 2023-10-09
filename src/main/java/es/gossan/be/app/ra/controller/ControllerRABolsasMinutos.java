package es.gossan.be.app.ra.controller;

import java.util.List;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.app.ra.llamadas.business.IBolsasMinutosRABusiness;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.ra.llamadas.BolsasMinutosRADTO;

@RestController
@Scope("prototype")
@RequestMapping("/app/ra/bolsas-minutos")
public class ControllerRABolsasMinutos {

    private static Logger logger = Logger.getLogger(ControllerRABolsasMinutos.class);

    @Autowired
    private IBolsasMinutosRABusiness bolsasMinutosRABusiness;

    @RequestMapping(path = "/search", method = RequestMethod.POST)
    public List<BolsasMinutosRADTO> search(@RequestBody BolsasMinutosRADTO dto) {
        try {
            return bolsasMinutosRABusiness.find(dto);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @RequestMapping(path = "/cliente/{id}", method = RequestMethod.DELETE)
    public void deleteCliente(@PathVariable Long id) {
        try {
            BolsasMinutosRADTO dto = new BolsasMinutosRADTO();
            dto.setCodCliente(id);
            bolsasMinutosRABusiness.delete(dto);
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
