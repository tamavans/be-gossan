package es.gossan.be.push.controller;

import java.util.Map;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.app.it.lleidaNet.business.LleidaNetBusiness;
import es.gossan.be.app.it.lleidaNet.dto.NotificationDTO;
import es.gossan.be.app.it.vidsigne.business.VIDsignerBusiness;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.utils.BEURI;
import es.gossan.it.vidsigner.client.model.DocumentInfoDTO;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.PUSH.SIGN_CONTRACT)
public class ControllerPushSignContract {

    private static final Logger logger = Logger.getLogger(ControllerPushSignContract.class);

    @Autowired
    private LleidaNetBusiness lleidaNetBusiness;
    @Autowired
    private VIDsignerBusiness vIDsignerBusiness;

    @RequestMapping(value = "/lleida-net", method = RequestMethod.POST, consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE)
    public void RecepcionRs(@RequestParam Map<String, String> param) {
        try {
            NotificationDTO notification = null;

            notification = new NotificationDTO();
            notification.setContractId(param.get("contract_id"));
            notification.setSignatureId(param.get("signature_id"));
            notification.setStatus(param.get("status"));

            logger.info("contractId: " + notification.getContractId());
            logger.info("signatureId: " + notification.getSignatureId());
            logger.info("status: " + notification.getStatus());

            lleidaNetBusiness.notification(notification);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @PostMapping(path = "/vid-signer/docstatus/{docGUI}")
    public void vIDsignerNotification(@RequestBody DocumentInfoDTO documentInfo, @PathVariable(name = "docGUI") String docGUI) {
        try {

            logger.info("docGUI: " + docGUI);
            logger.info("documentInfo: " + documentInfo.toString());

            vIDsignerBusiness.notification(documentInfo, docGUI);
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
