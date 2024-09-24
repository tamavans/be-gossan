package es.gossan.be.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.ImportResource;

@Configuration
@ImportResource(value = "/WEB-INF/config/app-mail-config.xml")
public class SpringAppMailConfig {

    public SpringAppMailConfig() {
        System.out.println("------------------ SpringAppMailConfig ------------------");
        for (int i = 0; i < 3; i++)
            System.out.println("------------------");
    }
}
