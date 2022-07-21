package es.gossan.be.app.sp.data.business;

import java.util.Collections;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.sp.data.mapper.NotificacionesSPMapper;
import es.gossan.be.core.AdapterBasicBusiness;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessErrorCode;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.BusinessInternalException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.common.dto.app.sp.incidencias.NotificacionesSPDTO;
import es.gossan.common.lang.FinalKeyPropertiesEnum;

@Component("notificacionesSPBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class NotificacionesSPBusiness extends AdapterBasicBusiness<NotificacionesSPDTO, NotificacionesSPMapper> implements INotificacionesSPBusiness {

    /**
     * 
     */
    private static final long serialVersionUID = -9142901511168352007L;

    @Override
    @Autowired(required = true)
    public void setDao(NotificacionesSPMapper notificacionesSPDAO) {
        super.setDao(notificacionesSPDAO);
    }

    @Override
    public void init() {
    }

    @Override
    protected void beforeCreate(NotificacionesSPDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);
        validateNotificacion(dto);
    }

    @Override
    protected void beforeModify(NotificacionesSPDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeModify(dto);
        validateNotificacion(dto);
    }

    private void validateNotificacion(NotificacionesSPDTO dto) throws RuleException, BusinessException {
        // if (dto.getEstado() == null || dto.getEstado().getId() == null || dto.getEstado().getId().intValue() <= 0) {
        // throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_SP_NOTIF_VAL_STATE));
        // }

        // if (dto.getTipo() == null || dto.getTipo().getId() == null || dto.getTipo().getId().intValue() <= 0) {
        // throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_SP_NOTIF_VAL_TYPE));
        // }

        // if (dto.getTrabajo() == null || dto.getTrabajo().getId() == null || dto.getTrabajo().getId().intValue() <= 0) {
        // throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_SP_NOTIF_VAL_JOBS));
        // }

        // if (dto.getInforme() == null || StringUtils.isBlank(dto.getInforme().getFichero())) {
        // throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_SP_NOTIF_VAL_REPORT));
        // }

        if ((dto.getInforme() == null || StringUtils.isBlank(dto.getInforme().getFichero()))
                && (dto.getPlantilla() == null || StringUtils.isBlank(dto.getPlantilla()))) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_SP_NOTIF_VAL_REPORT_OR_TEMPLATE));
        }

        if (dto.getNumPag() != null && dto.getNumPag().intValue() <= 0) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_SP_NOTIF_VAL_NUMPAG));
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessException.class)
    public NotificacionesSPDTO obtenerNotificacion(NotificacionesSPDTO dto) throws BusinessException {
        if (dto == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parametros");
        }
        try {
            dto.setIncluirNulos(Boolean.TRUE);
            List<NotificacionesSPDTO> list = doFind(dto);
            if (list != null && !list.isEmpty()) {
                Collections.sort(list, ComparatorNotificaciones.instance);
                return list.get(0);
            }
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
        return null;
    }

}
