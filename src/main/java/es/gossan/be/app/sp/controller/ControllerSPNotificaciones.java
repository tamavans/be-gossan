package es.gossan.be.app.sp.controller;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.app.sp.data.business.NotificacionesSPBusiness;
import es.gossan.be.app.sp.data.mapper.NotificacionesSPMapper;
import es.gossan.be.core.BasicController;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.sp.incidencias.NotificacionesSPDTO;
import es.gossan.common.utils.BEURI;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.SP.CONTROLLER_SP_NOTIFICACIONES)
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

    @PostMapping(path = "/obtenerNotificacion")
    public NotificacionesSPDTO obtenerNotificacion(NotificacionesSPDTO dto) {
        try {
            return getBusiness().obtenerNotificacion(dto);
        } catch (Exception e) {
            getLogger().error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }
}
