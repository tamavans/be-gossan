package es.gossan.be.app.ge.direccion.business;

import java.sql.SQLException;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.ge.direccion.mapper.TipoCalleCCMapper;
import es.gossan.be.core.AdapterBasicBusiness;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.BusinessInternalException;
import es.gossan.be.core.exceptions.GossanMapperException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.common.dto.app.ge.direccion.TipoCalleCCDTO;
import es.gossan.common.lang.FinalKeyPropertiesEnum;
import es.gossan.common.utils.UtilsEnum;

@Component("tipoCalleCCBusiness")
@RequestScope
@Transactional(value = "#{txManager}", rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class TipoCalleCCBusiness extends AdapterBasicBusiness<TipoCalleCCDTO, TipoCalleCCMapper> implements ITipoCalleCCBusiness {
    /**
     * 
     */
    private static final long serialVersionUID = -1050030531779073019L;

    @Override
    @Autowired(required = true)
    public void setDao(TipoCalleCCMapper tipoCalleCCDAO) {
        super.setDao(tipoCalleCCDAO);
    }

    @Override
    public void init() {
        // No es necesario hacer nada
    }

    private void validate(TipoCalleCCDTO dto) throws RuleException, BusinessException {
        try {
            int stringLength;

            if (StringUtils.isBlank(dto.getName())) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO,
                        utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_EMPRESAS_FIELD_NAME)));
            }

            if ((stringLength = UtilsEnum.instance.stringLengthUTF8(dto.getName())) > 10) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_LENGTH,
                        utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_EMPRESAS_FIELD_NAME), String.valueOf(stringLength),
                        String.valueOf(10)));
            }

            if (getDao().exists(dto) > 0) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_RECURSO_YA_EXISTE));
            }
        } catch (GossanMapperException | SQLException e) {
            throw new BusinessException(e.getMessage(), e);
        }
    }

    @Override
    protected void beforeCreate(TipoCalleCCDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);

        validate(dto);
    }

    @Override
    protected void beforeModify(TipoCalleCCDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeModify(dto);

        validate(dto);
    }

    @Override
    protected void beforeDelete(TipoCalleCCDTO dto) throws RuleException, BusinessException, ApiException {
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