package es.gossan.be.app.co.cobros.controllers;

import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.app.bi.facturacion.business.IFacturaBIBusiness;
import es.gossan.be.app.cc.clientes.business.IClienteCCBusiness;
import es.gossan.be.app.co.cobros.business.ICarteraCOBusiness;
import es.gossan.be.app.co.cobros.business.IRedSysBusiness;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.be.system.param.business.IParamGSBusiness;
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
import es.gossan.common.utils.IUtilsMessages;

@RestController
@Scope("prototype")
@RequestMapping("/app/co/pasarela-pago")
public class ControllerCOPasarelaPago {

    private static Logger logger = Logger.getLogger(ControllerCOPasarelaPago.class);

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

    @RequestMapping(path = "/gen-pay-sign/{factura}", method = RequestMethod.GET)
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
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @RequestMapping(path = "/gen-pay-sign-bizum/{factura}", method = RequestMethod.GET)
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
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @RequestMapping(path = "/send-pay-email-sms/{cartera}", method = RequestMethod.POST)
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
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @RequestMapping(path = "/send-charge/{cartera}", method = RequestMethod.POST)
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
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @RequestMapping(path = "/send-massive-pay-email-sms", method = RequestMethod.PUT)
    public ActionGEResponseDTO sendMassivePayEmailSms(@RequestBody ActionGERequestBodyDTO requestBody) {
        ActionGEResponseDTO response = new ActionGEResponseDTO();

        try {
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
                        Thread.sleep(delay);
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

    @RequestMapping(path = "/process-pay-sign", method = RequestMethod.POST)
    public void processPaySign(@RequestBody RedSysResponseDTO dto) {
        try {
            redSysBusiness.processPaySign(dto);
        } catch (RuleException re) {
            logger.error(re.getMessage(), re);
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            logger.error(ae.getMessage(), ae);
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            throw e;
        }
    }

    @RequestMapping(path = "/gen-create-reference-sign/{cliente}", method = RequestMethod.GET)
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
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @RequestMapping(path = "/delete-reference/{cliente}", method = RequestMethod.DELETE)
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
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }
}
