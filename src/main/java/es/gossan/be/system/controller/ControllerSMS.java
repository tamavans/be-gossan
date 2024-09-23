package es.gossan.be.system.controller;

import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.be.system.communication.sms.business.ISMSFacade;
import es.gossan.common.dto.app.cc.sms.SMSDTO;
import es.gossan.common.utils.BEURI;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.SYSTEM.CONTROLLER_SMS)
public class ControllerSMS {

    private static final Logger logger = LoggerFactory.getLogger(ControllerSMS.class);

    @Autowired
    private ISMSFacade smsFacade;

    @PostMapping(path = "/enviar")
    public void enviar(@RequestBody SMSDTO smsdto) {
        try {
            smsFacade.enviar(smsdto);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    /**
     * consulta el credito
     * 
     * @param smsdto
     * @return
     * @throws BusinessException
     */
    @GetMapping(path = "/consultar")
    public SMSDTO consulta() {
        try {
            return smsFacade.consulta();
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }
}
