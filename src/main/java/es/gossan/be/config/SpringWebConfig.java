package es.gossan.be.config;

import java.text.SimpleDateFormat;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.converter.json.Jackson2ObjectMapperBuilder;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurationSupport;

import com.fasterxml.jackson.annotation.JsonInclude.Include;

import es.gossan.be.core.SystemConfig;
import es.gossan.common.utils.Constantes;

@Configuration
public class SpringWebConfig extends WebMvcConfigurationSupport {

    @Autowired
    private SystemConfig systemConfig;

    @Override
    protected void configureMessageConverters(List<HttpMessageConverter<?>> converters) {
        String configValue = systemConfig.value(Constantes.SystemConfig.SERIALIZATION_WRITE_DATES_AS_ISO_8601);

        if (Boolean.parseBoolean(configValue)) {
            Jackson2ObjectMapperBuilder builder = new Jackson2ObjectMapperBuilder();
            builder.serializationInclusion(Include.NON_NULL);
            builder.serializationInclusion(Include.NON_EMPTY);
            builder.failOnUnknownProperties(false);
            builder.dateFormat(new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSXXX"));
            converters.add(new MappingJackson2HttpMessageConverter(builder.build()));
        }

        addDefaultHttpMessageConverters(converters);
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/swagger-ui.html").addResourceLocations("classpath:/static/");
        registry.addResourceHandler("/webjars/**").addResourceLocations("classpath:/META-INF/resources/webjars/");
    }
}
