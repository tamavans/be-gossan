package es.gossan.be.app.ra.controller;

import java.util.List;

import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.kernel.app.ra.llamadas.business.IBolsasMinutosRABusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.ra.llamadas.BolsasMinutosRADTO;
import es.gossan.common.utils.BEURI;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.RA.CONTROLLER_RA_BOLSASMINUTOS)
public class ControllerRABolsasMinutos {

    private static Logger logger = LoggerFactory.getLogger(ControllerRABolsasMinutos.class);

    @Autowired
    private IBolsasMinutosRABusiness bolsasMinutosRABusiness;

    @PostMapping(path = "/search")
    public List<BolsasMinutosRADTO> search(@RequestBody BolsasMinutosRADTO dto) {
        try {
            return bolsasMinutosRABusiness.find(dto);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }

    @DeleteMapping(path = "/cliente/{id}")
    public void deleteCliente(@PathVariable Long id) {
        try {
            BolsasMinutosRADTO dto = new BolsasMinutosRADTO();
            dto.setCodCliente(id);
            bolsasMinutosRABusiness.delete(dto);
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
