package es.gossan.be.security.controller;

import org.apache.hc.core5.http.HttpHeaders;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.security.JwtTokenUtil;
import es.gossan.be.security.dto.GosUserControllerDTO;
import es.gossan.kernel.security.business.IGossanUserDetailsManager;
import es.gossan.kernel.security.dto.GosUserDTO;
import jakarta.servlet.http.HttpServletRequest;

@RestController
public class UserInfoController {

    private final JwtTokenUtil jwtTokenUtil;
    private final IGossanUserDetailsManager gossanUserDetailsManager;

    @Autowired
    public UserInfoController( //
            JwtTokenUtil jwtTokenUtil, //
            IGossanUserDetailsManager gossanUserDetailsManager //
    ) {
        super();

        this.jwtTokenUtil = jwtTokenUtil;
        this.gossanUserDetailsManager = gossanUserDetailsManager;
    }

    @GetMapping(path = "/user-info")
    @PreAuthorize("isAuthenticated()")
    public GosUserControllerDTO getAuthenticatedUser(HttpServletRequest request) {
        String token = request.getHeader(HttpHeaders.AUTHORIZATION);
        String username = jwtTokenUtil.getUsernameFromToken(token);
        GosUserDTO gosUser = (GosUserDTO) gossanUserDetailsManager.loadUserByUsername(username);
        return new GosUserControllerDTO(gosUser);
    }

}
