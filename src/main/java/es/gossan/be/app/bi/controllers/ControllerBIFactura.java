package es.gossan.be.app.bi.controllers;

import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.fge.jsonpatch.mergepatch.JsonMergePatch;

import es.gossan.be.clients.parlem.business.IParlemPagosBusiness;
import es.gossan.be.core.SystemConfig;
import es.gossan.be.core.exceptions.http.ServiceUnavailableException;
import es.gossan.be.core.v2.BasicController;
import es.gossan.common.dto.app.bi.facturacion.ClientesBIDTO;
import es.gossan.common.dto.app.bi.facturacion.FacturaBICriterialDTO;
import es.gossan.common.dto.app.bi.facturacion.FacturaBIDTO;
import es.gossan.common.dto.app.bi.facturacion.FacturaEnvioDTO;
import es.gossan.common.dto.app.bi.facturacion.FacturaInmediataBIDTO;
import es.gossan.common.dto.app.bi.facturacion.TipoDocumentoEnum;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.app.co.cobros.CodigoProcesoPagoEnum;
import es.gossan.common.enumerados.facturas.impresion.OrigenPeticionEnum;
import es.gossan.common.utils.BEURI;
import es.gossan.common.utils.Constantes;
import es.gossan.common.utils.conn.ClientList;
import es.gossan.common.utils.security.GosPermisosEnum;
import es.gossan.kernel.app.bi.facturacion.business.IClientesBIBusiness;
import es.gossan.kernel.app.bi.facturacion.business.IFacturaBIBusiness;
import es.gossan.kernel.app.cc.clientes.business.IClienteCCBusiness;
import es.gossan.kernel.app.cc.log.business.ILogCCBusiness;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.core.mail.business.IFacturaMailBusiness;
import es.gossan.kernel.core.utils.IUtilsMessages;
import es.gossan.kernel.lang.FinalKeyPropertiesEnum;
import es.gossan.kernel.security.GosSecurity;
import springfox.documentation.annotations.ApiIgnore;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.BI.CONTROLLER_BI_FACTURA)
public class ControllerBIFactura extends BasicController<FacturaBIDTO, FacturaBICriterialDTO, IFacturaBIBusiness> {

    private static Logger logger = LoggerFactory.getLogger(ControllerBIFactura.class);

    private final GosSecurity gosSecurity;
    private final IClienteCCBusiness clienteCCBusiness;
    private final IClientesBIBusiness clientesBIBusiness;
    private final IParlemPagosBusiness parlemPagosBusiness;
    private final IFacturaMailBusiness facturaMailBusiness;
    private final SystemConfig systemConfig;

    @Autowired
    public ControllerBIFactura(//
            IFacturaBIBusiness business, //
            ObjectMapper objectMapper, //
            IUtilsMessages utilsMessages, //
            GosSecurity gosSecurity, //
            IClienteCCBusiness clienteCCBusiness, //
            IClientesBIBusiness clientesBIBusiness, //
            IParlemPagosBusiness parlemPagosBusiness, //
            IFacturaMailBusiness facturaMailBusiness, //
            SystemConfig systemConfig//
    ) {
        super(business, objectMapper, utilsMessages);
        this.gosSecurity = gosSecurity;
        this.clienteCCBusiness = clienteCCBusiness;
        this.clientesBIBusiness = clientesBIBusiness;
        this.parlemPagosBusiness = parlemPagosBusiness;
        this.facturaMailBusiness = facturaMailBusiness;
        this.systemConfig = systemConfig;
    }

    @Override
    protected FacturaBIDTO getObjectFor(Long id) {
        return new FacturaBIDTO(id);
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

    // === Ignores ===

    @ApiIgnore
    @Override
    public List<FacturaBIDTO> obtenerTodos() {
        throw new ServiceUnavailableException();
    }

    // obtenerPorID

    // search

    @ApiIgnore
    @Override
    @PostMapping(path = "/")
    public FacturaBIDTO create(@RequestBody FacturaBIDTO newParam) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public FacturaBIDTO update(FacturaBIDTO modifyParam) {
        throw new ServiceUnavailableException();
    }

    @Override
    @DeleteMapping(path = "/{id}")
    public void delete(@PathVariable Long id) {
        try {
            FacturaBIDTO dto = getBusiness().findHeader(new FacturaBIDTO(id));

            if (dto.getIndPacobros() != null && dto.getIndPacobros().intValue() > 0 && !gosSecurity.tienePermiso(GosPermisosEnum.ELIMINAR_FACTURA_CO))
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.FALTAN_PERMISOS));

            if (dto.getIndPacontable() != null && dto.getIndPacontable().intValue() > 0
                    && !gosSecurity.tienePermiso(GosPermisosEnum.ELIMINAR_FACTURA_CONTABILIDAD))
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.FALTAN_PERMISOS));

            if (dto.getTipDocum().intValue() == TipoDocumentoEnum.ABONO.getId()) {
                getBusiness().deleteAbono(dto);
            } else {
                getBusiness().delete(dto);
            }
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @ApiIgnore
    @Override
    public FacturaBIDTO updatePatch(Long id, JsonMergePatch jsonMerge) {
        throw new ServiceUnavailableException();
    }

    // === Propios ===

    @PutMapping(path = "/actualizarPorDatosActuales")
    public void actualizarPorDatosActuales(@RequestBody FacturaBIDTO dto) {
        try {
            getBusiness().actualizarPorDatosActuales(dto);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @PutMapping(path = "/modificarFactura")
    public void modificarFactura(@RequestBody FacturaBIDTO dto) {
        try {
            getBusiness().modificarFactura(dto);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @PutMapping(path = "/modificarDatosFactura")
    public void modificarDatosFactura(@RequestBody FacturaBIDTO dto) {
        try {
            getBusiness().modificarDatosFactura(dto);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @PostMapping(path = "/pasoACobros")
    public void pasoACobros(@RequestBody FacturaBIDTO dto) {
        try {
            getBusiness().pasoACobros(dto);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @PostMapping(path = "/deshacer-paso-a-cobros")
    public void deshacerPasoACobros(@RequestBody FacturaBIDTO dto) {
        try {
            if (dto.getId() != null) {
                getBusiness().deshacerPasoACobro(dto);
            } else {
                if (dto.getCodPeriodo() != null) {
                    FacturaBICriterialDTO f = new FacturaBICriterialDTO();
                    f.setCodPeriodo(dto.getCodPeriodo());
                    f.setIndFormapago(dto.getIndFormapago());
                    List<FacturaBIDTO> list = getBusiness().find(f);
                    if (list != null && !list.isEmpty()) {
                        for (FacturaBIDTO fact : list) {
                            getBusiness().deshacerPasoACobro(fact);
                        }
                    }
                }
            }
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @PutMapping(path = "/cambioCliente/{id}/{codCliente}")
    public void cambioCliente(@PathVariable long id, @PathVariable long codCliente) {
        try {
            ClienteCCDTO cliente = clienteCCBusiness.findById(new ClienteCCDTO(codCliente));
            FacturaBIDTO f = getBusiness().findHeader(new FacturaBIDTO(id));
            getBusiness().cambioCliente(f, cliente);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @GetMapping(path = "/obtenerTipoDocumento/{id}")
    public Long obtenerTipoDocumento(@PathVariable long id) {
        try {
            return getBusiness().obtenerTipoDocumento(new FacturaBIDTO(id));
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @GetMapping(path = "/findHeader/{id}")
    public FacturaBIDTO findHeader(@PathVariable long id) {
        try {
            return getBusiness().findHeader(new FacturaBIDTO(id));
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @PostMapping(path = "/findSearch")
    public List<FacturaBIDTO> findSearch(@RequestBody FacturaBIDTO dto) {
        try {
            return getBusiness().findSearch(dto);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @PostMapping(path = "/facturasProcesadas")
    public Long facturasProcesadas(@RequestBody FacturaBIDTO dto) {
        try {
            return getBusiness().facturasProcesadas(dto);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @GetMapping(path = "/obtenerAbonos/{id}")
    public List<FacturaBIDTO> obtenerAbonos(@PathVariable long id) {
        try {
            FacturaBIDTO f = new FacturaBIDTO();
            f.setNumFactref(id);
            return getBusiness().obtenerAbonos(f);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @GetMapping(path = "/obtenerFacturaDelAbono/{id}")
    public FacturaBIDTO obtenerFacturaDelAbono(@PathVariable long id) {
        try {
            return getBusiness().obtenerFacturaDelAbono(new FacturaBIDTO(id));
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @GetMapping(path = "/validarDescargaFactura/{id}")
    public boolean validarDescargaFactura(@PathVariable long id) {
        try {
            return getBusiness().validarDescargaFactura(new FacturaBIDTO(id));
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @PostMapping(path = "/facturasEnCobroPorPeriodo")
    public Long facturasEnCobroPorPeriodo(@RequestBody FacturaBIDTO dto) {
        try {
            return getBusiness().facturasEnCobroPorPeriodo(dto);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @PostMapping(path = "/facturasEnRemesas")
    public Long facturasEnRemesas(@RequestBody FacturaBIDTO dto) {
        try {
            return getBusiness().facturasEnRemesas(dto);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @PostMapping(path = "/facturasCanceladas")
    public Long facturasCanceladas(@RequestBody FacturaBIDTO dto) {
        try {
            return getBusiness().facturasCanceladas(dto);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @GetMapping(path = "/comprobarEstadoProceso")
    public boolean comprobarEstadoProceso() {
        try {
            return getBusiness().comprobarEstadoProceso();
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @GetMapping(path = "/arrancarProceso")
    public void arrancarProceso() {
        try {
            getBusiness().arrancarProceso();
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @GetMapping(path = "/pararProceso")
    public void pararProcesoFactuacion() {
        try {
            getBusiness().pararProceso();
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @PostMapping(path = "/crear-abono")
    public Long crearAbono(@RequestBody FacturaBIDTO dto) {
        try {
            return getBusiness().crearAbono(dto).getResult().getId();
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @PostMapping(path = "/crearFactura")
    public FacturaBIDTO crearFactura(@RequestBody FacturaInmediataBIDTO factura) {
        try {
            ILogCCBusiness.OPERACION op = ILogCCBusiness.OPERACION.CREAR_FACTURA;
            if (!StringUtils.isBlank(factura.getCodigoOperacion())) {
                for (ILogCCBusiness.OPERACION e : ILogCCBusiness.OPERACION.values()) {
                    if (StringUtils.equalsIgnoreCase(e.name(), factura.getCodigoOperacion())) {
                        op = e;
                        break;
                    }
                }
            }

            if (factura.getCliente() == null)
                factura.setCliente(clientesBIBusiness.findById(new ClientesBIDTO(factura.getFactura().getCodCliente())));

            return getBusiness().crearFactura(factura.getCliente(), factura.getFactura(), factura.getFactura().getConceptos(), op).getResult();
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @PostMapping(path = "/proforma-inmediata/{id}")
    public Long pasoProformaInmediata(@PathVariable Long id) {
        try {
            Long numf = getBusiness().pasoProformaInmediata(new FacturaBIDTO(id));
            if (numf == null || numf < 0) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_FACTURA_ERROR_PASAR_FI));
            }
            return numf;
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @PostMapping(path = "/pagar-factura/{id}")
    public void pagarFactura(@PathVariable Long id) {
        try {
            if (StringUtils.equalsIgnoreCase(systemConfig.value(Constantes.SystemConfig.CLIENTE_ID), ClientList.PARLEM.name())) {
                parlemPagosBusiness.pagarDeudaFactura(id, CodigoProcesoPagoEnum.PAGO_MANUAL);
            } else {
                FacturaBIDTO factura = getBusiness().findById(new FacturaBIDTO(id));

                if (factura != null) {
                    getBusiness().pagar(factura);
                }
            }
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @PostMapping(path = "/pagar-factura/{id}/{type}")
    public void pagarFactura(@PathVariable Long id, @PathVariable String type) {
        try {
            if (StringUtils.equalsIgnoreCase(systemConfig.value(Constantes.SystemConfig.CLIENTE_ID), ClientList.PARLEM.name())) {
                parlemPagosBusiness.pagarDeudaFactura(id, CodigoProcesoPagoEnum.fromValueLiteral(type));
            } else {
                FacturaBIDTO factura = getBusiness().findById(new FacturaBIDTO(id));

                if (factura != null) {
                    getBusiness().pagar(factura, CodigoProcesoPagoEnum.fromValueLiteral(type), StringUtils.EMPTY);
                }
            }
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @PostMapping(path = "/imprime-factura/{id}")
    public byte[] imprimeDefault(@PathVariable Long id) {
        try {
            return getBusiness().imprime(new FacturaBIDTO(id), OrigenPeticionEnum.SERVICIO_REST.getValor());
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @PostMapping(path = "/imprime-factura/{id}/{modoImpresion}")
    public byte[] imprime(@PathVariable Long id, @PathVariable Integer modoImpresion) {
        try {
            return getBusiness().imprime(new FacturaBIDTO(id), (modoImpresion == null) ? OrigenPeticionEnum.SERVICIO_REST.getValor() : modoImpresion);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @PostMapping(path = "/imprime-factura-electronica/{id}", produces = MediaType.APPLICATION_XML_VALUE)
    public byte[] imprimeFacturaElectronica(@PathVariable Long id) {
        try {
            return getBusiness().imprimeElectronica(getBusiness().findById(new FacturaBIDTO(id)));
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @GetMapping(path = "/activeProcFacturacion")
    public boolean isActiveProcFacturacion() {
        return getBusiness().isActiveProcFacturacion();
    }

    @GetMapping(path = "/activeProcCobro")
    public boolean isActiveProcCobro() {
        return getBusiness().isActiveProcCobro();
    }

    @PostMapping(path = "/totales-facturas")
    public FacturaBIDTO totalesFacturas(@RequestBody FacturaBIDTO dto) {
        try {
            return getBusiness().totalesFacturas(dto);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @PostMapping(path = "/facturacion-ciclica")
    public void facturacionCiclica(@RequestBody FacturaBIDTO factura) {
        try {
            getBusiness().facturacionCiclica(factura, false);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @PostMapping(path = "/facturacion-ciclica/simulacion")
    public void simulacionCiclica(@RequestBody FacturaBIDTO factura) {
        try {
            getBusiness().facturacionCiclica(factura, true);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @PostMapping(path = "/facturacion-ciclica-multiproceso")
    public void facturacionCiclicaMultiProceso(@RequestBody FacturaBIDTO factura) {
        try {
            getBusiness().facturacionCiclicaMultiProceso(factura, false);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @PostMapping(path = "/facturacion-ciclica-multiproceso/simulacion")
    public void simulacionCiclicaMultiProceso(@RequestBody FacturaBIDTO factura) {
        try {
            getBusiness().facturacionCiclicaMultiProceso(factura, true);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @PostMapping(path = "/enviarFactura")
    public void enviarFactura(@RequestBody FacturaBIDTO dto, @RequestParam(value = "mailNotificacion", required = false) String mailNotificacion) {
        try {
            facturaMailBusiness.sendMail(OrigenPeticionEnum.ENVIO_FACTURA, dto, mailNotificacion);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @PostMapping(path = "/envioMasivoFactura")
    public void envioMasivoFactura(@RequestBody FacturaEnvioDTO facturaEnvio) {
        try {
            facturaMailBusiness.sendMail(OrigenPeticionEnum.ENVIO_FACTURA_MASIVO, facturaEnvio.getConfigFile(), facturaEnvio.getPeriodo(),
                    facturaEnvio.getTipoImpresion(), facturaEnvio.getFormaPago(), facturaEnvio.getNombreFactura(),
                    facturaEnvio.getMailNotification());
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

}
