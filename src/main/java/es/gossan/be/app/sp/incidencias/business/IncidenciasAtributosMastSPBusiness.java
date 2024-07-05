package es.gossan.be.app.sp.incidencias.business;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.sp.incidencias.mapper.IncidenciasAtributosMastSPMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.common.dto.app.sp.incidencias.IncidenciasAtributosMastSPDTO;
import es.gossan.common.lang.FinalKeyPropertiesEnum;

@Component("incidenciasAtributosMastSPBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class IncidenciasAtributosMastSPBusiness extends AdapterBasicBusiness<IncidenciasAtributosMastSPDTO, IncidenciasAtributosMastSPMapper>
        implements IIncidenciasAtributosMastSPBusiness {
    /**
     * serial uid
     */
    private static final long serialVersionUID = 9200237466547199710L;

    @Override
    @Autowired(required = true)
    public void setDao(IncidenciasAtributosMastSPMapper incidenciasAtributosMastSPDAO) {
        super.setDao(incidenciasAtributosMastSPDAO);
    }

    @Override
    public void init() {
    }

    @Override
    protected void beforeCreate(IncidenciasAtributosMastSPDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);
        validarDTO(dto);
    }

    @Override
    protected void beforeModify(IncidenciasAtributosMastSPDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeModify(dto);
        validarDTO(dto);
    }

    private void validarDTO(IncidenciasAtributosMastSPDTO dto) throws RuleException {
        if (StringUtils.isBlank(dto.getName())) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.INCIDENCIAS_ATRIBUTOS_EMPTY_NAME));
        }
    }
}