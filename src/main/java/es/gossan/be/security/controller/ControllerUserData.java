package es.gossan.be.security.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.config.ContextApp;
import es.gossan.be.core.BasicController;
import es.gossan.be.security.dto.GosUserControllerDTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.security.business.IGossanUserDetailsManager;
import es.gossan.kernel.security.dto.GosUserDTO;
import springfox.documentation.annotations.ApiIgnore;

@ApiIgnore
@RestController
@Scope("prototype")
@RequestMapping(BEURI.SYSTEM.CONTROLLER_USERDATA)
public class ControllerUserData {

    private static Logger logger = LoggerFactory.getLogger(ControllerUserData.class);

    private final ContextApp contextApp;
    private final IGossanUserDetailsManager gossanUserDetailsManager;

    @Autowired
    public ControllerUserData( //
            ContextApp contextApp, //
            IGossanUserDetailsManager gossanUserDetailsManager //
    ) {
        super();

        this.contextApp = contextApp;
        this.gossanUserDetailsManager = gossanUserDetailsManager;
    }

    @PostMapping(path = "/passwd/{oldPasswd}")
    public void updatePasswd(@RequestBody GosUserControllerDTO user, @PathVariable String oldPasswd) {
        try {
            gossanUserDetailsManager.changePassword(oldPasswd, user.getPassword());
        } catch (DataIntegrityViolationException e) {
            BasicController.managerException(e.getCause(), logger);
        } catch (Exception e) {
            BasicController.managerException(e, logger);
        }
    }

    @PostMapping(path = "/personalData")
    public void updatePersonalData(@RequestBody GosUserControllerDTO user) {
        try {
            GosUserDTO guser = contextApp.getUser();
            gossanUserDetailsManager.updatePersonalNameFormUser(guser.getUsername(), user.getPersonalName());
        } catch (DataIntegrityViolationException e) {
            BasicController.managerException(e.getCause(), logger);
        } catch (Exception e) {
            BasicController.managerException(e, logger);
        }
    }

}
