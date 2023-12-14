package es.gossan.be.security.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.config.ContextApp;
import es.gossan.be.security.business.GossanUserDetailsBusiness;
import es.gossan.be.security.dto.GosUserDTO;
import es.gossan.common.dto.security.UserDTO;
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
    private GossanUserDetailsBusiness userDetailsService;

    @PostMapping(path = "/passwd/{oldPasswd}")
    public void updatePasswd(@RequestBody UserDTO user, @PathVariable String oldPasswd) {
        userDetailsService.changePassword(oldPasswd, user.getPassword());
    }

    @PostMapping(path = "/personalData")
    public void updatePersonalData(@RequestBody UserDTO user) {
        GosUserDTO guser = contextApp.getUser();
        userDetailsService.updatePersonalNameFormUser(guser.getUsername(), user.getPersonalName());
    }

}
