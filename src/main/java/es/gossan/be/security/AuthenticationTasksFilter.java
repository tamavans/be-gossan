package es.gossan.be.security;

import java.io.IOException;

import org.apache.commons.lang3.StringUtils;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;
import org.springframework.web.filter.OncePerRequestFilter;

import es.gossan.common.utils.BEURI;
import es.gossan.common.utils.conn.ConnectionProfileEnum;
import es.gossan.kernel.security.dto.GosUserDTO;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class AuthenticationTasksFilter extends OncePerRequestFilter {

    private AntPathRequestMatcher antMatcher = new AntPathRequestMatcher(BEURI.API + BEURI.TASKS.BASE + "/*/**");

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        String connectionProfileValue = getConnectionProfileValue(request.getRequestURI());

        if (!StringUtils.isBlank(connectionProfileValue) && StringUtils.isNumeric(connectionProfileValue)) {

            UserDetails user = GosUserDTO.createFakeFullAuthorities(ConnectionProfileEnum.fromValue(Integer.parseInt(connectionProfileValue)));

            UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(user, null, user.getAuthorities());

            authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

            SecurityContextHolder.getContext().setAuthentication(authentication);
        }

        filterChain.doFilter(request, response);
    }

    private String getConnectionProfileValue(String pathService) {
        String[] path = StringUtils.split(pathService, "/");
        if (path != null && path.length > 3) {
            return path[3];
        }
        return null;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) throws ServletException {
        return !antMatcher.matches(request);
    }

}