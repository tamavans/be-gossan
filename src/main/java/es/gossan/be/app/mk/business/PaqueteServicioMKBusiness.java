package es.gossan.be.app.mk.business;

import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.mk.mapper.PaqueteServicioMKMapper;
import es.gossan.be.core.AdapterBasicBusiness;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessErrorCode;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.BusinessInternalException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.common.dto.app.mk.comercial.PaqueteServicioMKDTO;
import es.gossan.common.lang.FinalKeyPropertiesEnum;
import es.gossan.common.utils.Constantes;
import es.gossan.common.utils.UtilsEnum;
import es.gossan.common.utils.formatters.GosFormatter;

@Component("paqueteServicioMKBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class PaqueteServicioMKBusiness extends AdapterBasicBusiness<PaqueteServicioMKDTO, PaqueteServicioMKMapper>
        implements IPaqueteServicioMKBusiness {
    /**
     * serial uid
     */
    private static final long serialVersionUID = 1466771955351520130L;

    @Autowired
    private IServiciosMKBusiness serviciosMKBusiness;

    @Override
    @Autowired(required = true)
    public void setDao(PaqueteServicioMKMapper paqueteServicioMKDAO) {
        super.setDao(paqueteServicioMKDAO);
    }

    @Override
    public void init() {
    }

    @Override
    protected void beforeCreate(PaqueteServicioMKDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);

        if (dto.getIndOpcional() == null) {
            dto.setIndOpcional(0); // si no se indica será obligatorio
        }
        // si es obligatorio

        if (dto.getIndOpcional().intValue() == 0) {
            dto.setIndVisible(1);
            dto.setNumCiclosAplicar(null);
            dto.setNumCiclosFact(1l);
        } else {
            if (dto.getNumCiclosAplicar() != null && dto.getNumCiclosAplicar().longValue() <= 0) {
                dto.setNumCiclosAplicar(null);
            }
        }

        if (dto.getIndFacturable() == null) {
            dto.setIndFacturable(0);
        }

        if (dto.getIndVisible() == null) {
            dto.setIndVisible(1);
        }

        if (dto.getServicio().getId() == null) {
            serviciosMKBusiness.create(dto.getServicio());
        }

        PaqueteServicioMKDTO item = new PaqueteServicioMKDTO();
        item.setPaquete(dto.getPaquete());
        item.setServicio(dto.getServicio());
        try {
            item = getDao().getById(item);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }

        if (item != null) {
            if (item.getFecHasta() == null) {
                SimpleDateFormat sdf = new SimpleDateFormat(utilsMessages.getMessage(FinalKeyPropertiesEnum.CORE_GENERIC_DATE_FORMAT_SHORT));
                DecimalFormat df = new DecimalFormat(GosFormatter.Numerics.DEF_DECIMAL_FORMATO);
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_PAQUETE_SERVICIO_VIGENCIA_SOLAPE_SERV,
                        sdf.format(item.getFecDesde()), df.format(item.getImpPrecio()), dto.getServicio().getName()));
                // Hay un servicio vigente desde {0} con un coste {1}
            } else {
                if (UtilsEnum.instance.compararFechas(dto.getFecDesde(), item.getFecHasta()) <= 0) {
                    SimpleDateFormat sdf = new SimpleDateFormat(utilsMessages.getMessage(FinalKeyPropertiesEnum.CORE_GENERIC_DATE_FORMAT_SHORT));
                    DecimalFormat df = new DecimalFormat(GosFormatter.Numerics.DEF_DECIMAL_FORMATO);
                    throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_PAQUETE_SERVICIO_VIGENCIA_SOLAPE_FEC_HASTA,
                            sdf.format(item.getFecHasta()), df.format(item.getImpPrecio()), dto.getServicio().getName()));
                    // hay un servicio vigente hasta {0} con un coste {1}. La fecha debe ser posterior a la fecha {2}
                } else {
                    if (dto.getServicio() != null && dto.getServicio().getFecDesde() != null) {
                        if (UtilsEnum.instance.compararFechas(dto.getFecDesde(), dto.getServicio().getFecDesde()) < 0
                                || (dto.getServicio().getFecHasta() != null
                                        && UtilsEnum.instance.compararFechas(dto.getFecDesde(), dto.getServicio().getFecHasta()) > 0)) {
                            SimpleDateFormat sdf = new SimpleDateFormat(
                                    utilsMessages.getMessage(FinalKeyPropertiesEnum.CORE_GENERIC_DATE_FORMAT_SHORT));
                            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_PAQUETE_SERVICIO_VIGENCIA_ALTA_SERV,
                                    sdf.format(dto.getServicio().getFecDesde()),
                                    dto.getServicio().getFecHasta() != null ? sdf.format(dto.getServicio().getFecHasta()) : ""

                            ));
                        }
                    }
                }
            }
        }

        if (dto.getFecDesde() == null) {
            try {
                dto.setFecDesde(new SimpleDateFormat(Constantes.DateFormat.SHORT)
                        .parse("01/01/" + String.valueOf((new GregorianCalendar()).get(GregorianCalendar.YEAR))));
            } catch (Exception ex) {
                dto.setFecDesde(new Date());
            }
        }
    }

    protected PaqueteServicioMKDTO doOldCreate(PaqueteServicioMKDTO dto) throws BusinessInternalException {
        PaqueteServicioMKDTO paqs = dto;

        // TODO revisar todo el codigo.-->
        if (dto.getServicio().getId() == null) {
            paqs = super.doCreate(dto);
        } else {

            // al crear si es un servicio nuevo, pero existente tenemos quenter en cuenta que la fecha actual no sea inferior a la fecha del servicio
            // anterior.
            Long val = null;
            try {
                val = getDao().existe(dto);
            } catch (Exception ex) {
                throw new BusinessInternalException(ex.getMessage(), ex);
            }

            if (val == null || val.longValue() == 0) {
                super.doCreate(dto);
            } else {
                if (dto.getFecOperacion() != null) {
                    dto.setFecHasta(dto.getFecHasta());
                    try {
                        getDao().actualizarRegistroAnterior(dto);
                    } catch (Exception ex) {
                        throw new BusinessInternalException(ex.getMessage(), ex);
                    }
                    dto.setFecDesde(dto.getFecOperacion());
                    dto.setFecHasta(null);
                    super.doCreate(dto);
                } else {
                    super.modify(dto);
                }
            }
        }

        return paqs;
    }

    @Override
    protected void beforeModify(PaqueteServicioMKDTO dto) throws RuleException, BusinessException {
        if (dto == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                    "No se informado el dto de entrada - dao: " + getDao().getClass().getName());
        }

        if (dto.getNumCiclosAplicar() != null && dto.getNumCiclosAplicar().longValue() <= 0) {
            dto.setNumCiclosAplicar(null);
        }

        if (dto.getIndFacturable() == null) {
            dto.setIndFacturable(0);
        }

        if (dto.getIndOpcional() == null) {
            dto.setIndOpcional(0);
        }

        if (dto.getIndOpcional().intValue() == 0) {
            dto.setIndVisible(1);
        }

        if (dto.getIndVisible() == null) {
            dto.setIndVisible(1);
        }

        PaqueteServicioMKDTO item = new PaqueteServicioMKDTO();
        item.setPaquete(dto.getPaquete());
        item.setServicio(dto.getServicio());
        try {
            item = getDao().getById(item);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }

        if (item.getFecHasta() != null) {
            if (UtilsEnum.instance.compararFechas(dto.getFecDesde(), item.getFecHasta()) <= 0) {
                SimpleDateFormat sdf = new SimpleDateFormat(utilsMessages.getMessage(FinalKeyPropertiesEnum.CORE_GENERIC_DATE_FORMAT_SHORT));
                DecimalFormat df = new DecimalFormat(GosFormatter.Numerics.DEF_DECIMAL_FORMATO);
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_PAQUETE_SERVICIO_VIGENCIA_SOLAPE_FEC_HASTA,
                        sdf.format(item.getFecHasta()), df.format(item.getImpPrecio()), dto.getServicio().getName()));
                // hay un servicio vigente hasta {0} con un coste {1}. La fecha debe ser posterior a la fecha {2}
            }
        }
    }

    @Override
    protected PaqueteServicioMKDTO doModify(PaqueteServicioMKDTO dto) throws BusinessInternalException {
        if (dto.getFecOperacion() == null) {
            return super.doModify(dto);
        } else {
            dto.setFecOperacion(UtilsEnum.instance.limpiarFecha(dto.getFecOperacion()));

            dto.setFecHasta(dto.getFecOperacion());
            try {
                getDao().actualizarRegistroAnterior(dto);
            } catch (Exception ex) {
                throw new BusinessInternalException(ex.getMessage(), ex);
            }
            dto.setFecDesde(dto.getFecOperacion());
            dto.setFecHasta(null);

            return doCreate(dto);
        }
    }

    @Override
    protected void beforeDelete(PaqueteServicioMKDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeDelete(dto);

        if (dto.getServicio() == null || dto.getServicio().getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parametros");
        }

        if (dto.getPaquete() == null || dto.getPaquete().getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Falta parametros");
        }

        if (dto.getFecOperacion() == null) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_PAQUETE_SERVICIO_VIGENCIA_FEC_BAJA));
        }

        if (UtilsEnum.instance.compararFechas(dto.getFecOperacion(), dto.getFecDesde()) < 0) {
            SimpleDateFormat sdf = new SimpleDateFormat(utilsMessages.getMessage(FinalKeyPropertiesEnum.CORE_GENERIC_DATE_FORMAT_SHORT));
            throw new RuleException(
                    utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_PAQUETE_SERVICIO_VIGENCIA_DELETE, sdf.format(dto.getFecOperacion())));
            // No se puede aplicar una baja antes de la fecha de inicio del servicio {0}
        }
    }

    @Override
    protected void doDelete(PaqueteServicioMKDTO dto) throws BusinessInternalException {
        try {
            dto.setFecHasta(dto.getFecOperacion());
            getDao().actualizarRegistroAnterior(dto);
        } catch (Exception ex) {
            dto.setFecHasta(null);
            throw new BusinessInternalException(ex.getMessage(), ex);
        }
    }

    @Override
    protected void beforeFindById(PaqueteServicioMKDTO dto) throws RuleException, BusinessException {
        if (dto == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                    "No se informado el id en la consulta al dao: " + getDao().getClass().getName());
        }
    }

    @Transactional(rollbackFor = BusinessInternalException.class)
    public void modifyAll(List<PaqueteServicioMKDTO> servicios) throws BusinessException, RuleException, ApiException {
        if (servicios != null && !servicios.isEmpty()) {
            for (PaqueteServicioMKDTO item : servicios) {
                modify(item);
            }
        }
    }

    @Transactional(rollbackFor = BusinessInternalException.class)
    public void createAll(List<PaqueteServicioMKDTO> servicios) throws BusinessException, RuleException, ApiException {
        if (servicios != null && !servicios.isEmpty()) {
            for (PaqueteServicioMKDTO item : servicios) {
                create(item);
            }
        }
    }

    @Transactional(rollbackFor = BusinessInternalException.class)
    public void borrarPorPaquete(PaqueteServicioMKDTO dto) throws BusinessException {
        if (dto == null || dto.getPaquete() == null || dto.getPaquete().getId() == null || dto.getPaquete().getId().intValue() <= 0) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parmaetros");
        }

        try {
            getDao().borrarPorPaquete(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
    }

    @Transactional(rollbackFor = BusinessInternalException.class)
    public List<PaqueteServicioMKDTO> findByAbonadoPackages(PaqueteServicioMKDTO dto) throws BusinessException {
        if (dto == null || dto.getPaquete() == null || dto.getPaquete().getId() == null || dto.getPaquete().getId().intValue() <= 0
                || dto.getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parmaetros");
        }

        try {
            return getDao().findByAbonadoPackages(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void borrarPorPaqueteServicio(PaqueteServicioMKDTO dto) throws BusinessException {
        if (dto == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parámetro");
        }

        if (dto.getPaquete() == null || dto.getPaquete().getId() == null || dto.getPaquete().getId().intValue() <= 0) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan datos del paquete");
        }

        if (dto.getServicio() == null || dto.getServicio().getId() == null || dto.getServicio().getId().intValue() <= 0) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan datos del servicio");
        }

        try {
            getDao().borrarPorPaqueteServicio(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
    }
}