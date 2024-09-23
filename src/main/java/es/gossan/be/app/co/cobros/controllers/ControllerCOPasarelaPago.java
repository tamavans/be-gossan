package es.gossan.be.app.co.cobros.controllers;

import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.app.bi.facturacion.business.IFacturaBIBusiness;
import es.gossan.be.app.cc.clientes.business.IClienteCCBusiness;
import es.gossan.be.app.co.cobros.business.ICarteraCOBusiness;
import es.gossan.be.app.co.cobros.business.IRedSysBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.kernel.system.param.business.IParamGSBusiness;
import es.gossan.common.dto.app.bi.facturacion.FacturaBIDTO;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.app.co.cobros.CarteraCODTO;
import es.gossan.common.dto.app.co.cobros.PayDTO;
import es.gossan.common.dto.app.co.cobros.RedSysResponseDTO;
import es.gossan.common.dto.app.ge.query.ActionGERequestBodyDTO;
import es.gossan.common.dto.app.ge.query.ActionGEResponseDTO;
import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.app.gs.param.ParamGSDTO;
import es.gossan.common.lang.FinalKeyPropertiesEnum;
import es.gossan.common.utils.BEURI;
import es.gossan.common.utils.IUtilsMessages;
import es.gossan.common.utils.UtilsEnum;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.CO.CONTROLLER_CO_PASARELA_PAGO)
public class ControllerCOPasarelaPago {

    private static Logger logger = LoggerFactory.getLogger(ControllerCOPasarelaPago.class);

    @Autowired
    private IRedSysBusiness redSysBusiness;
    @Autowired
    private IFacturaBIBusiness facturaBIBusiness;
    @Autowired
    private IUtilsMessages utilsMessages;
    @Autowired
    private ICarteraCOBusiness carteraCOBusiness;
    @Autowired
    private IParamGSBusiness paramGSBusiness;
    @Autowired
    private IClienteCCBusiness clienteCCBusiness;

    @GetMapping(path = "/gen-pay-sign/{factura}")
    public PayDTO genPayWithSign(@PathVariable Long factura) {
        try {
            FacturaBIDTO f = facturaBIBusiness.findHeader(new FacturaBIDTO(factura));
            if (f != null && f.getId() != null) {
                return redSysBusiness.genPayWithSign(f);
            } else {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_RECURSO_NO_ENCONTRADO));
            }
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }

    @GetMapping(path = "/gen-pay-sign-bizum/{factura}")
    public PayDTO genPayWithSignBizum(@PathVariable Long factura) {
        try {
            FacturaBIDTO f = facturaBIBusiness.findHeader(new FacturaBIDTO(factura));
            if (f != null && f.getId() != null) {
                return redSysBusiness.genPayWithSign(f, true);
            } else {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_RECURSO_NO_ENCONTRADO));
            }
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }

    @PostMapping(path = "/send-pay-email-sms/{cartera}")
    public void sendPayEmailSms(@PathVariable Long cartera) {
        try {
            CarteraCODTO c = carteraCOBusiness.findById(new CarteraCODTO(cartera));
            if (c != null && c.getId() != null) {
                redSysBusiness.sendPayEmailSms(c);
            } else {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_RECURSO_NO_ENCONTRADO));
            }
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }

    @PostMapping(path = "/send-charge/{cartera}")
    public void sendCharge(@PathVariable Long cartera) {
        try {
            CarteraCODTO c = carteraCOBusiness.findById(new CarteraCODTO(cartera));
            if (c != null && c.getId() != null) {
                redSysBusiness.sendCharge(c);
            } else {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_RECURSO_NO_ENCONTRADO));
            }
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }

    @PutMapping(path = "/send-massive-pay-email-sms")
    public ActionGEResponseDTO sendMassivePayEmailSms(@RequestBody ActionGERequestBodyDTO requestBody) {
        ActionGEResponseDTO response = new ActionGEResponseDTO();

        try {
            // TO-DO Llevarse esta lógica al business en algún momento
            Long delay = null;
            ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.RED_SYS_PAYGOLD_MASSIVE_DELAY);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                try {
                    delay = Long.parseLong(param.getValor());
                } catch (Exception ex) {
                    logger.error("Parámetro RED_SYS_PAYGOLD_MASSIVE_DELAY mal configurado, no se usará", ex);
                    delay = null;
                }
            }

            for (Map<String, String> row : requestBody.getData()) {
                CarteraCODTO c = carteraCOBusiness.findById(new CarteraCODTO(Long.parseLong(row.get("CARTERA"))));
                if (c != null && c.getId() != null) {
                    redSysBusiness.sendPayEmailSms(c);
                    response.addMessage(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_SUCCESS) + ": " + row.get("CARTERA"));
                    if (delay != null)
                        UtilsEnum.instance.sleep(delay);
                } else {
                    throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_RECURSO_NO_ENCONTRADO));
                }
            }
        } catch (Exception e) {
            response.setError(Boolean.TRUE);
            response.addMessage(e.getMessage());
            logger.error(e.getMessage(), e);
        }

        return response;
    }

    @PostMapping(path = "/process-pay-sign")
    public void processPaySign(@RequestBody RedSysResponseDTO dto) {
        try {
            redSysBusiness.processPaySign(dto);
        } catch (RuleException re) {
            logger.error(re.getMessage(), re);
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            logger.error(ae.getMessage(), ae);
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }

    @GetMapping(path = "/gen-create-reference-sign/{cliente}")
    public PayDTO genCreateReferenceWithSign(@PathVariable Long cliente) {
        try {
            ClienteCCDTO c = clienteCCBusiness.findById(new ClienteCCDTO(cliente));
            if (c != null && c.getId() != null) {
                return redSysBusiness.genCreateReferenceWithSign(c);
            } else {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_RECURSO_NO_ENCONTRADO));
            }
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }

    @DeleteMapping(path = "/delete-reference/{cliente}")
    public void deleteReference(@PathVariable Long cliente) {
        try {
            ClienteCCDTO c = clienteCCBusiness.findById(new ClienteCCDTO(cliente));
            if (c != null && c.getId() != null) {
                redSysBusiness.deleteReference(c);
            } else {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_RECURSO_NO_ENCONTRADO));
            }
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
