package es.gossan.be.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.ImportResource;

@Configuration
@ImportResource(value = "/WEB-INF/config/app-business-config.xml")
public class SpringAppBusinessConfig {

    public SpringAppBusinessConfig() {
        System.out.println("------------------ SpringAppBusinessConfig ------------------");
        for (int i = 0; i < 3; i++)
            System.out.println("------------------");
    }
}
