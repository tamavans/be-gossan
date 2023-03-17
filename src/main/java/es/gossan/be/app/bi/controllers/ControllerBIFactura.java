package es.gossan.be.app.bi.controllers;

import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.app.bi.facturacion.business.IClientesBIBusiness;
import es.gossan.be.app.bi.facturacion.business.IFacturaBIBusiness;
import es.gossan.be.app.bi.facturacion.business.IFacturaEnvioBIBusiness;
import es.gossan.be.app.bi.facturacion.mapper.FacturaBIMapper;
import es.gossan.be.app.cc.clientes.business.IClienteCCBusiness;
import es.gossan.be.app.cc.log.business.ILogCCBusiness;
import es.gossan.be.clients.parlem.business.IParlemPagosBusiness;
import es.gossan.be.core.BasicController;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.BadRequestException;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.be.security.GosSecurity;
import es.gossan.common.dto.app.bi.facturacion.ClientesBIDTO;
import es.gossan.common.dto.app.bi.facturacion.FacturaBIDTO;
import es.gossan.common.dto.app.bi.facturacion.FacturaEnvioDTO;
import es.gossan.common.dto.app.bi.facturacion.FacturaInmediataBIDTO;
import es.gossan.common.dto.app.bi.facturacion.TipoDocumentoEnum;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.app.co.cobros.CodigoProcesoPagoEnum;
import es.gossan.common.enumerados.facturas.impresion.OrigenPeticionEnum;
import es.gossan.common.lang.FinalKeyPropertiesEnum;
import es.gossan.common.utils.BEURI;
import es.gossan.common.utils.IUtilsMessages;
import es.gossan.common.utils.security.GosPermisosEnum;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.BI.CONTROLLER_BI_FACTURA)
public class ControllerBIFactura extends BasicController<FacturaBIDTO, FacturaBIMapper, IFacturaBIBusiness> {

    private static Logger logger = Logger.getLogger(ControllerBIFactura.class);

    @Autowired
    private GosSecurity gosSecurity;
    @Autowired
    private IClienteCCBusiness clienteCCBusiness;
    @Autowired
    private IClientesBIBusiness clientesBIBusiness;
    @Autowired(required = true)
    protected IUtilsMessages utilsMessages;
    @Autowired
    private IParlemPagosBusiness parlemPagosBusiness;
    @Autowired
    private IFacturaEnvioBIBusiness facturaEnvioBIBusiness;

    @Autowired
    @Override
    protected void setBusiness(IFacturaBIBusiness facturaBIBusiness) {
        super.setBusiness(facturaBIBusiness);
    }

    @Override
    protected FacturaBIDTO getObjectFor(Long id) {
        return new FacturaBIDTO(id);
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

    @RequestMapping(path = "/", method = RequestMethod.POST)
    public FacturaBIDTO create(@RequestBody FacturaBIDTO newParam) {
        throw new BadRequestException();
    }

    @RequestMapping(path = "/actualizarPorDatosActuales", method = RequestMethod.PUT)
    public void actualizarPorDatosActuales(@RequestBody FacturaBIDTO dto) {
        try {
            getBusiness().actualizarPorDatosActuales(dto);
        } catch (BusinessException e) {
            getLogger().error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }

    @RequestMapping(path = "/modificarFactura", method = RequestMethod.PUT)
    public void modificarFactura(@RequestBody FacturaBIDTO dto) {
        try {
            getBusiness().modificarFactura(dto);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @RequestMapping(path = "/modificarDatosFactura", method = RequestMethod.PUT)
    public void modificarDatosFactura(@RequestBody FacturaBIDTO dto) {
        try {
            getBusiness().modificarDatosFactura(dto);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @RequestMapping(path = "/pasoACobros", method = RequestMethod.POST)
    public void pasoACobros(@RequestBody FacturaBIDTO dto) {
        try {
            getBusiness().pasoACobros(dto);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException e) {
            getLogger().error(e.getMessage(), e);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @RequestMapping(path = "/deshacer-paso-a-cobros", method = RequestMethod.POST)
    public void deshacerPasoACobros(@RequestBody FacturaBIDTO dto) {
        try {
            if (dto.getId() != null) {
                getBusiness().deshacerPasoACobro(dto);
            } else {
                if (dto.getCodPeriodo() != null) {
                    FacturaBIDTO f = new FacturaBIDTO();
                    f.setCodPeriodo(dto.getCodPeriodo());
                    f.setIndFormapago(dto.getIndFormapago());
                    List<FacturaBIDTO> list = getBusiness().find(f);
                    f = null;
                    if (list != null && !list.isEmpty()) {
                        for (FacturaBIDTO fact : list) {
                            getBusiness().deshacerPasoACobro(fact);
                        }
                    }
                }
            }
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException e) {
            getLogger().error(e.getMessage(), e);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @RequestMapping(path = "/cambioCliente/{id}/{codCliente}", method = RequestMethod.PUT)
    public void cambioCliente(@PathVariable long id, @PathVariable long codCliente) {
        try {
            ClienteCCDTO cliente = clienteCCBusiness.findById(new ClienteCCDTO(codCliente));
            FacturaBIDTO f = getBusiness().findHeader(new FacturaBIDTO(id));
            getBusiness().cambioCliente(f, cliente);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException e) {
            getLogger().error(e.getMessage(), e);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @Override
    @RequestMapping(path = "/{id}", method = RequestMethod.DELETE)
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
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException e) {
            getLogger().error(e.getMessage(), e);
            throw new InternalErrorException();
        } catch (ApiException ax) {
            throw new UnprocessableEntity(ax.getMessage(), ax);
        }
    }

    @RequestMapping(path = "/obtenerTipoDocumento/{id}", method = RequestMethod.GET)
    public Long obtenerTipoDocumento(@PathVariable long id) {
        try {
            return getBusiness().obtenerTipoDocumento(new FacturaBIDTO(id));
        } catch (BusinessException e) {
            getLogger().error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }

    @RequestMapping(path = "/findHeader/{id}", method = RequestMethod.GET)
    public FacturaBIDTO findHeader(@PathVariable long id) {
        try {
            return getBusiness().findHeader(new FacturaBIDTO(id));
        } catch (BusinessException e) {
            getLogger().error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }

    @RequestMapping(path = "/findSearch", method = RequestMethod.POST)
    public List<FacturaBIDTO> findSearch(@RequestBody FacturaBIDTO dto) {
        try {
            return getBusiness().findSearch(dto);
        } catch (BusinessException e) {
            getLogger().error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }

    @RequestMapping(path = "/facturasProcesadas", method = RequestMethod.POST)
    public Long facturasProcesadas(@RequestBody FacturaBIDTO dto) {
        try {
            return getBusiness().facturasProcesadas(dto);
        } catch (BusinessException e) {
            getLogger().error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }

    @RequestMapping(path = "/obtenerAbonos/{id}", method = RequestMethod.GET)
    public List<FacturaBIDTO> obtenerAbonos(@PathVariable long id) {
        try {
            FacturaBIDTO f = new FacturaBIDTO();
            f.setNumFactref(id);
            return getBusiness().obtenerAbonos(f);
        } catch (BusinessException e) {
            getLogger().error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }

    @RequestMapping(path = "/obtenerFacturaDelAbono/{id}", method = RequestMethod.GET)
    public FacturaBIDTO obtenerFacturaDelAbono(@PathVariable long id) {
        try {
            return getBusiness().obtenerFacturaDelAbono(new FacturaBIDTO(id));
        } catch (BusinessException e) {
            getLogger().error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }

    @RequestMapping(path = "/validarDescargaFactura/{id}", method = RequestMethod.GET)
    public Boolean validarDescargaFactura(@PathVariable long id) {
        try {
            return getBusiness().validarDescargaFactura(new FacturaBIDTO(id));
        } catch (BusinessException e) {
            getLogger().error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }

    @RequestMapping(path = "/facturasEnCobroPorPeriodo", method = RequestMethod.POST)
    public Long facturasEnCobroPorPeriodo(@RequestBody FacturaBIDTO dto) {
        try {
            return getBusiness().facturasEnCobroPorPeriodo(dto);
        } catch (BusinessException e) {
            getLogger().error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }

    @RequestMapping(path = "/facturasEnRemesas", method = RequestMethod.POST)
    public Long facturasEnRemesas(@RequestBody FacturaBIDTO dto) {
        try {
            return getBusiness().facturasEnRemesas(dto);
        } catch (BusinessException e) {
            getLogger().error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }

    @RequestMapping(path = "/facturasCanceladas", method = RequestMethod.POST)
    public Long facturasCanceladas(@RequestBody FacturaBIDTO dto) {
        try {
            return getBusiness().facturasCanceladas(dto);
        } catch (BusinessException e) {
            getLogger().error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }

    @RequestMapping(path = "/comprobarEstadoProceso", method = RequestMethod.GET)
    public boolean comprobarEstadoProceso() {
        return getBusiness().comprobarEstadoProceso();
    }

    @RequestMapping(path = "/arrancarProceso", method = RequestMethod.GET)
    public void arrancarProceso() {
        try {
            getBusiness().arrancarProceso();
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        }
    }

    @RequestMapping(path = "/pararProceso", method = RequestMethod.GET)
    public void pararProcesoFactuacion() {
        try {
            getBusiness().pararProceso();
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        }
    }

    @RequestMapping(path = "/crear-abono", method = RequestMethod.POST)
    public Long crearAbono(@RequestBody FacturaBIDTO dto) {
        try {
            return getBusiness().crearAbono(dto);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @RequestMapping(path = "/crearFactura", method = RequestMethod.POST)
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
            Long idFactura = getBusiness().crearFactura(factura.getCliente(), factura.getFactura(), factura.getFactura().getConceptos(), op);
            return new FacturaBIDTO(idFactura);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException e) {
            getLogger().error(e.getMessage(), e);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @RequestMapping(path = "/proforma-inmediata/{id}", method = RequestMethod.POST)
    public Long pasoProformaInmediata(@PathVariable Long id) {
        Long numf = null;
        try {
            numf = getBusiness().pasoProformaInmediata(new FacturaBIDTO(id));
            if (numf == null || numf < 0) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_FACTURA_ERROR_PASAR_FI));
            }
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException e) {
            getLogger().error(e.getMessage(), e);
            throw new InternalErrorException();
        } catch (ApiException ax) {
            throw new UnprocessableEntity(ax.getMessage(), ax);
        }
        return numf;
    }

    @Deprecated
    @RequestMapping(path = "/pagar-factura/{id}", method = RequestMethod.POST)
    public void pagar(@PathVariable Long id) {
        try {
            parlemPagosBusiness.pagarDeudaFactura(id, CodigoProcesoPagoEnum.PAGO_MANUAL);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException e) {
            getLogger().error(e.getMessage(), e);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @Deprecated
    @RequestMapping(path = "/pagar-factura/{id}/{type}", method = RequestMethod.POST)
    public void pagar(@PathVariable Long id, @PathVariable String type) {
        try {
            parlemPagosBusiness.pagarDeudaFactura(id, CodigoProcesoPagoEnum.inverseLiteral(type));
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException e) {
            getLogger().error(e.getMessage(), e);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @RequestMapping(path = "/imprime-factura/{id}", method = RequestMethod.POST)
    public byte[] imprimeDefault(@PathVariable Long id) {
        try {
            return getBusiness().imprime(new FacturaBIDTO(id), OrigenPeticionEnum.SERVICIO_REST.getValor());
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException e) {
            getLogger().error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }

    @RequestMapping(path = "/imprime-factura/{id}/{modoImpresion}", method = RequestMethod.POST)
    public byte[] imprime(@PathVariable Long id, @PathVariable Integer modoImpresion) {
        try {
            return getBusiness().imprime(new FacturaBIDTO(id), (modoImpresion == null) ? OrigenPeticionEnum.SERVICIO_REST.getValor() : modoImpresion);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException e) {
            getLogger().error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }

    @RequestMapping(path = "/imprime-factura-electronica/{id}", method = RequestMethod.POST, produces = MediaType.APPLICATION_XML_VALUE)
    public byte[] imprimeFacturaElectronica(@PathVariable Long id) {
        try {
            return getBusiness().imprimeElectronica(new FacturaBIDTO(id));
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException e) {
            getLogger().error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }

    @RequestMapping(path = "/activeProcFacturacion", method = RequestMethod.GET)
    public boolean isActiveProcFacturacion() {
        return getBusiness().isActiveProcFacturacion();
    }

    @RequestMapping(path = "/activeProcCobro", method = RequestMethod.GET)
    public boolean isActiveProcCobro() {
        return getBusiness().isActiveProcCobro();
    }

    @RequestMapping(path = "/totales-facturas", method = RequestMethod.POST)
    public FacturaBIDTO totalesFacturas(@RequestBody FacturaBIDTO dto) {
        try {
            return getBusiness().totalesFacturas(dto);
        } catch (BusinessException e) {
            getLogger().error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }

    @RequestMapping(path = "/facturacion-ciclica", method = RequestMethod.POST)
    public void facturacionCiclica(@RequestBody FacturaBIDTO factura) {
        try {
            getBusiness().facturacionCiclica(factura, false);
        } catch (BusinessException e) {
            getLogger().error(e.getMessage(), e);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @RequestMapping(path = "/facturacion-ciclica/simulacion", method = RequestMethod.POST)
    public void simulacionCiclica(@RequestBody FacturaBIDTO factura) {
        try {
            getBusiness().facturacionCiclica(factura, true);
        } catch (BusinessException e) {
            getLogger().error(e.getMessage(), e);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @RequestMapping(path = "/facturacion-ciclica-multiproceso", method = RequestMethod.POST)
    public void facturacionCiclicaMultiProceso(@RequestBody FacturaBIDTO factura) {
        try {
            getBusiness().facturacionCiclicaMultiProceso(factura, false);
        } catch (BusinessException e) {
            getLogger().error(e.getMessage(), e);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @RequestMapping(path = "/facturacion-ciclica-multiproceso/simulacion", method = RequestMethod.POST)
    public void simulacionCiclicaMultiProceso(@RequestBody FacturaBIDTO factura) {
        try {
            getBusiness().facturacionCiclicaMultiProceso(factura, true);
        } catch (BusinessException e) {
            getLogger().error(e.getMessage(), e);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @RequestMapping(path = "/enviarFactura", method = RequestMethod.POST)
    public void enviarFactura(@RequestBody FacturaBIDTO dto, @RequestParam(value = "mailNotificacion", required = false) String mailNotificacion) {
        try {
            facturaEnvioBIBusiness.enviarFactura(dto, mailNotificacion, gosSecurity.getContextApp().getUser());
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException e) {
            getLogger().error(e.getMessage(), e);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @RequestMapping(path = "/envioMasivoFactura", method = RequestMethod.POST)
    public void envioMasivoFactura(@RequestBody FacturaEnvioDTO dto) {
        try {
            facturaEnvioBIBusiness.envioFacturaDesdeFichero(dto, gosSecurity.getContextApp().getUser());
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }
}
