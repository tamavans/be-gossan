package es.gossan.be.config;

import org.springframework.stereotype.Component;

import es.gossan.common.dto.app.swagger.annotation.SwaggerForceInteger;
import springfox.documentation.builders.ModelPropertyBuilder;
import springfox.documentation.spi.DocumentationType;
import springfox.documentation.spi.schema.ModelPropertyBuilderPlugin;
import springfox.documentation.spi.schema.contexts.ModelPropertyContext;

@Component
public class SwaggerForceIntegerPlugin implements ModelPropertyBuilderPlugin {

    @Override
    public boolean supports(DocumentationType documentationType) {
        return true;
    }

    @Override
    public void apply(ModelPropertyContext context) {
        if (context.getBeanPropertyDefinition().isPresent()) {
            final var beanProperty = context.getBeanPropertyDefinition().get();
            if (beanProperty.getField() != null && beanProperty.getField().hasAnnotation(SwaggerForceInteger.class)) {
                ModelPropertyBuilder builder = context.getBuilder();
                builder.type(context.getResolver().resolve(Integer.class));
            }
        }
    }
}
