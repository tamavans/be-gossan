package es.gossan.be.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import es.gossan.be.security.AuthenticationFixedTokenFilter;
import es.gossan.be.security.UnAuthenticationEntryPoint;

@Configuration
@Order(1)
public class SpringPushSecureConfig extends WebSecurityConfigurerAdapter {

    @Autowired
    private UnAuthenticationEntryPoint unauthorizedHandler;

    @Override
    protected void configure(HttpSecurity http) throws Exception {

        http.antMatcher(AuthenticationFixedTokenFilter.PUSH_MATCHER)

                .cors().disable().csrf().disable()
                // don't create session
                .sessionManagement().sessionCreationPolicy(SessionCreationPolicy.STATELESS)

                .and().exceptionHandling().authenticationEntryPoint(unauthorizedHandler).accessDeniedPage("/403")

                .and()

                .authorizeRequests()

                .antMatchers(AuthenticationFixedTokenFilter.PUSH_MATCHER).authenticated().and()
                .addFilterBefore(authenticationFixedTokenFilter(), UsernamePasswordAuthenticationFilter.class);

    }

    @Bean
    public AuthenticationFixedTokenFilter authenticationFixedTokenFilter() throws Exception {
        return new AuthenticationFixedTokenFilter();
    }

}
