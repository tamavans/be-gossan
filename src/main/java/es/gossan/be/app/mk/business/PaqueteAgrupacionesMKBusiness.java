package es.gossan.be.app.mk.business;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.mk.mapper.PaqueteAgrupacionesMKMapper;
import es.gossan.be.core.AdapterBasicBusiness;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessErrorCode;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.BusinessInternalException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.common.dto.app.mk.comercial.PaqueteAgrupacionesMKDTO;

@Component("paqueteAgrupacionesMKBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class PaqueteAgrupacionesMKBusiness extends AdapterBasicBusiness<PaqueteAgrupacionesMKDTO, PaqueteAgrupacionesMKMapper>
        implements IPaqueteAgrupacionesMKBusiness {
    /**
     * 
     */
    private static final long serialVersionUID = 7954104494979334246L;

    @Override
    @Autowired(required = true)
    public void setDao(PaqueteAgrupacionesMKMapper paqueteAgrupacionesMKDAO) {
        super.setDao(paqueteAgrupacionesMKDAO);
    }

    @Autowired
    private IAgrupacionesMKBusiness agrupacionesMKBusiness;

    @Override
    public void init() {
    }

    @Override
    protected void beforeCreate(PaqueteAgrupacionesMKDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);

        if (dto.getPaquete() == null || dto.getPaquete().getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "No se informado el paquete");
        }

        if (dto.getAgrupacion() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "No se informado la agrupación");
        }

        if (dto.getAgrupacion().getId() == null) {
            agrupacionesMKBusiness.create(dto.getAgrupacion());
        }
    }

    @Transactional(rollbackFor = BusinessInternalException.class)
    public void borrarPorPaquete(PaqueteAgrupacionesMKDTO dto) throws BusinessException {
        if (dto == null || dto.getPaquete() == null || dto.getPaquete().getId() == null || dto.getPaquete().getId().intValue() <= 0) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parmaetros");
        }

        try {
            getDao().borrarPorPaquete(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
    }

}