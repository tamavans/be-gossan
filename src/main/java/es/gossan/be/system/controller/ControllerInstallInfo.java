package es.gossan.be.system.controller;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.core.SystemConfig;
import es.gossan.common.utils.BEURI;
import es.gossan.common.utils.Constantes;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.SYSTEM.CONTROLLER_INSTALLINFO)
public class ControllerInstallInfo {

    @Autowired
    private SystemConfig systemConfig;

    @RequestMapping(path = "/", method = RequestMethod.GET)
    public Map<String, String> getInfoSystem() {
        String[] keys = new String[] { Constantes.SystemConfig.CLIENTE_ID, Constantes.SystemConfig.VERSION_ID };
        Map<String, String> map = new HashMap<>();
        for (String k : keys) {
            map.put(k, systemConfig.value(k));
        }
        return map;
    }
}
