package es.gossan.be.app.sp.incidencias.business;

import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.sp.incidencias.mapper.IncidenciasAtributosSPMapper;
import es.gossan.kernel.app.sp.incidencias.business.IIncidenciasAtributosMastSPBusiness;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.common.dto.app.sp.incidencias.IncidenciasAtributosMastSPDTO;
import es.gossan.common.dto.app.sp.incidencias.IncidenciasAtributosSPDTO;
import es.gossan.common.lang.FinalKeyPropertiesEnum;

@Component("incidenciasAtributosSPBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class IncidenciasAtributosSPBusiness extends AdapterBasicBusiness<IncidenciasAtributosSPDTO, IncidenciasAtributosSPMapper>
        implements IIncidenciasAtributosSPBusiness {
    /**
     * serial uid
     */
    private static final long serialVersionUID = -4840871478859504522L;

    @Override
    @Autowired(required = true)
    public void setDao(IncidenciasAtributosSPMapper incidenciasAtributosSPDAO) {
        super.setDao(incidenciasAtributosSPDAO);
    }

    @Autowired
    private IIncidenciasAtributosMastSPBusiness incidenciasAtributosMastSPBusiness;

    @Override
    public void init() {
    }

    @Override
    protected void beforeCreate(IncidenciasAtributosSPDTO dto) throws RuleException, BusinessException, ApiException {
        if (dto == null || dto.getIncidencia() == null || dto.getIncidencia().getId() == null || dto.getAtributo() == null
                || dto.getAtributo().getId() == null)
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parametros");
        IncidenciasAtributosMastSPDTO atributo = incidenciasAtributosMastSPBusiness.findById(dto.getAtributo());
        if (atributo == null)
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parametros");
        if (atributo.isBindObligatorio() && StringUtils.isBlank(dto.getTxtValor()))
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_VALID_ATRIBUTO, atributo.getName()));

    }

    @Override
    public List<IncidenciasAtributosSPDTO> obtenerAtributosIncidenciasParteTrabajo(IncidenciasAtributosSPDTO dto) throws BusinessException {
        if (dto == null || dto.getIncidencia() == null || dto.getIncidencia().getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan Parámetro");
        }
        try {
            return getDao().obtenerAtributosIncidenciasParteTrabajo(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    @Override
    protected void beforeModify(IncidenciasAtributosSPDTO dto) throws RuleException, BusinessException {
        if (dto == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "No se informado el dto de entrada - dao: IncidenciasAtributos");
        }
    }
}