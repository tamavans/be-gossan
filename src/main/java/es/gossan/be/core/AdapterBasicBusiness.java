package es.gossan.be.core;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;

import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.error.management.ClassIdEnum;
import es.gossan.be.error.management.ErrorManagement;
import es.gossan.be.error.management.GenericErrorEnum;
import es.gossan.common.dto.core.BasicDTO;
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
    private static final String ID = "id";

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
            throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0001.getDescription()),
                    String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0001.getCode()));
        }
    }

    @Override
    protected void afterCreate(E dto, E created) throws RuleException, BusinessException, ApiException {
    }

    @Override
    protected void beforeDelete(E dto) throws RuleException, BusinessException, ApiException {
        if (dto == null) {
            throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0001.getDescription()),
                    String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0001.getCode()));
        }
    }

    @Override
    protected void afterDelete(E dto) throws RuleException, BusinessException, ApiException {
    }

    @Override
    protected void beforeModify(E dto) throws RuleException, BusinessException, ApiException {
        if (dto == null) {
            throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0001.getDescription()),
                    String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0001.getCode()));
        }
        if (dto.getId() == null) {
            throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), ID),
                    String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
        }
    }

    @Override
    protected void afterModify(E dto) throws RuleException, BusinessException, ApiException {
    }

    @Override
    protected void beforeFindById(E dto) throws RuleException, BusinessException, ApiException {
        if (dto == null)
            throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0001.getDescription()),
                    String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0001.getCode()));
        if (dto.getId() == null)
            throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), ID),
                    String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Override
    protected void afterFindById(E dto) throws RuleException, BusinessException, ApiException {
        if (dto == null)
            throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0004.getDescription(), ""),
                    String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0004.getCode()));
    }

    @Override
    protected void beforeFindAll(E dto) throws RuleException, BusinessException {
    }

    @Override
    protected void afterFindAll(List<E> dto) throws RuleException, BusinessException {
    }

    @Override
    protected E beforeFind(E dto) throws RuleException, BusinessException, ApiException {
        if (dto == null)
            throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0001.getDescription()),
                    String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0001.getCode()));
        return dto;
    }

    @Override
    protected void afterFind(List<E> list, E dto) throws RuleException, BusinessException {
    }

}
