package es.gossan.be.push.controller;

import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.core.BasicController;
import es.gossan.common.utils.BEURI;
import es.gossan.it.vidsigner.client.model.DocumentInfoDTO;
import es.gossan.kernel.app.it.lleidaNet.business.IlleidaNetBusiness;
import es.gossan.kernel.app.it.lleidaNet.dto.NotificationDTO;
import es.gossan.kernel.app.it.vidsigner.business.IVIDsignerBusiness;
import es.gossan.kernel.core.utils.IUtilsMessages;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.PUSH.SIGN_CONTRACT)
public class ControllerPushSignContract {

    private static final Logger logger = LoggerFactory.getLogger(ControllerPushSignContract.class);

    @Autowired
    private IlleidaNetBusiness lleidaNetBusiness;
    @Autowired
    private IVIDsignerBusiness vIDsignerBusiness;
    @Autowired
    private IUtilsMessages utilsMessages;

    @PostMapping(value = "/lleida-net", consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE)
    public void recepcionRs(@RequestParam Map<String, String> param) {
        try {
            NotificationDTO notification = null;

            notification = new NotificationDTO();
            notification.setContractId(param.get("contract_id"));
            notification.setSignatureId(param.get("signature_id"));
            notification.setStatus(param.get("status"));

            logger.info("contractId: {}", notification.getContractId());
            logger.info("signatureId: {}", notification.getSignatureId());
            logger.info("status: {}", notification.getStatus());

            lleidaNetBusiness.notification(notification);
        } catch (Exception e) {
            BasicController.managerException(e, logger, utilsMessages);

            throw new IllegalStateException();
        }
    }

    @PostMapping(path = "/vid-signer/docstatus/{docGUI}")
    public void vIDsignerNotification(@RequestBody DocumentInfoDTO documentInfo, @PathVariable(name = "docGUI") String docGUI) {
        try {

            logger.info("docGUI: {}", docGUI);
            logger.info("documentInfo: {}", documentInfo);

            vIDsignerBusiness.notification(documentInfo, docGUI);
        } catch (Exception e) {
            BasicController.managerException(e, logger, utilsMessages);

            throw new IllegalStateException();
        }
    }
}
