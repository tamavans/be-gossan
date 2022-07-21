package es.gossan.be.app.sp.pda.business;

import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.sp.pda.mapper.GeoPositionPDASPMapper;
import es.gossan.be.core.AdapterBasicBusiness;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessErrorCode;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.BusinessInternalException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.common.dto.app.sp.pda.GeoPositionPDASPDTO;

@Component("geoPositionPDASPBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class GeoPositionPDASPBusiness extends AdapterBasicBusiness<GeoPositionPDASPDTO, GeoPositionPDASPMapper> implements IGeoPositionPDASPBusiness {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -1103257361063717421L;

    @Override
    @Autowired(required = true)
    public void setDao(GeoPositionPDASPMapper geoPositionPDASPDAO) {
        super.setDao(geoPositionPDASPDAO);
    }

    @Override
    public void init() {
    }

    @Override
    protected void beforeCreate(GeoPositionPDASPDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);
        dto.setFecFecha(new Date());
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public List<Date> comboFecha(GeoPositionPDASPDTO dto) throws BusinessException {
        if (dto == null || dto.getCodTecnico() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parámetros");
        }
        try {
            return getDao().comboFecha(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public List<GeoPositionPDASPDTO> obtenerPosicionTecnicos() throws BusinessException {
        try {
            return getDao().obtenerPosicionTecnicos();
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
    }

}