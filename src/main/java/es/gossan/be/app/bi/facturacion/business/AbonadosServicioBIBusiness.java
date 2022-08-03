package es.gossan.be.app.bi.facturacion.business;

import java.sql.SQLException;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.bi.facturacion.mapper.AbonadosBIMapper;
import es.gossan.be.app.bi.facturacion.mapper.AbonadosServicioBIMapper;
import es.gossan.be.app.cc.abonados.business.AbonadoServicioCCBusiness;
import es.gossan.be.app.cc.abonados.business.AbonadoServicioCalcularFecha;
import es.gossan.be.app.mk.business.IServiciosMKBusiness;
import es.gossan.be.core.AdapterBasicBusiness;
import es.gossan.be.core.SystemConfig;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessErrorCode;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.BusinessInternalException;
import es.gossan.be.core.exceptions.GossanMapperException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.common.dto.app.bi.facturacion.AbonadosBIDTO;
import es.gossan.common.dto.app.bi.facturacion.AbonadosServicioBIDTO;
import es.gossan.common.dto.app.cc.abonados.TipoDescuentoServicio;
import es.gossan.common.dto.app.mk.comercial.PaqueteServicioMKDTO;
import es.gossan.common.dto.app.mk.comercial.ServiciosMKDTO;
import es.gossan.common.lang.FinalKeyPropertiesEnum;
import es.gossan.common.utils.Constantes;
import es.gossan.common.utils.UtilsEnum;
import es.gossan.common.utils.conn.ClientList;

@Component("abonadosServicioBIBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class AbonadosServicioBIBusiness extends AdapterBasicBusiness<AbonadosServicioBIDTO, AbonadosServicioBIMapper>
        implements IAbonadosServicioBIBusiness {
    /**
     * serial uid
     */
    private static final long serialVersionUID = 2782134382581183899L;

    @Autowired
    private SystemConfig systemConfig;

    @Autowired
    private IServiciosMKBusiness serviciosMKBusiness;

    @Autowired
    private AbonadoServicioCalcularFecha abonadoServicioCalcularFecha;

    @Autowired
    private AbonadosBIMapper abonadosBIDAO;

    @Override
    @Autowired(required = true)
    public void setDao(AbonadosServicioBIMapper abonadosServicioBIDAO) {
        super.setDao(abonadosServicioBIDAO);
    }

    @Override
    public void init() {
    }

    @Override
    protected void beforeCreate(AbonadosServicioBIDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);

        if (dto.getNumContadorDesc() == null) {
            dto.setNumContadorDesc(1l);
        }

        if (dto.getNumContadorOrig() == null) {
            dto.setNumContadorOrig(1l);
        }

        // / este codigo debe ser igual en cc
        ServiciosMKDTO servicio = serviciosMKBusiness.findById(new ServiciosMKDTO(dto.getCodServicio(), null));
        if (servicio != null && servicio.getIndFacturacion() != null && servicio.getIndFacturacion().intValue() == 0) {
            // Alta
            if (dto.getNumCiclosAplicarServicio() == null) {
                dto.setNumCiclosAplicarServicio(1l);
            }
        } else {
            dto.setNumCiclosAplicarServicio(null);
        }

        if (dto.getIndProrrate() == null) {
            dto.setIndProrrate(1);
        }

        if (dto.getFecDesde() != null) {
            dto.setFecDesde(UtilsEnum.instance.limpiarFecha(dto.getFecDesde()));
        }
        if (dto.getFecHasta() != null) {
            dto.setFecHasta(UtilsEnum.instance.limpiarFecha(dto.getFecHasta()));
        }
        if (dto.getIndTipoDescuento() == null) {
            dto.setIndTipoDescuento(TipoDescuentoServicio.SIN_DESCUENTO.value());
            dto.setNumDescuento(null);
        } else {
            switch (TipoDescuentoServicio.of(dto.getIndTipoDescuento())) {
                case SIN_DESCUENTO:
                    dto.setNumDescuento(null);
                    break;
                default: // no hya validacioens se supone que han pasado las de cc
                    break;
            }
        }

        if (dto.getFecHasta() == null) {
            dto.setFecHasta(getDefaultFecHasta(dto));
        }

        validarSolapeDeFechas(dto);
    }

    private Date getDefaultFecHasta(AbonadosServicioBIDTO dto) throws BusinessException {
        try {

            AbonadosBIDTO abonado = abonadosBIDAO.getById(new AbonadosBIDTO(dto.getCodAbonado()));

            Optional<Date> fecHasta = abonadoServicioCalcularFecha.obtenerFecha(dto.getFecDesde(),
                    new PaqueteServicioMKDTO(abonado.getCodPaqueteservicio(), dto.getCodServicio()));
            return fecHasta.orElse(dto.getFecHasta());

        } catch (SQLException | GossanMapperException e) {
            throw new BusinessException(e.getMessage(), e);
        }
    }

    @Override
    protected void beforeModify(AbonadosServicioBIDTO dto) throws RuleException, BusinessException, ApiException {

        if (dto == null || dto.getCodAbonado() == null || dto.getCodServicio() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parametros");
        }

        if (dto.getNumContadorDesc() == null) {
            dto.setNumContadorDesc(1l);
        }

        if (dto.getNumContadorOrig() == null) {
            dto.setNumContadorOrig(1l);
        }

        // / este codigo debe ser igual en cc
        ServiciosMKDTO servicio = serviciosMKBusiness.findById(new ServiciosMKDTO(dto.getCodServicio(), null));
        if (servicio != null && servicio.getIndFacturacion() != null && servicio.getIndFacturacion().intValue() == 0) {
            // Alta
            if (dto.getNumCiclosAplicarServicio() == null) {
                dto.setNumCiclosAplicarServicio(1l);
            }
        } else {
            dto.setNumCiclosAplicarServicio(null);
        }

        if (dto.getFecDesde() != null) {
            dto.setFecDesde(UtilsEnum.instance.limpiarFecha(dto.getFecDesde()));
        }
        if (dto.getFecHasta() != null) {
            dto.setFecHasta(UtilsEnum.instance.limpiarFecha(dto.getFecHasta()));
        }
        if (dto.getIndTipoDescuento() == null) {
            dto.setIndTipoDescuento(TipoDescuentoServicio.SIN_DESCUENTO.value());
            dto.setNumDescuento(null);
        } else {
            switch (TipoDescuentoServicio.of(dto.getIndTipoDescuento())) {
                case SIN_DESCUENTO:
                    dto.setNumDescuento(null);
                    break;
                default: // no hya validacioens se supone que han pasado las de cc
                    break;
            }
        }

        validarSolapeDeFechas(dto);
    }

    @Override
    protected void beforeDelete(AbonadosServicioBIDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeDelete(dto);
        if (dto.getCodAbonado() == null || dto.getCodSec() == null || dto.getCodServicio() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parametros");
        }
    }

    @Override
    protected void beforeFindById(AbonadosServicioBIDTO dto) throws RuleException, BusinessException {
        if (dto == null || dto.getCodAbonado() == null || dto.getCodServicio() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parámetros");
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public Boolean existeServicioYNoBaja(AbonadosServicioBIDTO dto) throws BusinessException {
        if (dto == null || dto.getCodAbonado() == null || dto.getCodServicio() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                    new Exception("Faltan parametros" + UtilsEnum.instance.toStringObject(dto)));
        }
        try {
            return getDao().existeServicioYNoBaja(dto) > 0;
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), new Exception(UtilsEnum.instance.toStringObject(dto)));
        }

    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void anularBajaServicio(AbonadosServicioBIDTO dto) throws BusinessException {
        if (dto == null || dto.getCodSec() == null || dto.getCodAbonado() == null || dto.getCodServicio() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parametros");
        }

        try {
            // UPDATE BI_ABONADOSERVICIO SET FEC_HASTA=null WHERE COD_SEC=? AND COD_ABONADO=? AND COD_SERVICIO=?
            getDao().anularBajaServicio(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void baja(AbonadosServicioBIDTO dto) throws BusinessException {
        if (dto == null || dto.getCodAbonado() == null || dto.getCodServicio() == null || dto.getCodSec() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parametros");
        }
        try {
            getDao().bajaAbonadoServicio(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public List<AbonadosServicioBIDTO> findSinCodSec(AbonadosServicioBIDTO dto) throws BusinessException {
        if (dto == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parámetros");
        }
        try {
            return getDao().findSinCodSec(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    /**
     * Al rehabilitar activa el indprorreto de los opcionales con fecha vigente para que se facture segun corresponda.
     * 
     * @param dto
     * @throws BusinessException
     */
    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void rehaiblitarProrrateo(AbonadosServicioBIDTO dto) throws BusinessException {

        if (dto == null || dto.getCodAbonado() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parametros");
        }
        try {
            getDao().updateRehabilitacionProrrateo(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    @Deprecated
    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void rehabilitar(AbonadosServicioBIDTO dto) throws BusinessException {
        List<AbonadosServicioBIDTO> list = null;

        if (dto == null || dto.getCodAbonado() == null || dto.getFecBaja() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parametros");
        }

        try {
            // OBTENER SERVICIOS MENSUALES
            dto.setTipoFacturacion(1); // Facturacion periodica
            list = getDao().serviciosParaRehabilitar(dto);
            if (list != null && !list.isEmpty()) {
                for (AbonadosServicioBIDTO abservicio : list) {
                    if (abservicio.getCodServicio().longValue() != AbonadoServicioCCBusiness.SUSPENSION_ABONADO) {
                        // Si tiene fecha baja entendemos que la fecha hasta se modificó en la baja.
                        if (!StringUtils.equalsIgnoreCase(systemConfig.value(Constantes.SystemConfig.CLIENTE_ID), ClientList.ONLYCABLE.name())
                                || abservicio.getCodServicio().longValue() != AbonadoServicioCCBusiness.SERVICIO_BONIFICACION_ONLY) {
                            if (UtilsEnum.instance.equalsObject(dto.getFecBaja(), abservicio.getFecHasta())) {
                                // las bonificaciones no se rehabilitan
                                abservicio.setFecHasta(null);
                                abservicio.setNumContadorDesc(abservicio.getNumContadorOrig());
                                abservicio.setIndProrrate(1);
                                abservicio.setFecDesde(dto.getFecDesde());
                                super.doCreate(abservicio);
                            }
                        } else {
                            if (UtilsEnum.instance.entre(abservicio.getFecDesde(), abservicio.getFecHasta(), dto.getFecDesde())) {
                                abservicio.setIndProrrate(1);
                                super.doModify(abservicio);
                            }
                        }
                    }
                }
            }

            // OBTENER SERVICIOS ALTA
            // facturación inicial
            dto.setTipoFacturacion(0);
            list = getDao().serviciosParaRehabilitar(dto);
            if (list != null && !list.isEmpty()) {
                for (AbonadosServicioBIDTO abservicio : list) {
                    if (abservicio.getCodServicio().longValue() != AbonadoServicioCCBusiness.SUSPENSION_ABONADO) {
                        if (UtilsEnum.instance.equalsObject(dto.getFecBaja(), abservicio.getFecHasta())) {
                            abservicio.setFecHasta(null);
                            anularBajaServicio(abservicio);
                        }
                    }
                }
            }
        } catch (SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        } catch (GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        } catch (BusinessInternalException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }

    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void anularBaja(AbonadosServicioBIDTO dto) throws BusinessException {

        List<AbonadosServicioBIDTO> list = null;
        AbonadosServicioBIDTO filtro = new AbonadosServicioBIDTO();
        filtro.setCodAbonado(dto.getCodAbonado());

        try {
            list = getDao().find(filtro);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
        if (list != null && !list.isEmpty()) {
            for (AbonadosServicioBIDTO servicio : list) {
                // Anulamos la baja del servicio, pasamos de las suspensiones
                if (servicio.getCodServicio() != null && servicio.getCodServicio().longValue() != AbonadoServicioCCBusiness.SUSPENSION_ABONADO) {
                    try {
                        // comprobar si only si bonificaion
                        if (!StringUtils.equalsIgnoreCase(systemConfig.value(Constantes.SystemConfig.CLIENTE_ID), ClientList.ONLYCABLE.name())
                                || servicio.getCodServicio().longValue() != AbonadoServicioCCBusiness.SERVICIO_BONIFICACION_ONLY) {
                            if (UtilsEnum.instance.equalsObject(dto.getFecBaja(), servicio.getFecHasta())) {
                                servicio.setFecHasta(null);
                            }
                        }
                        servicio.setFecBaja(null);
                        getDao().anularBajaServicio(servicio);
                    } catch (Exception e) {
                        throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
                    }
                }
            }
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void altaSuspension(AbonadosServicioBIDTO dto) throws BusinessException {
        if (dto.getCodAbonado() == null || dto.getFecDesde() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parametros");
        }
        try {

            if (dto.getFecDesde() != null) {
                dto.setFecDesde(UtilsEnum.instance.limpiarFecha(dto.getFecDesde()));
            }
            if (dto.getFecHasta() != null) {
                dto.setFecHasta(UtilsEnum.instance.limpiarFecha(dto.getFecHasta()));
            }

            dto.setCodServicio(AbonadoServicioCCBusiness.SUSPENSION_ABONADO);
            dto.setImpServicio(0d);
            dto.setNumCiclosAplicarServicio(null);
            dto.setNumContadorDesc(1l);
            dto.setNumContadorOrig(1l);
            dto.setIndProrrate(0);

            doCreate(dto);
        } catch (BusinessInternalException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void modificarSuspension(AbonadosServicioBIDTO dto) throws BusinessException {
        if (dto.getCodAbonado() == null || dto.getCodServicio() == null || dto.getFecDesde() == null || dto.getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parametros");
        }
        try {
            if (dto.getFecDesde() != null) {
                dto.setFecDesde(UtilsEnum.instance.limpiarFecha(dto.getFecDesde()));
            }
            if (dto.getFecHasta() != null) {
                dto.setFecHasta(UtilsEnum.instance.limpiarFecha(dto.getFecHasta()));
            }
            doModify(dto);
        } catch (BusinessInternalException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void cerrarSuspension(AbonadosServicioBIDTO dto) throws BusinessException {
        if (dto.getCodAbonado() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parametros");
        }
        try {
            getDao().cerrarSuspension(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void eliminarSuspension(AbonadosServicioBIDTO dto) throws BusinessException {
        if (dto.getCodAbonado() == null || dto.getCodServicio() == null || dto.getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parametros");
        }
        try {
            doDelete(dto);
        } catch (BusinessInternalException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void eliminarSuspensionesVigenteYFuturas(AbonadosServicioBIDTO dto) throws BusinessException {
        if (dto == null || dto.getCodAbonado() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parametros");
        }
        try {
            getDao().eliminarSuspensionesVigenteYFuturas(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void eliminarPorAbonado(AbonadosServicioBIDTO dto) throws BusinessException {
        if (dto.getCodAbonado() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parametros");
        }
        try {
            getDao().eliminarPorAbonado(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void deleteServiciosNoVinculados(AbonadosServicioBIDTO dto) throws BusinessException {
        if (dto == null || dto.getCodAbonado() == null) {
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
    public AbonadosServicioBIDTO findCCMatch(AbonadosServicioBIDTO dto) throws BusinessException {

        if (dto == null || dto.getCodAbonado() == null || dto.getCodServicio() == null || dto.getFecDesde() == null)
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parametros");
        try {
            List<AbonadosServicioBIDTO> list = getDao().findCCMatch(dto);
            if (list != null && !list.isEmpty())
                return list.get(0);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
        return null;
    }

    private void validarSolapeDeFechas(AbonadosServicioBIDTO dto) throws BusinessException, ApiException {
        try {
            if (this.getDao().solapeDeFechasGenerico(dto) > 0)
                throw new ApiException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_ABONADO_SERVICIO_SOLAPE_DE_FECHA,
                        "(" + dto.getFecDesde().toString() + " - " + dto.getFecHasta().toString() + ")", dto.getCodServicio().toString()));
        } catch (SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        } catch (GossanMapperException sql) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), sql);
        }
    }
}