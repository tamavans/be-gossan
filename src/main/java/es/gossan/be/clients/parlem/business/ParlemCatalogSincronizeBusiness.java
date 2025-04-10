package es.gossan.be.clients.parlem.business;

import java.util.ArrayList;
import java.util.Date;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.common.dto.app.bi.facturacion.ConceptosBIDTO;
import es.gossan.common.dto.app.bi.facturacion.DatosGeneralesBIDTO;
import es.gossan.common.dto.app.cc.abonados.PenalizacionCCDTO;
import es.gossan.common.dto.app.co.cobros.ConceptoCobroEnum;
import es.gossan.common.dto.app.co.cobros.ConceptosCODTO;
import es.gossan.common.dto.app.ge.ProductoGEDTO;
import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.app.gs.param.ParamGSDTO;
import es.gossan.common.dto.app.mk.comercial.GRPServicioBIDTO;
import es.gossan.common.dto.app.mk.comercial.GRPServicioConceptoDTO;
import es.gossan.common.dto.app.mk.comercial.PaqueteServicioMKDTO;
import es.gossan.common.dto.app.mk.comercial.PaquetesMKDTO;
import es.gossan.common.dto.app.mk.comercial.ServiciosMKDTO;
import es.gossan.common.utils.dto.enums.IndAdelantadoEnum;
import es.gossan.common.utils.dto.enums.IndFacturacionEnum;
import es.gossan.common.utils.dto.enums.TipoConceptoEnum;
import es.gossan.kernel.app.bi.facturacion.business.IConceptosBIBusiness;
import es.gossan.kernel.app.bi.facturacion.business.IDatosGeneralesBIBusiness;
import es.gossan.kernel.app.cc.abonados.business.IPenalizacionCCBusiness;
import es.gossan.kernel.app.mk.business.IPaqueteServicioMKBusiness;
import es.gossan.kernel.app.mk.business.IPaquetesMKBusiness;
import es.gossan.kernel.app.mk.business.IServiciosMKBusiness;
import es.gossan.kernel.clients.parlem.business.IParlemCatalogPRBusiness;
import es.gossan.kernel.clients.parlem.dto.ParlemCatalogPRDTO;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.system.param.business.IParamGSBusiness;

@Component("parlemCatalogSincronizeBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class ParlemCatalogSincronizeBusiness implements IParlemCatalogSincronizeBusiness {

    private static final long serialVersionUID = 1883200201494320923L;

    private static Logger logger = LoggerFactory.getLogger(ParlemCatalogSincronizeBusiness.class);

    private static final long COD_PRODUCTO_GENERAL = 5l;
    private static final long COD_GRP_SERVICIO_21 = 1l;

    @Autowired
    private IParlemCatalogPRBusiness parlemCatalogPRBusiness;
    @Autowired
    private IServiciosMKBusiness serviciosMKBusiness;
    @Autowired
    private IPaquetesMKBusiness paquetesMKBusiness;
    @Autowired
    private IPaqueteServicioMKBusiness paqueteServicioMKBusiness;
    @Autowired
    private IPenalizacionCCBusiness penalizacionCCBusiness;
    @Autowired
    private IConceptosBIBusiness conceptosBIBusiness;
    @Autowired
    private IDatosGeneralesBIBusiness datosGeneralesBIBusiness;
    @Autowired
    private IParamGSBusiness paramGSBusiness;

    @Override
    public void sincronize(ParlemCatalogPRDTO parlemCatalog) {
        try {
            ParlemCatalogPRDTO parlemCatalogOld = parlemCatalogPRBusiness.findById(parlemCatalog, false);

            if (parlemCatalogOld != null) {
                parlemCatalog.setCodPaquete(parlemCatalogOld.getCodPaquete());
                parlemCatalog.setCodServicio(parlemCatalogOld.getCodServicio());
                parlemCatalog.setCodServicioDescuento(parlemCatalogOld.getCodServicioDescuento());
                parlemCatalog.setCodServicioPromocion(parlemCatalogOld.getCodServicioPromocion());
                parlemCatalog.setCodPenalizacion(parlemCatalogOld.getCodPenalizacion());
                parlemCatalog.setCodConceptoPenalizacion(parlemCatalogOld.getCodConceptoPenalizacion());
                parlemCatalog.setCodConceptoDevolucionPenalizacion(parlemCatalogOld.getCodConceptoDevolucionPenalizacion());

                if (!parlemCatalog.equals(parlemCatalogOld)) {
                    sincronizePaqueteCatalogo(parlemCatalog);
                    sincronizeServicioCatalogo(parlemCatalog);
                    sincronizeServicioDescuentoCatalogo(parlemCatalog);
                    sincronizePenalizacionCatalogo(parlemCatalog);
                    sincronizeServicioPromocionCatalogo(parlemCatalog);

                    parlemCatalog.setId(1l);
                    parlemCatalogPRBusiness.modify(parlemCatalog);
                }
            } else {
                sincronizePaqueteCatalogo(parlemCatalog);
                sincronizeServicioCatalogo(parlemCatalog);
                sincronizeServicioDescuentoCatalogo(parlemCatalog);
                sincronizePenalizacionCatalogo(parlemCatalog);
                sincronizeServicioPromocionCatalogo(parlemCatalog);

                parlemCatalogPRBusiness.create(parlemCatalog);
            }
        } catch (Exception e) {
            logger.error(parlemCatalog.toString());
            logger.error(e.getMessage(), e);
        }
    }

    private void sincronizePaqueteCatalogo(ParlemCatalogPRDTO parlemCatalog) throws BusinessException, RuleException, ApiException {
        PaquetesMKDTO paquete;

        if (parlemCatalog.getCodPaquete() != null) {
            paquete = paquetesMKBusiness.findById(new PaquetesMKDTO(parlemCatalog.getCodPaquete()));
        } else {
            paquete = new PaquetesMKDTO();
        }

        paquete.setName(parlemCatalog.getDisplayName());
        paquete.setProducto(new ProductoGEDTO(COD_PRODUCTO_GENERAL));
        paquete.setFecDesde(parlemCatalog.getTimeWindowStartDate());
        paquete.setFecHasta(parlemCatalog.getTimeWindowEndDate());
        paquete.setIndMostrar(true);
        paquete.setIndTelefonia(false);

        if (parlemCatalog.getCodPaquete() != null) {
            paquetesMKBusiness.modify(paquete);
        } else {
            paquete = paquetesMKBusiness.create(paquete);
            parlemCatalog.setCodPaquete(paquete.getId());
        }
    }

    private void sincronizeServicioCatalogo(ParlemCatalogPRDTO parlemCatalog) throws BusinessException, RuleException, ApiException {
        parlemCatalog.setCodServicio(sincronizeServicio(parlemCatalog.getDisplayName(), parlemCatalog.getTimeWindowStartDate(),
                parlemCatalog.getTimeWindowEndDate(), parlemCatalog.getFinalPricePriceWithoutVatFinal(), TipoConceptoEnum.CARGOS,
                parlemCatalog.getCodPaquete(), parlemCatalog.getCodServicio(), 0));
    }

    private void sincronizeServicioDescuentoCatalogo(ParlemCatalogPRDTO parlemCatalog) throws BusinessException, RuleException, ApiException {
        if (parlemCatalog.getDiscountsPercentaje() != null || parlemCatalog.getDiscountsNumber() != null) {

            double impPrecio = 0;

            if (parlemCatalog.getDiscountsPercentaje() != null)
                impPrecio = parlemCatalog.getFinalPricePriceWithoutVatFinal() * parlemCatalog.getDiscountsPercentaje() / 100;

            if (parlemCatalog.getDiscountsNumber() != null)
                impPrecio = parlemCatalog.getDiscountsNumber();

            parlemCatalog.setCodServicioDescuento(sincronizeServicio("Descompte " + parlemCatalog.getDisplayName(),
                    parlemCatalog.getTimeWindowStartDate(), parlemCatalog.getTimeWindowEndDate(), impPrecio, TipoConceptoEnum.DESCUENTO,
                    parlemCatalog.getCodPaquete(), parlemCatalog.getCodServicioDescuento(), 0));

        } else if (parlemCatalog.getCodServicioDescuento() != null) {
            paqueteServicioMKBusiness
                    .borrarPorPaqueteServicio(new PaqueteServicioMKDTO(parlemCatalog.getCodPaquete(), parlemCatalog.getCodServicioDescuento()));

            serviciosMKBusiness.delete(new ServiciosMKDTO(parlemCatalog.getCodServicioDescuento()));

            parlemCatalog.setCodServicioDescuento(null);
        }
    }

    private long sincronizeServicio(String name, Date fecDesde, Date fecHasta, double impPrecio, TipoConceptoEnum tipConcepto, long codPaquete,
            Long codServicioOld, Integer indOpcional) throws BusinessException, RuleException, ApiException {
        ServiciosMKDTO servicio;

        if (codServicioOld != null) {
            servicio = serviciosMKBusiness.findById(new ServiciosMKDTO(codServicioOld));
        } else {
            servicio = new ServiciosMKDTO();
        }

        servicio.setName(name);
        servicio.setProducto(new ProductoGEDTO(COD_PRODUCTO_GENERAL));
        servicio.setFecDesde(fecDesde);
        servicio.setFecHasta(fecHasta);
        servicio.setIndFacturacion(IndFacturacionEnum.PERIODICA);
        servicio.setAnadirEtiquetaAbonado(false);
        servicio.setAnadirEtiquetaMes(false);
        servicio.setAnadirEtiquetaTriMes(false);
        servicio.setIndAdelantado(IndAdelantadoEnum.ADELANTADO);
        servicio.setCodGrupoServicio(COD_GRP_SERVICIO_21);
        servicio.setTipoConcepto(TipoConceptoEnum.fromValue((int) tipConcepto.getValue()));
        servicio.setCodCtacontable(null);
        servicio.setIndVisibleFactura(true);

        if (codServicioOld != null) {
            serviciosMKBusiness.modify(servicio);
        } else {
            servicio = serviciosMKBusiness.create(servicio);
        }

        PaqueteServicioMKDTO paqueteServicioNew = new PaqueteServicioMKDTO();

        paqueteServicioNew.setPaquete(new PaquetesMKDTO(codPaquete));
        paqueteServicioNew.setServicio(servicio);
        paqueteServicioNew.setImpPrecio(impPrecio);
        paqueteServicioNew.setFecDesde(fecDesde);
        paqueteServicioNew.setFecHasta(fecHasta);
        paqueteServicioNew.setIndOpcional(indOpcional == 1);
        paqueteServicioNew.setCuandoAplica(true);
        paqueteServicioNew.setTiempoAplicacion(true);
        paqueteServicioNew.setIndFacturable(true);
        paqueteServicioNew.setNumCiclosFact(1l);

        if (codServicioOld != null) {
            paqueteServicioMKBusiness.borrarPorPaqueteServicio(paqueteServicioNew);
            paqueteServicioMKBusiness.create(paqueteServicioNew);
        } else {
            paqueteServicioMKBusiness.create(paqueteServicioNew);
        }

        return servicio.getId();
    }

    private void sincronizePenalizacionCatalogo(ParlemCatalogPRDTO parlemCatalog) throws BusinessException, RuleException, ApiException {
        if (parlemCatalog.getSpecificationsPermanence().equals(Boolean.TRUE)) {
            PenalizacionCCDTO penalizacion;
            ConceptosBIDTO conceptoCargo;
            ConceptosBIDTO conceptoDevolucion;

            if (parlemCatalog.getCodPenalizacion() != null) {
                penalizacion = penalizacionCCBusiness.findById(new PenalizacionCCDTO(parlemCatalog.getCodPenalizacion()));
                conceptoCargo = conceptosBIBusiness.findById(new ConceptosBIDTO(parlemCatalog.getCodConceptoPenalizacion()));
                conceptoDevolucion = conceptosBIBusiness.findById(new ConceptosBIDTO(parlemCatalog.getCodConceptoDevolucionPenalizacion()));
            } else {
                penalizacion = new PenalizacionCCDTO();
                conceptoCargo = new ConceptosBIDTO();
                conceptoDevolucion = new ConceptosBIDTO();
            }

            penalizacion.setName(parlemCatalog.getDisplayName() + " (" + parlemCatalog.getSpecificationsPermanenceTime() + ")");
            penalizacion.setNumImporte(1d);
            penalizacion.setNumDuracion(numeroInCadena(parlemCatalog.getSpecificationsPermanenceTime()));
            penalizacion.setIndTipo(1); // Meses
            penalizacion.setIndVisible(1);

            configureConcepto(conceptoCargo,
                    "Penalització " + parlemCatalog.getDisplayName() + " (" + parlemCatalog.getSpecificationsPermanenceTime() + ")",
                    parlemCatalog.getTimeWindowStartDate(), parlemCatalog.getTimeWindowEndDate(), 1l, ConceptoCobroEnum.CARGO);

            configureConcepto(conceptoDevolucion,
                    "Devolución Penalització " + parlemCatalog.getDisplayName() + " (" + parlemCatalog.getSpecificationsPermanenceTime() + ")",
                    parlemCatalog.getTimeWindowStartDate(), parlemCatalog.getTimeWindowEndDate(), 0l, ConceptoCobroEnum.ABONO);

            if (parlemCatalog.getCodPenalizacion() != null) {
                conceptosBIBusiness.modify(conceptoCargo);
                conceptosBIBusiness.modify(conceptoDevolucion);
                penalizacionCCBusiness.modify(penalizacion);
            } else {
                conceptoCargo = conceptosBIBusiness.create(conceptoCargo);

                conceptoDevolucion.setCodConceptoOrig(conceptoCargo.getId());
                conceptoDevolucion = conceptosBIBusiness.create(conceptoDevolucion);

                penalizacion.setCodConcepto(conceptoCargo.getId());
                penalizacion = penalizacionCCBusiness.create(penalizacion);

                parlemCatalog.setCodPenalizacion(penalizacion.getId());
                parlemCatalog.setCodConceptoPenalizacion(conceptoCargo.getId());
                parlemCatalog.setCodConceptoDevolucionPenalizacion(conceptoDevolucion.getId());
            }
        } else {
            if (parlemCatalog.getCodPenalizacion() != null //
                    && !penalizacionCCBusiness.enUso(new PenalizacionCCDTO(parlemCatalog.getCodPenalizacion())) //
                    && !conceptosBIBusiness.enUso(new ConceptosBIDTO(parlemCatalog.getCodConceptoPenalizacion())) //
                    && !conceptosBIBusiness.enUso(new ConceptosBIDTO(parlemCatalog.getCodConceptoDevolucionPenalizacion()))) {

                penalizacionCCBusiness.delete(new PenalizacionCCDTO(parlemCatalog.getCodPenalizacion()));
                conceptosBIBusiness.delete(new ConceptosBIDTO(parlemCatalog.getCodConceptoPenalizacion()));
                conceptosBIBusiness.delete(new ConceptosBIDTO(parlemCatalog.getCodConceptoDevolucionPenalizacion()));

                parlemCatalog.setCodPenalizacion(null);
                parlemCatalog.setCodConceptoPenalizacion(null);
                parlemCatalog.setCodConceptoDevolucionPenalizacion(null);
            }
        }
    }

    private void configureConcepto(ConceptosBIDTO concepto, String name, Date fecDesde, Date fecHasta, long indDebe, ConceptoCobroEnum conceptoCobro)
            throws BusinessException {
        DatosGeneralesBIDTO datosGenerales = datosGeneralesBIBusiness.obtenerDatosGenerales();

        concepto.setName(name);
        concepto.setProducto(new ProductoGEDTO(COD_PRODUCTO_GENERAL));
        concepto.setTipConcepto(TipoConceptoEnum.CARGOS.getValue().longValue());
        concepto.setIndDebe(indDebe);
        concepto.setIndAdelantado(1l);
        concepto.setCodModulo(3l);// Marketing
        concepto.setIndRedondeoFinal(datosGenerales.getNumMonedaPrecision());
        concepto.setCodCtacontable(cuentaContableDefault());
        concepto.setConceptoCobros(new ConceptosCODTO(conceptoCobro.getValue()));
        concepto.setGrpservicios(new ArrayList<>());

        GRPServicioConceptoDTO grpServicioConcepto = new GRPServicioConceptoDTO();

        GRPServicioBIDTO grpServicio = new GRPServicioBIDTO();
        grpServicio.setId(COD_GRP_SERVICIO_21);

        grpServicioConcepto.setGrupoServicio(grpServicio);
        grpServicioConcepto.setFecDesde(fecDesde);
        grpServicioConcepto.setFecHasta(fecHasta);

        concepto.getGrpservicios().add(grpServicioConcepto);
    }

    private long numeroInCadena(String cadena) {
        char[] charArrayCadena = cadena.toCharArray();
        StringBuilder sbNumero = new StringBuilder("0");

        for (char c : charArrayCadena) {
            if (Character.isDigit(c))
                sbNumero.append(c);
        }

        return Long.parseLong(sbNumero.toString());
    }

    private Long cuentaContableDefault() throws BusinessException {
        Long codCtacontable = null;
        ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.CTA_CONTABLE_DEFECTO);
        if (param != null && !StringUtils.isBlank(param.getValor())) {
            try {
                codCtacontable = Long.parseLong(param.getValor());
            } catch (Exception ex) {
                codCtacontable = null;
            }
        }
        return codCtacontable;
    }

    private void sincronizeServicioPromocionCatalogo(ParlemCatalogPRDTO parlemCatalog) throws BusinessException, RuleException, ApiException {
        if (parlemCatalog.getOfferPriceDurationDaysPromotionalPrize() != null && parlemCatalog.getOfferPriceDurationDaysPromotionalPrize() > 0) {

            parlemCatalog.setCodServicioPromocion(sincronizeServicio("Promoció " + parlemCatalog.getDisplayName(),
                    parlemCatalog.getTimeWindowStartDate(), parlemCatalog.getTimeWindowEndDate(), 0, TipoConceptoEnum.DESCUENTO,
                    parlemCatalog.getCodPaquete(), parlemCatalog.getCodServicioPromocion(), 1));

        } else if (parlemCatalog.getCodServicioPromocion() != null) {
            paqueteServicioMKBusiness
                    .borrarPorPaqueteServicio(new PaqueteServicioMKDTO(parlemCatalog.getCodPaquete(), parlemCatalog.getCodServicioPromocion()));

            serviciosMKBusiness.delete(new ServiciosMKDTO(parlemCatalog.getCodServicioPromocion()));

            parlemCatalog.setCodServicioPromocion(null);
        }
    }
}
