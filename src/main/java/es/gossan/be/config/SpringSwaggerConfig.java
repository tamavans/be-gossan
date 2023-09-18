package es.gossan.be.config;

import static com.google.common.base.Predicates.not;
import static com.google.common.base.Predicates.or;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import es.gossan.common.utils.Constantes;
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

    // @Autowired
    // private ServletContext servletContext;

    // // @Bean
    // public Docket api() {
    // // return new Docket(DocumentationType.SWAGGER_2).select().apis(RequestHandlerSelectors.any()).paths(PathSelectors.any()).build()
    // // .apiInfo(apiInfo());
    //
    // // RelativePathProvider
    // return new Docket(DocumentationType.SWAGGER_2).select().apis(RequestHandlerSelectors.any()).paths(PathSelectors.any()).build()
    // .apiInfo(apiInfo("General")).securitySchemes(Arrays.asList(apiKey())).securityContexts(Arrays.asList(securityContext()));
    //
    // /*
    // * .pathProvider(new RelativePathProvider(servletContext) {
    // *
    // * @Override protected String applicationPath() { return (isNullOrEmpty(servletContext.getContextPath()) ? ROOT :
    // * servletContext.getContextPath()); }
    // *
    // * @Override protected String getDocumentationPath() { return servletContext.getContextPath() + "/api"; }
    // *
    // * })
    // */
    //
    // }

    @Bean
    public Docket apiUsuario() {
        return new Docket(DocumentationType.SWAGGER_2).select().apis(RequestHandlerSelectors.basePackage("es.gossan.be.security.controller"))
                .paths(PathSelectors.any()).build().apiInfo(apiInfo("API Cliente")).securitySchemes(Arrays.asList(apiKey()))
                .securityContexts(Arrays.asList(securityContext())).groupName("Autenticacion");
    }

    @Bean
    public Docket apiCC() {
        return new Docket(DocumentationType.SWAGGER_2).select().apis(RequestHandlerSelectors.basePackage("es.gossan.be.app.cc.controller"))
                .paths(PathSelectors.any()).build().apiInfo(apiInfo("API Cliente")).securitySchemes(Arrays.asList(apiKey()))
                .securityContexts(Arrays.asList(securityContext())).groupName("Cliente");
    }

    @Bean
    public Docket apiIncidencias() {
        return new Docket(DocumentationType.SWAGGER_2).select().apis(RequestHandlerSelectors.basePackage("es.gossan.be.app.sp.controller"))
                .paths(PathSelectors.any()).build().apiInfo(apiInfo("API Incidencias")).securitySchemes(Arrays.asList(apiKey()))
                .securityContexts(Arrays.asList(securityContext())).groupName("Incidencias");
    }

    @Bean
    public Docket apiFacturacionCobros() {
        return new Docket(DocumentationType.SWAGGER_2).select()
                .apis(or(RequestHandlerSelectors.basePackage("es.gossan.be.app.bi.controllers"),
                        RequestHandlerSelectors.basePackage("es.gossan.be.app.co.cobros.controllers")))
                .paths(PathSelectors.any()).build().apiInfo(apiInfo("API Facturación y Cobros")).securitySchemes(Arrays.asList(apiKey()))
                .securityContexts(Arrays.asList(securityContext())).groupName("Facturacion");
    }

    @Bean
    public Docket apiFacturacionLlamadas() {
        return new Docket(DocumentationType.SWAGGER_2).select().apis(RequestHandlerSelectors.basePackage("es.gossan.be.app.ra.controller"))
                .paths(PathSelectors.any()).build().apiInfo(apiInfo("API Llamadas")).securitySchemes(Arrays.asList(apiKey()))
                .securityContexts(Arrays.asList(securityContext())).groupName("Telefonia");
    }

    @Bean
    public Docket apiFacturacionPaquetes() {
        return new Docket(DocumentationType.SWAGGER_2).select().apis(RequestHandlerSelectors.basePackage("es.gossan.be.app.mk.controllers"))
                .paths(PathSelectors.any()).build().apiInfo(apiInfo("API Paquetes")).securitySchemes(Arrays.asList(apiKey()))
                .securityContexts(Arrays.asList(securityContext())).groupName("Paquetes");
    }

    @Bean
    public Docket apiGeneral() {
        return new Docket(DocumentationType.SWAGGER_2).select()
                .apis(or(RequestHandlerSelectors.basePackage("es.gossan.be.app.re.informes.controller"),
                        RequestHandlerSelectors.basePackage("es.gossan.be.app.ge.controller")))
                .paths(PathSelectors.any()).build().apiInfo(apiInfo("API General")).securitySchemes(Arrays.asList(apiKey()))
                .securityContexts(Arrays.asList(securityContext())).groupName("General");
    }

    @Bean
    public Docket apiSistemasProvision() {
        return new Docket(DocumentationType.SWAGGER_2).select().apis(RequestHandlerSelectors.basePackage("es.gossan.be.app.pr.controller"))
                .paths(PathSelectors.any()).build().apiInfo(apiInfo("API Sistemas provision")).securitySchemes(Arrays.asList(apiKey()))
                .securityContexts(Arrays.asList(securityContext())).groupName("Sistemas provision");
    }

    @Bean
    public Docket apiSistema() {
        return new Docket(DocumentationType.SWAGGER_2).select().apis(RequestHandlerSelectors.basePackage("es.gossan.be.system"))
                .paths(PathSelectors.any()).build().apiInfo(apiInfo("API Sistema")).securitySchemes(Arrays.asList(apiKey()))
                .securityContexts(Arrays.asList(securityContext())).groupName("Sistema");
    }

    private ApiInfo apiInfo(String nameAPI) {
        return new ApiInfo(nameAPI, "----", "© Gossan Information Technologies SL", "Terms of service",
                new Contact("Gossan ", "http://gossan.com/", "jmguti@gossan.es"), "License of API", "http://gossan.com/api/license",
                Collections.emptyList());
    }

    private ApiKey apiKey() {
        return new ApiKey("mykey", Constantes.Header.AUTH, "header");
    }

    private SecurityContext securityContext() {
        // return SecurityContext.builder().securityReferences(defaultAuth()).forPaths(PathSelectors.regex("/anyPath.*")).build();
        // PathSelectors.any()
        return SecurityContext.builder().securityReferences(defaultAuth()).forPaths(not(PathSelectors.ant("/**/login"))).build();
    }

    List<SecurityReference> defaultAuth() {
        AuthorizationScope authorizationScope = new AuthorizationScope("global", "accessEverything");
        AuthorizationScope[] authorizationScopes = new AuthorizationScope[1];
        authorizationScopes[0] = authorizationScope;
        return Arrays.asList(new SecurityReference("mykey", authorizationScopes));
    }

}
