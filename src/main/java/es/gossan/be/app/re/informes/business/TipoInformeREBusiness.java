package es.gossan.be.app.re.informes.business;

import java.sql.SQLException;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.re.informes.mapper.TipoInformeREMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.common.dto.app.re.informes.TipoInformeREDTO;
import es.gossan.common.lang.FinalKeyPropertiesEnum;

@Component("tipoInformeREBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class TipoInformeREBusiness extends AdapterBasicBusiness<TipoInformeREDTO, TipoInformeREMapper> implements ITipoInformeREBusiness {

    /**
     * 
     */
    private static final long serialVersionUID = -7179667854211904912L;

    @Override
    @Autowired(required = true)
    public void setDao(TipoInformeREMapper tipoInformeREDAO) {
        super.setDao(tipoInformeREDAO);
    }

    @Override
    public void init() {
    }

    @Override
    protected void beforeCreate(TipoInformeREDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);
        validateRE(dto);
    }

    @Override
    protected void beforeModify(TipoInformeREDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeModify(dto);
        validateRE(dto);
    }

    /**
     * validar informes antes de la persistencia.
     * 
     * @param dto
     * @throws RuleException
     * @throws BusinessException
     */
    private void validateRE(TipoInformeREDTO dto) throws RuleException, BusinessException {
        if (StringUtils.isBlank(dto.getName())) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_RE_TIPO_VAL_NAME));
        }

        try {
            if (getDao().exists(dto) > 0) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_RE_TIPO_VAL_EXISTS));
            }
        } catch (GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        } catch (SQLException sql) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), sql);
        }
    }

    @Override
    protected void beforeDelete(TipoInformeREDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeDelete(dto);
        try {
            if (getDao().erasable(dto).intValue() != 0) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_RESTRIC_TIP_INF));
            }
        } catch (GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                    "Error al procesar la query - dao: " + getDao().getClass().getName());
        } catch (SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                    "Error al procesar la query - dao: " + getDao().getClass().getName());
        }
    }
}
