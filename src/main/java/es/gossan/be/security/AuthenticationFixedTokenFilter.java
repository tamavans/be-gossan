package es.gossan.be.security;

import java.io.IOException;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class AuthenticationFixedTokenFilter extends OncePerRequestFilter {

    private final Log logger = LogFactory.getLog(this.getClass());

    public static final String PUSH_MATCHER = "/api/push/**";

    private AntPathRequestMatcher antMatcher = new AntPathRequestMatcher(PUSH_MATCHER);

    @Autowired
    private UserDetailsService gossanUserDetailsManager;

    @Autowired(required = false)
    private List<FixedTokenConfig> fixedTokenConfig;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {

        // request.getHeader(Constantes.Header.TOKEN_ID_INTRANET);
        String authToken = getAuthToken(request.getRequestURI());
        String ip = request.getRemoteAddr();

        logger.debug("Check Fixed Token: " + String.valueOf(request.getRequestURL()));

        if (!StringUtils.isBlank(authToken) && fixedTokenConfig != null && !fixedTokenConfig.isEmpty()) {
            for (FixedTokenConfig tokenItem : fixedTokenConfig) {
                if (tokenItem.getToken().equals(authToken) && checkIp(ip, tokenItem)) {
                    UserDetails user = gossanUserDetailsManager.loadUserByUsername(tokenItem.getUsername());
                    if (user != null) {
                        UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(user, null,
                                user.getAuthorities());
                        authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                        SecurityContextHolder.getContext().setAuthentication(authentication);
                    }
                }
            }
        }

        chain.doFilter(request, response);
    }

    private String getAuthToken(String pathService) {
        String[] path = StringUtils.split(pathService, "/");
        if (path != null && path.length > 3) {
            return path[3];
        }
        return null;
    }

    private boolean checkIp(String ip, FixedTokenConfig tokenItem) {
        if (tokenItem.getListIpWhite() != null) {
            for (String whiteIP : tokenItem.getListIpWhite()) {
                if (whiteIP.equals("*") || whiteIP.equals(ip))
                    return true;
            }
        }
        return false;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) throws ServletException {
        return !antMatcher.matches(request);
    }
}