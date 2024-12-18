package es.gossan.be.system.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.core.BasicController;
import es.gossan.common.dto.system.SystemInfoDTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.core.utils.IUtilsMessages;
import es.gossan.kernel.system.business.ISystemInfoBusiness;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.SYSTEM.CONTROLLER_INFOSYSTEM)
public class ControllerInfoSystem {

    private static Logger logger = LoggerFactory.getLogger(ControllerInfoSystem.class);

    @Autowired
    private ISystemInfoBusiness systemInfoBusiness;
    @Autowired
    private IUtilsMessages utilsMessages;

    @GetMapping
    public SystemInfoDTO getInfoSystem() {
        try {
            return systemInfoBusiness.obtenerInformacionSistema();
        } catch (Exception e) {
            BasicController.managerException(e, logger, utilsMessages);

            throw new IllegalStateException();
        }
    }
}
