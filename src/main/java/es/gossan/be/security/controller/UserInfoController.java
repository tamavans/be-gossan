package es.gossan.be.security.controller;

import org.apache.hc.core5.http.HttpHeaders;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.security.JwtTokenUtil;
import es.gossan.be.security.dto.GosUserDTO;
import es.gossan.common.dto.security.UserDTO;
import jakarta.servlet.http.HttpServletRequest;

@RestController
public class UserInfoController {

    @Autowired
    private JwtTokenUtil jwtTokenUtil;

    @Autowired
    private UserDetailsService userDetailsService;

    @GetMapping(path = "/user-info")
    @PreAuthorize("isAuthenticated()")
    public UserDTO getAuthenticatedUser(HttpServletRequest request) {
        String token = request.getHeader(HttpHeaders.AUTHORIZATION);
        String username = jwtTokenUtil.getUsernameFromToken(token);
        GosUserDTO guser = (GosUserDTO) userDetailsService.loadUserByUsername(username);
        return guser.toUserDTO();
    }

}
