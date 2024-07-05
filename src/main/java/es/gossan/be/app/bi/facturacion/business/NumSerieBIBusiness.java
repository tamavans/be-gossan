package es.gossan.be.app.bi.facturacion.business;

import java.sql.SQLException;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.bi.facturacion.mapper.NumSerieBIMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.common.dto.app.bi.facturacion.NumSerieBIDTO;
import es.gossan.common.lang.FinalKeyPropertiesEnum;

@Component("numSerieBIBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class NumSerieBIBusiness extends AdapterBasicBusiness<NumSerieBIDTO, NumSerieBIMapper> implements INumSerieBIBusiness {

    private static final long serialVersionUID = 6369479330993314307L;

    @Override
    @Autowired(required = true)
    public void setDao(NumSerieBIMapper numSerieBIDAO) {
        super.setDao(numSerieBIDAO);
    }

    @Override
    public void init() {
        // No es necesario hacer nada
    }

    private void validate(NumSerieBIDTO dto) throws RuleException, BusinessException {
        try {
            if (StringUtils.isBlank(dto.getName())) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO,
                        utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_EMPRESAS_FIELD_NAME)));
            }

            if (getDao().exists(dto) > 0) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_RECURSO_YA_EXISTE));
            }
        } catch (GossanMapperException | SQLException e) {
            throw new BusinessException(e.getMessage(), e);
        }
    }

    @Override
    protected void beforeCreate(NumSerieBIDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);

        validate(dto);
    }

    @Override
    protected void beforeModify(NumSerieBIDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeModify(dto);

        validate(dto);
    }

    @Override
    protected void beforeDelete(NumSerieBIDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeDelete(dto);

        try {
            if (getDao().erasable(dto).intValue() != 0) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_RECURSO_ELIMINAR_EN_USO));
            }
        } catch (GossanMapperException | SQLException e) {
            throw new BusinessException(e.getMessage(), e);
        }
    }
}