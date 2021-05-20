package es.gossan.be.security.controller;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.security.JwtTokenUtil;
import es.gossan.be.security.dto.GosUserDTO;
import es.gossan.common.dto.security.UserDTO;
import es.gossan.common.utils.Constantes;

@RestController
public class UserInfoController {

    @Autowired
    private JwtTokenUtil jwtTokenUtil;

    @Autowired
    private UserDetailsService userDetailsService;

    @RequestMapping(path = "/user-info", method = RequestMethod.GET)
    @PreAuthorize("isAuthenticated()")
    public UserDTO getAuthenticatedUser(HttpServletRequest request) {
        String token = request.getHeader(Constantes.Header.AUTH);
        String username = jwtTokenUtil.getUsernameFromToken(token);
        GosUserDTO guser = (GosUserDTO) userDetailsService.loadUserByUsername(username);
        return guser.toUserDTO();
    }

}
