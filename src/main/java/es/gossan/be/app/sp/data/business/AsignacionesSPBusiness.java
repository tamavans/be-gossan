package es.gossan.be.app.sp.data.business;

import java.sql.SQLException;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.sp.data.mapper.AsignacionesSPMapper;
import es.gossan.be.core.AdapterBasicBusiness;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessErrorCode;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.BusinessInternalException;
import es.gossan.be.core.exceptions.GossanMapperException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.common.dto.app.sp.incidencias.AsignacionesSPDTO;
import es.gossan.common.lang.FinalKeyPropertiesEnum;

@Component("asignacionesSPBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class AsignacionesSPBusiness extends AdapterBasicBusiness<AsignacionesSPDTO, AsignacionesSPMapper> implements IAsignacionesSPBusiness {

    /**
     * 
     */
    private static final long serialVersionUID = 4362402005451501982L;

    // private static final Logger logger = Logger.getLogger(AsignacionesSPBusiness.class);

    @Override
    @Autowired(required = true)
    public void setDao(AsignacionesSPMapper asignacionesSPDAO) {
        super.setDao(asignacionesSPDAO);
    }

    @Override
    public void init() {
    }

    @Override
    protected void beforeCreate(AsignacionesSPDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);
        validateSP(dto);
    }

    @Override
    protected void beforeModify(AsignacionesSPDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeModify(dto);
        validateSP(dto);
    }

    @Override
    protected void afterDelete(AsignacionesSPDTO dto) throws RuleException, BusinessException, ApiException {

        super.afterDelete(dto);
        List<AsignacionesSPDTO> elist = null;

        try {

            if (getDao().asignadoAccionAsistente(dto) > 0) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_SP_ALLOCAT_VAL_ENUSO));
            }
            if (getDao().asignadoIncidenciaAsistente(dto) > 0) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_SP_ALLOCAT_VAL_ENUSO));
            }
            if (getDao().asignadoIncidencia(dto) > 0) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_SP_ALLOCAT_VAL_ENUSO));
            }
            if (getDao().asignadoPlanIncidencia(dto) > 0) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_SP_ALLOCAT_VAL_ENUSO));
            }
            if (getDao().asignadoGeoPosition(dto) > 0) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_SP_ALLOCAT_VAL_ENUSO));
            }
            if (getDao().asignadoPaqueteIncidencia(dto) > 0) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_SP_ALLOCAT_VAL_ENUSO));
            }

            // despues de eliminar actualizamos todos los registros que en los que era responsable y lo ponemos a null.
            elist = getDao().find(new AsignacionesSPDTO(null, null, null, dto.getId()));
            for (AsignacionesSPDTO item : elist) {
                item.setManager(new AsignacionesSPDTO());
                getDao().update(item);
            }
        } catch (GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        } catch (SQLException sql) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), sql);
        }
    }

    private void validateSP(AsignacionesSPDTO dto) throws RuleException, BusinessException {
        if (StringUtils.isBlank(dto.getName())) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_SP_ALLOCAT_VAL_NAME));
        }

        try {
            if (getDao().exists(dto) > 0) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_SP_ALLOCAT_VAL_EXISTS));
            }
        } catch (GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        } catch (SQLException sql) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), sql);
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional(rollbackFor = BusinessException.class)
    public List<AsignacionesSPDTO> getComboManager(AsignacionesSPDTO criteria) throws RuleException, BusinessException {
        List<AsignacionesSPDTO> list = null;

        try {
            list = getDao().getComboManager((criteria != null) ? criteria : new AsignacionesSPDTO());
        } catch (GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        } catch (SQLException sql) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), sql);
        }
        return list;
    }

    @Override
    @Transactional(rollbackFor = BusinessException.class)
    public List<AsignacionesSPDTO> obtenerAsignacionesIncidencias(AsignacionesSPDTO dto) throws BusinessException {
        if (dto == null || dto.getCodIncidencia() == null || dto.getCodSeq() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "faltan parametros");
        }
        try {
            return getDao().obtenerAsignacionesIncidencias(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
    }

}
