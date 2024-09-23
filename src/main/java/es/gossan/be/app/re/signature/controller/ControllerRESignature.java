package es.gossan.be.app.re.signature.controller;

import java.util.List;

import org.slf4j.Logger; import org.slf4j.LoggerFactory;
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
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.it.lleidaNet.ConfigDTO;
import es.gossan.common.dto.core.ItemDTO;
import es.gossan.common.dto.core.StreamDTO;
import es.gossan.common.utils.BEURI;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.RE.CONTROLLER_RE_SIGNATURE)
public class ControllerRESignature {

    private static final Logger logger = LoggerFactory.getLogger(ControllerRESignature.class);

    @Autowired
    private LleidaNetBusiness lleidaNetBusiness;

    @Autowired
    private VIDsignerBusiness vIDsignerBusiness;

    public ControllerRESignature() {
        // No hacemos nada
    }

    @GetMapping(path = "/lleida-net/config")
    public List<ConfigDTO> lleidaNetGetConfigList() {
        try {
            return lleidaNetBusiness.getConfigList();
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @PostMapping(path = "/lleida-net/signature/{plantilla}/{cliente}")
    public void lleidaNetSign(@RequestBody StreamDTO streamContrato, @PathVariable(name = "plantilla") Integer configId,
            @PathVariable(name = "cliente") Long codCliente) {
        try {
            lleidaNetBusiness.sign(configId, streamContrato, codCliente, null);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @PostMapping(path = "/lleida-net/signature/{plantilla}/{cliente}/{abonado}")
    public void lleidaNetSign(@RequestBody StreamDTO streamContrato, @PathVariable(name = "plantilla") Integer configId,
            @PathVariable(name = "cliente") Long codCliente, @PathVariable(name = "abonado") Long codAbonado) {
        try {
            lleidaNetBusiness.sign(configId, streamContrato, codCliente, codAbonado);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @PostMapping(path = "/lleida-net/notificacion")
    public void lleidaNetNotification(@RequestBody NotificationDTO dto) {
        try {
            lleidaNetBusiness.notification(dto);
        } catch (RuleException e) {
            throw new UnprocessableEntity(e.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @GetMapping(path = "/vid-signer/is-active")
    public boolean vIDsignerActive() {
        return vIDsignerBusiness.isActivo();
    }

    @GetMapping(path = "/vid-signer/devices")
    public List<ItemDTO<String>> vIDsignerGetDevicesList() {
        try {
            return vIDsignerBusiness.getDevicesList();
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @PostMapping(path = "/vid-signer/signature/email-and-sms/{cliente}")
    public void vIDsignerEmailAndAmsSign(@RequestBody StreamDTO streamContrato, @PathVariable(name = "cliente") Long codCliente) {
        try {
            vIDsignerBusiness.emailAndAmsSign(streamContrato, codCliente);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @PostMapping(path = "/vid-signer/signature/email-and-sms/{cliente}/{abonado}")
    public void vIDsignerEmailAndSmsSign(@RequestBody StreamDTO streamContrato, @PathVariable(name = "cliente") Long codCliente,
            @PathVariable(name = "abonado") Long codAbonado) {
        try {
            vIDsignerBusiness.emailAndAmsSign(streamContrato, codCliente, codAbonado);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @PostMapping(path = "/vid-signer/signature/bio/{device-name}/{cliente}")
    public void vIDsignerBioSign(@RequestBody StreamDTO streamContrato, @PathVariable(name = "device-name") String deviceName,
            @PathVariable(name = "cliente") Long codCliente) {
        try {
            vIDsignerBusiness.bioSign(streamContrato, deviceName, codCliente);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @PostMapping(path = "/vid-signer/signature/bio/{device-name}/{cliente}/{abonado}")
    public void vIDsignerBioSign(@RequestBody StreamDTO streamContrato, @PathVariable(name = "device-name") String deviceName,
            @PathVariable(name = "cliente") Long codCliente, @PathVariable(name = "abonado") Long codAbonado) {
        try {
            vIDsignerBusiness.bioSign(streamContrato, deviceName, codCliente, codAbonado);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }
}
