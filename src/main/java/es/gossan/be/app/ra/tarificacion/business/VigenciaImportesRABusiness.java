package es.gossan.be.app.ra.tarificacion.business;

import java.util.Date;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.ra.tarificacion.mapper.VigenciaImportesRAMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.common.dto.app.ra.tarificacion.VigenciaImportesRADTO;

@Component("vigenciaImportesRABusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class VigenciaImportesRABusiness extends AdapterBasicBusiness<VigenciaImportesRADTO, VigenciaImportesRAMapper>
        implements IVigenciaImportesRABusiness {
    /**
     * serial uid
     */
    private static final long serialVersionUID = 7136926451695933152L;

    @Override
    @Autowired(required = true)
    public void setDao(VigenciaImportesRAMapper vigenciaImportesRADAO) {
        super.setDao(vigenciaImportesRADAO);
    }

    @Override
    public void init() {
    }

    @Override
    public Date findExportar(VigenciaImportesRADTO dto) throws BusinessException {
        Date fecha = null;
        try {
            fecha = getDao().findExportar(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
        return fecha;
    }
}