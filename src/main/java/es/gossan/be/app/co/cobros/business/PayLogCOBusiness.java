package es.gossan.be.app.co.cobros.business;

import java.text.DecimalFormat;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.co.cobros.mapper.PayLogCOMapper;
import es.gossan.be.core.AdapterBasicBusiness;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessErrorCode;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.BusinessInternalException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.common.dto.app.co.cobros.PayLogCODTO;

@Component("payLogCOBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class PayLogCOBusiness extends AdapterBasicBusiness<PayLogCODTO, PayLogCOMapper> implements IPayLogCOBusiness {

    /**
     * serail uid
     */
    private static final long serialVersionUID = -2655721625918217672L;

    @Override
    @Autowired(required = true)
    public void setDao(PayLogCOMapper payLogCODAO) {
        super.setDao(payLogCODAO);
    }

    @Override
    public void init() {

    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public Long estado(PayLogCODTO dto) throws BusinessException {
        if (dto == null || dto.getCodCartera() == null) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), "Faltan parámetros");
        }
        try {
            return getDao().estado(dto);
        } catch (Exception be) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), be);
        }
    }

    @Override
    public String newOrder() throws BusinessException {
        try {
            Long id = getDao().newOrder();
            return new DecimalFormat("000000000000").format(id);
        } catch (Exception be) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), be);
        }
    }

    @Override
    public PayLogCODTO getByOrder(PayLogCODTO dto) throws BusinessException {
        try {
            if (dto == null || StringUtils.isBlank(dto.getTxtOrder())) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parametros");
            }
            return getDao().getByOrder(dto);
        } catch (Exception be) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), be);
        }
    }

    @Override
    protected void beforeModify(PayLogCODTO dto) throws RuleException, BusinessException {
        if (dto == null || StringUtils.isBlank(dto.getTxtOrder()) || dto.getIndEjecutado() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan datos obligatorios");
        }

    }

    @Override
    protected void beforeCreate(PayLogCODTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);

        if (dto == null || (dto.getCodCartera() == null && dto.getCodCliente() == null)) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan datos obligatorios");
        }
    }
}