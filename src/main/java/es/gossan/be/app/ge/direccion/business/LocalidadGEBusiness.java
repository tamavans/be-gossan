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

import es.gossan.be.app.ge.direccion.mapper.LocalidadGEMapper;
import es.gossan.be.core.AdapterBasicBusiness;
import es.gossan.be.core.exceptions.BusinessErrorCode;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.BusinessInternalException;
import es.gossan.be.core.exceptions.GossanMapperException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.system.ssh.ISSHBusiness;
import es.gossan.common.dto.app.ge.direccion.CodigoPostalGEDTO;
import es.gossan.common.dto.app.ge.direccion.LocalidadGEDTO;
import es.gossan.common.lang.FinalKeyPropertiesEnum;

@Component("localidadGEBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class LocalidadGEBusiness extends AdapterBasicBusiness<LocalidadGEDTO, LocalidadGEMapper> implements ILocalidadGEBusiness {

    /**
     * 
     */
    private static final long serialVersionUID = 612453533815113824L;
    private static final Logger logger = Logger.getLogger(LocalidadGEBusiness.class);

    @Autowired
    private ISSHBusiness sshBusiness;

    @Autowired
    private ICodigoPostalGEBusiness codigoPostalGEBusiness;

    @Override
    @Autowired(required = true)
    public void setDao(LocalidadGEMapper localidadGEDAO) {
        super.setDao(localidadGEDAO);
    }

    @Override
    public void init() {

    }

    // Si el código postal no exixte lo damos de alta para tenerlo disponible en un futuro
    private void createCodigoPostal(LocalidadGEDTO dto) throws BusinessException, RuleException {
        CodigoPostalGEDTO codigoPostal = new CodigoPostalGEDTO();

        codigoPostal.setCodPostal(dto.getPostalCode());
        codigoPostal.setLocalidadGEDTO(dto);

        List<CodigoPostalGEDTO> list;

        list = codigoPostalGEBusiness.find(codigoPostal);

        if (list == null || list.isEmpty()) {
            codigoPostalGEBusiness.create(codigoPostal);
        }
    }

    @Override
    protected void beforeCreate(LocalidadGEDTO dto) throws RuleException, BusinessException {
        super.beforeCreate(dto);
        List<LocalidadGEDTO> list = null;

        if (StringUtils.isBlank(dto.getName())) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_TOWN_VAL_NAME));
        } else {
            dto.setName(StringUtils.trim(dto.getName()));
        }

        if (StringUtils.isBlank(dto.getPostalCode())) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_TOWN_VAL_CPOSTAL));
        } else {
            dto.setPostalCode(StringUtils.trim(dto.getPostalCode()));
        }

        if (dto.getProvinciaGEDTO() != null && dto.getProvinciaGEDTO().getId() != null && dto.getProvinciaGEDTO().getId().intValue() <= 0) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_TOWN_VAL_PROV));
        }

        if (dto.getPaisGEDTO() != null && dto.getPaisGEDTO().getId() != null && dto.getPaisGEDTO().getId().intValue() <= 0) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_TOWN_VAL_COUNTRY));
        }

        try {
            list = getDao().exists(dto);
            if (list != null && !list.isEmpty()) {
                for (LocalidadGEDTO item : list) {
                    if (item.getPaisGEDTO().getId().equals(dto.getPaisGEDTO().getId())
                            && item.getProvinciaGEDTO().getId().equals(dto.getProvinciaGEDTO().getId())) {
                        throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_PROV_VAL_EXISTS));
                    }
                }
            }

            // if (getDao().existsPostalCode(dto) > 0) {
            // throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_PROV_VAL_CP_EXISTS));
            // }
        } catch (GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        } catch (SQLException sql) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), sql);
        }
    }

    @Override
    protected void beforeModify(LocalidadGEDTO dto) throws RuleException, BusinessException {
        super.beforeModify(dto);
        List<LocalidadGEDTO> list = null;

        if (StringUtils.isBlank(dto.getName())) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_TOWN_VAL_NAME));
        } else {
            dto.setName(StringUtils.trim(dto.getName()));
        }

        if (StringUtils.isBlank(dto.getPostalCode())) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_TOWN_VAL_CPOSTAL));
        } else {
            dto.setPostalCode(StringUtils.trim(dto.getPostalCode()));
        }

        if (dto.getProvinciaGEDTO() != null && dto.getProvinciaGEDTO().getId() != null && dto.getProvinciaGEDTO().getId().intValue() <= 0) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_TOWN_VAL_PROV));
        }

        if (dto.getPaisGEDTO() != null && dto.getPaisGEDTO().getId() != null && dto.getPaisGEDTO().getId().intValue() <= 0) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_TOWN_VAL_COUNTRY));
        }

        try {
            list = getDao().exists(dto);
            if (list != null && !list.isEmpty()) {
                for (LocalidadGEDTO item : list) {
                    if (!item.getId().equals(dto.getId()) && item.getPaisGEDTO().getId().equals(dto.getPaisGEDTO().getId())
                            && item.getProvinciaGEDTO().getId().equals(dto.getProvinciaGEDTO().getId())) {
                        throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_PROV_VAL_EXISTS));
                    }
                }
            }

            if (getDao().existsPostalCode(dto) > 0) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_PROV_VAL_CP_EXISTS));
            }
        } catch (GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        } catch (SQLException sql) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), sql);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessException.class)
    public List<LocalidadGEDTO> obtenerCombo(LocalidadGEDTO dto) throws BusinessException {
        if (dto == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parámetros");
        }
        try {
            return getDao().obtenerCombo(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
    }

    @Override
    protected void afterCreate(LocalidadGEDTO dto, LocalidadGEDTO created) throws RuleException, BusinessException {
        super.afterCreate(dto, created);

        createCodigoPostal(dto);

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
    protected void afterModify(LocalidadGEDTO dto) throws RuleException, BusinessException {
        super.afterModify(dto);

        createCodigoPostal(dto);
    }

    @Override
    protected void beforeDelete(LocalidadGEDTO dto) throws RuleException, BusinessException {
        super.beforeDelete(dto);
        try {
            if (getDao().erasable(dto).intValue() != 0) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_RESTRIC_PROV));
            }

            getDao().deleteCodigoPostal(dto);
        } catch (GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                    "Error al procesar la query - dao: " + getDao().getClass().getName());
        } catch (SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                    "Error al procesar la query - dao: " + getDao().getClass().getName());
        }
    }

    @Override
    protected void afterFindById(LocalidadGEDTO dto) throws RuleException, BusinessException {
        if (dto == null) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_TOWN_VAL_NOT_EXISTS));
        }
    }

}
