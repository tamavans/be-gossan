package es.gossan.be.system.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.system.business.IInfoSystemBusiness;
import es.gossan.common.dto.system.SystemInfoDTO;

@RestController
public class ControllerInfoSystem {

    @Autowired
    IInfoSystemBusiness infoSystemBusiness;

    @RequestMapping(path = "/system/info", method = RequestMethod.GET)
    public SystemInfoDTO getInfoSystem() {
        return infoSystemBusiness.obtenerInformacionSistema();
    }
}
