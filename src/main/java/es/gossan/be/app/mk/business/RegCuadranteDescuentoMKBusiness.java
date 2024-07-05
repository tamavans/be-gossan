package es.gossan.be.app.mk.business;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.mk.mapper.RegCuadranteDescuentoMKMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.common.dto.app.mk.comercial.RegCuadranteDescuentoMKDTO;

@Component("regCuadranteDescuentoMKBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class RegCuadranteDescuentoMKBusiness extends AdapterBasicBusiness<RegCuadranteDescuentoMKDTO, RegCuadranteDescuentoMKMapper>
        implements IRegCuadranteDescuentoMKBusiness {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 2038243481168596097L;

    @Override
    @Autowired(required = true)
    public void setDao(RegCuadranteDescuentoMKMapper regCuadranteDescuentoMKDAO) {
        super.setDao(regCuadranteDescuentoMKDAO);
    }

    @Override
    public void init() {
    }

    @Override
    protected void afterCreate(RegCuadranteDescuentoMKDTO dto, RegCuadranteDescuentoMKDTO created)
            throws RuleException, BusinessException, ApiException {
        super.afterCreate(dto, created);

        if (dto.getCodLinea() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parámetros");
        }

        if (dto.getCuadrante() == null || dto.getCuadrante().getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parámetros");
        }

        if (StringUtils.isBlank(dto.getIndTipoDescuento())
                || (!"M".equalsIgnoreCase(dto.getIndTipoDescuento()) && !"P".equalsIgnoreCase(dto.getIndTipoDescuento()))) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parámetros");
        }

        if (dto.getImpDescuento() == null || dto.getImpDescuento().doubleValue() <= 0) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parámetros");
        }
    }

    @Override
    protected void beforeModify(RegCuadranteDescuentoMKDTO dto) throws RuleException, BusinessException {
        if (dto == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                    "No se informado el dto de entrada - dao: " + getDao().getClass().getName());
        }
    }
}