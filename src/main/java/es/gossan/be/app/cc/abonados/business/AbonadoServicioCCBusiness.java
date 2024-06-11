package es.gossan.be.app.cc.abonados.business;

import java.sql.SQLException;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.bi.facturacion.business.IAbonadosBIBusiness;
import es.gossan.be.app.bi.facturacion.business.IAbonadosServicioBIBusiness;
import es.gossan.be.app.cc.abonados.mapper.AbonadoServicioCCMapper;
import es.gossan.be.app.cc.log.business.ILogCCBusiness;
import es.gossan.be.app.cc.log.business.LogCCBusiness;
import es.gossan.be.app.ge.data.business.IOperacionesLogGEBusiness;
import es.gossan.be.app.mk.business.IPaqueteServicioMKBusiness;
import es.gossan.be.app.mk.business.IServiciosMKBusiness;
import es.gossan.be.app.pr.business.IAccionesProgramadasPRBusiness;
import es.gossan.be.core.AdapterBasicBusiness;
import es.gossan.be.core.SystemConfig;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessErrorCode;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.BusinessInternalException;
import es.gossan.be.core.exceptions.GossanMapperException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.system.param.business.IParamGSBusiness;
import es.gossan.common.dto.app.bi.facturacion.AbonadosServicioBIDTO;
import es.gossan.common.dto.app.cc.abonados.AbonadoServicioCCDTO;
import es.gossan.common.dto.app.cc.abonados.AbonadosCCDTO;
import es.gossan.common.dto.app.cc.abonados.TipoDescuentoServicio;
import es.gossan.common.dto.app.cc.log.LogCCDTO;
import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.app.gs.param.ParamGSDTO;
import es.gossan.common.dto.app.mk.comercial.PaqueteServicioMKDTO;
import es.gossan.common.dto.app.mk.comercial.PaqueteServicioTipoFacturacion;
import es.gossan.common.dto.app.mk.comercial.PaquetesMKDTO;
import es.gossan.common.dto.app.mk.comercial.ServiciosMKDTO;
import es.gossan.common.dto.app.pr.AccionesProgramadasPRDTO;
import es.gossan.common.dto.app.pr.TipoAccionProgramada;
import es.gossan.common.lang.FinalKeyPropertiesEnum;
import es.gossan.common.utils.UtilsEnum;
import jakarta.annotation.PostConstruct;

@Component("abonadoServicioCCBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class AbonadoServicioCCBusiness extends AdapterBasicBusiness<AbonadoServicioCCDTO, AbonadoServicioCCMapper>
        implements IAbonadoServicioCCBusiness {

    private static final Logger logger = Logger.getLogger(AbonadoServicioCCBusiness.class);
    public static final long SUSPENSION_ABONADO = -999l;
    public static final long SERVICIO_BONIFICACION_ONLY = 31l;

    private static final long serialVersionUID = -665052472539871380L;

    @Autowired
    private SystemConfig systemConfig;
    @Autowired
    private ILogCCBusiness logCCBusiness;
    @Autowired
    private IAbonadosServicioBIBusiness abonadosServicioBIBusiness;
    @Autowired
    private IAbonadosBIBusiness abonadosBIBusiness;
    @Autowired
    private IServiciosMKBusiness serviciosMKBusiness;
    @Autowired
    private IPaqueteServicioMKBusiness paqueteServicioMKBusiness;
    @Autowired
    private IAccionesProgramadasPRBusiness accionesProgramadasPRBusiness;
    @Autowired
    private IParamGSBusiness paramGSBusiness;
    @Autowired
    private IOperacionesLogGEBusiness operacionesLogGEBusiness;
    @Autowired
    private AbonadoServicioCalcularFecha abonadoServicioCalcularFecha;

    @Override
    @Autowired(required = true)
    public void setDao(AbonadoServicioCCMapper abonadoServicioCCDAO) {
        super.setDao(abonadoServicioCCDAO);
    }

    @Override
    @PostConstruct
    public void init() {
        // No hacemos nada
    }

    @Override
    protected void beforeCreate(AbonadoServicioCCDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);

        validar(dto);

        if (dto.getIndProrrateo() == null) {
            dto.setIndProrrateo(1);
        }

        if (dto.getNumCiclosFact() == null) {
            dto.setNumCiclosFact(1l);
        }

        if (dto.getIndFacturable() == null) {
            dto.setIndFacturable(1);
        }

        configuracionServicioFacturacionIncial(dto);

        configurarValoresDefectoServicioPaquete(dto);

        if (dto.getFecDesde() != null) {
            dto.setFecDesde(UtilsEnum.instance.limpiarFecha(dto.getFecDesde()));
        }

        if (dto.getFecHasta() != null) {
            dto.setFecHasta(UtilsEnum.instance.limpiarFecha(dto.getFecHasta()));
        }

        configurarDescuento(dto);

        long codSec = 0l;
        try {
            codSec = getDao().exsteAbonadoServicio(dto);
            dto.setId(codSec + 1);
        } catch (SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        } catch (GossanMapperException sql) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), sql);
        }
        dto.setFecHasta(getDefaultFecHasta(dto));
    }

    @Override
    public Date getDefaultFecHasta(AbonadoServicioCCDTO dto) throws BusinessException, ApiException {

        if (dto.getAbonado().getFecInstalacion() != null && dto.getAbonado().getPaquete() != null && dto.getAbonado().getPaquete().getId() != null
                && dto.getFecHasta() == null) {
            Date initDate = null;
            if (dto.getFecDesde().before(dto.getAbonado().getFecInstalacion())) {
                initDate = dto.getAbonado().getFecInstalacion();
            } else {
                initDate = dto.getFecDesde();
            }

            Optional<Date> date = abonadoServicioCalcularFecha.obtenerFecha(initDate,
                    new PaqueteServicioMKDTO(dto.getAbonado().getPaquete().getId(), dto.getServicio().getId()));
            return date.orElse(dto.getFecHasta());
        }

        return dto.getFecHasta();
    }

    private void configuracionServicioFacturacionIncial(AbonadoServicioCCDTO dto) throws BusinessException, RuleException, ApiException {
        ServiciosMKDTO servicio = serviciosMKBusiness.findById(dto.getServicio());

        if (servicio != null && servicio.getIndFacturacion() != null
                && servicio.getIndFacturacion().intValue() == PaqueteServicioTipoFacturacion.INICIAL.value()) {
            if (dto.getNumCiclosAplicar() == null) {
                dto.setNumCiclosAplicar(1l);
            }
        } else {
            dto.setNumCiclosAplicar(null);
        }
    }

    private void configurarValoresDefectoServicioPaquete(AbonadoServicioCCDTO dto) throws BusinessException, RuleException, ApiException {
        if (StringUtils.isBlank(dto.getTxtConcepto()) || dto.getImpPrecio() == null) {
            PaqueteServicioMKDTO idPaqueteServicio = new PaqueteServicioMKDTO();
            idPaqueteServicio.setServicio(new ServiciosMKDTO(dto.getServicio().getId()));
            idPaqueteServicio.setPaquete(new PaquetesMKDTO(dto.getAbonado().getPaquete().getId()));

            PaqueteServicioMKDTO paqueteServicio = paqueteServicioMKBusiness.findById(idPaqueteServicio);

            if (StringUtils.isBlank(dto.getTxtConcepto())) {
                dto.setTxtConcepto(paqueteServicio.getServicio().getName());
            }

            if (dto.getImpPrecio() == null) {
                dto.setImpPrecio(paqueteServicio.getImpPrecio());
            }
        }
    }

    private void configurarDescuento(AbonadoServicioCCDTO dto) throws RuleException {
        if (dto.getIndTipoDescuento() == null) {
            dto.setIndTipoDescuento(TipoDescuentoServicio.SIN_DESCUENTO.value());
            dto.setNumDescuento(null);
        } else {
            switch (TipoDescuentoServicio.of(dto.getIndTipoDescuento())) {
                case SIN_DESCUENTO:
                    dto.setNumDescuento(null);
                    break;
                case IMPORTE:
                    if (dto.getNumDescuento() == null || dto.getNumDescuento().doubleValue() <= 0 || (dto.getNumDescuento() > dto.getImpPrecio()
                            * (dto.getNumUnidades() == null ? 1d : dto.getNumUnidades().doubleValue()))) {
                        throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_ABONADO_SERVICIO_DESCUENTO_INCORRECTO,
                                dto.getServicio().getName()));
                    }
                    break;
                case PORCENTAJE:
                    if (dto.getNumDescuento() == null || dto.getNumDescuento().doubleValue() <= 0 || dto.getNumDescuento().doubleValue() > 100) {
                        throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_ABONADO_SERVICIO_DESCUENTO_INCORRECTO,
                                dto.getServicio().getName()));
                    }
                    break;
            }
        }
    }

    @Override
    protected void afterCreate(AbonadoServicioCCDTO dto, AbonadoServicioCCDTO created) throws RuleException, BusinessException, ApiException {
        super.afterCreate(dto, created);

        LogCCDTO logDTO = LogCCBusiness.getAbonadoASLogCCBusiness(dto.getAbonado());
        logDTO.setDescription("[abonado: " + String.valueOf(dto.getAbonado().getId()) + " servicio: " + String.valueOf(dto.getServicio().getId())
                + " sec: " + String.valueOf(dto.getId()) + "] ");
        logDTO.setTxtOperacion(LogCCBusiness.OPERACION.CREAR.name());
        logDTO.setClass(this.getClass());
        logDTO.setTxtDetalle(StringUtils.substring(dto.toString(), 0, 3000));
        logCCBusiness.create(logDTO);
    }

    @Override
    protected void beforeModify(AbonadoServicioCCDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeModify(dto);

        validar(dto);

        if (dto.getNumCiclosFact() == null) {
            dto.setNumCiclosFact(1l);
        }

        configuracionServicioFacturacionIncial(dto);

        if (dto.getFecDesde() != null) {
            dto.setFecDesde(UtilsEnum.instance.limpiarFecha(dto.getFecDesde()));
        }
        if (dto.getFecHasta() != null) {
            dto.setFecHasta(UtilsEnum.instance.limpiarFecha(dto.getFecHasta()));
        }

        configurarDescuento(dto);
    }

    @Override
    protected void afterModify(AbonadoServicioCCDTO dto) throws RuleException, BusinessException, ApiException {
        super.afterModify(dto);

        LogCCDTO logDTO = LogCCBusiness.getAbonadoASLogCCBusiness(dto.getAbonado());
        logDTO.setDescription("[abonado: " + String.valueOf(dto.getAbonado().getId()) + " servicio: " + String.valueOf(dto.getServicio().getId())
                + " sec: " + String.valueOf(dto.getId()) + "] ");
        logDTO.setTxtOperacion(LogCCBusiness.OPERACION.MODIFICAR.name());
        logDTO.setClass(this.getClass());
        logDTO.setTxtDetalle(StringUtils.substring(dto.toString(), 0, 3000));
        logCCBusiness.create(logDTO);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public List<AbonadoServicioCCDTO> obtenerServiciosVigentesAbonados(AbonadoServicioCCDTO dto) throws RuleException, BusinessException {
        List<AbonadoServicioCCDTO> list = null;
        if (dto != null && dto.getAbonado() != null && dto.getAbonado().getId() != null) {
            try {
                list = getDao().obtenerServiciosVigentesAbonados(dto);
            } catch (SQLException e) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
            } catch (GossanMapperException sql) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), sql);
            }
        } else {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), "No se ha informado el código del abonado.");
        }
        return list;
    }

    @Override
    protected void afterDelete(AbonadoServicioCCDTO dto) throws RuleException, BusinessException, ApiException {
        super.afterDelete(dto);

        AbonadosServicioBIDTO filtro = new AbonadosServicioBIDTO();
        filtro.setCodAbonado(dto.getAbonado().getId());
        filtro.setCodServicio(dto.getServicio().getId());
        filtro.setFecDesde(UtilsEnum.instance.limpiarFecha(dto.getFecDesde()));
        filtro.setFecHasta(UtilsEnum.instance.limpiarFecha(dto.getFecHasta()));

        AbonadosServicioBIDTO toDel = abonadosServicioBIBusiness.findCCMatch(filtro);

        if (toDel == null //
                && dto.getId() != null //
                && dto.getId().intValue() == 1 //
                && dto.getAbonado() != null //
                && dto.getAbonado().getFecInstalacion() != null) {

            filtro.setFecDesde(UtilsEnum.instance.limpiarFecha(dto.getAbonado().getFecInstalacion()));
            toDel = abonadosServicioBIBusiness.findCCMatch(filtro);
        }

        if (toDel != null)
            abonadosServicioBIBusiness.delete(toDel);

        LogCCDTO logDTO = LogCCBusiness.getAbonadoASLogCCBusiness(dto.getAbonado());
        logDTO.setDescription(
                String.format("[abonadoCC: %s servicioCC: %s secCC: %s] ", dto.getAbonado().getId(), dto.getServicio().getId(), dto.getId()));

        if (toDel != null)
            logDTO.setDescription(logDTO.getDescription()
                    + String.format("[abonadoBI: %s servicioBI: %s secBI: %s] ", toDel.getCodAbonado(), toDel.getCodServicio(), toDel.getId()));
        else
            logDTO.setDescription(logDTO.getDescription() + String.format("[abonadoBI: %s servicioBI: %s secBI: %s] ", null, null, null));

        logDTO.setTxtOperacion(ILogCCBusiness.OPERACION.ELIMINAR.name());
        logDTO.setTxtDetalle(StringUtils.substring(dto.toString(), 0, 3000));
        logDTO.setClass(this.getClass());
        logCCBusiness.create(logDTO);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void altaSuspension(List<AbonadoServicioCCDTO> list) throws RuleException, BusinessException, ApiException {
        if (list != null && !list.isEmpty()) {
            for (AbonadoServicioCCDTO dto : list) {
                altaSuspension(dto);
            }
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void eliminarSuspensiones(AbonadoServicioCCDTO dto) throws BusinessException {
        if (dto == null || dto.getAbonado() == null || dto.getAbonado().getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parametros");
        }
        dto.setServicio(new ServiciosMKDTO(SUSPENSION_ABONADO, null));
        try {
            getDao().deleteServicioAbonado(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void altaSuspension(AbonadoServicioCCDTO dto) throws RuleException, BusinessException, ApiException {
        try {
            dto.setServicio(new ServiciosMKDTO(SUSPENSION_ABONADO, ""));
            dto.setFecDesde(UtilsEnum.instance.limpiarFecha(dto.getFecDesde()));
            dto.setFecHasta(UtilsEnum.instance.limpiarFecha(dto.getFecHasta()));

            validarSuspension(dto);

            dto.setImpPrecio(0d);
            dto.setNumCiclosAplicar(null);
            dto.setNumCiclosFact(1l);
            dto.setIndFacturable(1);
            dto.setIndProrrateo(0);

            dto.setId(nextIdSuspension(dto.getAbonado().getId()));

            if (dto.getMotivoOper() == null || dto.getMotivoOper().getId() == null) {
                dto.setObsMotivoOper(null);
            }

            try {
                doCreate(dto);
            } catch (BusinessInternalException e) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
            }

            AbonadosServicioBIDTO sbi = new AbonadosServicioBIDTO();
            sbi.setCodAbonado(dto.getAbonado().getId());
            sbi.setCodServicio(SUSPENSION_ABONADO);
            sbi.setFecDesde(dto.getFecDesde());
            sbi.setFecHasta(dto.getFecHasta());
            sbi.setImpServicio(0d);
            sbi.setNumCiclosAplicarServicio(null);
            sbi.setNumContadorDesc(1l);
            sbi.setNumContadorOrig(1l);
            sbi.setIndProrrate(0);
            abonadosServicioBIBusiness.altaSuspension(sbi);

            ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.ALEA_ONOFF);
            boolean activeAleaOnOff = param != null && !StringUtils.isBlank(param.getValor());

            if (activeAleaOnOff && dto.getAbonado().getCodProvision() != null) {
                altaAccionGenerica(dto);
            }

            operacionesLogGEBusiness.addOperacion(IOperacionesLogGEBusiness.USERTASK.ALTA_SUSPENSION);

            LogCCDTO logDTO = LogCCBusiness.getAbonadoASLogCCBusiness(dto.getAbonado());
            logDTO.setDescription("[abonado: " + dto.getAbonado().getId() + " ; suspension: " + dto.getId() + " ]");
            logDTO.setTxtOperacion(LogCCBusiness.OPERACION.ALTA_SUSPENSION.name());
            logDTO.setClass(this.getClass());
            logDTO.setTxtDetalle(StringUtils.substring(UtilsEnum.instance.toStringObject(dto), 0, 3000));
            logCCBusiness.create(logDTO);

        } catch (SQLException | GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    private Long nextIdSuspension(Long codAbonado) throws BusinessException {
        try {
            AbonadoServicioCCDTO suspension = new AbonadoServicioCCDTO(new AbonadosCCDTO(codAbonado));
            suspension.setServicio(new ServiciosMKDTO(SUSPENSION_ABONADO, null));
            return getDao().exsteAbonadoServicio(suspension) + 1;
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void actualizarSuspension(AbonadoServicioCCDTO dto) throws RuleException, BusinessException, ApiException {
        try {
            dto.setServicio(new ServiciosMKDTO(SUSPENSION_ABONADO, ""));
            dto.setFecDesde(UtilsEnum.instance.limpiarFecha(dto.getFecDesde()));
            dto.setFecHasta(UtilsEnum.instance.limpiarFecha(dto.getFecHasta()));

            validarSuspension(dto);

            dto.setImpPrecio(0d);
            dto.setNumCiclosAplicar(null);
            dto.setNumCiclosFact(1l);
            dto.setIndFacturable(1);
            dto.setIndProrrateo(0);

            if (dto.getMotivoOper() == null || dto.getMotivoOper().getId() == null) {
                dto.setObsMotivoOper(null);
            }

            AbonadoServicioCCDTO asccOriginal = getDao().getByIdSuspension(dto);

            try {
                doModify(dto);
            } catch (BusinessInternalException e) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
            }

            AbonadosServicioBIDTO asbiFindCCMatch = new AbonadosServicioBIDTO();
            asbiFindCCMatch.setCodAbonado(asccOriginal.getAbonado().getId());
            asbiFindCCMatch.setCodServicio(SUSPENSION_ABONADO);
            asbiFindCCMatch.setFecDesde(asccOriginal.getFecDesde());
            asbiFindCCMatch.setFecHasta(asccOriginal.getFecHasta());

            AbonadosServicioBIDTO sbi = abonadosServicioBIBusiness.findCCMatch(asbiFindCCMatch);
            if (sbi != null) {
                sbi.setFecDesde(dto.getFecDesde());
                sbi.setFecHasta(dto.getFecHasta());
                sbi.setImpServicio(0d);
                sbi.setNumCiclosAplicarServicio(null);
                sbi.setNumContadorDesc(1l);
                sbi.setNumContadorOrig(1l);
                sbi.setIndProrrate(0);
                abonadosServicioBIBusiness.modificarSuspension(sbi);
            } else {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                        "Abonado Servicio BI no encontrado: " + asbiFindCCMatch.toString());
            }

            ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.ALEA_ONOFF);
            boolean activeAleaOnOff = param != null && !StringUtils.isBlank(param.getValor());

            if (activeAleaOnOff && dto.getAbonado().getCodProvision() != null) {
                actualizarAcciones(dto);
            }

            operacionesLogGEBusiness.addOperacion(IOperacionesLogGEBusiness.USERTASK.EDITAR_SUSPENSION);

            LogCCDTO logDTO = LogCCBusiness.getAbonadoASLogCCBusiness(dto.getAbonado());
            logDTO.setDescription("[abonado: " + dto.getAbonado().getId() + " ; suspension: " + dto.getId() + " ]");
            logDTO.setTxtOperacion(LogCCBusiness.OPERACION.MODIFICAR_SUSPENSION.name());
            logDTO.setClass(this.getClass());
            logDTO.setTxtDetalle(StringUtils.substring(UtilsEnum.instance.toStringObject(dto), 0, 3000));
            logCCBusiness.create(logDTO);

        } catch (SQLException | GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public List<AbonadoServicioCCDTO> findBasic(AbonadoServicioCCDTO dto) throws BusinessException {
        if (dto == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                    "No se informado el dto de entrada - dao: " + getDao().getClass().getName());
        }
        try {
            return getDao().findBasic(dto);
        } catch (SQLException | GossanMapperException e) {
            throw new BusinessException(e.getMessage(), e);
        }
    }

    private void actualizarAcciones(AbonadoServicioCCDTO dto) throws BusinessException, RuleException, ApiException {
        eliminarAccion(dto);
        altaAccionGenerica(dto);

    }

    private void eliminarAccion(AbonadoServicioCCDTO dto) throws BusinessException, RuleException, ApiException {
        AccionesProgramadasPRDTO filtro = new AccionesProgramadasPRDTO();
        filtro.setTxtRequest("%\"cliente\":\"" + dto.getAbonado().getCliente().getId() + "\",\"abonado\":\"" + dto.getAbonado().getId()
                + "\",\"idserv\":\"" + dto.getId() + "\"%");
        filtro.setIndAjuste(0);
        List<AccionesProgramadasPRDTO> list = accionesProgramadasPRBusiness.find(filtro);
        filtro = null;

        // 3 posibilidades: 0 1 o 2 registros
        if (list != null && !list.isEmpty()) {
            AccionesProgramadasPRDTO accionesDesde = list.get(0);
            AccionesProgramadasPRDTO accionesHasta = null;

            if (list.size() == 2) {
                accionesHasta = list.get(1);
            }

            accionesProgramadasPRBusiness.delete(accionesDesde);
            if (accionesHasta != null) {
                accionesProgramadasPRBusiness.delete(accionesHasta);
            }

            if (accionesDesde.ejecutada() && (accionesHasta == null || !accionesHasta.ejecutada())) {
                crearAccion(dto, new Date(), TipoAccionProgramada.ACTIVAR, true);
            }

        }

    }

    private String createJSONObject(AbonadoServicioCCDTO dto) {
        return "{\"id\":\"" + (StringUtils.isBlank(dto.getIdProvision()) ? "" : dto.getIdProvision()) + "\",\"cliente\":\""
                + dto.getAbonado().getCliente().getId() + "\",\"abonado\":\"" + dto.getAbonado().getId() + "\",\"idserv\":\"" + dto.getId() + "\"}";
    }

    private void crearAccion(AbonadoServicioCCDTO dto, Date fecEjecucion, TipoAccionProgramada tp)
            throws BusinessException, RuleException, ApiException {
        this.crearAccion(dto, fecEjecucion, tp, false);
    }

    private void crearAccion(AbonadoServicioCCDTO dto, Date fecEjecucion, TipoAccionProgramada tp, boolean ajuste)
            throws BusinessException, RuleException, ApiException {
        AccionesProgramadasPRDTO accion = new AccionesProgramadasPRDTO();
        accion.setFecEjecucion(fecEjecucion);
        accion.setFecIntro(new Date());
        accion.setIndAccion(tp.getId());
        if (dto.getAbonado().getCodProvision() == null) {
            accion.setCodProvision(1);
        } else {
            accion.setCodProvision(dto.getAbonado().getCodProvision());
        }
        if (ajuste)
            accion.setIndAjuste(1);
        else
            accion.setIndAjuste(0);
        accion.setTxtRequest(createJSONObject(dto));
        accionesProgramadasPRBusiness.create(accion);
    }

    private void altaAccionGenerica(AbonadoServicioCCDTO dto) throws BusinessException, RuleException, ApiException {
        crearAccion(dto, dto.getFecDesde(), TipoAccionProgramada.DESACTIVAR);
        if (dto.getFecHasta() != null) {
            crearAccion(dto, dto.getFecHasta(), TipoAccionProgramada.ACTIVAR);
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void eliminarSuspension(AbonadoServicioCCDTO dto) throws RuleException, BusinessException, ApiException {
        try {
            if (dto == null || dto.getAbonado() == null || dto.getAbonado().getId() == null || dto.getId() == null) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                        "No se informado el dto de entrada - dao: " + getDao().getClass().getName());
            }

            dto.setServicio(new ServiciosMKDTO(SUSPENSION_ABONADO, null));

            AbonadoServicioCCDTO asccOriginal = getDao().getByIdSuspension(dto);

            doDelete(dto);

            AbonadosServicioBIDTO asbiFindCCMatch = new AbonadosServicioBIDTO();
            asbiFindCCMatch.setCodAbonado(asccOriginal.getAbonado().getId());
            asbiFindCCMatch.setCodServicio(SUSPENSION_ABONADO);
            asbiFindCCMatch.setFecDesde(asccOriginal.getFecDesde());
            asbiFindCCMatch.setFecHasta(asccOriginal.getFecHasta());

            AbonadosServicioBIDTO sbi = abonadosServicioBIBusiness.findCCMatch(asbiFindCCMatch);
            if (sbi != null) {
                abonadosServicioBIBusiness.eliminarSuspension(sbi);
            } else {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                        "Abonado Servicio BI no encontrado: " + asbiFindCCMatch.toString());
            }

            ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.ALEA_ONOFF);
            boolean activeAleaOnOff = param != null && !StringUtils.isBlank(param.getValor());

            if (activeAleaOnOff && dto.getAbonado().getCodProvision() != null) {
                eliminarAccion(dto);
            }

            operacionesLogGEBusiness.addOperacion(IOperacionesLogGEBusiness.USERTASK.ELIMINAR_SUSPENSION);

            LogCCDTO logDTO = LogCCBusiness.getAbonadoASLogCCBusiness(dto.getAbonado());
            logDTO.setDescription("[abonado: " + dto.getAbonado().getId() + " ; suspension: " + dto.getId() + " ]");
            logDTO.setTxtOperacion(LogCCBusiness.OPERACION.ELIMINAR_SUSPENSION.name());
            logDTO.setClass(this.getClass());
            logDTO.setTxtDetalle(StringUtils.substring(UtilsEnum.instance.toStringObject(dto), 0, 3000));
            logCCBusiness.create(logDTO);

        } catch (BusinessInternalException | SQLException | GossanMapperException e) {
            throw new BusinessException(e.getMessage(), e);
        }
    }

    /**
     * @param dto
     * @throws BusinessException
     * @throws RuleException
     */
    // private void registrarOperacion(AbonadoServicioCCDTO dto, long codOperacion) throws BusinessException, RuleException {
    // OperacionesQEDTO operaciones = new OperacionesQEDTO();
    // operaciones.setCodCodigo(dto.getAbonado().getId());
    // operaciones.setCodSec(dto.getId());
    // operaciones.setCodSecundario(SUSPENSION_ABONADO);
    // operaciones.setCodTabla(3l);
    // operaciones.setFecOperacion(new Date());
    // operaciones.setCodOperacion(codOperacion);
    //
    // operacionesQEBusiness.create(operaciones);
    // }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public List<AbonadoServicioCCDTO> buscarSuspension(AbonadoServicioCCDTO dto) throws BusinessException {
        try {
            return this.getDao().obtenerSuspensiones(dto);
        } catch (SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        } catch (GossanMapperException sql) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), sql);
        }
    }

    /**
     * @param dto
     * @throws BusinessException
     * @throws RuleException
     * @throws GossanMapperException
     * @throws SQLException
     */
    private void validarSuspension(AbonadoServicioCCDTO dto) throws BusinessException, RuleException, SQLException, GossanMapperException {
        if (dto.getAbonado() == null || dto.getAbonado().getId() == null) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), "No se ha informado el código del abonado");
        }

        if (dto.getFecDesde() == null) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_SUSPESION_FECHA_DESDE));
        }
        //
        // if (dto.getFecHasta() == null) {
        // throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_SUSPESION_FECHA_HASTA));
        // }

        if (dto.getFecHasta() != null
                && UtilsEnum.instance.limpiarFecha(dto.getFecHasta()).before(UtilsEnum.instance.limpiarFecha(dto.getFecDesde()))) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_SUSPESION_FECHA_DSDHASTA));
        }

        Integer solape = getDao().solapeDeFechasGenerico(dto);

        if (solape != null && solape.intValue() > 0) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_SUSPESION_SOLAPE_FECHA));
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public List<AbonadoServicioCCDTO> obtenerTodosPorAbonado(AbonadoServicioCCDTO dto) throws BusinessException {
        if (dto == null || dto.getAbonado() == null || dto.getAbonado().getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parametros");
        }
        try {
            return getDao().obtenerTodosPorAbonado(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void deleteServiciosNoVinculados(AbonadoServicioCCDTO dto) throws BusinessException {
        if (dto == null || dto.getAbonado() == null || dto.getAbonado().getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parametros");
        }
        try {
            getDao().deleteServiciosNoVinculados(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public Long obtenerCiclosPendientes(AbonadoServicioCCDTO dto) throws BusinessException {
        if (dto == null || dto.getServicio() == null || dto.getServicio().getId() == null || dto.getAbonado() == null
                || dto.getAbonado().getId() == null)
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan datos");
        try {
            return getDao().obtenerCiclosPendientes(dto);
        } catch (Exception ex) {
            throw new BusinessException(ex.getMessage(), ex);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public List<AbonadoServicioCCDTO> findRequiredServices(AbonadoServicioCCDTO dto) throws BusinessException {
        if (dto == null || dto.getAbonado() == null || dto.getAbonado().getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parametros");
        }
        try {
            return getDao().findRequiredServices(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void eliminarSuspensionesVigenteYFuturas(AbonadoServicioCCDTO dto) throws BusinessException {
        if (dto == null || dto.getAbonado() == null || dto.getAbonado().getId() == null)
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan datos");
        try {
            getDao().eliminarSuspensionesVigenteYFuturas(dto);
        } catch (Exception ex) {
            throw new BusinessException(ex.getMessage(), ex);
        }
        abonadosServicioBIBusiness.eliminarSuspensionesVigenteYFuturas(new AbonadosServicioBIDTO().setCodAbonadoObject(dto.getAbonado().getId()));
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void cerrarSuspension(AbonadoServicioCCDTO dto) throws BusinessException {
        if (dto == null || dto.getAbonado() == null || dto.getAbonado().getId() == null)
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan datos");
        try {
            getDao().cerrarSuspension(dto);
        } catch (Exception ex) {
            throw new BusinessException(ex.getMessage(), ex);
        }
        abonadosServicioBIBusiness.cerrarSuspension(new AbonadosServicioBIDTO().setCodAbonadoObject(dto.getAbonado().getId()));
    }

    private void validar(AbonadoServicioCCDTO dto) throws ApiException {
        if (dto.getFecDesde() == null)
            throw new ApiException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "fecDesde"));

        if (dto.getServicio() == null || dto.getServicio().getId() == null)
            throw new ApiException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "servicio.id"));

        if (dto.getId() == null) { // Creación abonado servicio

            // Valores requeridos función configurarValoresDefectoServicioPaquete
            if (StringUtils.isBlank(dto.getTxtConcepto()) || dto.getImpPrecio() == null) {
                if (dto.getAbonado() == null || dto.getAbonado().getPaquete() == null || dto.getAbonado().getPaquete().getId() == null)
                    throw new ApiException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "abonado.paquete.id"));
            }
        } else { // Modificación abonado servicio

        }
    }
}