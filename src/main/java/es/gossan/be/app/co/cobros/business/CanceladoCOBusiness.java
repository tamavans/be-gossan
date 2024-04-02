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
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessErrorCode;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.BusinessInternalException;
import es.gossan.be.error.management.ClassIdEnum;
import es.gossan.be.error.management.GenericErrorEnum;
import es.gossan.common.dto.app.co.cobros.CanceladoCODTO;

@Component("canceladoCOBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class CanceladoCOBusiness extends AdapterBasicBusiness<CanceladoCODTO, CanceladoCOMapper> implements ICanceladoCOBusiness {

    private static final long serialVersionUID = -1548760620551861661L;

    private static final String COD_CLIENTE = "codCliente";
    private static final String NUM_FACTURA = "numFactura";
    private static final String NUM_FAC_INTERNO = "numFacInterno";
    private static final String COD_INTRO_CARTERA = "codIntroCartera";

    @Override
    public void init() {
        // No hacemos nada
    }

    @Override
    @Autowired(required = true)
    public void setDao(CanceladoCOMapper canceladoCODAO) {
        super.setDao(canceladoCODAO);
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public Double totalDeudaCancelada(CanceladoCODTO dto) throws BusinessException, ApiException {
        Double deuda = null;

        if (dto == null)
            throw new ApiException(ClassIdEnum.CLASS_0017, GenericErrorEnum.ERROR_0001);

        if (dto.getCodCliente() == null)
            throw new ApiException(ClassIdEnum.CLASS_0017, GenericErrorEnum.ERROR_0002, COD_CLIENTE);

        try {
            deuda = getDao().totalDeudaCancelada(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }

        return deuda;
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public List<CanceladoCODTO> obtenerDeudaCancelada(CanceladoCODTO dto) throws BusinessException, ApiException {
        if (dto == null)
            throw new ApiException(ClassIdEnum.CLASS_0017, GenericErrorEnum.ERROR_0001);

        if (dto.getCodIntroCartera() == null)
            throw new ApiException(ClassIdEnum.CLASS_0017, GenericErrorEnum.ERROR_0002, COD_INTRO_CARTERA);

        try {
            return getDao().obtenerDeudaCancelada(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void updateCambioFactura(CanceladoCODTO dto) throws BusinessException, ApiException {
        if (dto == null)
            throw new ApiException(ClassIdEnum.CLASS_0017, GenericErrorEnum.ERROR_0001);

        if (dto.getNumFacInterno() == null)
            throw new ApiException(ClassIdEnum.CLASS_0017, GenericErrorEnum.ERROR_0002, NUM_FAC_INTERNO);

        if (StringUtils.isBlank(dto.getNumFactura()))
            throw new ApiException(ClassIdEnum.CLASS_0017, GenericErrorEnum.ERROR_0002, NUM_FACTURA);

        try {
            getDao().updateCambioFactura(dto);
        } catch (Exception be) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, be);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public Long obtenerNumEjecucion() throws BusinessException {
        try {
            return getDao().obtenerNumEjecucion();
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e.getMessage());
        }
    }
}