package es.gossan.be.clients.parlem;

import java.util.Arrays;
import java.util.Date;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import es.gossan.be.app.bi.facturacion.business.IFacturaBIBusiness;
import es.gossan.be.app.co.cobros.business.ICarteraCOBusiness;
import es.gossan.be.app.co.cobros.business.ICollectionCOBusiness;
import es.gossan.be.app.co.cobros.business.IIntroCarteraCOBusiness;
import es.gossan.be.app.sp.incidencias.business.IIncidenciasPasosSPBusiness;
import es.gossan.be.core.exceptions.BusinessErrorCode;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.BusinessInternalException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.mq.business.IMessageMQBusiness;
import es.gossan.be.system.param.business.IParamGSBusiness;
import es.gossan.common.dto.app.bi.facturacion.FacturaBIDTO;
import es.gossan.common.dto.app.bi.facturacion.TipoDocumentoEnum;
import es.gossan.common.dto.app.cc.abonados.AbonadosCCDTO;
import es.gossan.common.dto.app.cc.almacen.EstadosSPEnum;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.app.co.cobros.CarteraCODTO;
import es.gossan.common.dto.app.co.cobros.CodigoProcesoPagoEnum;
import es.gossan.common.dto.app.co.cobros.CollectionsCODTO;
import es.gossan.common.dto.app.co.cobros.DevolucionDTO;
import es.gossan.common.dto.app.co.cobros.IntroCarteraCODTO;
import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.app.gs.param.ParamGSDTO;
import es.gossan.common.dto.app.sp.incidencias.AsignacionesSPDTO;
import es.gossan.common.dto.app.sp.incidencias.EstadosSPDTO;
import es.gossan.common.dto.app.sp.incidencias.IncidenciasPasosSPDTO;
import es.gossan.common.dto.app.sp.incidencias.IncidenciasSPDTO;
import es.gossan.common.dto.app.sp.incidencias.PrioridadesSPDTO;
import es.gossan.common.dto.app.sp.incidencias.TiposSPDTO;
import es.gossan.common.dto.app.sp.incidencias.TrabajosSPDTO;
import es.gossan.common.dto.mq.ConstantesMQ;
import es.gossan.common.dto.mq.MessageMQDTO;
import es.gossan.common.dto.mq.QueueMQDTO;
import es.gossan.common.dto.mq.messages.MessageDevolucionDTO;
import es.gossan.common.lang.FinalKeyPropertiesEnum;
import es.gossan.common.utils.IUtilsMessages;

@Component("parlemPagosBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class ParlemPagosBusiness implements IParlemPagosBusiness {

    /**
     * 
     */
    private static final long serialVersionUID = -8009559010866881877L;

    private static Logger logger = Logger.getLogger(ParlemPagosBusiness.class);

    @Autowired
    ICarteraCOBusiness carteraCOBusiness;

    @Autowired
    IFacturaBIBusiness facturaBIBusiness;

    @Autowired
    ICollectionCOBusiness collectionCOBusiness;

    @Autowired(required = true)
    protected IUtilsMessages utilsMessages;

    @Autowired
    private IMessageMQBusiness messageMQBusiness;

    @Autowired
    private IIntroCarteraCOBusiness introCarteraCOBusiness;

    @Autowired
    private IParamGSBusiness paramGSBusiness;

    @Autowired
    private IIncidenciasPasosSPBusiness incidenciasPasosSPBusiness;

    /**
     * id podrá ser el numFactInterno de una factura o el codIntroCartera de una deuda
     */
    public void pagarDeudaFactura(Long id, CodigoProcesoPagoEnum modoPago) throws BusinessException, RuleException {
        FacturaBIDTO factura = null;
        CarteraCODTO cartera = null;

        factura = facturaBIBusiness.findHeader(new FacturaBIDTO(id));
        cartera = carteraCOBusiness.findById(new CarteraCODTO(id));

        if (factura != null && cartera != null) {
            if (carteraCOBusiness.existeEnCarteraPorNumFactInterno(new CarteraCODTO(factura)) > 0) {
                throw new RuleException(
                        utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_PARLEM_PAGOS_ENCONTRADA_FACTURA_Y_DEUDA_CON_ID, String.valueOf(id)));
            } else {
                factura = null;
            }
        }

        if (cartera != null) {
            pagarDeuda(cartera, modoPago);
        }

        if (factura != null) {
            facturaBIBusiness.pagar(factura, modoPago, StringUtils.EMPTY);
        }

    }

    private void pagarDeuda(CarteraCODTO cartera, CodigoProcesoPagoEnum modoPago) throws BusinessException, RuleException {
        CollectionsCODTO collections = null;

        collections = new CollectionsCODTO();
        collections.setCodCliente(cartera.getCodCliente());
        collections.setCodFormaPago(cartera.getIndFormapago());
        collections.setTxtFormaPago(cartera.getTxtNumformatopago());
        if (cartera.getFactura() != null) {
            collections.setNumfactinterno(cartera.getFactura().getId());
            collections.setNumFact(cartera.getFactura().getNumFactura());
        }
        collections.setCodtipdocum(cartera.getTipDocum() != null ? cartera.getTipDocum().intValue() : null);
        if (cartera.getTipDocum() != null && cartera.getTipDocum().longValue() == TipoDocumentoEnum.ABONO.getId()) {
            collections.setImporte(Math.abs(cartera.getImpHaber()) * -1);
        } else {
            collections.setImporte(cartera.getImpDebe());
        }
        collections.setFecCargo(new Date());
        collections.setFecIntro(new Date());
        collections.setRealizaPago(3);
        collections.setCodProceso(modoPago.getId());
        collections.setCodIntroCartera(cartera.getId());

        collectionCOBusiness.vfnPagos(collections);
    }

    @Override
    public void aplicarDevolucionFactura(DevolucionFacturaDTO devolucionFactura) throws BusinessException, RuleException {
        FacturaBIDTO factura = null;

        if (devolucionFactura.getIdGossan() == null) {
            throw new RuleException("Indique un valor para idGossan");
        }

        if (StringUtils.isAllBlank(devolucionFactura.getCodeMotive())) {
            throw new RuleException("Indique un valor para codeMotive");
        }

        if (devolucionFactura.getDate() == null) {
            throw new RuleException("Indique un valor para date");
        }

        factura = facturaBIBusiness.findHeader(new FacturaBIDTO(devolucionFactura.getIdGossan()));

        if (factura == null) {
            throw new RuleException("Factura no encontrada");
        }

        if (factura.getIndPacobros() == null || factura.getIndPacobros() == 0) {
            facturaBIBusiness.pasoACobros(factura);

            CarteraCODTO cartera = new CarteraCODTO();
            cartera.setFactura(new FacturaBIDTO(devolucionFactura.getIdGossan()));
            List<CarteraCODTO> listCartera = carteraCOBusiness.find(cartera);

            if (listCartera == null || listCartera.isEmpty()) {
                throw new RuleException("Deuda no encontrada para la factura indicada");
            }

            for (CarteraCODTO iCartera : listCartera) {
                DevolucionDTO devolucion = new DevolucionDTO();
                devolucion.setRefInterna(iCartera.getId().toString());
                devolucion.setCartera(iCartera);
                devolucion.setMotivo(devolucionFactura.getCodeMotive());
                devolucion.setFecha(devolucionFactura.getDate());

                this.crearIncidenciaDevolucion(devolucion);

                this.crearMensajeDevolucion(devolucion);
            }
        } else {
            DevolucionDTO devolucion;
            IntroCarteraCODTO intro = new IntroCarteraCODTO();
            intro.setFactura(factura);
            intro.setCodOrigenIntro((long) CodigoProcesoPagoEnum.PAGO_BANCARIO.getId());

            List<IntroCarteraCODTO> listPagos = introCarteraCOBusiness.find(intro);

            for (IntroCarteraCODTO iIntroCartera : listPagos) {
                CollectionsCODTO coDto = new CollectionsCODTO();
                coDto.setCodIntroCartera(iIntroCartera.getCodIntroCartera());
                coDto.setTxtObservaciones("Devolución Netsuite");

                long res = collectionCOBusiness.desaplicarPago(coDto, true);

                if (res == -1) { // Error
                    throw new RuleException("Error al desaplicar el movimiento");
                } else if (res == 0) { // Ya está desaplicado
                    devolucion = new DevolucionDTO();
                    devolucion.setRefInterna(iIntroCartera.getCodIntroCartera().toString());
                    devolucion.setCartera(null);
                    devolucion.setMotivo(devolucionFactura.getCodeMotive());
                    devolucion.setFecha(devolucionFactura.getDate());
                } else { // cod_cartera generado
                    devolucion = new DevolucionDTO();
                    devolucion.setRefInterna(iIntroCartera.getCodIntroCartera().toString());
                    devolucion.setCartera(carteraCOBusiness.findById(new CarteraCODTO(res)));
                    devolucion.setMotivo(devolucionFactura.getCodeMotive());
                    devolucion.setFecha(devolucionFactura.getDate());
                }

                this.crearIncidenciaDevolucion(devolucion);

                this.crearMensajeDevolucion(devolucion);
            }
        }
    }

    private void crearMensajeDevolucion(DevolucionDTO devolucion) throws BusinessException, RuleException {
        try {
            ObjectMapper mapper;
            mapper = new ObjectMapper();
            mapper.setSerializationInclusion(Include.NON_NULL);

            MessageDevolucionDTO messageDevolucion = new MessageDevolucionDTO();
            messageDevolucion.setCodEjecucion(0);
            messageDevolucion.setDevolucion(devolucion);

            messageMQBusiness.create(new MessageMQDTO(mapper.writeValueAsString(messageDevolucion), new QueueMQDTO(ConstantesMQ.Queues.DEVOLUCION)));
        } catch (JsonProcessingException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e.getMessage());
        }
    }

    private void crearIncidenciaDevolucion(DevolucionDTO devolucion) throws BusinessException, RuleException {
        ParamGSDTO param = null;
        Long estado = null;
        String descripcion = null;
        Long asignacion = null;
        Long trabajo = null;
        Long prioridad = null;
        Long tipo = null;

        try {
            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.GESTIONDEUDA_MENSAJE_DEFECTO);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                descripcion = StringUtils.trim(param.getValor());
            }
        } catch (Exception ex) {
            logger.warn(ex.getMessage(), ex);
        }

        try {
            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.GESTIONDEUDA_ESTADO);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                estado = Long.parseLong(param.getValor());
            }
        } catch (Exception ex) {
            estado = EstadosSPEnum.INICIAL.getValue();
            logger.warn(ex.getMessage(), ex);
        }

        try {
            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.GESTIONDEUDA_ASIGNA);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                asignacion = Long.parseLong(param.getValor());
            }
        } catch (Exception ex) {
            logger.warn(ex.getMessage(), ex);
        }

        try {
            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.GESTIONDEUDA_TRABAJO);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                trabajo = Long.parseLong(param.getValor());

            }
        } catch (Exception ex) {
            logger.warn(ex.getMessage(), ex);
        }

        try {
            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.GESTIONDEUDA_PRIORID);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                prioridad = Long.parseLong(param.getValor());

            }
        } catch (Exception ex) {
            logger.warn(ex.getMessage(), ex);
        }

        try {
            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.GESTIONDEUDA_TIPO);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                tipo = Long.parseLong(param.getValor());
            }
        } catch (Exception ex) {
            logger.warn(ex.getMessage(), ex);
        }

        if (devolucion.getCartera() != null && devolucion.getCartera().getId() != null) {
            IncidenciasPasosSPDTO incidencia = new IncidenciasPasosSPDTO();

            incidencia.setIncidencia(new IncidenciasSPDTO());
            incidencia.getIncidencia().setCliente(new ClienteCCDTO(devolucion.getCartera().getCodCliente()));
            incidencia.getIncidencia().setAbonado(new AbonadosCCDTO());

            if (devolucion.getCartera().getFactura() != null)
                incidencia.getIncidencia().setFactura(devolucion.getCartera().getFactura());

            incidencia.setTxtDescripcion(descripcion);

            incidencia.setEstado(new EstadosSPDTO());
            if (estado != null)
                incidencia.getEstado().setId(estado);

            incidencia.setTrabajo(new TrabajosSPDTO());
            if (trabajo != null)
                incidencia.getTrabajo().setId(trabajo);

            incidencia.setPrioridad(new PrioridadesSPDTO());
            if (prioridad != null)
                incidencia.getPrioridad().setId(prioridad);

            incidencia.setTipo(new TiposSPDTO());
            if (tipo != null)
                incidencia.getTipo().setId(tipo);

            if (asignacion != null) {
                incidencia.setAsignaciones(Arrays.asList(new AsignacionesSPDTO(asignacion)));
            }

            incidenciasPasosSPBusiness.create(incidencia);

            IntroCarteraCODTO intro = new IntroCarteraCODTO();
            intro.setId(Long.parseLong(devolucion.getRefInterna()));
            intro.setCodIntroCartera(Long.parseLong(devolucion.getRefInterna()));
            intro.setCodIncidencia(incidencia.getIncidencia().getId());
            introCarteraCOBusiness.updateIncidencia(intro);
        }
    }

    @Override
    public void aplicarCambiosPim(AplicarCambiosPimDTO aplicarCambiosPim) throws BusinessException, RuleException {
        // TODO Auto-generated method stub

    }
}
