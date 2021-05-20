package es.gossan.be.app.co.cobros.business;

import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.co.cobros.mapper.CanceladoCOMapper;
import es.gossan.be.core.AdapterBasicBusiness;
import es.gossan.be.core.exceptions.BusinessErrorCode;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.BusinessInternalException;
import es.gossan.common.dto.app.co.cobros.CanceladoCODTO;

@Component("canceladoCOBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class CanceladoCOBusiness extends AdapterBasicBusiness<CanceladoCODTO, CanceladoCOMapper> implements ICanceladoCOBusiness {
    /**
     * 
     */
    private static final long serialVersionUID = -1548760620551861661L;

    @Override
    public void init() {
    }

    @Override
    @Autowired(required = true)
    public void setDao(CanceladoCOMapper canceladoCODAO) {
        super.setDao(canceladoCODAO);
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public Double totalDeudaCancelada(CanceladoCODTO dto) throws BusinessException {
        Double deuda = null;

        if (dto == null || dto.getCodCliente() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parametros");
        }

        try {
            deuda = getDao().totalDeudaCancelada(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }

        return deuda;
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public List<CanceladoCODTO> obtenerDeudaCancelada(CanceladoCODTO dto) throws BusinessException {
        if (dto == null || dto.getCodIntroCartera() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parametros");
        }
        try {
            return getDao().obtenerDeudaCancelada(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void updateCambioFactura(CanceladoCODTO dto) throws BusinessException {
        if (dto == null || dto.getNumFacInterno() == null || StringUtils.isBlank(dto.getNumFactura())) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), "Faltan parámetros");
        }
        try {
            getDao().updateCambioFactura(dto);
        } catch (Exception be) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), be);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public Long obtenerNumEjecucion() throws BusinessException {
        try {
            return getDao().obtenerNumEjecucion();
        } catch (Exception e) {
            throw new BusinessException(e.getMessage(), e);
        }
    }
}