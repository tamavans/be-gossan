package es.gossan.be.app.co.cobros.business;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.GregorianCalendar;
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

import es.gossan.be.app.cc.clientes.business.IClienteBloqueoCCBusiness;
import es.gossan.be.app.cc.clientes.business.IClienteCCBusiness;
import es.gossan.be.app.cc.log.business.ILogCCBusiness;
import es.gossan.be.app.cc.log.business.LogCCBusiness;
import es.gossan.be.app.co.cajas.business.ICabecerasCajaCOBusiness;
import es.gossan.be.app.co.cajas.business.ICajasCOBusiness;
import es.gossan.be.app.co.cajas.business.IOperacionesCajaCOBusiness;
import es.gossan.be.app.ge.comunicaciones.business.IComunicacionesBusiness;
import es.gossan.be.app.it.paymefy.business.IPaymefyBusiness;
import es.gossan.be.app.sp.incidencias.business.IIncidenciasPasosSPBusiness;
import es.gossan.be.config.ContextApp;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessErrorCode;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.BusinessInternalException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.mq.business.IMessageMQBusiness;
import es.gossan.be.security.GosSecurity;
import es.gossan.be.security.dto.GosUserDTO;
import es.gossan.be.system.param.business.IParamGSBusiness;
import es.gossan.be.system.util.FSync;
import es.gossan.common.dto.app.bi.facturacion.FacturaBIDTO;
import es.gossan.common.dto.app.bi.facturacion.NumSerieBIDTO;
import es.gossan.common.dto.app.bi.facturacion.TipoDocumentoEnum;
import es.gossan.common.dto.app.cc.almacen.EstadosSPEnum;
import es.gossan.common.dto.app.cc.clientes.ClienteBloqueoCCDTO;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.app.cc.log.LogCCDTO;
import es.gossan.common.dto.app.co.cajas.CabecerasCajaCODTO;
import es.gossan.common.dto.app.co.cajas.ConceptosCajaCODTO;
import es.gossan.common.dto.app.co.cajas.IndOperacionCajaEnum;
import es.gossan.common.dto.app.co.cajas.OperacionesCajaCODTO;
import es.gossan.common.dto.app.co.cobros.CanceladoCODTO;
import es.gossan.common.dto.app.co.cobros.CarteraCODTO;
import es.gossan.common.dto.app.co.cobros.CodigoProcesoPagoEnum;
import es.gossan.common.dto.app.co.cobros.CodigoProcesoPagoSubTipoEnum;
import es.gossan.common.dto.app.co.cobros.CollectionsCODTO;
import es.gossan.common.dto.app.co.cobros.ConceptoCobroEnum;
import es.gossan.common.dto.app.co.cobros.FormaPagoCODTO;
import es.gossan.common.dto.app.co.cobros.IntroCarteraCODTO;
import es.gossan.common.dto.app.co.cobros.OperacionConceptosCajaEnum;
import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.app.gs.param.ParamGSDTO;
import es.gossan.common.dto.app.it.ErrorDTO;
import es.gossan.common.dto.app.it.paymefy.InvoiceUpdateRequestDTO;
import es.gossan.common.dto.app.it.paymefy.PaymefyConstantes;
import es.gossan.common.dto.app.sp.incidencias.IncidenciasPasosSPDTO;
import es.gossan.common.dto.mq.ConstantesMQ;
import es.gossan.common.dto.mq.MessageMQDTO;
import es.gossan.common.dto.mq.QueueMQDTO;
import es.gossan.common.dto.mq.messages.MessagePagoManualDTO;
import es.gossan.common.lang.FinalKeyPropertiesEnum;
import es.gossan.common.utils.IUtilsMessages;
import es.gossan.common.utils.UtilsEnum;
import es.gossan.common.utils.formatters.GosFormatter;
import es.gossan.common.utils.security.GosPermisosEnum;
import es.gossan.common.utils.validate.ValidateCCCIBAN;

@Component("collectionCOBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class CollectionCOBusiness implements ICollectionCOBusiness {

    private static final Logger logger = Logger.getLogger(CollectionCOBusiness.class);
    private static final FSync<Long, CollectionsCODTO, IntroCarteraCODTO> pagoSync = new FSync<>();
    private static final FSync<Long, CollectionsCODTO, Long> despSync = new FSync<>();
    private static final FSync<Long, CollectionsCODTO, Double> amortizaSync = new FSync<>();

    @Autowired
    private ContextApp contextApp;
    @Autowired
    private GosSecurity gosSecurity;
    @Autowired
    private IClienteCCBusiness clienteCCBusiness;
    @Autowired
    private ICarteraCOBusiness carteraCOBusiness;
    @Autowired
    private ICanceladoCOBusiness canceladoCOBusiness;
    @Autowired
    private IIntroCarteraCOBusiness introCarteraCOBusiness;
    @Autowired
    private IIncidenciasPasosSPBusiness incidenciasPasosSPBusiness;
    @Autowired
    private IClienteBloqueoCCBusiness clienteBloqueoCCBusiness;
    @Autowired
    private ILogCCBusiness logCCBusiness;
    @Autowired
    private ICabecerasCajaCOBusiness cabecerasCajaCOBusiness;
    @Autowired
    private IOperacionesCajaCOBusiness operacionesCajaCOBusiness;
    @Autowired
    private IFormaPagoCOBusiness formaPagoCOBusiness;
    @Autowired
    private IUtilsMessages utilsMessages;
    @Autowired
    private IParamGSBusiness paramGSBusiness;
    @Autowired
    private IPaymefyBusiness paymefyBusiness;
    @Autowired
    private IMessageMQBusiness messageMQBusiness;
    @Autowired
    private IComunicacionesBusiness comunicacionesBusiness;
    @Autowired
    private ICajasCOBusiness cajasCOBusiness;

    public void init() {
    }

    /**
     * return 1 en caso de exito y 0 en otro caso.
     * 
     * @throws ApiException
     */
    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public Integer bfnDesAplicarPago(CollectionsCODTO dto) throws BusinessException, RuleException, ApiException {
        dto.setCheckBloqueaoCliente(Boolean.TRUE);
        Long res = desaplicarPago(dto);
        return res > 0l ? 1 : res.intValue();
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public Long desaplicarPago(CollectionsCODTO dto, boolean validarBloqueoCliente) throws BusinessException, RuleException, ApiException {
        dto.setCheckBloqueaoCliente(validarBloqueoCliente);
        return desaplicarPago(dto);
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public Integer desaplicarFacturaAbono(CollectionsCODTO dto) throws BusinessException, RuleException, ApiException {

        if (dto != null && dto.getNumfactinterno() != null) {
            IntroCarteraCODTO filtro = new IntroCarteraCODTO(dto.getNumfactinterno());
            filtro.setTipDocum(TipoDocumentoEnum.ABONO.getId());
            List<IntroCarteraCODTO> list = introCarteraCOBusiness.find(filtro);
            if (list != null && list.size() == 1) {
                CollectionsCODTO desaplicadto = new CollectionsCODTO();
                desaplicadto.setCodIntroCartera(list.get(0).getId());
                desaplicadto.setCheckBloqueaoCliente(Boolean.TRUE);
                Long res = desaplicarPago(desaplicadto);
                return res > 0l ? 1 : res.intValue();
            } else {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_COLLECTIONS_DESAPLICAR_ABONO_NO_COBROS));
            }
        } else {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parametros");
        }

    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void desaplicarFactura(CollectionsCODTO dto) throws BusinessException, RuleException, ApiException {
        if (dto != null && dto.getNumfactinterno() != null) {
            IntroCarteraCODTO filtro = new IntroCarteraCODTO(dto.getNumfactinterno());
            filtro.setMovimientosPago(Boolean.TRUE);
            List<IntroCarteraCODTO> list = introCarteraCOBusiness.find(filtro);
            if (list != null && !list.isEmpty()) {
                for (IntroCarteraCODTO ele : list) {
                    CollectionsCODTO desaplicadto = new CollectionsCODTO();
                    desaplicadto.setCodIntroCartera(ele.getId());
                    if (dto.getCheckBloqueaoCliente() == null)
                        desaplicadto.setCheckBloqueaoCliente(Boolean.TRUE);
                    else
                        desaplicadto.setCheckBloqueaoCliente(dto.getCheckBloqueaoCliente());
                    if (desaplicarPago(desaplicadto) < 0) {
                        throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_COLLECTIONS_DESAPLICAR_ABONO_NO_COBROS));
                    }
                }
            }

        }
    }

    @Override
    public int desaplicarPagoDevolucion(final IntroCarteraCODTO dto, final Double cargoPorDevolucion) throws BusinessException {

        int resultado = 0;
        if (dto == null || dto.getCodIntroCartera() == null) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), "Faltan Parametros");
        }
        try {
            Long bfnDes = null;
            CollectionsCODTO collec = new CollectionsCODTO();
            collec.setIndDesaplicacion(dto.getIndDesaplicado());
            collec.setFecDesaplicacion(dto.getFecDesaplicacion());
            collec.setCodIntroCartera(dto.getCodIntroCartera());
            collec.setTxtObservaciones(dto.getTxtObservaciones());
            collec.setCheckBloqueaoCliente(Boolean.FALSE);

            bfnDes = desaplicarPago(collec);

            if (bfnDes != null) {
                if (bfnDes.intValue() > 0) {
                    if (cargoPorDevolucion != null) {
                        CarteraCODTO c = new CarteraCODTO().setIdObject(bfnDes);
                        c.setImpDebe(cargoPorDevolucion);
                        carteraCOBusiness.addCargo(c);
                        IntroCarteraCODTO ic = new IntroCarteraCODTO().setCodIntroCarteraObject(bfnDes);
                        ic.setImpImporte(cargoPorDevolucion);
                        introCarteraCOBusiness.addCargo(ic);
                    }
                    // -- Para poner fec de generacion a la deuda que acabamos de dar por devuelta
                    // desde
                    // el fichero de devoluciones de la N19.
                    // --Lo hacemos si asi lo indica CO_DATOSGENERALES.IND_REMESAR_DEVN19
                    carteraCOBusiness.updateFechaGeneracionCartera(new CarteraCODTO().setIdObject(bfnDes));
                    resultado = 1;
                } else {
                    resultado = bfnDes.intValue();
                }
            }

        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
        return resultado;
    }

    /**
     * Si la caja ya se cerró el pago hay que mantenerlo, pero si la caja está abierta hay que eliminarlo
     * 
     * @param intro
     * @throws BusinessException
     * @throws RuleException
     * @throws ApiException
     */
    private void desaplicarPagoActualizarCaja(IntroCarteraCODTO intro) throws BusinessException, RuleException, ApiException {
        Long codCabeceraCaja = findCabeceraCajaYControlBloqueo();
        if (intro.getCodCabeceraCaja() != null && codCabeceraCaja != null) {
            if (cabecerasCajaCOBusiness.estaCabCajaCerrada(new CabecerasCajaCODTO(intro.getCodCabeceraCaja()))) {

                OperacionesCajaCODTO operacion = new OperacionesCajaCODTO();
                operacion.setImpOperacion(intro.getImpHaber() != null ? intro.getImpHaber() : intro.getImpDebe());
                operacion.setCabecera(cabecerasCajaCOBusiness.findById(new CabecerasCajaCODTO(codCabeceraCaja)));
                operacion.setConcepto(new ConceptosCajaCODTO(OperacionConceptosCajaEnum.ABONO.getValor()));
                operacion.setIndOperacion(IndOperacionCajaEnum.SALIDA.getValor());
                if (!StringUtils.isBlank(intro.getFactura().getNumFactura())) {
                    operacion.setDescription(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_COLLECTIONS_FACTURA_DESAPLICADA)
                            + intro.getFactura().getNumFactura());
                    operacion.setNumFactura(intro.getFactura().getNumFactura());
                } else {
                    operacion.setDescription(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_COLLECTIONS_FACTURA_DESAPLICADA) + "-");
                }
                operacionesCajaCOBusiness.create(operacion);
            } else {
                IntroCarteraCODTO introCarteraUpdate = new IntroCarteraCODTO();
                introCarteraUpdate.setCodIntroCartera(intro.getCodIntroCartera());
                introCarteraUpdate.setCodCabeceraCaja(null);
                introCarteraCOBusiness.actualizarCaja(introCarteraUpdate);
            }
        }
    }

    private void desaplicarPagoIntroCartera(final CollectionsCODTO dto) throws BusinessException {
        IntroCarteraCODTO intro = new IntroCarteraCODTO();
        intro.setCodIntroCartera(dto.getCodIntroCartera());
        intro.setIndDesaplicado(dto.getIndDesaplicacion() != null ? dto.getIndDesaplicacion().longValue() : 1l);
        intro.setFecDesaplicacion(dto.getFecDesaplicacion() != null ? dto.getFecDesaplicacion() : new Date());
        intro.setTxtObsDesaplicado(StringUtils.trim(dto.getTxtObservaciones()));
        introCarteraCOBusiness.updateIntroCarteraDesplicar(intro);
    }

    /**
     * 
     * @param codto
     * @return Long
     * @throws BusinessException
     * @throws RuleException
     * @throws ApiException
     */
    private Long desaplicarPago(final CollectionsCODTO codto) throws BusinessException, RuleException, ApiException {

        Long rst = 0l;

        if (!gosSecurity.tienePermiso(GosPermisosEnum.DESAPLICAR_FACTURA)) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.FALTAN_PERMISOS));
        }

        if (codto != null && codto.getCodIntroCartera() != null) {

            rst = despSync.execute(codto.getCodIntroCartera(), codto, (dto) -> {

                IntroCarteraCODTO intro = new IntroCarteraCODTO();
                intro.setCodIntroCartera(dto.getCodIntroCartera());
                intro = introCarteraCOBusiness.findById(intro);

                // Recuperamos el cliente
                ClienteCCDTO cliente = new ClienteCCDTO(intro.getCodCliente());
                cliente = clienteCCBusiness.findById(cliente);

                // check: obtenemos los datos del cliente y validamos que tenga permisos
                if (Boolean.TRUE.equals(dto.getCheckBloqueaoCliente())
                        && clienteBloqueoCCBusiness.bloqueado(new ClienteBloqueoCCDTO(intro.getCodCliente())) > 0) {
                    throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CODIGO_BARRAS_CLIENTE_BLOQUEADO,
                            String.valueOf((intro.getFactura() == null ? null : intro.getFactura().getId())), String.valueOf(intro.getCodCliente())));
                }

                Long resultado = 0l;

                if (intro.getCodOrigenIntroSubtipo() != null
                        && intro.getCodOrigenIntroSubtipo() == CodigoProcesoPagoSubTipoEnum.IMPORTE_COBRO_ADICIONAL.getId()) {

                    desaplicarPagoActualizarCaja(intro);

                    desaplicarPagoIntroCartera(dto);

                    return resultado;
                } else {
                    // check: esta en deuda
                    Long indDesaplicado = introCarteraCOBusiness
                            .obtenerIndDesaplicado(new IntroCarteraCODTO().setCodIntroCarteraObject(dto.getCodIntroCartera()));
                    if (indDesaplicado != null && indDesaplicado.longValue() == 0) {

                        List<CanceladoCODTO> list = null;
                        CarteraCODTO cartera = null;
                        CanceladoCODTO deudaCancelada = null;

                        // de los dos movimientos que hay en co_cancelado, lo que ha seleccionado el
                        // cliente es pago (lo selec de co_intro_cartera pero se
                        // corresponde con el pago).
                        list = canceladoCOBusiness.obtenerDeudaCancelada(new CanceladoCODTO(dto.getCodIntroCartera()));

                        // check: existen los dos movimientos de pago
                        if (list != null && list.size() == 2) {
                            deudaCancelada = list.get(0);

                            if (deudaCancelada.getCodConcepto() == null
                                    || deudaCancelada.getCodConcepto().longValue() == ConceptoCobroEnum.ABONO.getValue()) {
                                deudaCancelada = list.get(1);
                            }

                            // 1 comprobar que exista
                            cartera = carteraCOBusiness.findById(new CarteraCODTO().setCodIntroCartera(deudaCancelada.getCodIntroCartera()));

                            if (cartera != null && cartera.getId() != null) {
                                // caso existe: hacemos un update de la suma

                                if (cartera.getCodConcepto() != null && cartera.getCodConcepto().longValue() == ConceptoCobroEnum.ABONO.getValue()) {
                                    // caso es un abono o una factura normal pero con codigo concepto abono..
                                    // ha dejado cantidad de deuda
                                    // el importe a desaplicar es introcartera.impDeuda
                                    if (cartera.getImpDebe() != null && cartera.getImpDebe() > 0) {
                                        // comparamos con la cantidad a desaplicar
                                        if (cartera.getImpDebe() > deudaCancelada.getImpDebe()) {
                                            cartera.setImpDebe(cartera.getImpDebe() - deudaCancelada.getImpDebe());
                                            cartera.setImpHaber(0d);
                                        } else {
                                            cartera.setImpHaber(deudaCancelada.getImpDebe() - cartera.getImpDebe());
                                            cartera.setImpDebe(0d);
                                        }
                                    } else {
                                        // hay cantidad a cuenta del cliente
                                        cartera.setImpDebe(0d);
                                        cartera.setImpHaber(cartera.getImpHaber() + deudaCancelada.getImpDebe());
                                    }
                                } else {
                                    // es cargo, el importe a desaplicar es introcartera.impHaber
                                    if (cartera.getImpHaber() != null && cartera.getImpHaber() > 0) {
                                        if (cartera.getImpHaber() > deudaCancelada.getImpHaber()) {
                                            cartera.setImpHaber(cartera.getImpHaber() - deudaCancelada.getImpDebe());
                                            cartera.setImpDebe(0d);
                                        } else {
                                            cartera.setImpHaber(0d);
                                            cartera.setImpDebe(deudaCancelada.getImpDebe() - cartera.getImpHaber());
                                        }
                                    } else {
                                        cartera.setImpHaber(0d);
                                        cartera.setImpDebe(cartera.getImpDebe() + deudaCancelada.getImpHaber());
                                    }

                                }

                                cartera.setImpSaldo(Math.abs((cartera.getImpDebe() != null ? cartera.getImpDebe() : 0d)
                                        - (cartera.getImpHaber() != null ? cartera.getImpHaber() : 0d)));
                                carteraCOBusiness.updateImporte(cartera);
                            } else {
                                // caso no existe se crea
                                cartera = new CarteraCODTO();
                                cartera.setId(deudaCancelada.getCodIntroCartera());
                                cartera.setCodCliente(deudaCancelada.getCodCliente());
                                cartera.setCodAbonado(deudaCancelada.getCodAbonado());
                                cartera.setFactura(new FacturaBIDTO());
                                cartera.getFactura().setId(deudaCancelada.getNumFacInterno());
                                cartera.getFactura().setNumFactura(deudaCancelada.getNumFactura());
                                cartera.setTipDocum(deudaCancelada.getTipDocum());
                                cartera.setCodCentremi(deudaCancelada.getCodCentremi());
                                cartera.setCodConcepto(deudaCancelada.getCodConcepto());
                                if (deudaCancelada.getTipDocum() != null
                                        && deudaCancelada.getTipDocum().longValue() == TipoDocumentoEnum.ABONO.getId()) {
                                    cartera.setImpDebe(0d);
                                    cartera.setImpHaber(deudaCancelada.getImpDebe());
                                    cartera.setImpSaldo(deudaCancelada.getImpDebe());
                                } else {
                                    cartera.setImpDebe(deudaCancelada.getImpDebe());
                                    cartera.setImpHaber(0d);
                                    cartera.setImpSaldo(deudaCancelada.getImpDebe());
                                }
                                cartera.setFecEfectividad(deudaCancelada.getFecEfectividad());
                                cartera.setFecAntiguedad(dto.getFecDesaplicacion() != null ? dto.getFecDesaplicacion() : new Date());
                                cartera.setFecVencimiento(deudaCancelada.getFecVencimiento());

                                cartera.setFecGeneracion(null);
                                cartera.setIndRefinanciacion(deudaCancelada.getIndRefinanciacion());

                                IntroCarteraCODTO movPago = new IntroCarteraCODTO();
                                movPago.setCodIntroCartera(dto.getCodIntroCartera());
                                movPago = introCarteraCOBusiness.findById(movPago);

                                String titular = titular(cliente);
                                if (movPago != null && !StringUtils.isBlank(movPago.getTxtNumformatopago())) {
                                    cartera.setTxtTitular(StringUtils.isBlank(movPago.getTxtTitular()) ? titular : movPago.getTxtTitular());
                                    cartera.setTxtNumformatopago(movPago.getTxtNumformatopago());
                                    cartera.setIndFormapago(movPago.getIndFormapago());
                                } else {
                                    if (cliente != null) {
                                        cartera.setTxtTitular(titular);
                                        cartera.setIndFormapago(cliente.getFormapago().getId());
                                        cartera.setTxtNumformatopago(cliente.getTxtNumformatopago());
                                    }
                                }

                                carteraCOBusiness.create(cartera);
                            }

                            // borramos cancelado
                            canceladoCOBusiness.delete(new CanceladoCODTO().setIdObject(deudaCancelada.getId()));

                            // caso que sea una amorización o abono
                            if ((intro.getCodOrigenIntro().intValue() == CodigoProcesoPagoEnum.AMORTIZACION.getId()
                                    || intro.getCodOrigenIntro().intValue() == CodigoProcesoPagoEnum.ABONO.getId()) && list != null
                                    && list.size() == 2) {
                                CanceladoCODTO abonoCancelado = list.get(0);
                                if (abonoCancelado.getCodConcepto() == null
                                        || abonoCancelado.getCodConcepto().longValue() != ConceptoCobroEnum.ABONO.getValue()) {
                                    abonoCancelado = list.get(1);
                                }
                                cartera = null;
                                // buscamos el abono en cartera.

                                cartera = carteraCOBusiness.findById(new CarteraCODTO().setCodIntroCartera(abonoCancelado.getCodIntroCartera()));
                                if (cartera == null) {
                                    if (intro.getCodRefCartera() != null) {
                                        cartera = carteraCOBusiness.findById(new CarteraCODTO().setCodIntroCartera(intro.getCodRefCartera()));
                                    }
                                    if (cartera == null) {
                                        if (abonoCancelado.getNumFacInterno() != null && abonoCancelado.getNumFacInterno() != 0) {
                                            List<CarteraCODTO> tmpList = carteraCOBusiness
                                                    .find(new CarteraCODTO(new FacturaBIDTO(abonoCancelado.getNumFacInterno())));
                                            if (tmpList != null && !tmpList.isEmpty()) {
                                                cartera = tmpList.get(0);
                                            }
                                        }
                                    }
                                }
                                if (cartera != null) {
                                    cartera.setImpDebe(0d);
                                    cartera.setImpHaber(cartera.getImpHaber() + abonoCancelado.getImpHaber());
                                    cartera.setImpSaldo(cartera.getImpHaber());
                                    carteraCOBusiness.updateImporte(cartera);
                                } else {

                                    // caso no existe se crea
                                    cartera = new CarteraCODTO();
                                    if (intro.getCodOrigenIntro().intValue() == CodigoProcesoPagoEnum.AMORTIZACION.getId()
                                            && intro.getCodRefCartera() != null) {
                                        cartera.setId(intro.getCodRefCartera());
                                    } else {
                                        cartera.setId(abonoCancelado.getCodIntroCartera());
                                    }
                                    cartera.setCodCliente(abonoCancelado.getCodCliente());
                                    cartera.setCodAbonado(abonoCancelado.getCodAbonado());
                                    cartera.setFactura(new FacturaBIDTO());
                                    cartera.getFactura().setId(abonoCancelado.getNumFacInterno());
                                    cartera.getFactura().setNumFactura(abonoCancelado.getNumFactura());
                                    cartera.setCodCentremi(abonoCancelado.getCodCentremi());
                                    cartera.setCodConcepto(abonoCancelado.getCodConcepto());
                                    cartera.setTipDocum(abonoCancelado.getTipDocum());
                                    cartera.setImpDebe(0d);
                                    cartera.setImpHaber(abonoCancelado.getImpDebe());
                                    cartera.setImpSaldo(abonoCancelado.getImpDebe());
                                    cartera.setFecEfectividad(abonoCancelado.getFecEfectividad());
                                    cartera.setFecAntiguedad(abonoCancelado.getFecAntiguedad());
                                    cartera.setFecVencimiento(abonoCancelado.getFecVencimiento());

                                    // GregorianCalendar gc = new GregorianCalendar();
                                    // gc.add(GregorianCalendar.DAY_OF_YEAR, -1);
                                    cartera.setFecGeneracion(null);

                                    if (intro != null && !StringUtils.isBlank(intro.getTxtNumformatopago())) {
                                        cartera.setTxtTitular(intro.getTxtTitular());
                                        cartera.setTxtNumformatopago(intro.getTxtNumformatopago());
                                        cartera.setIndFormapago(intro.getIndFormapago());
                                    } else {
                                        if (cliente != null) {
                                            cartera.setTxtTitular(titular(cliente));
                                            cartera.setIndFormapago(cliente.getFormapago().getId());
                                            cartera.setTxtNumformatopago(cliente.getTxtNumformatopago());
                                        }
                                    }
                                    carteraCOBusiness.create(cartera);

                                }
                            }
                            // fin caso amortización

                            // gestion de cajas...
                            desaplicarPagoActualizarCaja(intro);

                            desaplicarPagoIntroCartera(dto);

                            resultado = cartera.getId();

                        } else {
                            // no se puede desaplicar
                            resultado = -1l;
                        }

                        LogCCDTO log = new LogCCDTO();
                        log.setClass(CollectionCOBusiness.class);
                        if (cartera != null && cartera.getCodCliente() != null) {
                            log.setCodCliente(String.valueOf(cartera.getCodCliente()));
                        } else {
                            log.setCodCliente(String.valueOf(dto.getCodCliente()));
                        }
                        log.setTxtOperacion(LogCCBusiness.OPERACION.DESAPLICAR.name());
                        log.setDescription(
                                "[c intro cartera: " + String.valueOf(dto.getCodIntroCartera()) + "] RESULTADO:  " + String.valueOf(resultado));
                        logCCBusiness.create(log);
                    }
                    return resultado;
                }
            });

        }

        return rst;
    }

    private String titular(ClienteCCDTO cliente) {
        StringBuilder titular = new StringBuilder();
        if (cliente != null) {
            if (!StringUtils.isBlank(cliente.getTxtNombre())) {
                titular.append(cliente.getTxtNombre());
            }
            if (!StringUtils.isBlank(cliente.getTxtApellido())) {
                titular.append(" ").append(cliente.getTxtApellido());
            }
            if (!StringUtils.isBlank(cliente.getTxtLastApellido())) {
                titular.append(" ").append(cliente.getTxtLastApellido());
            }
        }
        return titular.toString();
    }

    @Transactional(rollbackFor = BusinessInternalException.class)
    public Long ingresoACuenta(CollectionsCODTO dtoCO) throws BusinessException, RuleException {
        Long codIntroCartera = null;
        if (dtoCO != null && dtoCO.getImporte() != null) {

            // finalmente preparamos la nueva deuda.
            IntroCarteraCODTO intro = new IntroCarteraCODTO();
            intro.setCodAbonado(null);
            intro.setCodCabeceraCaja(null);
            intro.setCodCliente(dtoCO.getCodCliente());
            intro.setCodIncidencia(null);
            intro.setCodOrigenIntro((long) CodigoProcesoPagoEnum.INGRESO_A_CUENTA.getId());

            if (dtoCO.getCodProcesoSubtipo() == null) {
                if (dtoCO.getCodProceso() == CodigoProcesoPagoEnum.PAGO_MANUAL.getId()) {
                    intro.setCodOrigenIntroSubtipo((long) CodigoProcesoPagoSubTipoEnum.PAGO_EFECTIVO.getId());
                } else if (dtoCO.getCodProceso() == CodigoProcesoPagoEnum.PAGO_TARJETA.getId()) {
                    intro.setCodOrigenIntroSubtipo((long) CodigoProcesoPagoSubTipoEnum.PAGO_TARJETA.getId());
                } else if (dtoCO.getCodProceso() == CodigoProcesoPagoEnum.PAGO_TRANSFERENCIA.getId()) {
                    intro.setCodOrigenIntroSubtipo((long) CodigoProcesoPagoSubTipoEnum.PAGO_TRANSFERENCIA.getId());
                } else if (dtoCO.getCodProceso() == CodigoProcesoPagoEnum.PAGO_CHEQUE.getId()) {
                    intro.setCodOrigenIntroSubtipo((long) CodigoProcesoPagoSubTipoEnum.PAGO_CHEQUE.getId());
                } else if (dtoCO.getCodProceso() == CodigoProcesoPagoEnum.STRIPE.getId()) {
                    intro.setCodOrigenIntroSubtipo((long) CodigoProcesoPagoSubTipoEnum.STRIPE.getId());
                } else if (dtoCO.getCodProceso() == CodigoProcesoPagoEnum.PAYPAL.getId()) {
                    intro.setCodOrigenIntroSubtipo((long) CodigoProcesoPagoSubTipoEnum.PAYPAL.getId());
                } else if (dtoCO.getCodProceso() == CodigoProcesoPagoEnum.PAYME.getId()) {
                    intro.setCodOrigenIntroSubtipo((long) CodigoProcesoPagoSubTipoEnum.PAYME.getId());
                }
            } else {
                intro.setCodOrigenIntroSubtipo((long) dtoCO.getCodProcesoSubtipo());
            }

            intro.setCodRemesa(null);
            intro.setFactura(new FacturaBIDTO());
            intro.getFactura().setId(-9999999999l);
            intro.setFecDesaplicacion(null);
            intro.setFecIntro(new Date());
            intro.setTipDocum(TipoDocumentoEnum.ABONO.getId());
            intro.setImpDebe(0d);
            intro.setImpHaber(Math.abs(dtoCO.getImporte()));
            intro.setImpImporte(intro.getImpHaber());

            intro.setIndContable(null);
            intro.setIndDesaplicado(0l);
            intro.setIndFormapago(dtoCO.getCodFormaPago());
            intro.setTxtNumformatopago(dtoCO.getTxtFormaPago());
            intro.setIndRefinanciacion(0l);
            intro.setTxtFicheroConta(null);
            intro.setTxtObservaciones(dtoCO.getTxtObservaciones());

            CarteraCODTO cartera = new CarteraCODTO();

            cartera.setCodCliente(dtoCO.getCodCliente());
            cartera.setCodAbonado(null);
            // compartimos la referencia con intro_cartera
            cartera.setFactura(intro.getFactura());

            cartera.setTipDocum(intro.getTipDocum());
            cartera.setCodCentremi(null);
            cartera.setCodConcepto(ConceptoCobroEnum.CARGO.getValue());
            cartera.setImpDebe(0d);
            cartera.setImpHaber(intro.getImpHaber());
            cartera.setImpSaldo(intro.getImpHaber());

            cartera.setFecAntiguedad(new Date());
            cartera.setFecGeneracion(new Date());

            cartera.setTxtTitular(dtoCO.getTitular());

            cartera.setIndFormapago(dtoCO.getCodFormaPago());
            cartera.setTxtNumformatopago(dtoCO.getTxtFormaPago());

            intro.setFecIntro(new Date());
            cartera.setFecEfectividad(intro.getFecIntro());
            cartera.setFecGeneracion(intro.getFecIntro());
            cartera.setFecVencimiento(intro.getFecIntro());

            if (intro.getCodOrigenIntroSubtipo().intValue() == CodigoProcesoPagoSubTipoEnum.PAGO_EFECTIVO.getId()) {
                intro.setCodCabeceraCaja(findCabeceraCajaYControlBloqueo());
            } else {
                intro.setCodCabeceraCaja(null);
            }

            try {
                intro.getFactura().setNumFactura("");
                intro.getFactura().setId(0l);

                introCarteraCOBusiness.create(intro);
                cartera.setId(intro.getCodIntroCartera());
                cartera.getFactura().setNumFactura(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GESTION_COBROS_ERROR_AMORTIZAR_OP));
                carteraCOBusiness.create(cartera);
                codIntroCartera = cartera.getId();
            } catch (RuleException | ApiException re) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), re);
            }

            LogCCDTO log = new LogCCDTO();
            log.setClass(CollectionCOBusiness.class);
            log.setCodCliente(String.valueOf(dtoCO.getCodCliente()));
            log.setTxtOperacion(LogCCBusiness.OPERACION.INGRESO_A_CUENTA.name());
            log.setDescription("Ingreso a Cuenta [ codIntro: " + String.valueOf(cartera.getId()) + "] ");
            try {
                logCCBusiness.create(log);
            } catch (Exception e) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
            }
        }
        return codIntroCartera;
    }

    /**
     * Cuando el usuario decide amortizar una deuda el sistema intentan buscar el abono de esa deuda, si existe y se ajusta a la cantidad se realiza
     * se paga y se mete en cartera, si no se hace un pago de esa parte y se busca en el resto de abonos pendietes para ir pagando, cada abono produce
     * un pago de la deuda.
     * 
     * Las amortizaciones no van a caja.
     * 
     * @param dtoCO
     *            {codIntroCartera, codCliente, ?numfactinterno, ?numFact, ?soloAbonoFactura, ?tipDocum, ?txtObservaciones)
     * @return Double Devuelve el importe amortizado
     * @throws BusinessException
     */
    @Transactional(rollbackFor = BusinessInternalException.class)
    public Double amortizar(CollectionsCODTO dtoCO) throws BusinessException {
        Double importeAmortizado = 0d;

        try {
            if (dtoCO != null && dtoCO.getCodIntroCartera() != null) {
                importeAmortizado = amortizaSync.execute(dtoCO.getCodIntroCartera(), dtoCO, (noUse) -> {
                    CarteraCODTO deuda = null;
                    IntroCarteraCODTO intro = null;
                    StringBuilder sbuild = new StringBuilder();
                    Double impDeudaInicial = null;
                    Double impDeuda = null;

                    dtoCO.setCodProceso(CodigoProcesoPagoEnum.AMORTIZACION.getId());

                    try {
                        deuda = carteraCOBusiness.findById(new CarteraCODTO().setCodIntroCartera(dtoCO.getCodIntroCartera()));
                    } catch (RuleException re) {
                        throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), re);
                    }

                    // comprobar que es un deuda en cartera
                    if (deuda != null && deuda.getImpDebe() != null && deuda.getImpDebe() > 0) {
                        // buscar en cartera abonos pendientes (obtener listado ordenado por fecha)
                        // (Primero intentar anular con la factura)
                        // carteraCOBusiness.
                        impDeudaInicial = deuda.getImpDebe();
                        impDeuda = deuda.getImpDebe();
                        CarteraCODTO abonoDeuda = null;

                        List<CarteraCODTO> listAbonos = null;
                        if (deuda.getFactura() != null && deuda.getFactura().getId() != null) {
                            listAbonos = carteraCOBusiness.obtenerAbonoCarteraPorIDFactura(deuda);
                            if (listAbonos != null && !listAbonos.isEmpty())
                                abonoDeuda = listAbonos.get(0);

                            if (abonoDeuda != null && abonoDeuda.getImpHaber() != null && abonoDeuda.getImpHaber() > 0) {
                                impDeuda = impDeuda - abonoDeuda.getImpHaber();
                                sbuild.append(abonoDeuda.getFactura() != null && !StringUtils.isBlank(abonoDeuda.getFactura().getNumFactura())
                                        ? abonoDeuda.getFactura().getNumFactura()
                                        : "");
                            }
                        }

                        // importe abono es sufuciente
                        if (impDeuda == 0) {
                            // 2 Insertamos en co_intro
                            intro = genIntroCarteraAmortizar(dtoCO, abonoDeuda);
                            introCarteraCOBusiness.create(intro);
                            carteraCOBusiness.deleteByIntroCartera(abonoDeuda);
                            carteraCOBusiness.deleteByIntroCartera(deuda);
                            Long nejecucion = canceladoCOBusiness.obtenerNumEjecucion();
                            canceladoCOBusiness.create(genIntroCanceladoAmortizar(intro, nejecucion));
                            canceladoCOBusiness.create(genCanceladoAmortizar(deuda, nejecucion));
                        } else {
                            if (impDeuda < 0) { // sobra importe del abono de la factura

                                carteraCOBusiness.deleteByIntroCartera(deuda);
                                abonoDeuda.setImpDebe(0d);
                                abonoDeuda.setImpHaber(abonoDeuda.getImpHaber() - deuda.getImpDebe());
                                abonoDeuda.setImpSaldo(abonoDeuda.getImpHaber());
                                carteraCOBusiness.updateImporte(abonoDeuda);

                                abonoDeuda.setImpDebe(0d);
                                abonoDeuda.setImpHaber(deuda.getImpDebe());
                                abonoDeuda.setImpSaldo(deuda.getImpDebe());
                                intro = genIntroCarteraAmortizar(dtoCO, abonoDeuda);
                                introCarteraCOBusiness.create(intro);

                                // preparamos para cancelado
                                Long nejecucion = canceladoCOBusiness.obtenerNumEjecucion();
                                canceladoCOBusiness.create(genIntroCanceladoAmortizar(intro, nejecucion));
                                canceladoCOBusiness.create(genCanceladoAmortizar(deuda, nejecucion));
                            } else {
                                // no existe el abono o la deuda es mayor, se buscará en otros abonos para
                                // completar la operación

                                if (abonoDeuda != null) {
                                    // da igual de lo que sea de la deuda es superior y se paga lo q tiene el abono,
                                    // el resto está en impDeuda
                                    carteraCOBusiness.deleteByIntroCartera(abonoDeuda);
                                    // carteraCOBusiness.delete(deuda); --> no se borrará de cartera hasta que
                                    // impDeuda sea 0<=
                                    listAbonos.remove(abonoDeuda);

                                    intro = genIntroCarteraAmortizar(dtoCO, abonoDeuda);
                                    introCarteraCOBusiness.create(intro);

                                    Long nejecucion = canceladoCOBusiness.obtenerNumEjecucion();
                                    canceladoCOBusiness.create(genIntroCanceladoAmortizar(intro, nejecucion));
                                    deuda.setImpDebe(abonoDeuda.getImpHaber());
                                    deuda.setImpSaldo(abonoDeuda.getImpHaber());
                                    canceladoCOBusiness.create(genCanceladoAmortizar(deuda, nejecucion));
                                }

                                if (!Boolean.TRUE.equals(dtoCO.getSoloAbonoFactura())) {
                                    List<CarteraCODTO> abonos = new ArrayList<CarteraCODTO>();

                                    if (dtoCO.getTipDocum() != null
                                            && TipoDocumentoEnum.OTRA_LINEA_FACTURACION.getId() == dtoCO.getTipDocum().longValue()) {
                                        abonos = carteraCOBusiness
                                                .obtenerDarkSideCarteraPorCliente(new CarteraCODTO().setCodClienteObject(dtoCO.getCodCliente()));
                                    } else {
                                        abonos = carteraCOBusiness
                                                .obtenerAbonoCarteraPorCliente(new CarteraCODTO().setCodClienteObject(dtoCO.getCodCliente()));
                                    }

                                    if (listAbonos != null && !listAbonos.isEmpty())
                                        abonos.addAll(0, listAbonos);

                                    if (abonos != null && !abonos.isEmpty()) {
                                        double cantidadPendiente = 0d;
                                        for (CarteraCODTO item : abonos) {
                                            cantidadPendiente = impDeuda - item.getImpHaber();
                                            if (cantidadPendiente == 0) {
                                                // paga la deuda justo
                                                carteraCOBusiness.deleteByIntroCartera(item);

                                                intro = genIntroCarteraAmortizar(dtoCO, item);
                                                introCarteraCOBusiness.create(intro);

                                                Long nejecucion = canceladoCOBusiness.obtenerNumEjecucion();
                                                canceladoCOBusiness.create(genIntroCanceladoAmortizar(intro, nejecucion));
                                                deuda.setImpDebe(impDeuda);
                                                deuda.setImpSaldo(0d);
                                                canceladoCOBusiness.create(genCanceladoAmortizar(deuda, nejecucion));
                                                impDeuda = 0d;
                                                break;
                                            } else {
                                                if (cantidadPendiente > 0) {
                                                    // falta mas importe por abonar
                                                    carteraCOBusiness.deleteByIntroCartera(item);

                                                    intro = genIntroCarteraAmortizar(dtoCO, item);
                                                    introCarteraCOBusiness.create(intro);

                                                    Long nejecucion = canceladoCOBusiness.obtenerNumEjecucion();
                                                    canceladoCOBusiness.create(genIntroCanceladoAmortizar(intro, nejecucion));
                                                    deuda.setImpDebe(item.getImpHaber());
                                                    deuda.setImpSaldo(item.getImpHaber());
                                                    canceladoCOBusiness.create(genCanceladoAmortizar(deuda, nejecucion));
                                                    impDeuda = cantidadPendiente;
                                                } else {
                                                    // sobra importe

                                                    item.setImpDebe(0d);
                                                    item.setImpHaber(item.getImpHaber() - impDeuda);
                                                    item.setImpSaldo(item.getImpHaber());
                                                    carteraCOBusiness.updateImporte(item);

                                                    // preparamos para introcartera
                                                    item.setImpHaber(impDeuda);
                                                    item.setImpDebe(0d);
                                                    intro = genIntroCarteraAmortizar(dtoCO, item);
                                                    introCarteraCOBusiness.create(intro);

                                                    Long nejecucion = canceladoCOBusiness.obtenerNumEjecucion();
                                                    canceladoCOBusiness.create(genIntroCanceladoAmortizar(intro, nejecucion));
                                                    deuda.setImpDebe(impDeuda);
                                                    deuda.setImpHaber(0d);
                                                    deuda.setImpSaldo(impDeuda);
                                                    canceladoCOBusiness.create(genCanceladoAmortizar(deuda, nejecucion));
                                                    impDeuda = 0d;
                                                    break;
                                                }
                                            }

                                        }
                                    }
                                }
                                if (impDeuda <= 0) {
                                    carteraCOBusiness.deleteByIntroCartera(deuda);
                                } else {
                                    deuda.setImpDebe(impDeuda);
                                    deuda.setImpSaldo(impDeuda);
                                    carteraCOBusiness.updateImporte(deuda);
                                }
                            }
                        }

                        LogCCDTO log = new LogCCDTO();
                        log.setClass(CollectionCOBusiness.class);
                        log.setCodCliente(String.valueOf(dtoCO.getCodCliente()));
                        log.setTxtOperacion(LogCCBusiness.OPERACION.AMORTIZAR.name());
                        log.setDescription("[ cliente: " + String.valueOf(dtoCO.getCodCliente()) + "; cic:"
                                + String.valueOf(dtoCO.getCodIntroCartera()) + "; nf:" + String.valueOf(dtoCO.getNumfactinterno()) + "] ");
                        try {
                            logCCBusiness.create(log);
                        } catch (Exception e) {
                            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
                        }
                    }

                    double impAmortizado;

                    if (impDeuda == null) {
                        impAmortizado = 0d;
                    } else if (impDeuda <= 0) {
                        impAmortizado = impDeudaInicial;
                    } else {
                        impAmortizado = impDeudaInicial - impDeuda;
                    }

                    if (impAmortizado > 0)
                        createMessagePago(dtoCO, deuda);

                    return impAmortizado;
                });
            }

            return importeAmortizado;
        } catch (BusinessException e) {
            throw e;
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }

    }

    /**
     * @param dtoCO
     * @param cartera
     * @return
     */
    private IntroCarteraCODTO genIntroCarteraAmortizar(CollectionsCODTO dtoCO, CarteraCODTO cartera) {
        IntroCarteraCODTO intro = new IntroCarteraCODTO();

        intro.setCodCliente(cartera.getCodCliente() != null ? cartera.getCodCliente() : 0l);
        intro.setCodAbonado(cartera.getCodAbonado() != null ? cartera.getCodAbonado() : 0l);
        if (cartera.getFactura() != null) {
            intro.setFactura(cartera.getFactura());
        } else {
            intro.setFactura(new FacturaBIDTO());
            intro.getFactura().setId(null);
            intro.getFactura().setNumFactura(null);
        }

        intro.setCodRefCartera(cartera.getId());
        intro.setCodOrigenIntro((long) CodigoProcesoPagoEnum.AMORTIZACION.getId());
        intro.setTipDocum(cartera.getTipDocum());
        intro.setImpDebe(0d);
        // uno de los dos siempre será 0
        intro.setImpHaber(Math.abs(cartera.getImpDebe() - cartera.getImpHaber()));
        intro.setImpImporte(cartera.getImpHaber());
        intro.setIndFormapago(cartera.getIndFormapago());
        intro.setIndDesaplicado(0l);
        intro.setIndRefinanciacion(0l);

        intro.setTxtObservaciones(dtoCO.getTxtObservaciones());
        intro.setNumFacturaAbonada(!StringUtils.isBlank(dtoCO.getNumFact()) ? dtoCO.getNumFact() : "");

        GosUserDTO user = contextApp.getUser();
        if (user != null) {
            intro.setUsuario(user.getUsername());
        }

        intro.setFecIntro(new Date());
        intro.setCodCabeceraCaja(null);
        return intro;
    }

    private CanceladoCODTO genCanceladoAmortizar(CarteraCODTO deuda, Long numEjecucion) {
        CanceladoCODTO cancelado = new CanceladoCODTO(deuda.getId());
        cancelado.setId(numEjecucion);
        cancelado.setCodCliente(deuda.getCodCliente());
        cancelado.setCodAbonado(deuda.getCodAbonado());
        if (deuda.getFactura() != null) {
            cancelado.setNumFacInterno(deuda.getFactura().getId());
            cancelado.setNumFactura(deuda.getFactura().getNumFactura());
        } else {
            cancelado.setNumFacInterno(null);
            cancelado.setNumFactura(null);
        }
        cancelado.setTipDocum(deuda.getTipDocum());
        cancelado.setCodConcepto(ConceptoCobroEnum.CARGO.getValue());
        cancelado.setIndRefinanciacion(deuda.getIndRefinanciacion());
        cancelado.setImpDebe(deuda.getImpDebe());
        cancelado.setImpHaber(deuda.getImpDebe());
        cancelado.setImpSaldo(0d);
        cancelado.setFecEfectividad(new Date());
        cancelado.setFecAntiguedad(new Date());
        cancelado.setFecVencimiento(new Date());
        cancelado.setFecPago(new Date());
        return cancelado;
    }

    private CanceladoCODTO genIntroCanceladoAmortizar(IntroCarteraCODTO deuda, Long numEjecucion) {
        CanceladoCODTO cancelado = new CanceladoCODTO(deuda.getCodIntroCartera());
        cancelado.setId(numEjecucion);
        cancelado.setCodCliente(deuda.getCodCliente());
        cancelado.setCodAbonado(deuda.getCodAbonado());
        if (deuda.getFactura() != null) {
            cancelado.setNumFacInterno(deuda.getFactura().getId());
            cancelado.setNumFactura(deuda.getFactura().getNumFactura());
        } else {
            cancelado.setNumFacInterno(null);
            cancelado.setNumFactura(null);
        }
        cancelado.setTipDocum(deuda.getTipDocum());
        cancelado.setCodConcepto(ConceptoCobroEnum.ABONO.getValue());
        cancelado.setImpDebe(deuda.getImpHaber());
        cancelado.setImpHaber(deuda.getImpHaber());
        cancelado.setImpSaldo(0d);
        cancelado.setFecEfectividad(new Date());
        cancelado.setFecAntiguedad(new Date());
        cancelado.setFecVencimiento(new Date());
        cancelado.setFecPago(new Date());
        return cancelado;
    }

    @Transactional(rollbackFor = BusinessInternalException.class)
    public Double refinanciarDeuda(CollectionsCODTO dto) throws BusinessException, RuleException {
        Double resultado = null;
        try {
            synchronized (this.getClass()) {

                if (dto != null && dto.getDeuda() != null && !dto.getDeuda().isEmpty() && dto.getNumMeses() != null) {

                    FormaPagoCODTO formapago = formaPagoCOBusiness.findById(new FormaPagoCODTO(dto.getCodFormaPago()));
                    if (formapago == null) {
                        throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO,
                                utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_BUSINESS_CARTERA_FIELD_FORMA_PAGO)));
                    }

                    if (formapago.getCodBancoN19() != null && formapago.getCodN19().intValue() > 0
                            && (StringUtils.isBlank(dto.getTxtFormaPago()) || !ValidateCCCIBAN.instance.validarIBAN(dto.getTxtFormaPago()))) {
                        throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "NCC"));
                    }

                    Double total = 0.0;
                    StringBuilder sbuild = new StringBuilder();

                    // SELECT CO_SEQ_REFINANCIACION.NEXTVAL INTO co_seq FROM dual
                    Long codigoRefinanciacion = carteraCOBusiness.obtenerIdentificadorRefinanciacion();

                    for (CarteraCODTO c : dto.getDeuda()) {
                        // recuperar el importe
                        c = carteraCOBusiness.findById(c);
                        if (c == null)
                            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_FAIL));

                        total += c.getImpDebe();
                        sbuild.append(String.valueOf(c.getId())).append(", ");
                        introCarteraCOBusiness.updateRefinanciacion(
                                new IntroCarteraCODTO().setCodIntroCarteraObject(c.getId()).setIndRefinanciacionObject(codigoRefinanciacion));
                        carteraCOBusiness.deleteByIntroCartera(c);

                        avanzarIncidencia(c);
                    }

                    // finalmente preparamos la nueva deuda.
                    IntroCarteraCODTO intro = new IntroCarteraCODTO();
                    intro.setCodAbonado(null);
                    intro.setCodCabeceraCaja(null);
                    intro.setCodCliente(dto.getCodCliente());
                    intro.setCodIncidencia(null);
                    intro.setCodOrigenIntro((long) CodigoProcesoPagoEnum.REFINANCIACION.getId());
                    intro.setCodRemesa(null);
                    intro.setFactura(new FacturaBIDTO());
                    intro.setFecDesaplicacion(null);
                    intro.setFecIntro(new Date());
                    intro.setTipDocum(TipoDocumentoEnum.NO_FACTURABLE.getId());
                    intro.setImpDebe((double) Math.round((total / dto.getNumMeses()) * 100) / 100);
                    intro.setImpHaber(0d);
                    intro.setImpImporte(intro.getImpDebe());

                    intro.setIndContable(null);
                    intro.setIndDesaplicado(0l);
                    intro.setIndFormapago(dto.getCodFormaPago());
                    intro.setTxtNumformatopago(dto.getTxtFormaPago());
                    intro.setIndRefinanciacion(0l);
                    intro.setTxtFicheroConta(null);
                    intro.setTxtObservaciones(null);

                    CarteraCODTO cartera = new CarteraCODTO();

                    cartera.setCodCliente(dto.getCodCliente());
                    cartera.setCodAbonado(null);
                    // compartimos la referencia con intro_cartera
                    cartera.setFactura(intro.getFactura());
                    cartera.setTipDocum(intro.getTipDocum());
                    cartera.setCodCentremi(null);
                    cartera.setCodConcepto(ConceptoCobroEnum.CARGO.getValue());
                    cartera.setImpDebe(intro.getImpDebe());
                    cartera.setImpHaber(0d);
                    cartera.setImpSaldo(cartera.getImpDebe());

                    cartera.setFecAntiguedad(new Date());
                    cartera.setFecGeneracion(new Date());

                    cartera.setTxtTitular(dto.getTitular());

                    cartera.setIndFormapago(dto.getCodFormaPago());
                    cartera.setTxtNumformatopago(dto.getTxtFormaPago());
                    cartera.setIndRefinanciacion(codigoRefinanciacion);

                    GregorianCalendar gc = new GregorianCalendar();
                    gc.setTime(dto.getFecIni());
                    for (int i = 0; i < dto.getNumMeses(); i++) {
                        // factura id <= SELECT bi_seq_num_factinterno.NEXTVAL INTO v_factinterno FROM
                        // dual;

                        if (i == dto.getNumMeses() - 1) {
                            intro.setImpDebe((double) Math.round((total - (intro.getImpDebe() * (dto.getNumMeses() - 1))) * 100) / 100);
                            intro.setImpImporte(intro.getImpDebe());
                            cartera.setImpDebe(intro.getImpDebe());
                            cartera.setImpSaldo(intro.getImpDebe());
                        }

                        if (i > 0) {
                            gc.add(GregorianCalendar.MONTH, +1);
                        }
                        intro.setFecIntro(UtilsEnum.instance.limpiarFecha(gc.getTime()));
                        cartera.setFecEfectividad(intro.getFecIntro());
                        cartera.setFecGeneracion(intro.getFecIntro());
                        cartera.setFecVencimiento(intro.getFecIntro());

                        intro.getFactura().setNumFactura(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_COLLECTIONS_TEXTO_REFINANCIACION,
                                String.valueOf(codigoRefinanciacion), String.valueOf(i + 1), String.valueOf(dto.getNumMeses())));

                        introCarteraCOBusiness.create(intro);
                        cartera.setId(intro.getCodIntroCartera());
                        carteraCOBusiness.create(cartera);
                    }
                    intro = null;
                    cartera = null;
                    gc = null;

                    LogCCDTO log = new LogCCDTO();
                    log.setClass(CollectionCOBusiness.class);
                    log.setCodCliente(String.valueOf(dto.getCodCliente()));
                    log.setTxtOperacion(LogCCBusiness.OPERACION.REFINANCIAR.name());
                    log.setDescription("Refinanciar [ nf: " + sbuild.toString() + "; fpago:"
                            + (dto.getCodFormaPago() != null ? String.valueOf(dto.getCodFormaPago()) : "null") + "; ccc:"
                            + (StringUtils.isBlank(dto.getTxtFormaPago()) ? dto.getTxtFormaPago() : "null") + "] ");
                    try {
                        logCCBusiness.create(log);
                    } catch (Exception e) {
                        throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
                    }
                }
            }
        } catch (RuleException e) {
            throw e;
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                    new Exception(dto != null ? UtilsEnum.instance.toStringObject(dto) : " dto <- null", e));
        }

        return resultado;
    }

    private void paymefy(CollectionsCODTO dto, CarteraCODTO cartera) throws BusinessException, RuleException {
        InvoiceUpdateRequestDTO invoiceUpdateRequest;

        ErrorDTO err;
        ParamGSDTO param;
        Double deuda;
        Long customerId;

        param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.PAYMEFY_GOSBILLING);
        if (param == null || StringUtils.isBlank(param.getValor())) {
            return;
        }

        if (dto.getCodProceso() == CodigoProcesoPagoEnum.PAGO_BANCARIO.getId() || dto.getCodProceso() == CodigoProcesoPagoEnum.PAYME.getId()) {
            return;
        }

        if (!gosSecurity.tienePermiso(GosPermisosEnum.PAGO_MANUAL_NOTIFICAR_PAYMEFY)) {
            return;
        }

        // Verificamos si la serie de facturación está en la lista negra, si es así finalizamos el proceso
        param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.PAGO_MANUAL_NOTIFICAR_PAYMEFY_SERIES_FACTURACION_LISTA_NEGRA);
        if (param != null) {
            String[] valorMultiple = param.getValorMultiple();

            if (valorMultiple != null) {
                List<Long> seriesFacturacionListaNegra = new ArrayList<>();

                for (String valor : valorMultiple) {
                    seriesFacturacionListaNegra.add(Long.parseLong(valor.trim()));
                }

                if (cartera.getId() != null) {
                    NumSerieBIDTO serie = null;

                    // Si la factura está informada obtenemos la serie de esta, en otro caso la obtenemos del cliente
                    if (cartera.getFactura() != null && cartera.getFactura().getNumSerieBIDTO() != null) {
                        serie = cartera.getFactura().getNumSerieBIDTO();
                    } else {
                        ClienteCCDTO cliente = clienteCCBusiness.findById(new ClienteCCDTO(cartera.getCodCliente()));
                        serie = cliente.getNumSerie();
                    }

                    if (!seriesFacturacionListaNegra.isEmpty() && serie != null && seriesFacturacionListaNegra.contains(serie.getId())) {
                        return;
                    }
                }
            }
        }

        param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.PAYMEFY);
        if (param != null && !StringUtils.isBlank(param.getValor())) {

            customerId = Long.parseLong(param.getValor());

            invoiceUpdateRequest = new InvoiceUpdateRequestDTO();
            invoiceUpdateRequest.setCustomerId(customerId);
            invoiceUpdateRequest.setInvoiceId(cartera.getId());

            deuda = (double) Math.round((cartera.getImpSaldo() - dto.getImporte()) * GosFormatter.Numerics.Redondeo.DOS_DECIMALES)
                    / GosFormatter.Numerics.Redondeo.DOS_DECIMALES;

            if (deuda > 0) { // Actualizo la deuda
                invoiceUpdateRequest.setAmount(deuda);
            } else { // Doy la duda por pagada

                if (dto.getCodProceso() == CodigoProcesoPagoEnum.PAGO_MANUAL.getId()) {
                    invoiceUpdateRequest.setStatus(PaymefyConstantes.InvoiceStatus.STOP_CLAIM.name());
                } else if (dto.getCodProceso() == CodigoProcesoPagoEnum.PAGO_TARJETA.getId()) {
                    invoiceUpdateRequest.setStatus(PaymefyConstantes.InvoiceStatus.PAID.name());
                    invoiceUpdateRequest.setPaymentMethod(PaymefyConstantes.InvoicePaymentMethod.CREDIT_CARD.name());
                } else if (dto.getCodProceso() == CodigoProcesoPagoEnum.PAGO_TRANSFERENCIA.getId()) {
                    invoiceUpdateRequest.setStatus(PaymefyConstantes.InvoiceStatus.PAID.name());
                    invoiceUpdateRequest.setPaymentMethod(PaymefyConstantes.InvoicePaymentMethod.BANK_TRANSFER.name());
                } else {
                    invoiceUpdateRequest.setStatus(PaymefyConstantes.InvoiceStatus.PAID.name());
                    invoiceUpdateRequest.setPaymentMethod(PaymefyConstantes.InvoicePaymentMethod.OTHER.name());
                }

                invoiceUpdateRequest.setComments(dto.getTxtObservaciones());
            }

            err = paymefyBusiness.invoiceUpdate(invoiceUpdateRequest);

            if (err.getError()) {
                // En Parlmen inicialmente se notificafa el numFactInterno y después se cambió al codIntroCartera
                // Si se produce un error a la hora de notificar el cod intro cartera intentamos enviar el numFactInterno
                if (dto.getNumfactinterno() != null) {
                    param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.PARLEM_NUM_FACTINTERNO_NOTIFICACION_PAYMEFY);
                    if (param != null && !StringUtils.isBlank(param.getValor()) && dto.getNumfactinterno() > Long.parseLong(param.getValor())) {

                        invoiceUpdateRequest.setInvoiceId(dto.getNumfactinterno());

                        err = paymefyBusiness.invoiceUpdate(invoiceUpdateRequest);

                        if (err.getError()) {
                            throw new RuleException(err.sumary());
                        }
                    } else {
                        throw new RuleException(err.sumary());
                    }
                } else {
                    throw new RuleException(err.sumary());
                }
            }
        }
    }

    /**
     * 1- PAso Cobros 2 - Ajustes Interno 3 - Pagos manuales 4 - pago bancario 5 - pago por tarjeta
     * 
     * @throws ApiException
     */
    @Transactional(rollbackFor = BusinessInternalException.class)
    public Integer vfnPagos(CollectionsCODTO dto) throws BusinessException, RuleException, ApiException {

        // REVISAR LA DESAPLICACIÓN CUANDO AMORTICEMOS CON LA FUNCION DEL PAGO!!!!!
        // IMPORTANTE, AL DESPLICAR TENEMSO QUE TENER ENE CUENTA LOS CASOS EN
        // LOS QUE SE HALLA AMORTIZADO
        IntroCarteraCODTO introCartera = null;

        // si no se indica por defecto check bloqueo cliente
        if (dto.getCheckBloqueaoCliente() == null) {
            dto.setCheckBloqueaoCliente(Boolean.TRUE);
        }

        // if (dto.getCodProceso().intValue() == CodigoProcesoPagoEnum.PAGO_TARJETA.getId() &&
        // !gosSecurity.tienePermiso(GosPermisosEnum.PASARELA_PAGO))
        // throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.FALTAN_PERMISOS));

        logger.info("Inicio PAGO ##################################################################################### ");
        if (dto != null && dto.getCodIntroCartera() != null && dto.getImporte() != null) {
            logger.info("COD PAGO [" + String.valueOf(dto.getCodIntroCartera()) + "]");
            logger.info("### validaciones....");

            if (Boolean.TRUE.equals(dto.getCheckBloqueaoCliente())) {
                if (dto.getCodCliente() != null) {
                    if (clienteBloqueoCCBusiness.bloqueado(new ClienteBloqueoCCDTO(dto.getCodCliente())) > 0) {
                        throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CODIGO_BARRAS_CLIENTE_BLOQUEADO,
                                dto.getNumfactinterno() != null ? String.valueOf(dto.getNumfactinterno()) : "null",
                                String.valueOf(dto.getCodCliente())));
                    }
                } else {
                    logger.warn("No se puede validar el bloqueo cliente, codigo de cliente a null......... NUM FACT INTERNO: "
                            + dto.getNumfactinterno() != null ? String.valueOf(dto.getNumfactinterno()) : "null");
                }
            }

            if (dto.getRealizaPago() != null && dto.getRealizaPago().intValue() == 3) {// realizar pago
                if (dto.getCodtipdocum() != null && TipoDocumentoEnum.ABONO.getId() == dto.getCodtipdocum().longValue()) {
                    if (dto.getImporte() == null || dto.getImporte().doubleValue() > 0) {
                        throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_COLLECTIONS_IMPORTE_NEGATIVO));
                    }
                } else {
                    if (dto.getImporte() == null || dto.getImporte().doubleValue() <= 0) {
                        throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_COLLECTIONS_IMPORTE_POSTIVO));
                    }
                }
            }

            logger.info("Validaciones [OK]");
            logger.info("### Buscando deuda...");

            introCartera = pagoSync.execute(dto.getCodIntroCartera(), dto, (dt) -> {
                IntroCarteraCODTO intro = null;
                CarteraCODTO cartera = carteraCOBusiness.findById(new CarteraCODTO().setIdObject(dt.getCodIntroCartera()));
                if (cartera != null) {

                    this.paymefy(dto, cartera);

                    this.createMessagePago(dto, cartera);

                    double sobrante = 0;

                    // 1 Actualizamos Cartera...
                    dt.setImporte((double) Math.round(Math.abs(dt.getImporte()) * GosFormatter.Numerics.Redondeo.DOS_DECIMALES)
                            / GosFormatter.Numerics.Redondeo.DOS_DECIMALES);
                    cartera.setImpSaldo((double) Math.round(Math.abs(
                            (cartera.getImpDebe() != null ? cartera.getImpDebe() : 0d) - (cartera.getImpHaber() != null ? cartera.getImpHaber() : 0d))
                            * GosFormatter.Numerics.Redondeo.DOS_DECIMALES) / GosFormatter.Numerics.Redondeo.DOS_DECIMALES);

                    if (dt.getImporte() > cartera.getImpSaldo()) {
                        sobrante = (double) Math.round((dt.getImporte() - cartera.getImpSaldo()) * GosFormatter.Numerics.Redondeo.DOS_DECIMALES)
                                / GosFormatter.Numerics.Redondeo.DOS_DECIMALES;
                        dt.setImporte(cartera.getImpSaldo());
                    }

                    if (cartera.getTipDocum() != null && cartera.getTipDocum().longValue() == TipoDocumentoEnum.ABONO.getId()
                            || (cartera.getCodConcepto() != null && cartera.getCodConcepto().longValue() == ConceptoCobroEnum.ABONO.getValue())) {
                        if (cartera.getImpSaldo() > dt.getImporte()) {
                            // EXEC SQL update co_cartera set imp_debe=imp_debe-:dTotFactura where
                            // cod_intro_cartera= :lCodIntroCartera;
                            cartera.setImpHaber(cartera.getImpSaldo() - dt.getImporte());
                            // cartera.setImpHaber((double) Math.round(cartera.getImpHaber() * 100) / 100);
                            cartera.setImpDebe(0d);
                            cartera.setImpSaldo(cartera.getImpHaber());
                            carteraCOBusiness.updateImporte(cartera);
                        } else {
                            // EXEC SQL delete co_cartera where cod_intro_cartera= :lCodIntroCartera;
                            carteraCOBusiness.deleteByIntroCartera(cartera);
                        }
                    } else {
                        if (cartera.getImpSaldo() > dt.getImporte()) {
                            // EXEC SQL update co_cartera set imp_debe=imp_debe-:dTotFactura where
                            // cod_intro_cartera= :lCodIntroCartera;
                            cartera.setImpDebe(cartera.getImpSaldo() - dt.getImporte());
                            // cartera.setImpDebe((double) Math.round(cartera.getImpDebe() * 100) / 100);
                            cartera.setImpHaber(0d);
                            cartera.setImpSaldo(cartera.getImpDebe());
                            carteraCOBusiness.updateImporte(cartera);
                        } else {
                            // EXEC SQL delete co_cartera where cod_intro_cartera= :lCodIntroCartera;
                            carteraCOBusiness.deleteByIntroCartera(cartera);
                        }
                    }

                    // 2 Insertamos en co_intro
                    intro = vfnPagosCreateIntroCartera(cartera, dto, false);
                    vfnPagosCreateIntroCartera(cartera, dto, true);

                    // 3 Insertamos en co_cancelado
                    // EXEC SQL SELECT CO_SEQ_NUM_EJECUCION.NEXTVAL INTO :lNumEjecucionCO FROM DUAL;
                    CanceladoCODTO cancelado = new CanceladoCODTO(intro.getCodIntroCartera());
                    cancelado.setId(canceladoCOBusiness.obtenerNumEjecucion());
                    cancelado.setCodCliente(cartera.getCodCliente());
                    cancelado.setCodAbonado(cartera.getCodAbonado());
                    if (cartera.getFactura() != null) {
                        cancelado.setNumFacInterno(cartera.getFactura().getId());
                        cancelado.setNumFactura(cartera.getFactura().getNumFactura());
                    } else {
                        cancelado.setNumFacInterno(null);
                        cancelado.setNumFactura(null);
                    }
                    cancelado.setTipDocum(cartera.getTipDocum());
                    cancelado.setCodConcepto(ConceptoCobroEnum.ABONO.getValue());
                    cancelado.setImpDebe(dt.getImporte());
                    cancelado.setImpHaber(dt.getImporte());
                    cancelado.setImpSaldo(0d);
                    cancelado.setFecEfectividad(new Date());
                    cancelado.setFecAntiguedad(new Date());
                    cancelado.setFecVencimiento(new Date());
                    cancelado.setFecPago(new Date());
                    canceladoCOBusiness.create(cancelado);

                    cancelado.setCodIntroCartera(dt.getCodIntroCartera());
                    cancelado.setCodConcepto(ConceptoCobroEnum.CARGO.getValue());
                    cancelado.setIndRefinanciacion(cartera.getIndRefinanciacion());
                    canceladoCOBusiness.create(cancelado);

                    if (sobrante > 0) {
                        // si sobra hacemos un ingreso a cuenta.
                        dt.setImporte(sobrante);
                        ingresoACuenta(dt);
                    }

                    // 4 avanzar incidencias;
                    avanzarIncidencia(cartera);

                    if (dt.getCodProceso() != null //
                            && dt.getCodProceso().intValue() != CodigoProcesoPagoEnum.PASO_COBROS.getId()//
                            && dt.getCodProceso().intValue() != CodigoProcesoPagoEnum.PAGO_BANCARIO.getId()//
                            && dt.getCodProceso().intValue() != CodigoProcesoPagoEnum.NO_ESPECIFICADO.getId()) {

                        comunicacionesBusiness.notificarPago(cartera);
                    }

                    logger.info("Pago realizado.");

                    LogCCDTO log = new LogCCDTO();
                    log.setClass(CollectionCOBusiness.class);
                    log.setCodCliente(String.valueOf(dt.getCodCliente()));
                    // 1- PAso Cobros 2 - Ajustes Interno 3 - Pagos manuales 4 - pago bancario 5 -
                    // pago por tarjeta
                    if (dt.getCodProceso() != null) {

                        switch (CodigoProcesoPagoEnum.inverser(dt.getCodProceso().intValue())) {
                            case PASO_COBROS:
                                log.setTxtOperacion(LogCCBusiness.OPERACION.PASO_COBRO.name());
                                break;
                            case AJUSTE_INTERNO:
                                log.setTxtOperacion(LogCCBusiness.OPERACION.AJUSTE_INTERNO.name());
                                break;
                            case PAGO_MANUAL:
                                log.setTxtOperacion(LogCCBusiness.OPERACION.PAGO_MANUAL.name());
                                break;
                            case PAGO_BANCARIO:
                                log.setTxtOperacion(LogCCBusiness.OPERACION.PAGO_BANCARIO.name());
                                break;
                            case PAGO_TARJETA:
                                log.setTxtOperacion(LogCCBusiness.OPERACION.PAGO_TARJETA.name());
                                break;
                            case REFINANCIACION:
                                log.setTxtOperacion(LogCCBusiness.OPERACION.REFINANCIAR.name());
                                break;
                            case PREPAGO_TELEFONICO:
                                log.setTxtOperacion(LogCCBusiness.OPERACION.PREPAGO_TELEFONICO.name());
                                break;
                            case PAGO_TRANSFERENCIA:
                                log.setTxtOperacion(LogCCBusiness.OPERACION.PAGO_TRANSFERENCIA.name());
                                break;
                            case PAGO_CHEQUE:
                                log.setTxtOperacion(LogCCBusiness.OPERACION.PAGO_CHEQUE.name());
                                break;
                            default:
                                log.setTxtOperacion(LogCCBusiness.OPERACION.PAGO_SIN_ESPECIFICAR.name());
                                break;
                        }
                    } else {
                        log.setTxtOperacion(LogCCBusiness.OPERACION.PAGO_SIN_ESPECIFICAR.name());
                    }
                    log.setDescription("[nf: " + dto.getNumfactinterno() != null ? String.valueOf(dto.getNumfactinterno())
                            : "null" + "; importe: " + String.valueOf(dt.getImporte()) + "] ");
                    logCCBusiness.create(log);
                }

                return intro;
            });

        }
        logger.info(">>> FIN PAGO ##################################################################################### ");

        return introCartera != null && introCartera.getCodIntroCartera() != null ? introCartera.getCodIntroCartera().intValue() : null;
    }

    /**
     * 
     * @param cartera
     * @param dt
     * @param paraImporteAdicional
     *            - Si es valor el true genera la entrada en cartera tomando la información del importe adicioanl
     * @throws BusinessException
     * @throws RuleException
     * @throws ApiException
     */
    private IntroCarteraCODTO vfnPagosCreateIntroCartera(CarteraCODTO cartera, CollectionsCODTO dt, boolean paraImporteAdicional)
            throws BusinessException, RuleException, ApiException {

        if (paraImporteAdicional && (dt.getImporteAdicional() == null || dt.getImporteAdicional() <= 0))
            return null;

        IntroCarteraCODTO intro = new IntroCarteraCODTO();

        intro.setCodCliente(cartera.getCodCliente() != null ? cartera.getCodCliente() : 0l);
        intro.setCodAbonado(cartera.getCodAbonado() != null ? cartera.getCodAbonado() : 0l);
        if (cartera.getFactura() != null) {
            intro.setFactura(cartera.getFactura());
        } else {
            intro.setFactura(new FacturaBIDTO());
            intro.getFactura().setId(null);
            intro.getFactura().setNumFactura(null);
        }

        intro.setCodOrigenIntro(dt.getCodProceso().longValue());
        intro.setTipDocum(cartera.getTipDocum());
        if (cartera.getTipDocum() != null && cartera.getTipDocum().longValue() == TipoDocumentoEnum.ABONO.getId()
                || (cartera.getCodConcepto() != null && cartera.getCodConcepto().longValue() == ConceptoCobroEnum.ABONO.getValue())) {
            intro.setImpDebe(paraImporteAdicional ? dt.getImporteAdicional() : dt.getImporte());
            intro.setImpHaber(0d);
        } else {
            intro.setImpDebe(0d);
            intro.setImpHaber(paraImporteAdicional ? dt.getImporteAdicional() : dt.getImporte());
        }
        intro.setImpImporte(paraImporteAdicional ? dt.getImporteAdicional() : dt.getImporte());
        intro.setIndDesaplicado(0l);
        intro.setIndRefinanciacion(0l);

        intro.setTxtObservaciones(paraImporteAdicional ? dt.getTxtObservacionesImporteAdicional() : dt.getTxtObservaciones());

        GosUserDTO user = contextApp.getUser();
        if (user != null) {
            intro.setUsuario(user.getUsername());
        }

        if (dt.getFecCargo() != null && UtilsEnum.instance.compararFechas(dt.getFecCargo(), new Date()) != 0) {
            intro.setFecIntro(dt.getFecCargo());
        } else {
            intro.setFecIntro(new Date());
        }

        if (dt.getCodProceso() != null && dt.getCodProceso().intValue() == CodigoProcesoPagoEnum.PAGO_MANUAL.getId()) {
            intro.setCodCabeceraCaja(findCabeceraCajaYControlBloqueo());
        } else {
            intro.setCodCabeceraCaja(null);
        }

        intro.setCodCtaCaja(dt.getCodCtaPago());
        intro.setTxtNumformatopago(cartera.getTxtNumformatopago());
        intro.setIndFormapago(cartera.getIndFormapago());
        intro.setTxtTitular(cartera.getTxtTitular());
        intro.setCodRemesa(dt.getCodRemesa());
        intro.setUsuario(dt.getUser());

        if (paraImporteAdicional)
            intro.setCodOrigenIntroSubtipo((long) CodigoProcesoPagoSubTipoEnum.IMPORTE_COBRO_ADICIONAL.getId());

        introCarteraCOBusiness.create(intro);

        return intro;
    }

    private void avanzarIncidencia(CarteraCODTO cartera) throws BusinessException, RuleException {
        if (cartera.getFactura() != null && cartera.getFactura().getId() != null) {
            String codigoTrabajosIncidenciaCerrar = null;
            ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.PAGO_DEUDA_CERRAR_INCIDENCIA_EN_COD_TRABAJOS);

            if (param != null && !StringUtils.isEmpty(param.getValor())) {
                codigoTrabajosIncidenciaCerrar = param.getValor();
            }

            IntroCarteraCODTO intro = new IntroCarteraCODTO();
            intro.setFactura(cartera.getFactura());
            List<IntroCarteraCODTO> list = introCarteraCOBusiness.obtenerCodIncidencias(intro);
            if (list != null && !list.isEmpty()) {
                for (IntroCarteraCODTO item : list) {

                    IncidenciasPasosSPDTO incidenciasPasos = incidenciasPasosSPBusiness.findById(new IncidenciasPasosSPDTO(item.getCodIncidencia()));

                    if (codigoTrabajosIncidenciaCerrar != null) {
                        if (incidenciasPasos.getEstado().getId() == EstadosSPEnum.FINAL.getValue()//
                                || !Arrays.asList(UtilsEnum.instance.tokenizer(codigoTrabajosIncidenciaCerrar))
                                        .contains(incidenciasPasos.getTrabajo().getId().toString())) {
                            break;
                        }
                    }

                    incidenciasPasosSPBusiness.avanzarIncidencia(incidenciasPasos);
                }
            }
        }
    }

    private Long findCabeceraCajaYControlBloqueo() throws BusinessException, RuleException {
        CabecerasCajaCODTO cabeceraCaja = cabecerasCajaCOBusiness.findCabeceraActiva();

        if (cabeceraCaja != null) {
            if (cajasCOBusiness.estaBloqueada(cabeceraCaja.getCaja().getId())) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_OPERACIONES_CAJA_AVISO_BLOQUEO));
            }
            return cabeceraCaja.getId();
        } else {
            return null;
        }
    }

    private void createMessagePago(CollectionsCODTO collections, CarteraCODTO cartera) throws BusinessException, RuleException, ApiException {
        try {
            boolean create;
            ParamGSDTO param;

            /*
             * Ahora que los mensajes de MQ se crean directamente en BD, damos la opción de que se creen todos los mensajes de pago
             */
            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.CREATE_MESSAGE_PAGO_ALL_CODIGO_PROCESO_PAGO);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                create = true;
            } else {
                create = collections.getCodProceso() != null && collections.getCodProceso().intValue() != CodigoProcesoPagoEnum.PAGO_BANCARIO.getId();
            }

            if (create) {
                ObjectMapper mapper = new ObjectMapper();
                mapper.setSerializationInclusion(Include.NON_NULL);

                MessagePagoManualDTO messagePagoManual = new MessagePagoManualDTO();
                messagePagoManual.setCodEjecucion(0);
                messagePagoManual.setCartera(cartera);
                messagePagoManual.setCollections(collections);

                messageMQBusiness.create(new MessageMQDTO(mapper.writeValueAsString(messagePagoManual), new QueueMQDTO(ConstantesMQ.Queues.PAGO)));

                if (gosSecurity.tienePermiso(GosPermisosEnum.PAGO_MANUAL_NOTIFICAR_PAYMEFY)) {
                    messagePagoManual = new MessagePagoManualDTO();
                    messagePagoManual.setCodEjecucion(0);
                    messagePagoManual.setCartera(cartera);
                    messagePagoManual.setCollections(collections);

                    messageMQBusiness.create(
                            new MessageMQDTO(mapper.writeValueAsString(messagePagoManual), new QueueMQDTO(ConstantesMQ.Queues.PAGO_MANUAL_PAYMEFY)));
                }
            }
        } catch (JsonProcessingException ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
    }
}