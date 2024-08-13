package es.gossan.be.app.sp.data.business;

import java.sql.SQLException;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.sp.data.mapper.TrabajosSPMapper;
import es.gossan.kernel.app.sp.data.business.IRelTipoTrabajoSPBusiness;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.common.dto.app.sp.incidencias.RelTipoTrabajoSPDTO;
import es.gossan.common.dto.app.sp.incidencias.TiposSPDTO;
import es.gossan.common.dto.app.sp.incidencias.TrabajosSPDTO;
import es.gossan.common.lang.FinalKeyPropertiesEnum;

@Component("trabajosSPBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class TrabajosSPBusiness extends AdapterBasicBusiness<TrabajosSPDTO, TrabajosSPMapper> implements ITrabajosSPBusiness {

    /**
     * 
     */
    private static final long serialVersionUID = -2437156585201836796L;

    @Autowired
    private IRelTipoTrabajoSPBusiness relTipoTrabajoSPBusiness;

    @Override
    @Autowired(required = true)
    public void setDao(TrabajosSPMapper trabajosSPDAO) {
        super.setDao(trabajosSPDAO);
    }

    @Override
    public void init() {
    }

    @Override
    protected void beforeCreate(TrabajosSPDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);
        validateTrabajos(dto);
    }

    @Override
    protected void beforeModify(TrabajosSPDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeModify(dto);
        validateTrabajos(dto);
    }

    @Override
    protected void afterCreate(TrabajosSPDTO dto, TrabajosSPDTO created) throws RuleException, BusinessException, ApiException {
        super.afterCreate(dto, created);
        if (dto.getTipos() != null) {
            for (TiposSPDTO tipo : dto.getTipos())
                relTipoTrabajoSPBusiness.create(new RelTipoTrabajoSPDTO(tipo, created));
        }
    }

    @Override
    protected void afterModify(TrabajosSPDTO dto) throws RuleException, BusinessException, ApiException {
        super.afterModify(dto);
        relTipoTrabajoSPBusiness.delete(new RelTipoTrabajoSPDTO(null, dto));
        if (dto.getTipos() != null) {
            for (TiposSPDTO tipo : dto.getTipos())
                relTipoTrabajoSPBusiness.create(new RelTipoTrabajoSPDTO(tipo, dto));
        }
    }

    @Override
    protected void afterDelete(TrabajosSPDTO dto) throws RuleException, BusinessException, ApiException {
        super.afterDelete(dto);
        relTipoTrabajoSPBusiness.delete(new RelTipoTrabajoSPDTO(null, dto));
    }

    @Override
    protected void beforeDelete(TrabajosSPDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeDelete(dto);
        try {
            if (getDao().erasable(dto).intValue() != 0) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_RESTRIC_TRABAJOS));
            }
        } catch (GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                    "Error al procesar la query - dao: " + getDao().getClass().getName());
        } catch (SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                    "Error al procesar la query - dao: " + getDao().getClass().getName());
        }
    }

    private void validateTrabajos(TrabajosSPDTO dto) throws RuleException, BusinessException {
        if (StringUtils.isBlank(dto.getName())) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_SP_TRABAJOS_VAL_NAME));
        }

        if (dto.getOrder() != null && dto.getOrder().intValue() <= 0) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_SP_TRABAJOS_VAL_DEF));
        }

        if (dto.getPresetTime() != null && dto.getPresetTime().intValue() <= 0) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_SP_TRABAJOS_VAL_PRESETTIME));
        }

        try {
            if (getDao().exists(dto) > 0) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_SP_TRABAJOS_VAL_EXISTS));
            }
        } catch (GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        } catch (SQLException sql) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), sql);
        }

        if (dto.getTipos() != null && !dto.getTipos().isEmpty()) {
            for (TiposSPDTO t : dto.getTipos()) {
                if (t.getId() == null) {
                    throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_FALTAN_PARAMETROS));
                }
            }
        }
    }
}
