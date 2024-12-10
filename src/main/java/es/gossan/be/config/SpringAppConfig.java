package es.gossan.be.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.ImportResource;
import org.springframework.http.converter.json.Jackson2ObjectMapperBuilder;
import org.springframework.web.context.annotation.RequestScope;

import com.fasterxml.jackson.annotation.JsonInclude.Include;

import es.gossan.be.core.utils.UtilsMessagesEnum;
import es.gossan.kernel.core.utils.IUtilsMessages;

@Configuration
@ImportResource("/WEB-INF/config/app-basic-config.xml")
public class SpringAppConfig {

    private static final Logger logger = LoggerFactory.getLogger(SpringAppConfig.class);

    public SpringAppConfig() {
        System.out.println("------------------ SpringAppConfig ------------------");
        for (int i = 0; i < 3; i++)
            System.out.println("------------------");

        logger.error("Test logger level ERROR");
        logger.warn("Test logger level WARN");
        logger.info("Test logger level INFO");
        logger.debug("Test logger level DEBUG");
        logger.trace("Test logger level TRACE");
    }

    @Autowired
    private ContextApp contextApp;

    @Bean
    public Jackson2ObjectMapperBuilder objectMapperBuilder() {
        Jackson2ObjectMapperBuilder builder = new Jackson2ObjectMapperBuilder();
        builder.serializationInclusion(Include.NON_NULL);
        builder.failOnUnknownProperties(false);
        return builder;
    }

    @Bean(name = "utilsMessages")
    @RequestScope
    public IUtilsMessages getMessageUtils() {
        return UtilsMessagesEnum.inverse(contextApp.getRequestLocale());
    }
}
