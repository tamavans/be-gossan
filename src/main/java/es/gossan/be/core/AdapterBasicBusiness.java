package es.gossan.be.core;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;

import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessErrorCode;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.common.dto.core.BasicDTO;
import es.gossan.common.lang.FinalKeyPropertiesEnum;
import es.gossan.common.utils.IUtilsMessages;

/**
 * @author jmsanchezmartagon
 * 
 */
public abstract class AdapterBasicBusiness<E extends BasicDTO, DAO extends BaseMapperInterface<E>> extends BasicBusiness<E, DAO> {

    @Autowired(required = true)
    protected IUtilsMessages utilsMessages;
    // Validación de permisos

    /**
     * serial uid
     */
    private static final long serialVersionUID = -2927415315100850308L;

    public AdapterBasicBusiness() {
        // System.out.println("Creando: " + this.getClass().getCanonicalName());
    }

    @Override
    protected void securityCreate(E dto) throws RuleException, BusinessException {
    }

    @Override
    protected void securityDelete(E dto) throws RuleException, BusinessException {
    }

    @Override
    protected void securityModify(E dto) throws RuleException, BusinessException {
    }

    @Override
    protected void securityFindAll(E dto) throws RuleException, BusinessException {
    }

    @Override
    protected void securityFind(E dto) throws RuleException, BusinessException {
    }

    @Override
    protected void securityFindId(E dto) throws RuleException, BusinessException {
    }

    // Operaciones CRUD

    @Override
    protected void beforeCreate(E dto) throws RuleException, BusinessException, ApiException {
        if (dto == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                    "No se informado el dto de entrada - dao: " + getDao().getClass().getName());
        }
    }

    @Override
    protected void afterCreate(E dto, E created) throws RuleException, BusinessException, ApiException {
    }

    @Override
    protected void beforeDelete(E dto) throws RuleException, BusinessException, ApiException {
        if (dto == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                    "No se informado el dto de entrada - dao: " + getDao().getClass().getName());
        }
    }

    @Override
    protected void afterDelete(E dto) throws RuleException, BusinessException, ApiException {
    }

    @Override
    protected void beforeModify(E dto) throws RuleException, BusinessException, ApiException {
        // if (dto == null || dto.getId() == null || dto.getId().intValue() <= 0) {
        if (dto == null || dto.getId() == null) {
            String explain = "";
            if (dto == null) {
                explain = " # El dto es nulo";
            }
            if (dto != null && dto.getId() == null) {
                explain += " # el id del dto es nulo ";
            }
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                    "No se informado el dto de entrada - dao: " + getDao().getClass().getName() + "Desc: " + explain);
        }
    }

    @Override
    protected void afterModify(E dto) throws RuleException, BusinessException, ApiException {
    }

    @Override
    protected void beforeFindById(E dto) throws RuleException, BusinessException {
        if (dto == null || dto.getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                    "No se informado el id en la consulta al dao: " + getDao().getClass().getName());
        }
    }

    @Override
    protected void afterFindById(E dto) throws RuleException, BusinessException {
        if (dto == null) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_RECURSO_NO_ENCONTRADO));
        }
    }

    @Override
    protected void beforeFindAll(E dto) throws RuleException, BusinessException {
    }

    @Override
    protected void afterFindAll(List<E> dto) throws RuleException, BusinessException {
    }

    @Override
    protected E beforeFind(E dto) throws RuleException, BusinessException {
        if (dto == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                    "No se informado el dto de entrada - dao: " + getDao().getClass().getName());
        }
        return dto;
    }

    @Override
    protected void afterFind(List<E> list, E dto) throws RuleException, BusinessException {
    }

}
