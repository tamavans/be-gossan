package es.gossan.be.app.mk.business;

import java.util.GregorianCalendar;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.mk.mapper.GRPServicioConceptoMapper;
import es.gossan.be.core.AdapterBasicBusiness;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessErrorCode;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.BusinessInternalException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.common.dto.app.mk.comercial.GRPServicioConceptoDTO;
import es.gossan.common.lang.FinalKeyPropertiesEnum;
import es.gossan.common.utils.UtilsEnum;

@Component("grpServicioConceptoBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class GRPServicioConceptoBusiness extends AdapterBasicBusiness<GRPServicioConceptoDTO, GRPServicioConceptoMapper>
        implements IGRPServicioConceptoBusiness {
    /**
     * serial uid
     */
    private static final long serialVersionUID = 2607739961964954031L;

    @Override
    @Autowired(required = true)
    public void setDao(GRPServicioConceptoMapper grpServicioConceptoDAO) {
        super.setDao(grpServicioConceptoDAO);
    }

    @Override
    public void init() {
    }

    @Override
    protected void beforeCreate(GRPServicioConceptoDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);

        GRPServicioConceptoDTO filtro = obtenerIntervalo(dto);
        if (filtro != null) {
            if (UtilsEnum.instance.compararFechas(dto.getFecDesde(), filtro.getFecDesde()) < 0) {
                // Si la fecha es inferior al intervalo
                GregorianCalendar gc = new GregorianCalendar();
                gc.setTime(filtro.getFecDesde());
                gc.add(GregorianCalendar.DAY_OF_YEAR, -1);
                dto.setFecHasta(gc.getTime());
            } else {
                if (UtilsEnum.instance.compararFechas(dto.getFecDesde(), filtro.getFecHasta()) > 0) {
                    GregorianCalendar gc = new GregorianCalendar();
                    gc.setTime(dto.getFecDesde());
                    gc.add(GregorianCalendar.DAY_OF_YEAR, -1);

                    GRPServicioConceptoDTO sc = new GRPServicioConceptoDTO();
                    sc.setConcepto(dto.getConcepto());
                    sc.setFecHasta(gc.getTime());

                    try {
                        getDao().actualizarUltima(sc);
                    } catch (Exception ex) {
                        throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
                    }
                } else {
                    throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_GRP_SERVICIO_CONCEPTO));
                }
            }
        }
    }

    @Override
    protected void beforeModify(GRPServicioConceptoDTO dto) throws RuleException, BusinessException, ApiException {
        dto.setId(0l);
        super.beforeModify(dto);
    }

    @Override
    protected void beforeDelete(GRPServicioConceptoDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeDelete(dto);
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void delete(GRPServicioConceptoDTO dto) throws BusinessException, RuleException, ApiException {
        super.delete(dto);
        if ((dto.getConcepto() == null || dto.getConcepto().getId() == null)
                && (dto.getGrupoServicio() == null || dto.getGrupoServicio().getId() == null)) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parametros");
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public GRPServicioConceptoDTO obtenerIntervalo(GRPServicioConceptoDTO dto) throws BusinessException {
        GRPServicioConceptoDTO ele = null;
        List<GRPServicioConceptoDTO> list = null;

        try {
            if (dto != null && dto.getConcepto() != null && dto.getConcepto().getId() != null) {
                list = getDao().obtenerIntervalo(dto);

                if (list != null && !list.isEmpty()) {
                    ele = list.get(0);
                }
            }
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }

        return ele;
    }
}