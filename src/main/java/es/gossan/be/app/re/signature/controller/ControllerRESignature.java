package es.gossan.be.app.re.signature.controller;

import java.util.List;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.app.it.lleidaNet.business.LleidaNetBusiness;
import es.gossan.be.app.it.lleidaNet.dto.NotificationDTO;
import es.gossan.be.app.it.vidsigne.business.VIDsignerBusiness;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.it.lleidaNet.ConfigDTO;
import es.gossan.common.dto.core.ItemDTO;
import es.gossan.common.dto.core.StreamDTO;
import es.gossan.common.utils.BEURI;
import es.gossan.it.vidsigner.client.model.DocumentInfoDTO;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.RE.CONTROLLER_RE_SIGNATURE)
public class ControllerRESignature {

    private static final Logger logger = Logger.getLogger(ControllerRESignature.class);

    @Autowired
    private LleidaNetBusiness lleidaNetBusiness;

    @Autowired
    private VIDsignerBusiness vIDsignerBusiness;

    public ControllerRESignature() {
    }

    @GetMapping(path = "/lleida-net/config")
    public List<ConfigDTO> lleidaNetGetConfigList() {
        try {
            return lleidaNetBusiness.getConfigList();
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @PostMapping(path = "/lleida-net/signature/{plantilla}/{cliente}")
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

    @PostMapping(path = "/lleida-net/signature/{plantilla}/{cliente}/{abonado}")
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

    @PostMapping(path = "/lleida-net/notificacion")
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

    @GetMapping(path = "/vid-signer/devices")
    public List<ItemDTO<String>> vIDsignerGetDevicesList() {
        try {
            return vIDsignerBusiness.getDevicesList();
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @PostMapping(path = "/vid-signer/email-and-sms/signature/{cliente}")
    public void vIDsignerEmailAndAmsSign(@RequestBody StreamDTO streamContrato, @PathVariable(name = "cliente") Long codCliente) {
        try {
            vIDsignerBusiness.emailAndAmsSign(streamContrato, codCliente);
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @PostMapping(path = "/vid-signer/email-and-sms/signature/{cliente}/{abonado}")
    public void vIDsignerEmailAndSmsSign(@RequestBody StreamDTO streamContrato, @PathVariable(name = "cliente") Long codCliente,
            @PathVariable(name = "abonado") Long codAbonado) {
        try {
            vIDsignerBusiness.emailAndAmsSign(streamContrato, codCliente, codAbonado);
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @PostMapping(path = "/vid-signer/bio/signature/{device}/{cliente}")
    public void vIDsignerBioSign(@RequestBody StreamDTO streamContrato, @PathVariable(name = "device") String device,
            @PathVariable(name = "cliente") Long codCliente) {
        try {
            vIDsignerBusiness.bioSign(streamContrato, codCliente);
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @PostMapping(path = "/vid-signer/bio/signature/{device}/{cliente}/{abonado}")
    public void vIDsignerBioSign(@RequestBody StreamDTO streamContrato, @PathVariable(name = "device") String device,
            @PathVariable(name = "cliente") Long codCliente, @PathVariable(name = "abonado") Long codAbonado) {
        try {
            vIDsignerBusiness.bioSign(streamContrato, codCliente, codAbonado);
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @PostMapping(path = "/vid-signer/notificacion/docstatus/{docGUI}")
    public void vIDsignerNotification(@RequestBody DocumentInfoDTO documentInfo, @PathVariable(name = "docGUI") String docGUI) {
        try {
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
