package es.gossan.be.security.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.config.ContextApp;
import es.gossan.kernel.security.business.GossanUserOracleDetailsManagerImpl;
import es.gossan.kernel.security.dto.GosUserDTO;
import es.gossan.be.security.dto.GosUserControllerDTO;
import es.gossan.common.utils.BEURI;
import springfox.documentation.annotations.ApiIgnore;

@ApiIgnore
@RestController
@Scope("prototype")
@RequestMapping(BEURI.SYSTEM.CONTROLLER_USERDATA)
public class ControllerUserData {

    @Autowired
    private ContextApp contextApp;
    @Autowired
    private GossanUserOracleDetailsManagerImpl gossanUserDetailsManager;

    @PostMapping(path = "/passwd/{oldPasswd}")
    public void updatePasswd(@RequestBody GosUserControllerDTO user, @PathVariable String oldPasswd) {
        gossanUserDetailsManager.changePassword(oldPasswd, user.getPassword());
    }

    @PostMapping(path = "/personalData")
    public void updatePersonalData(@RequestBody GosUserControllerDTO user) {
        GosUserDTO guser = contextApp.getUser();
        gossanUserDetailsManager.updatePersonalNameFormUser(guser.getUsername(), user.getPersonalName());
    }

}
