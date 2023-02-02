package es.gossan.be.system.param.business;

import java.io.Serializable;
import java.sql.SQLException;

import javax.annotation.PostConstruct;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.core.AdapterBasicBusiness;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessErrorCode;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.BusinessInternalException;
import es.gossan.be.core.exceptions.GossanMapperException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.system.param.mapper.ParamGSMapper;
import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.app.gs.param.ParamGSDTO;
import es.gossan.common.dto.app.gs.param.TipoGSEnum;
import es.gossan.common.lang.FinalKeyPropertiesEnum;

@Component("paramGSBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class ParamGSBusiness extends AdapterBasicBusiness<ParamGSDTO, ParamGSMapper> implements IParamGSBusiness, Serializable {

    /**
     * 
     */
    private static final long serialVersionUID = 184564712250334402L;

    @Autowired(required = true)
    public void setDao(ParamGSMapper paramGSDAO) {
        super.setDao(paramGSDAO);
    }

    @PostConstruct
    public void init() {
    }

    @Override
    protected void beforeCreate(ParamGSDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);
        try {
            if (getDao().exist(dto) > 0) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_FAIL_CREATE));
            }
        } catch (RuleException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex.getMessage());
        }

        if (dto.getItipo() == null) {
            dto.setTipo(TipoGSEnum.SIMPLE);
        }
        if (StringUtils.isBlank(dto.getToken())) {
            dto.setToken(",");
        }
    }

    @Override
    protected void beforeModify(ParamGSDTO dto) throws RuleException, BusinessException {
        if (dto == null || StringUtils.isBlank(dto.getKey())) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                    "No se informado el dto de entrada - dao: " + getDao().getClass().getName());
        }
    }

    @Override
    protected void beforeFindById(ParamGSDTO dto) throws RuleException, BusinessException {
        if (dto == null || StringUtils.isBlank(dto.getKey())) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                    "No se informado el id en la consulta al dao: " + getDao().getClass().getName());
        }
    }

    @Override
    public ParamGSDTO obtenerParametro(final FinalParamGSEnum parametro) throws BusinessException {
        if (parametro == null) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), "No se ha informodo la key del parametro");
        } else {
            return obtenerParametro(parametro.getKey());
        }
    }

    @Override
    public String obtenerValor(final FinalParamGSEnum parametro) throws BusinessException {
        if (parametro == null) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), "No se ha informodo la key del parametro");
        }
        return obtenerValor(parametro.name());
    }

    @Override
    public String obtenerValor(final String parametro) throws BusinessException {
        if (StringUtils.isBlank(parametro)) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), "No se ha informodo la key del parametro");
        }
        ParamGSDTO p = obtenerParametro(parametro);
        return p != null ? p.getValor() : null;
    }

    @Override
    public ParamGSDTO obtenerParametro(String parametro) throws BusinessException {
        if (StringUtils.isBlank(parametro)) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), "No se ha informodo la key del parametro");
        } else {
            ParamGSDTO dto = new ParamGSDTO();
            dto.setKey(parametro);
            try {
                dto = getDao().getById(dto);
                // if (dto != null && !StringUtils.isBlank(dto.getValor()) && !StringUtils.isBlank(dto.getToken()) && dto.getTipo() != null
                // && dto.getTipo().getValue() == TipoGSEnum.MULTIPLE.getValue()) {
                // dto.setValorMultiple(dto.getValor().split(dto.getToken()));
                // }
            } catch (GossanMapperException e) {
                throw new BusinessException(e.getMessage(), e);
            } catch (SQLException e) {
                throw new BusinessException(e.getMessage(), e);
            }

            return dto;
        }
    }

    @Override
    public String obtenerValor(final FinalParamGSEnum parametro, String defecto) throws BusinessException {
        String param = obtenerValor(parametro);
        if (StringUtils.isBlank(param)) {
            param = defecto;
        }

        return param;
    }

    @Override
    public String obtenerValor(final String parametro, String defecto) throws BusinessException {
        String param = obtenerValor(parametro);
        if (StringUtils.isBlank(param)) {
            param = defecto;
        }

        return param;
    }
}