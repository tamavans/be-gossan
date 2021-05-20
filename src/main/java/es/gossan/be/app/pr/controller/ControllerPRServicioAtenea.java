package es.gossan.be.app.pr.controller;

import java.util.Map;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.app.pr.business.IServiciosAteneaPRBusiness;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.pr.ServiciosAteneaPRDTO;
import es.gossan.common.utils.BEURI;

@RestController
@Scope(value = BeanDefinition.SCOPE_PROTOTYPE)
@RequestMapping(BEURI.PR.CONTROLLER_PR_SERVICIO_ATENEA)
public class ControllerPRServicioAtenea {

    private static final Logger logger = Logger.getLogger(ControllerPRServicioAtenea.class);
    @Autowired
    private IServiciosAteneaPRBusiness serviciosAteneaPRBusiness;

    @GetMapping(path = "/map-servicices-by-package/{packageId}")
    public Map<Long, ServiciosAteneaPRDTO> search(@PathVariable Long packageId) {
        try {
            return serviciosAteneaPRBusiness.mapServicicesByPackage(packageId);
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }
}
