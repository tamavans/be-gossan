package es.gossan.be.app.bi.facturacion.business;

import java.sql.SQLException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.bi.facturacion.mapper.NumSerieBIMapper;
import es.gossan.be.core.AdapterBasicBusiness;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessErrorCode;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.BusinessInternalException;
import es.gossan.be.core.exceptions.GossanMapperException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.common.dto.app.bi.facturacion.NumSerieBIDTO;
import es.gossan.common.lang.FinalKeyPropertiesEnum;

@Component("numSerieBIBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class NumSerieBIBusiness extends AdapterBasicBusiness<NumSerieBIDTO, NumSerieBIMapper> implements INumSerieBIBusiness {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 6369479330993314307L;

    @Override
    @Autowired(required = true)
    public void setDao(NumSerieBIMapper numSerieBIDAO) {
        super.setDao(numSerieBIDAO);
    }

    @Override
    public void init() {
    }

    @Override
    protected void beforeCreate(NumSerieBIDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);
        try {
            if (getDao().exists(dto) > 0) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_RECURSO_YA_EXISTE));
            }
        } catch (GossanMapperException | SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e.getMessage());
        }
    }

    @Override
    protected void beforeDelete(NumSerieBIDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeDelete(dto);

        try {
            if (getDao().erasable(dto) > 0) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_RECURSO_ELIMINAR_EN_USO));
            }
        } catch (GossanMapperException | SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e.getMessage());
        }
    }
}