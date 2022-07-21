package es.gossan.be.app.re.signature.controller;

import java.util.List;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.app.it.lleidaNet.business.LleidaNetBusiness;
import es.gossan.be.app.it.lleidaNet.dto.NotificationDTO;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.it.lleidaNet.ConfigDTO;
import es.gossan.common.dto.core.StreamDTO;
import es.gossan.common.utils.BEURI;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.RE.CONTROLLER_RE_SIGNATURE)
public class ControllerRESignature {

    private static final Logger logger = Logger.getLogger(ControllerRESignature.class);

    @Autowired
    private LleidaNetBusiness lleidaNetBusiness;

    public ControllerRESignature() {
    }

    @RequestMapping(path = "/lleida-net/config", method = RequestMethod.GET)
    public List<ConfigDTO> lleidaNetGetConfigList() {
        try {
            return lleidaNetBusiness.getConfigList();
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @RequestMapping(path = "/lleida-net/signature/{plantilla}/{cliente}", method = RequestMethod.POST)
    public void lleidaNetSign(@RequestBody StreamDTO streamContrato, @PathVariable(name = "plantilla") Integer configId,
            @PathVariable(name = "cliente") Long codCliente) {
        try {
            lleidaNetBusiness.sign(configId, streamContrato, codCliente, null);
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @RequestMapping(path = "/lleida-net/signature/{plantilla}/{cliente}/{abonado}", method = RequestMethod.POST)
    public void lleidaNetSign(@RequestBody StreamDTO streamContrato, @PathVariable(name = "plantilla") Integer configId,
            @PathVariable(name = "cliente") Long codCliente, @PathVariable(name = "abonado") Long codAbonado) {
        try {
            lleidaNetBusiness.sign(configId, streamContrato, codCliente, codAbonado);
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @RequestMapping(path = "/lleida-net/notificacion", method = RequestMethod.POST)
    public void lleidaNetNotification(@RequestBody NotificationDTO dto) {
        try {
            lleidaNetBusiness.notification(dto);
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (RuleException e) {
            throw new UnprocessableEntity(e.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }
}
