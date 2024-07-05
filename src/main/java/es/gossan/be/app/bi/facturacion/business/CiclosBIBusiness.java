package es.gossan.be.app.bi.facturacion.business;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.bi.facturacion.mapper.CiclosBIMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.common.dto.app.bi.facturacion.CiclosBIDTO;
import es.gossan.common.dto.app.bi.facturacion.TiposCicloEnum;
import es.gossan.common.lang.FinalKeyPropertiesEnum;

@Component("ciclosBIBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class CiclosBIBusiness extends AdapterBasicBusiness<CiclosBIDTO, CiclosBIMapper> implements ICiclosBIBusiness {

    /**
     * 
     */
    private static final long serialVersionUID = -8125959681165126505L;

    @Override
    @Autowired(required = true)
    public void setDao(CiclosBIMapper ciclosBIDAO) {
        super.setDao(ciclosBIDAO);
    }

    @Override
    public void init() {
    }

    @Override
    protected void beforeCreate(CiclosBIDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);
        validar(dto);
    }

    @Override
    protected void beforeModify(CiclosBIDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeModify(dto);
        validar(dto);
    }

    @Override
    protected void beforeDelete(CiclosBIDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeDelete(dto);
        Long dependencias = null;
        try {
            dependencias = getDao().validarBorrado(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Error al comprobar las dependencias del ciclo con los periodos");
        }
        if (dependencias != null && dependencias.longValue() > 0) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_ALTA_CICLO_BI_VALIDAR_BORRAR));
        }
    }

    private void validar(CiclosBIDTO dto) throws RuleException {
        if (StringUtils.isBlank(dto.getName()) || dto.getName().length() > 100) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_ALTA_CICLO_BI_VALIDAR_NOMBRE));
        }

        if (StringUtils.isBlank(dto.getPeriodicidad()) || TiposCicloEnum.inverse(dto.getPeriodicidad()) == null) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_ALTA_CICLO_BI_VALIDAR_PERIODICIDAD));
        }

    }
}
