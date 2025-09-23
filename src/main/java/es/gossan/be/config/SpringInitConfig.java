package es.gossan.be.config;

import org.springframework.web.servlet.support.AbstractAnnotationConfigDispatcherServletInitializer;

public class SpringInitConfig extends AbstractAnnotationConfigDispatcherServletInitializer {

    public SpringInitConfig() {
        System.out.println("------------------SpringInitConfig---------------------");
        System.out.println("------------------");
        System.out.println("------------------");
        System.out.println("------------------");
    }

    @Override
    protected Class<?>[] getRootConfigClasses() {
        return new Class[] { SpringWebSecurityConfig.class, SpringAppConfig.class, SpringJDBCConfig.class };
    }

    @Override
    protected Class<?>[] getServletConfigClasses() {
        return null;
    }

    @Override
    protected String[] getServletMappings() {
        return new String[] { "/api/*" };
    }

}
