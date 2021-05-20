package es.gossan.be.app.cc.abonados.business;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.cc.abonados.mapper.AbonadoConsumoMinimoCCMapper;
import es.gossan.be.core.AdapterBasicBusiness;
import es.gossan.be.core.exceptions.BusinessErrorCode;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.BusinessInternalException;
import es.gossan.common.dto.app.cc.abonados.AbonadoConsumoMinimoCCDTO;

@Component("abonadoConsumoMinimoCCBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class AbonadoConsumoMinimoCCBusiness extends AdapterBasicBusiness<AbonadoConsumoMinimoCCDTO, AbonadoConsumoMinimoCCMapper>
        implements IAbonadoConsumoMinimoCCBusiness {
    /**
     * serial uid
     */
    private static final long serialVersionUID = -5961579664404427638L;

    @Override
    @Autowired(required = true)
    public void setDao(AbonadoConsumoMinimoCCMapper abonadoConsumoMinimoCCDAO) {
        super.setDao(abonadoConsumoMinimoCCDAO);
    }

    @Override
    public void init() {
    }

    @Transactional(rollbackFor = BusinessInternalException.class)
    public List<AbonadoConsumoMinimoCCDTO> obtenerVigente(AbonadoConsumoMinimoCCDTO dto) throws BusinessException {

        if (dto == null || dto.getCodAbonado() == null || dto.getCodCliente() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parametros");
        }
        try {
            return getDao().obtenerVigente(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    @Transactional(rollbackFor = BusinessInternalException.class)
    public void cambiarAbonadoCliente(AbonadoConsumoMinimoCCDTO dto) throws BusinessException {

        if (dto == null || dto.getCodAbonado() == null || dto.getCodCliente() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parametros");
        }
        try {
            getDao().cambiarAbonadoCliente(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }
}