package es.gossan.be.app.sp.controller;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.app.sp.data.business.NotificacionesSPBusiness;
import es.gossan.be.app.sp.data.mapper.NotificacionesSPMapper;
import es.gossan.be.core.BasicController;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.sp.incidencias.NotificacionesSPDTO;

@RestController
@Scope("prototype")
@RequestMapping("/app/sp/notificacion")
public class ControllerSPNotificaciones extends BasicController<NotificacionesSPDTO, NotificacionesSPMapper, NotificacionesSPBusiness> {

    private static Logger logger = Logger.getLogger(ControllerSPNotificaciones.class);

    @Override
    @Autowired
    public void setBusiness(NotificacionesSPBusiness notificacionesSPBusiness) {
        super.setBusiness(notificacionesSPBusiness);
    }

    @Override
    protected NotificacionesSPDTO getObjectFor(Long id) {
        return new NotificacionesSPDTO(id);
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

    @RequestMapping(path = "obtenerNotificacion", method = RequestMethod.POST)
    public NotificacionesSPDTO obtenerNotificacion(NotificacionesSPDTO dto) {
        try {
            return getBusiness().obtenerNotificacion(dto);
        } catch (BusinessException e) {
            getLogger().error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }
}
