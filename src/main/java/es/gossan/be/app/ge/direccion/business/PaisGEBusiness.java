package es.gossan.be.app.ge.direccion.business;

import java.sql.SQLException;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.ge.direccion.mapper.PaisGEMapper;
import es.gossan.be.core.AdapterBasicBusiness;
import es.gossan.be.core.exceptions.BusinessErrorCode;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.BusinessInternalException;
import es.gossan.be.core.exceptions.GossanMapperException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.system.ssh.ISSHBusiness;
import es.gossan.common.dto.app.ge.direccion.PaisGEDTO;
import es.gossan.common.lang.FinalKeyPropertiesEnum;

@Component("paisGEBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class PaisGEBusiness extends AdapterBasicBusiness<PaisGEDTO, PaisGEMapper> implements IPaisGEBusiness {

    /**
     * 
     */
    private static final long serialVersionUID = 2416694458727545987L;
    private static final Logger logger = Logger.getLogger(PaisGEBusiness.class);

    @Autowired
    private ISSHBusiness sshBusiness;

    @Override
    @Autowired(required = true)
    public void setDao(PaisGEMapper paisGEDO) {
        super.setDao(paisGEDO);
    }

    @Override
    public void init() {
    }

    @Override
    protected void beforeCreate(PaisGEDTO dto) throws RuleException, BusinessException {
        super.beforeCreate(dto);
        List<PaisGEDTO> list = null;

        if (StringUtils.isBlank(dto.getName())) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_COUNTRY_VAL_NAME));
        } else {
            dto.setName(StringUtils.trim(dto.getName()));
        }

        if (dto.getOrder() != null && dto.getOrder().intValue() <= 0) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_COUNTRY_VAL_DEFAULT));
        }

        try {
            list = getDao().exists(dto);
            if (list != null && !list.isEmpty()) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_COUNTRY_VAL_EXISTS));
            }
        } catch (GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        } catch (SQLException sql) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), sql);
        }
    }

    @Override
    protected void beforeModify(PaisGEDTO dto) throws RuleException, BusinessException {
        super.beforeModify(dto);
        List<PaisGEDTO> list = null;
        if (StringUtils.isBlank(dto.getName())) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_COUNTRY_VAL_NAME));
        } else {
            dto.setName(StringUtils.trim(dto.getName()));
        }

        if (dto.getOrder() != null && dto.getOrder().intValue() <= 0) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_COUNTRY_VAL_DEFAULT));
        }

        try {
            list = getDao().exists(dto);
            if (list != null && !list.isEmpty()) {

                for (PaisGEDTO item : list) {
                    if (StringUtils.equalsIgnoreCase(dto.getName(), item.getName()) && !dto.getId().equals(item.getId())) {
                        throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_COUNTRY_VAL_EXISTS));
                    }
                }
            }
        } catch (GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        } catch (SQLException sql) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), sql);
        }
    }

    @Override
    protected void beforeDelete(PaisGEDTO dto) throws RuleException, BusinessException {
        super.beforeDelete(dto);
        try {
            if (getDao().erasable(dto).intValue() != 0) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_RESTRIC_COUNTRY));
            }
        } catch (GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                    "Error al procesar la query - dao: " + getDao().getClass().getName());
        } catch (SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                    "Error al procesar la query - dao: " + getDao().getClass().getName());
        }
    }

    @Override
    protected void afterCreate(PaisGEDTO dto, PaisGEDTO created) throws RuleException, BusinessException {
        super.afterCreate(dto, created);
        new Thread(new Runnable() {

            @Override
            public void run() {
                try {
                    if (sshBusiness.comprobarEstadoProceso()) {
                        sshBusiness.pararProcesoFactuacion();
                    }
                } catch (Exception ex) {
                    logger.error(ex.getMessage(), ex);
                }

            }
        }).start();
    }

    @Override
    public List<PaisGEDTO> obtenerPaisDefault() throws BusinessException {
        try {
            return getDao().obtenerPaisDefault();
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
    }
}
