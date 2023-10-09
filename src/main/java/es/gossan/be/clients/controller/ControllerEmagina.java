package es.gossan.be.clients.controller;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.apache.http.HttpStatus;
import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.app.bi.facturacion.business.IFacturaBIBusiness;
import es.gossan.be.app.co.cobros.business.IRedSysBusiness;
import es.gossan.be.clients.emagina.business.IEmaginaFinesDeSemanaBusiness;
import es.gossan.be.clients.emagina.business.IEmaginaImpagadoBusiness;
import es.gossan.be.clients.emagina.business.IEmaginaMigracionGDBusiness;
import es.gossan.be.clients.emagina.business.IEmaginaNadal21Business;
import es.gossan.be.clients.emagina.business.IEmaginaProcessBusiness;
import es.gossan.be.clients.emagina.dto.ConfirmacionContratoDTO;
import es.gossan.be.clients.emagina.dto.RecepcionConfirmacionContrato;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessErrorCode;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.ConflictRequestException;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.be.it.sage.ISageBusiness;
import es.gossan.be.system.communication.mail.business.ClienteMailBusiness;
import es.gossan.be.system.communication.mail.business.IClienteMailBusiness;
import es.gossan.be.system.param.business.IParamGSBusiness;
import es.gossan.common.dto.app.bi.facturacion.FacturaBIDTO;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.app.co.cobros.CarteraCODTO;
import es.gossan.common.dto.app.co.cobros.PayDTO;
import es.gossan.common.dto.app.co.cobros.RedSysResponseDTO;
import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.clients.emagina.InfoContratacion;
import es.gossan.common.dto.mail.MailDTO;
import es.gossan.common.lang.FinalKeyPropertiesEnum;
import es.gossan.common.utils.IUtilsMessages;
import es.gossan.common.utils.UtilsEnum;
import springfox.documentation.annotations.ApiIgnore;

@ApiIgnore
@RestController
@Scope("prototype")
@RequestMapping("/app/clients/emagina")
public class ControllerEmagina {

    private static final Logger logger = Logger.getLogger(ControllerEmagina.class);

    @Autowired
    private ISageBusiness sageBusiness;
    @Autowired
    private IRedSysBusiness redSysBusiness;
    @Autowired
    private IEmaginaProcessBusiness emaginaProcessBusiness;
    @Autowired
    private IEmaginaImpagadoBusiness emaginaImpagadoBusiness;
    @Autowired
    private IEmaginaFinesDeSemanaBusiness emaginaFinesDeSemanaBusiness;
    @Autowired
    private IFacturaBIBusiness facturaBIBusiness;
    @Autowired
    private IClienteMailBusiness clienteMailBusiness;
    @Autowired
    private IUtilsMessages utilsMessages;
    @Autowired
    private IParamGSBusiness paramGSBusiness;
    @Autowired
    private IEmaginaNadal21Business emaginaNadal21Business;
    @Autowired
    private IEmaginaMigracionGDBusiness emaginaMigracionGDBusiness;

    @RequestMapping(path = "/confirmacion-contrato", method = RequestMethod.POST)
    public ConfirmacionContratoDTO procesoInstalacion(@RequestBody RecepcionConfirmacionContrato dto) {
        ConfirmacionContratoDTO response = new ConfirmacionContratoDTO();
        Long idDocumento = null;

        boolean datosValidos = true;

        if (StringUtils.isBlank(dto.getId_operacion())) {
            response.setCode(HttpStatus.SC_BAD_REQUEST);
            response.setStatus("id_operacion no informado");
            datosValidos = false;
        } else {
            try {
                idDocumento = Long.parseLong(dto.getId_operacion().trim());
            } catch (NumberFormatException nfe) {
                response.setCode(HttpStatus.SC_UNPROCESSABLE_ENTITY);
                response.setStatus("id_operacion debe ser un campo numérico");
                datosValidos = false;
            }
            if (StringUtils.isBlank(dto.getEstado())) {
                response.setCode(HttpStatus.SC_BAD_REQUEST);
                response.setStatus("estado no informado");
                datosValidos = false;
            } else {
                if (StringUtils.isBlank(dto.getCertificado())) {
                    response.setCode(HttpStatus.SC_BAD_REQUEST);
                    response.setStatus("certificado no informado");
                    datosValidos = false;
                }
            }
        }

        if (datosValidos) {
            try {
                dto.setIdDocumento(idDocumento);
                emaginaProcessBusiness.confirmarContrato(dto);
                response.setCode(HttpStatus.SC_OK);
            } catch (RuleException re) {
                throw new UnprocessableEntity(re.getMessage());
            } catch (BusinessException ex) {
                logger.error(ex.getMessage(), ex);
                throw new InternalErrorException();
            } catch (ApiException ae) {
                throw new UnprocessableEntity(ae.getMessage(), ae);
            }
        }

        return response;
    }

    @RequestMapping(path = "/tv-up/instalacion/{codCliente}", method = RequestMethod.POST)
    public void instalacionTVUP(@PathVariable Long codCliente) {
        try {
            emaginaProcessBusiness.instalacionTVUP(codCliente);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @RequestMapping(path = "/gen-pay-sign/{factura}", method = RequestMethod.GET)
    public PayDTO genPayWithSign(@PathVariable Long factura) {
        try {
            FacturaBIDTO f = facturaBIBusiness.findHeader(new FacturaBIDTO(factura));
            if (f != null && f.getId() != null) {

                int status = sageBusiness.getStatusFactures(f.getNumFactura());
                if (status >= 0) {
                    if (status != 7 && status != 10) {
                        return redSysBusiness.genPayWithSign(f);
                    } else {
                        // no se puede generar el apgo de una factura pagada.
                        throw new ConflictRequestException();
                    }
                } else {
                    throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_REDSYS_PAGO_NO_AUTORIZADO));
                }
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

    @RequestMapping(path = "/process-pay-sign", method = RequestMethod.POST)
    public void processPaySign(@RequestBody RedSysResponseDTO dto) {
        String factura = "";
        try {
            CarteraCODTO cartera = redSysBusiness.processPaySign(dto);

            if (cartera != null && cartera.getFactura() != null && StringUtils.isNotBlank(cartera.getFactura().getNumFactura())) {
                factura = cartera.getFactura().getNumFactura();
                sageBusiness.pagarFactura(factura);
            }
        } catch (BusinessException | RuleException | ApiException e) {
            logger.error("PARAMS: " + String.valueOf(dto.getParams()) + " SIGN: " + String.valueOf(dto.getSignature()));
            logger.error(e.getMessage(), e);

            try {
                MailDTO mdto = new MailDTO();

                mdto.setMails(
                        Arrays.asList(UtilsEnum.instance.tokenizer(paramGSBusiness.obtenerValor(FinalParamGSEnum.EMAGINA_MAIL_ERROR_PAGO_FACTURA))));
                mdto.setSubject("Error Pago Factura: " + factura);
                mdto.setTemplate(ClienteMailBusiness.TEMPLATE_MAIL_EMPTY);

                Map<String, Object> params = new HashMap<>();
                StringBuilder message = new StringBuilder("Factura: <br /> ").append(factura).append(" ");
                if (StringUtils.equalsIgnoreCase(e.getMessage(), BusinessErrorCode.ERROR_SAGE.getCode())) {
                    message.append("Problema al pagar la factura en Sage");
                } else {
                    message.append(e.getMessage());
                }
                params.put("body", message.toString());

                clienteMailBusiness.sendMail(mdto, params);
            } catch (Exception ex) {
                logger.error(ex.getMessage(), ex);
            }
            throw new InternalErrorException();
        }
    }

    @RequestMapping(path = "/impagados/gestion", method = RequestMethod.POST)
    public void gestionarImpagados() {
        try {
            emaginaImpagadoBusiness.gestionarImpagados();
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @RequestMapping(path = "/impagados/gestion-no-alarmado", method = RequestMethod.POST)
    public void gestionarImpagadosNoSage() {
        try {
            emaginaImpagadoBusiness.gestionarImpagadosNoSage();
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }

    @RequestMapping(path = "/fin-de-semana/contratacion-diaria", method = RequestMethod.POST)
    public void actualizarContratacionDiaria() {
        try {
            emaginaFinesDeSemanaBusiness.actualizarContratacionDiaria();
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @RequestMapping(path = "/fin-de-semana/contratacion-servicio-diario", method = RequestMethod.POST)
    public void contratacionServicioDiario(@RequestBody InfoContratacion info) {
        try {
            emaginaFinesDeSemanaBusiness.contratacionServicioDiario(info);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @RequestMapping(path = "/fin-de-semana/anular-contratacion-servicio-diario", method = RequestMethod.POST)
    public void anularDiasContratados(@RequestBody InfoContratacion info) {
        try {
            emaginaFinesDeSemanaBusiness.anularDiasContratados(info);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @RequestMapping(path = "/fin-de-semana/informacion-paquete/{codCliente}", method = RequestMethod.GET)
    public List<InfoContratacion> recuperarInformacionPaquete(@PathVariable Long codCliente) {
        try {
            return emaginaFinesDeSemanaBusiness.recuperarInformacionPaquete(new ClienteCCDTO(codCliente));
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @RequestMapping(path = "/tv-up/contratar-emagina-tv-nadal-21/{codCliente}", method = RequestMethod.POST)
    public void contratarEmaginaTvNadal21(@PathVariable Long codCliente) {
        try {
            emaginaNadal21Business.contratarEmaginaTvNadal21(codCliente);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @RequestMapping(path = "/tv-up/control-emagina-tv-nadal-21/{meses}/{dias}", method = RequestMethod.POST, produces = "text/plain")
    public String controlEmaginaTvNadal21(@PathVariable Integer meses, @PathVariable Integer dias) {
        try {
            return emaginaNadal21Business.controlEmaginaTvNadal21(meses, dias);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @PostMapping(path = "/gestion-documental/migracion")
    public void controlMigracionGestionDocumental() {
        try {
            emaginaMigracionGDBusiness.controlMigracionGestionDocumental(null);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @PostMapping(path = "/gestion-documental/migracion/{codCliente}")
    public void controlMigracionGestionDocumental(@PathVariable Long codCliente) {
        try {
            emaginaMigracionGDBusiness.controlMigracionGestionDocumental(codCliente);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }
}
