package es.gossan.be.app.cc.abonados.business;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.cc.abonados.mapper.AbonadosDescTarifCCMapper;
import es.gossan.be.core.AdapterBasicBusiness;
import es.gossan.be.core.exceptions.BusinessErrorCode;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.BusinessInternalException;
import es.gossan.common.dto.app.cc.abonados.AbonadosDescTarifCCDTO;

@Component("abonadosDescTarifCCBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class AbonadosDescTarifCCBusiness extends AdapterBasicBusiness<AbonadosDescTarifCCDTO, AbonadosDescTarifCCMapper>
        implements IAbonadosDescTarifCCBusiness {
    /**
     * serial uid
     */
    private static final long serialVersionUID = 8009382843768900923L;

    @Override
    @Autowired(required = true)
    public void setDao(AbonadosDescTarifCCMapper abonadosDescTarifCCDAO) {
        super.setDao(abonadosDescTarifCCDAO);
    }

    @Override
    public void init() {
    }

    @Override
    protected AbonadosDescTarifCCDTO doModify(AbonadosDescTarifCCDTO dto) throws BusinessInternalException {
        AbonadosDescTarifCCDTO original = doFindById(dto);
        if (!original.equals(dto)) {
            return super.doModify(dto);
        }
        return dto;
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public List<Long> descuentosPorFechas(AbonadosDescTarifCCDTO dto) throws BusinessException {
        if (dto == null || dto.getAbonado() == null || dto.getAbonado().getId() == null || dto.getAbonado().getFecDesde() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parámetros");
        }

        try {
            return getDao().descuentosPorFechas(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public List<AbonadosDescTarifCCDTO> obtenerDescuentosAbonado(AbonadosDescTarifCCDTO dto) throws BusinessException {
        if (dto == null || dto.getAbonado() == null || dto.getAbonado().getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parámetros");
        }

        try {
            return getDao().obtenerDescuentosAbonado(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
    }
}