package es.gossan.be.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.ImportResource;

@Configuration
@ImportResource(value = "/WEB-INF/config/app-integration-config.xml")
public class SpringAppIntegrationConfig {

    public SpringAppIntegrationConfig() {
        System.out.println("------------------ SpringAppIntegrationConfig ------------------");
        for (int i = 0; i < 3; i++)
            System.out.println("------------------");
    }
}
