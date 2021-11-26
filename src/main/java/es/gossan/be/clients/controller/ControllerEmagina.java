package es.gossan.be.clients.controller;

import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.apache.http.HttpStatus;
import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.app.bi.facturacion.business.IFacturaBIBusiness;
import es.gossan.be.app.cc.abonados.business.IAbonadoServicioCCBusiness;
import es.gossan.be.app.co.cobros.business.IRedSysBusiness;
import es.gossan.be.clients.emagina.business.IEmaginaFinesDeSemanaBusiness;
import es.gossan.be.clients.emagina.business.IEmaginaImpagadoBusiness;
import es.gossan.be.clients.emagina.business.IEmaginaProcessBusiness;
import es.gossan.be.clients.emagina.dto.ConfirmacionContratoDTO;
import es.gossan.be.clients.emagina.dto.RecepcionConfirmacionContrato;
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
import es.gossan.common.dto.app.cc.abonados.AbonadoServicioCCDTO;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.app.co.cobros.CarteraCODTO;
import es.gossan.common.dto.app.co.cobros.PayDTO;
import es.gossan.common.dto.app.co.cobros.RedSysResponseDTO;
import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.app.mk.comercial.ServiciosMKDTO;
import es.gossan.common.dto.clients.emagina.InfoContratacion;
import es.gossan.common.dto.mail.MailDTO;
import es.gossan.common.lang.FinalKeyPropertiesEnum;
import es.gossan.common.utils.Constantes;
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
    private IAbonadoServicioCCBusiness abonadoServicioCCBusiness;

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
        } catch (BusinessException | RuleException e) {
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
        }
    }

    @RequestMapping(path = "/tv-up/contratar-emagina-tv-nadal-21/{codCliente}", method = RequestMethod.POST)
    public void contratarEmaginaTvNadal21(@PathVariable Long codCliente) {
        try {
            emaginaProcessBusiness.contratarEmaginaTvNadal21(codCliente);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @RequestMapping(path = "/tv-up/control-emagina-tv-nadal-21/{meses}/{dias}", method = RequestMethod.POST, produces = "text/plain")
    public String controlEmaginaTvNadal21(@PathVariable Integer meses, @PathVariable Integer dias) {
        try {
            AbonadoServicioCCDTO abonadoServicioFind = new AbonadoServicioCCDTO();
            abonadoServicioFind.setServicio(new ServiciosMKDTO(Constantes.Services.Emagina.EMAGINA_TV_PREMIUM_PROMO));
            List<AbonadoServicioCCDTO> listAbonadoServicioEmaginaTvPremiumPromo = abonadoServicioCCBusiness.find(abonadoServicioFind);

            StringBuilder logs = new StringBuilder();

            for (AbonadoServicioCCDTO abonadoServicioEmaginaTvPremiumPromoLoop : listAbonadoServicioEmaginaTvPremiumPromo) {
                controlEmaginaTvNadal21AbonadoServicio(abonadoServicioEmaginaTvPremiumPromoLoop, meses, dias, logs);
            }

            return logs.toString();
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    private void controlEmaginaTvNadal21LogAddMessage(StringBuilder logs, String message) {
        SimpleDateFormat sdfLog = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss,SSS");
        logs.append(sdfLog.format(new Date()));
        logs.append(" - ");
        logs.append(message);
        logs.append(System.getProperty("line.separator"));
    }

    private void controlEmaginaTvNadal21AbonadoServicio(AbonadoServicioCCDTO abonadoServicio, int meses, int dias, StringBuilder logs) {
        try {
            Date now = UtilsEnum.instance.limpiarFecha(new Date());

            if (abonadoServicio.getFecHasta() == null) {
                controlEmaginaTvNadal21LogAddMessage(logs, "Inicio abonado " + abonadoServicio.getAbonado().getId());

                Calendar calendar = Calendar.getInstance();

                calendar.setTime(abonadoServicio.getFecDesde());
                calendar.add(Calendar.MONTH, meses);
                calendar.add(Calendar.DAY_OF_MONTH, dias);

                if (now.after(calendar.getTime())) {
                    emaginaProcessBusiness.controlEmaginaTvNadal21ChangeEmagineTvPremiumPromoToEmaginaTvFree(abonadoServicio.getAbonado().getId());
                    controlEmaginaTvNadal21LogAddMessage(logs, "Se realiza el cambio de servicio a EmaginaTvFree");
                    emaginaProcessBusiness.controlEmaginaTvNadal21EnviarCorreoFinalizacion(abonadoServicio.getAbonado().getId());
                    controlEmaginaTvNadal21LogAddMessage(logs, "Se notifica la finalización del servicio EmaginaTvPremium");
                } else {
                    calendar.add(Calendar.DAY_OF_MONTH, -7);

                    if (now.compareTo(calendar.getTime()) == 0) {
                        emaginaProcessBusiness.controlEmaginaTvNadal21EnviarCorreoProximaFinalizacion(abonadoServicio.getAbonado().getId());
                        controlEmaginaTvNadal21LogAddMessage(logs, "Se notifica la próxima finalización del servicio EmaginaTvPremium");
                    } else {
                        controlEmaginaTvNadal21LogAddMessage(logs,
                                "En promoción, fecha de inicio " + (new SimpleDateFormat("yyyy-MM-dd").format(abonadoServicio.getFecDesde())));
                    }
                }

                controlEmaginaTvNadal21LogAddMessage(logs, "Fin abonado " + abonadoServicio.getAbonado().getId());
                logs.append(System.getProperty("line.separator"));
            }
        } catch (Exception e) {
            logger.error(e);

            controlEmaginaTvNadal21LogAddMessage(logs, e.toString());
        }
    }
}
