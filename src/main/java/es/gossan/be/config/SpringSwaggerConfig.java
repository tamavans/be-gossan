package es.gossan.be.config;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.apache.hc.core5.http.HttpHeaders;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.google.common.base.Predicates;

import es.gossan.common.utils.dto.enums.IndAdelantadoEnum;
import es.gossan.common.utils.dto.enums.IndFacturacionEnum;
import es.gossan.common.utils.dto.enums.TipoConceptoEnum;
import springfox.documentation.builders.PathSelectors;
import springfox.documentation.builders.RequestHandlerSelectors;
import springfox.documentation.service.ApiInfo;
import springfox.documentation.service.ApiKey;
import springfox.documentation.service.AuthorizationScope;
import springfox.documentation.service.Contact;
import springfox.documentation.service.SecurityReference;
import springfox.documentation.spi.DocumentationType;
import springfox.documentation.spi.service.contexts.SecurityContext;
import springfox.documentation.spring.web.plugins.Docket;
import springfox.documentation.swagger2.annotations.EnableSwagger2;

@Configuration
@EnableSwagger2
public class SpringSwaggerConfig {

    @Bean
    public Docket apiUsuario() {
        Docket docket = new Docket(DocumentationType.SWAGGER_2) //
                .select() //
                .apis(RequestHandlerSelectors.basePackage("es.gossan.be.security.controller")) //
                .paths(PathSelectors.any()) //
                .build() //
                .apiInfo(apiInfo("API Cliente")) //
                .securitySchemes(Arrays.asList(apiKey())) //
                .securityContexts(Arrays.asList(securityContext())) //
                .groupName("Autenticacion");

        return directModelSubstitute(docket);
    }

    @Bean
    public Docket apiCC() {
        Docket docket = new Docket(DocumentationType.SWAGGER_2) //
                .select() //
                .apis(RequestHandlerSelectors.basePackage("es.gossan.be.app.cc.controller")) //
                .paths(PathSelectors.any()) //
                .build() //
                .apiInfo(apiInfo("API Cliente")) //
                .securitySchemes(Arrays.asList(apiKey())) //
                .securityContexts(Arrays.asList(securityContext())) //
                .groupName("Cliente");

        return directModelSubstitute(docket);
    }

    @Bean
    public Docket apiIncidencias() {
        Docket docket = new Docket(DocumentationType.SWAGGER_2) //
                .select() //
                .apis(RequestHandlerSelectors.basePackage("es.gossan.be.app.sp.controller")) //
                .paths(PathSelectors.any()) //
                .build() //
                .apiInfo(apiInfo("API Incidencias")) //
                .securitySchemes(Arrays.asList(apiKey())) //
                .securityContexts(Arrays.asList(securityContext())) //
                .groupName("Incidencias");

        return directModelSubstitute(docket);
    }

    @Bean
    public Docket apiFacturacionCobros() {
        Docket docket = new Docket(DocumentationType.SWAGGER_2) //
                .select()
                .apis(Predicates.or(RequestHandlerSelectors.basePackage("es.gossan.be.app.bi.controllers"),
                        RequestHandlerSelectors.basePackage("es.gossan.be.app.co.cobros.controllers"))) //
                .paths(PathSelectors.any()) //
                .build() //
                .apiInfo(apiInfo("API Facturación y Cobros")) //
                .securitySchemes(Arrays.asList(apiKey())) //
                .securityContexts(Arrays.asList(securityContext())) //
                .groupName("Facturacion");

        return directModelSubstitute(docket);
    }

    @Bean
    public Docket apiFacturacionLlamadas() {
        Docket docket = new Docket(DocumentationType.SWAGGER_2) //
                .select() //
                .apis(RequestHandlerSelectors.basePackage("es.gossan.be.app.ra.controller")) //
                .paths(PathSelectors.any()) //
                .build() //
                .apiInfo(apiInfo("API Llamadas")) //
                .securitySchemes(Arrays.asList(apiKey())) //
                .securityContexts(Arrays.asList(securityContext())) //
                .groupName("Telefonia");

        return directModelSubstitute(docket);
    }

    @Bean
    public Docket apiFacturacionPaquetes() {
        Docket docket = new Docket(DocumentationType.SWAGGER_2) //
                .select() //
                .apis(RequestHandlerSelectors.basePackage("es.gossan.be.app.mk.controllers")) //
                .paths(PathSelectors.any()) //
                .build() //
                .apiInfo(apiInfo("API Paquetes")) //
                .securitySchemes(Arrays.asList(apiKey())) //
                .securityContexts(Arrays.asList(securityContext())) //
                .groupName("Paquetes");

        return directModelSubstitute(docket);
    }

    @Bean
    public Docket apiGeneral() {
        Docket docket = new Docket(DocumentationType.SWAGGER_2) //
                .select()
                .apis(Predicates.or(RequestHandlerSelectors.basePackage("es.gossan.be.app.re.informes.controller"),
                        RequestHandlerSelectors.basePackage("es.gossan.be.app.ge.controller"))) //
                .paths(PathSelectors.any()) //
                .build() //
                .apiInfo(apiInfo("API General")) //
                .securitySchemes(Arrays.asList(apiKey())) //
                .securityContexts(Arrays.asList(securityContext())) //
                .groupName("General");

        return directModelSubstitute(docket);
    }

    @Bean
    public Docket apiSistemasProvision() {
        Docket docket = new Docket(DocumentationType.SWAGGER_2) //
                .select() //
                .apis(RequestHandlerSelectors.basePackage("es.gossan.be.app.pr.controller")) //
                .paths(PathSelectors.any()) //
                .build() //
                .apiInfo(apiInfo("API Sistemas provision")) //
                .securitySchemes(Arrays.asList(apiKey())) //
                .securityContexts(Arrays.asList(securityContext())) //
                .groupName("Sistemas provision");

        return directModelSubstitute(docket);
    }

    @Bean
    public Docket apiSistema() {
        Docket docket = new Docket(DocumentationType.SWAGGER_2) //
                .select() //
                .apis(RequestHandlerSelectors.basePackage("es.gossan.be.system")) //
                .paths(PathSelectors.any()) //
                .build() //
                .apiInfo(apiInfo("API Sistema")) //
                .securitySchemes(Arrays.asList(apiKey())) //
                .securityContexts(Arrays.asList(securityContext())) //
                .groupName("Sistema");

        return directModelSubstitute(docket);
    }

    private ApiInfo apiInfo(String nameAPI) {
        return new ApiInfo(nameAPI, null, null, null, new Contact("Gossan ", null, "jmguti@gossan.es"), null, null, Collections.emptyList());
    }

    private ApiKey apiKey() {
        return new ApiKey("mykey", HttpHeaders.AUTHORIZATION, "header");
    }

    private SecurityContext securityContext() {
        return SecurityContext.builder().securityReferences(defaultAuth()).forPaths(Predicates.not(PathSelectors.ant("/**/login"))).build();
    }

    List<SecurityReference> defaultAuth() {
        AuthorizationScope authorizationScope = new AuthorizationScope("global", "accessEverything");
        AuthorizationScope[] authorizationScopes = new AuthorizationScope[1];
        authorizationScopes[0] = authorizationScope;
        return Arrays.asList(new SecurityReference("mykey", authorizationScopes));
    }

    /**
     * Establece en el modelo de datos los sustitutos de determinadas clases, por ejemplo, propiedades transformadas a enumerados que originalmente
     * eran tratadas como enteros.
     */
    private Docket directModelSubstitute(Docket docket) {
        docket.directModelSubstitute(IndFacturacionEnum.class, Integer.class);
        docket.directModelSubstitute(IndAdelantadoEnum.class, Integer.class);
        docket.directModelSubstitute(TipoConceptoEnum.class, Integer.class);

        return docket;
    }
}
