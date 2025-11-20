package es.gossan.be.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;

import es.gossan.be.security.AuthenticationTasksFilter;
import es.gossan.be.security.UnAuthenticationEntryPoint;
import es.gossan.common.utils.BEURI;

@Configuration
@EnableWebSecurity
public class SpringTasksSecureConfig {

    @Autowired
    private UnAuthenticationEntryPoint unauthorizedHandler;

    @Bean
    protected SecurityFilterChain tasksUrlSecurityFilterChain(HttpSecurity http) throws Exception {

        return http.securityMatcher(AntPathRequestMatcher.antMatcher(BEURI.API + BEURI.TASKS.BASE + "/*/**"))

                // CORS
                .cors(AbstractHttpConfigurer::disable)

                // CSRF
                .csrf(AbstractHttpConfigurer::disable)

                // Session Management
                .sessionManagement(sessionManagementCustomizer -> sessionManagementCustomizer.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                // Exception Handling
                .exceptionHandling(exceptionHandlingCustomizer -> exceptionHandlingCustomizer.authenticationEntryPoint(unauthorizedHandler))

                // Authorization
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(BEURI.API + BEURI.TASKS.BASE + "/*/**")).authenticated())

                // Filtro personalizado
                .addFilterBefore(authenticationTasksFilter(), UsernamePasswordAuthenticationFilter.class)

                .build();
    }

    @Bean
    public AuthenticationTasksFilter authenticationTasksFilter() {
        return new AuthenticationTasksFilter();
    }

}
