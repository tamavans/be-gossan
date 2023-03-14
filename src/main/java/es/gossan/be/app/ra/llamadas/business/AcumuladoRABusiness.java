package es.gossan.be.app.ra.llamadas.business;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.ra.llamadas.mapper.AcumuladoRAMapper;
import es.gossan.be.core.AdapterBasicBusiness;
import es.gossan.be.core.exceptions.BusinessErrorCode;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.BusinessInternalException;
import es.gossan.common.dto.app.ra.llamadas.AcumuladoRADTO;

@Component("acumuladoRABusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class AcumuladoRABusiness extends AdapterBasicBusiness<AcumuladoRADTO, AcumuladoRAMapper> implements IAcumuladoRABusiness {
    /**
     * 
     */
    private static final long serialVersionUID = 1421870026374269475L;

    @Override
    @Autowired(required = true)
    public void setDao(AcumuladoRAMapper acumuladoRADAO) {
        super.setDao(acumuladoRADAO);
    }

    @Override
    public void init() {
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void cambiarAbonadoCliente(AcumuladoRADTO dto) throws BusinessException {
        if (dto == null || dto.getCodAbonado() == null || dto.getCodCliente() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan Parametros");
        }

        try {
            getDao().cambiarAbonadoCliente(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
    }
}