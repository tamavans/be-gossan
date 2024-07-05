package es.gossan.be.app.sp.data.business;

import java.sql.SQLException;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.sp.data.mapper.MensajesSPMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.common.dto.app.sp.incidencias.MensajesSPDTO;
import es.gossan.common.lang.FinalKeyPropertiesEnum;

@Component("mensajesSPBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class MensajesSPBusiness extends AdapterBasicBusiness<MensajesSPDTO, MensajesSPMapper> implements IMensajesSPBusiness {

    /**
     * 
     */
    private static final long serialVersionUID = -8106380473782826888L;

    @Override
    @Autowired(required = true)
    public void setDao(MensajesSPMapper mensajesSPDAO) {
        super.setDao(mensajesSPDAO);
    }

    @Override
    public void init() {
    }

    @Override
    protected void beforeCreate(MensajesSPDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);
        validateEstadosSP(dto);
    }

    @Override
    protected void beforeModify(MensajesSPDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeModify(dto);
        validateEstadosSP(dto);
    }

    private void validateEstadosSP(MensajesSPDTO dto) throws RuleException, BusinessException {
        if (StringUtils.isBlank(dto.getName())) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_SP_MENSAJES_VAL_NAME));
        }

        try {
            if (getDao().exists(dto) > 0) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_SP_MENSAJES_VAL_EXISTS));
            }
        } catch (GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        } catch (SQLException sql) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), sql);
        }
    }
}
