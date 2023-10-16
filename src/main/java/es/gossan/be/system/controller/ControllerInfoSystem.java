package es.gossan.be.system.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.system.business.IInfoSystemBusiness;
import es.gossan.common.dto.system.SystemInfoDTO;
import es.gossan.common.utils.BEURI;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.SYSTEM.CONTROLLER_INFOSYSTEM)
public class ControllerInfoSystem {

    @Autowired
    IInfoSystemBusiness infoSystemBusiness;

    @GetMapping
    public SystemInfoDTO getInfoSystem() {
        return infoSystemBusiness.obtenerInformacionSistema();
    }
}
