package es.gossan.be.system.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.be.system.business.ISystemInfoBusiness;
import es.gossan.common.dto.system.SystemInfoDTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.RuleException;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.SYSTEM.CONTROLLER_INFOSYSTEM)
public class ControllerInfoSystem {

    private static Logger logger = LoggerFactory.getLogger(ControllerInfoSystem.class);

    @Autowired
    private ISystemInfoBusiness systemInfoBusiness;

    @GetMapping
    public SystemInfoDTO getInfoSystem() {
        try {
            return systemInfoBusiness.obtenerInformacionSistema();
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }
}
