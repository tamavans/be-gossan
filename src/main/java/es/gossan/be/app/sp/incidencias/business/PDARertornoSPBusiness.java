package es.gossan.be.app.sp.incidencias.business;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.sp.incidencias.mapper.PDARertornoSPMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.common.dto.app.sp.incidencias.PDARertornoSPDTO;

@Component("pdaRertornoSPBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class PDARertornoSPBusiness extends AdapterBasicBusiness<PDARertornoSPDTO, PDARertornoSPMapper> implements IPDARertornoSPBusiness {
    /**
     * serial uid
     */
    private static final long serialVersionUID = 755946425754151844L;

    @Override
    @Autowired(required = true)
    public void setDao(PDARertornoSPMapper pdaRertornoSPDAO) {
        super.setDao(pdaRertornoSPDAO);
    }

    @Override
    public void init() {
    }

    @Override
    public List<PDARertornoSPDTO> obtenerPDARetornoParteTrabajo(PDARertornoSPDTO dto) throws BusinessException {
        if (dto == null || dto.getCodIncidencia() == null || dto.getCodSeq() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parámetros");
        }

        try {
            return getDao().obtenerPDARetornoParteTrabajo(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parámetros");
        }
    }
}