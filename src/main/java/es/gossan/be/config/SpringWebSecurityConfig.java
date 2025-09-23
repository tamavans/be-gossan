package es.gossan.be.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.BeanIds;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.password.NoOpPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;

import es.gossan.be.security.AuthenticationTokenFilter;
import es.gossan.be.security.UnAuthenticationEntryPoint;
import es.gossan.common.utils.BEURI;
import es.gossan.common.utils.security.GosPermisosEnum;

@Configuration
@EnableWebMvc
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
@ComponentScan(basePackages = "es.gossan.be.*") // En gosbilling se usa <context:component-scan>
@ComponentScan(basePackages = "es.gossan.kernel.*") // En gosbilling se usa <context:component-scan>
public class SpringWebSecurityConfig {

    private static final Logger logger = LoggerFactory.getLogger(SpringWebSecurityConfig.class);

    private final UnAuthenticationEntryPoint unauthorizedHandler;

    @Autowired
    public SpringWebSecurityConfig(UnAuthenticationEntryPoint unauthorizedHandler) {
        super();

        this.unauthorizedHandler = unauthorizedHandler;

        logger.info("------------------ SpringWebSecurityConfig ------------------");
        for (int i = 0; i < 3; i++)
            logger.info("------------------");
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        // Pendiente activación en v3.2
        // return new BCryptPasswordEncoder(Constantes.Securty.BCrypt.STRENGTH_PASSWORD_ENCODER);
        return NoOpPasswordEncoder.getInstance();
    }

    @Bean
    public SecurityFilterChain webUrlSecurityFilterChain(HttpSecurity http) throws Exception {
        //
        // ¡¡¡Importante!!!
        //
        // Después de realizar pruebas se elimina configuración asociada al permiso de ACCESO, ya que, establecía que únicamente teniendo el permiso
        // de ACCESO podía ejecutar los endpoint.
        //
        // Para requerir que al ejectuar cada endpoint el usuario tenga del permiso de ACCESO, se tiene que utilizar la siguiente código. Se deja
        // pendiente aplicarlo a cada endpoint, al consdierar que el permiso de acceso no es extrictamente necesario.
        //
        // .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.GET, BEURI.API + BEURI.CC.CONTROLLER_CC_CLIENTE + "/**"))
        // .access(AuthorizationManagers.allOf(AuthorityAuthorizationManager.hasAuthority(GosPermisosEnum.ACCESO.name()),
        // AuthorityAuthorizationManager.hasAuthority(GosPermisosEnum.CONSULTA_CLIENTE.name())))
        //
        return http.securityMatcher(AntPathRequestMatcher.antMatcher(BEURI.API + "/**"))

                // CORS
                .cors(AbstractHttpConfigurer::disable)

                // CSRF
                .csrf(AbstractHttpConfigurer::disable)

                // Session Management
                .sessionManagement(sessionManagementCustomizer -> sessionManagementCustomizer.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                .exceptionHandling(exceptionHandlingCustomizer -> exceptionHandlingCustomizer.authenticationEntryPoint(unauthorizedHandler))

                // permitAll
                // .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                //
                // .requestMatchers(AntPathRequestMatcher.antMatcher("/**")).permitAll()
                //
                // )

                // Swagger-ui
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.GET, BEURI.API + "/swagger-ui.html")).permitAll()

                )

                // Api-docs
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.GET, BEURI.API + "/v2/api-docs/**")).permitAll()

                )

                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + "/login")).permitAll()

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.GET, BEURI.API + "/refresh")).authenticated()

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.GET, BEURI.API + "/user-info")).authenticated()

                )

                // ControllerBICargos
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.GET, BEURI.API + BEURI.BI.CONTROLLER_BI_CARGOS + "/**"))
                        .hasAuthority(GosPermisosEnum.CONSULTA_CARGOS_EXTRA.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.BI.CONTROLLER_BI_CARGOS + "/"))
                        .hasAuthority(GosPermisosEnum.GESTIONAR_CARGOS_EXTRA.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PUT, BEURI.API + BEURI.BI.CONTROLLER_BI_CARGOS + "/"))
                        .hasAuthority(GosPermisosEnum.GESTIONAR_CARGOS_EXTRA.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.DELETE, BEURI.API + BEURI.BI.CONTROLLER_BI_CARGOS + "/*"))
                        .hasAuthority(GosPermisosEnum.GESTIONAR_CARGOS_EXTRA.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PATCH, BEURI.API + BEURI.BI.CONTROLLER_BI_CARGOS + "/*"))
                        .hasAuthority(GosPermisosEnum.GESTIONAR_CARGOS_EXTRA.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.BI.CONTROLLER_BI_CARGOS + "/search"))
                        .hasAuthority(GosPermisosEnum.CONSULTA_CARGOS_EXTRA.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.BI.CONTROLLER_BI_CARGOS + "/all"))
                        .hasAuthority(GosPermisosEnum.GESTIONAR_CARGOS_EXTRA.name())

                )

                // ControllerBICatImpositiva
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.GET, BEURI.API + BEURI.BI.CONTROLLER_BI_CATIMPOSITIVA + "/**"))
                        .hasAuthority(GosPermisosEnum.ACCESO.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.BI.CONTROLLER_BI_CATIMPOSITIVA + "/"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PUT, BEURI.API + BEURI.BI.CONTROLLER_BI_CATIMPOSITIVA + "/"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.DELETE, BEURI.API + BEURI.BI.CONTROLLER_BI_CATIMPOSITIVA + "/*"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PATCH, BEURI.API + BEURI.BI.CONTROLLER_BI_CATIMPOSITIVA + "/*"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.BI.CONTROLLER_BI_CATIMPOSITIVA + "/search"))
                        .hasAuthority(GosPermisosEnum.ACCESO.name())

                )

                // ControllerBICiclos
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.GET, BEURI.API + BEURI.BI.CONTROLLER_BI_CICLOS + "/**"))
                        .hasAuthority(GosPermisosEnum.ACCESO.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.BI.CONTROLLER_BI_CICLOS + "/"))
                        .hasAuthority(GosPermisosEnum.GESTION_CICLOS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PUT, BEURI.API + BEURI.BI.CONTROLLER_BI_CICLOS + "/"))
                        .hasAuthority(GosPermisosEnum.GESTION_CICLOS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.DELETE, BEURI.API + BEURI.BI.CONTROLLER_BI_CICLOS + "/*"))
                        .hasAuthority(GosPermisosEnum.GESTION_CICLOS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PATCH, BEURI.API + BEURI.BI.CONTROLLER_BI_CICLOS + "/*"))
                        .hasAuthority(GosPermisosEnum.GESTION_CICLOS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.BI.CONTROLLER_BI_CICLOS + "/search"))
                        .hasAuthority(GosPermisosEnum.ACCESO.name())

                )

                // ControllerBIPeriodos
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.GET, BEURI.API + BEURI.BI.CONTROLLER_BI_PERIODOS + "/**"))
                        .hasAuthority(GosPermisosEnum.ACCESO.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.BI.CONTROLLER_BI_PERIODOS + "/"))
                        .hasAuthority(GosPermisosEnum.GESTION_CICLOS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PUT, BEURI.API + BEURI.BI.CONTROLLER_BI_PERIODOS + "/"))
                        .hasAuthority(GosPermisosEnum.GESTION_CICLOS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.DELETE, BEURI.API + BEURI.BI.CONTROLLER_BI_PERIODOS + "/*"))
                        .hasAuthority(GosPermisosEnum.GESTION_CICLOS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PATCH, BEURI.API + BEURI.BI.CONTROLLER_BI_PERIODOS + "/*"))
                        .hasAuthority(GosPermisosEnum.GESTION_CICLOS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.BI.CONTROLLER_BI_PERIODOS + "/search"))
                        .hasAuthority(GosPermisosEnum.ACCESO.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.BI.CONTROLLER_BI_PERIODOS + "/generarPeriodos"))
                        .hasAuthority(GosPermisosEnum.GESTION_CICLOS.name())

                )

                // ControllerBIClienteDescuentoTotal
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(BEURI.API + BEURI.BI.CONTROLLER_BI_CLIENTEDESCUENTOTOTAL + "/**"))
                        .hasAuthority(GosPermisosEnum.DESCUENTOS_TOTALES.name())

                )

                // ControllerBIClientes
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(BEURI.API + BEURI.BI.CONTROLLER_BI_CLIENTES + "/**"))
                        .hasAuthority(GosPermisosEnum.CONSULTA_CLIENTE.name())

                )

                // ControllerBIConcepto
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.GET, BEURI.API + BEURI.BI.CONTROLLER_BI_CONCEPTO + "/**"))
                        .hasAuthority(GosPermisosEnum.ACCESO.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.BI.CONTROLLER_BI_CONCEPTO + "/"))
                        .hasAuthority(GosPermisosEnum.GESTION_CONCEPTOS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PUT, BEURI.API + BEURI.BI.CONTROLLER_BI_CONCEPTO + "/"))
                        .hasAuthority(GosPermisosEnum.GESTION_CONCEPTOS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.DELETE, BEURI.API + BEURI.BI.CONTROLLER_BI_CONCEPTO + "/*"))
                        .hasAuthority(GosPermisosEnum.GESTION_CONCEPTOS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PATCH, BEURI.API + BEURI.BI.CONTROLLER_BI_CONCEPTO + "/*"))
                        .hasAuthority(GosPermisosEnum.GESTION_CONCEPTOS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.BI.CONTROLLER_BI_CONCEPTO + "/search"))
                        .hasAuthority(GosPermisosEnum.ACCESO.name())

                )

                // ControllerBINumSerie
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.GET, BEURI.API + BEURI.BI.CONTROLLER_BI_NUM_SERIE + "/**"))
                        .hasAuthority(GosPermisosEnum.ACCESO.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.BI.CONTROLLER_BI_NUM_SERIE + "/"))
                        .hasAuthority(GosPermisosEnum.FACTURACION_NUM_SERIE.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PUT, BEURI.API + BEURI.BI.CONTROLLER_BI_NUM_SERIE + "/"))
                        .hasAuthority(GosPermisosEnum.FACTURACION_NUM_SERIE.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.DELETE, BEURI.API + BEURI.BI.CONTROLLER_BI_NUM_SERIE + "/*"))
                        .hasAuthority(GosPermisosEnum.FACTURACION_NUM_SERIE.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PATCH, BEURI.API + BEURI.BI.CONTROLLER_BI_NUM_SERIE + "/*"))
                        .hasAuthority(GosPermisosEnum.FACTURACION_NUM_SERIE.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.BI.CONTROLLER_BI_NUM_SERIE + "/search"))
                        .hasAuthority(GosPermisosEnum.ACCESO.name())

                )

                // ControllerBINumSerieFormato
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.GET, BEURI.API + BEURI.BI.CONTROLLER_BI_NUM_SERIE_FORMATO + "/**"))
                        .hasAuthority(GosPermisosEnum.ACCESO.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.BI.CONTROLLER_BI_NUM_SERIE_FORMATO + "/"))
                        .hasAuthority(GosPermisosEnum.FACTURACION_NUM_SERIE.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PUT, BEURI.API + BEURI.BI.CONTROLLER_BI_NUM_SERIE_FORMATO + "/"))
                        .hasAuthority(GosPermisosEnum.FACTURACION_NUM_SERIE.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.DELETE, BEURI.API + BEURI.BI.CONTROLLER_BI_NUM_SERIE_FORMATO + "/*"))
                        .hasAuthority(GosPermisosEnum.FACTURACION_NUM_SERIE.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.PATCH, BEURI.API + BEURI.BI.CONTROLLER_BI_NUM_SERIE_FORMATO + "/*"))
                        .hasAuthority(GosPermisosEnum.FACTURACION_NUM_SERIE.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.BI.CONTROLLER_BI_NUM_SERIE_FORMATO + "/search"))
                        .hasAuthority(GosPermisosEnum.ACCESO.name())

                )

                // ControllerBIFactura
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.GET, BEURI.API + BEURI.BI.CONTROLLER_BI_FACTURA + "/**"))
                        .hasAuthority(GosPermisosEnum.CONSULTA_FACTURA.name())

                        // POST, PUT sin permiso

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.DELETE, BEURI.API + BEURI.BI.CONTROLLER_BI_FACTURA + "/*"))
                        .hasAuthority(GosPermisosEnum.ELIMINAR_FACTURA.name())

                        // PATCH sin permiso

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.BI.CONTROLLER_BI_FACTURA + "/search"))
                        .hasAuthority(GosPermisosEnum.CONSULTA_FACTURA.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PUT,
                                BEURI.API + BEURI.BI.CONTROLLER_BI_FACTURA + "/actualizarPorDatosActuales"))
                        .hasAuthority(GosPermisosEnum.EDITAR_FACTURA.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.PUT, BEURI.API + BEURI.BI.CONTROLLER_BI_FACTURA + "/modificarFactura"))
                        .hasAuthority(GosPermisosEnum.EDITAR_FACTURA.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PUT,
                                BEURI.API + BEURI.BI.CONTROLLER_BI_FACTURA + "/modificarDatosFactura"))
                        .hasAuthority(GosPermisosEnum.EDITAR_FACTURA.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.BI.CONTROLLER_BI_FACTURA + "/pasoACobros"))
                        .hasAnyAuthority(GosPermisosEnum.PASO_COBROS_FACTURA.name(), GosPermisosEnum.PASO_COBRO.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST,
                                BEURI.API + BEURI.BI.CONTROLLER_BI_FACTURA + "/deshacer-paso-a-cobros"))
                        .hasAnyAuthority(GosPermisosEnum.PASO_COBROS_FACTURA.name(), GosPermisosEnum.PASO_COBRO.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.PUT, BEURI.API + BEURI.BI.CONTROLLER_BI_FACTURA + "/cambioCliente/**"))
                        .hasAuthority(GosPermisosEnum.EDITAR_FACTURA.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.BI.CONTROLLER_BI_FACTURA + "/findSearch"))
                        .hasAuthority(GosPermisosEnum.CONSULTA_FACTURA.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.BI.CONTROLLER_BI_FACTURA + "/facturasProcesadas"))
                        .hasAuthority(GosPermisosEnum.CONSULTA_FACTURA.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST,
                                BEURI.API + BEURI.BI.CONTROLLER_BI_FACTURA + "/facturasEnCobroPorPeriodo"))
                        .hasAuthority(GosPermisosEnum.CONSULTA_FACTURA.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.BI.CONTROLLER_BI_FACTURA + "/facturasEnRemesas"))
                        .hasAuthority(GosPermisosEnum.CONSULTA_FACTURA.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.BI.CONTROLLER_BI_FACTURA + "/facturasCanceladas"))
                        .hasAuthority(GosPermisosEnum.CONSULTA_FACTURA.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.BI.CONTROLLER_BI_FACTURA + "/crear-abono"))
                        .hasAuthority(GosPermisosEnum.EDITAR_FACTURA.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.BI.CONTROLLER_BI_FACTURA + "/crearFactura"))
                        .hasAuthority(GosPermisosEnum.EDITAR_FACTURA.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST,
                                BEURI.API + BEURI.BI.CONTROLLER_BI_FACTURA + "/proforma-inmediata/*"))
                        .hasAuthority(GosPermisosEnum.EDITAR_FACTURA.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.BI.CONTROLLER_BI_FACTURA + "/pagar-factura/**"))
                        .hasAuthority(GosPermisosEnum.EDITAR_FACTURA.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.BI.CONTROLLER_BI_FACTURA + "/imprime-factura/**"))
                        .hasAuthority(GosPermisosEnum.CONSULTA_FACTURA.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST,
                                BEURI.API + BEURI.BI.CONTROLLER_BI_FACTURA + "/imprime-factura-electronica/*"))
                        .hasAuthority(GosPermisosEnum.CONSULTA_FACTURA.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.BI.CONTROLLER_BI_FACTURA + "/totales-facturas"))
                        .hasAuthority(GosPermisosEnum.CONSULTA_FACTURA.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST,
                                BEURI.API + BEURI.BI.CONTROLLER_BI_FACTURA + "/facturacion-ciclica"))
                        .hasAuthority(GosPermisosEnum.CONSULTA_FACTURA.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST,
                                BEURI.API + BEURI.BI.CONTROLLER_BI_FACTURA + "/facturacion-ciclica/simulacion"))
                        .hasAuthority(GosPermisosEnum.CONSULTA_FACTURA.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST,
                                BEURI.API + BEURI.BI.CONTROLLER_BI_FACTURA + "/facturacion-ciclica-multiproceso"))
                        .hasAuthority(GosPermisosEnum.CONSULTA_FACTURA.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST,
                                BEURI.API + BEURI.BI.CONTROLLER_BI_FACTURA + "/facturacion-ciclica-multiproceso/simulacion"))
                        .hasAuthority(GosPermisosEnum.CONSULTA_FACTURA.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.BI.CONTROLLER_BI_FACTURA + "/enviarFactura"))
                        .hasAuthority(GosPermisosEnum.ENVIO_FACTURA_CORREO.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.BI.CONTROLLER_BI_FACTURA + "/envioMasivoFactura"))
                        .hasAuthority(GosPermisosEnum.PROC_ENVIO_FACTURA_CORREO.name()))

                // ControllerBIFacturaSimulacion
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.GET, BEURI.API + BEURI.BI.CONTROLLER_BI_FACTURASIMULACION + "/**"))
                        .hasAuthority(GosPermisosEnum.CONSULTA_FACTURA.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.BI.CONTROLLER_BI_FACTURASIMULACION + "/"))
                        .hasAuthority(GosPermisosEnum.FACTURA_SIMULADA.name())

                        // PUT sin permiso

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.DELETE, BEURI.API + BEURI.BI.CONTROLLER_BI_FACTURASIMULACION + "/*"))
                        .hasAuthority(GosPermisosEnum.FACTURA_SIMULADA.name())

                        // PATCH sin permiso

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.BI.CONTROLLER_BI_FACTURASIMULACION + "/search"))
                        .hasAuthority(GosPermisosEnum.CONSULTA_FACTURA.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST,
                                BEURI.API + BEURI.BI.CONTROLLER_BI_FACTURASIMULACION + "/findLikeFactura"))
                        .hasAuthority(GosPermisosEnum.CONSULTA_FACTURA.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST,
                                BEURI.API + BEURI.BI.CONTROLLER_BI_FACTURASIMULACION + "/facturasProcesadas"))
                        .hasAuthority(GosPermisosEnum.CONSULTA_FACTURA.name())

                )

                // ControllerBIViewFactura
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(BEURI.API + BEURI.BI.CONTROLLER_BI_VIEWFACTURA + "/**"))
                        .hasAuthority(GosPermisosEnum.CONSULTA_FACTURA.name())

                )

                // ControllerBIZonaImpositiva
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.GET, BEURI.API + BEURI.BI.CONTROLLER_BI_ZONAIMPOSITIVA + "/**"))
                        .hasAuthority(GosPermisosEnum.ACCESO.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.BI.CONTROLLER_BI_ZONAIMPOSITIVA + "/"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PUT, BEURI.API + BEURI.BI.CONTROLLER_BI_ZONAIMPOSITIVA + "/"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.DELETE, BEURI.API + BEURI.BI.CONTROLLER_BI_ZONAIMPOSITIVA + "/*"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PATCH, BEURI.API + BEURI.BI.CONTROLLER_BI_ZONAIMPOSITIVA + "/*"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.BI.CONTROLLER_BI_ZONAIMPOSITIVA + "/search"))
                        .hasAuthority(GosPermisosEnum.ACCESO.name())

                )

                // ControllerBIImpuesto
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.GET, BEURI.API + BEURI.BI.CONTROLLER_BI_IMPUESTO + "/**"))
                        .hasAuthority(GosPermisosEnum.ACCESO.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.BI.CONTROLLER_BI_IMPUESTO + "/"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PUT, BEURI.API + BEURI.BI.CONTROLLER_BI_IMPUESTO + "/"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.DELETE, BEURI.API + BEURI.BI.CONTROLLER_BI_IMPUESTO + "/*"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PATCH, BEURI.API + BEURI.BI.CONTROLLER_BI_IMPUESTO + "/*"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.BI.CONTROLLER_BI_IMPUESTO + "/search"))
                        .hasAuthority(GosPermisosEnum.ACCESO.name())

                )

                // ControllerBIAEATSII
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(BEURI.API + BEURI.BI.CONTROLLER_BI_AEATSII + "/**"))
                        .hasAuthority(GosPermisosEnum.GENERAR_MANUAL_SII.name())

                )

                // ControllerBIEmpresa
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.GET, BEURI.API + BEURI.BI.CONTROLLER_BI_EMPRESA + "/**"))
                        .hasAuthority(GosPermisosEnum.ACCESO.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.BI.CONTROLLER_BI_EMPRESA + "/"))
                        .hasAuthority(GosPermisosEnum.GESTION_EMPRESAS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PUT, BEURI.API + BEURI.BI.CONTROLLER_BI_EMPRESA + "/"))
                        .hasAuthority(GosPermisosEnum.GESTION_EMPRESAS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.DELETE, BEURI.API + BEURI.BI.CONTROLLER_BI_EMPRESA + "/*"))
                        .hasAuthority(GosPermisosEnum.GESTION_EMPRESAS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PATCH, BEURI.API + BEURI.BI.CONTROLLER_BI_EMPRESA + "/*"))
                        .hasAuthority(GosPermisosEnum.GESTION_EMPRESAS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.BI.CONTROLLER_BI_EMPRESA + "/search"))
                        .hasAuthority(GosPermisosEnum.ACCESO.name())

                )

                // ControllerCCCliente
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.GET, BEURI.API + BEURI.CC.CONTROLLER_CC_CLIENTE + "/**"))
                        .hasAuthority(GosPermisosEnum.CONSULTA_CLIENTE.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.CC.CONTROLLER_CC_CLIENTE + "/"))
                        .hasAuthority(GosPermisosEnum.ALTA_CLIENTE.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PUT, BEURI.API + BEURI.CC.CONTROLLER_CC_CLIENTE + "/"))
                        .hasAuthority(GosPermisosEnum.EDITAR_CLIENTE.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.DELETE, BEURI.API + BEURI.CC.CONTROLLER_CC_CLIENTE + "/*"))
                        .hasAuthority(GosPermisosEnum.ELIMINAR_CLIENTE.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PATCH, BEURI.API + BEURI.CC.CONTROLLER_CC_CLIENTE + "/*"))
                        .hasAuthority(GosPermisosEnum.EDITAR_CLIENTE.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.CC.CONTROLLER_CC_CLIENTE + "/search"))
                        .hasAuthority(GosPermisosEnum.CONSULTA_CLIENTE.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.PUT, BEURI.API + BEURI.CC.CONTROLLER_CC_CLIENTE + "/bajaLogicaCliente/*"))
                        .hasAuthority(GosPermisosEnum.BAJA_CLIENTE.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PUT,
                                BEURI.API + BEURI.CC.CONTROLLER_CC_CLIENTE + "/rehabilitarClienteEnBaja"))
                        .hasAuthority(GosPermisosEnum.REHABILITAR_CLIENTE.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.CC.CONTROLLER_CC_CLIENTE + "/buscarNombreUnico"))
                        .hasAuthority(GosPermisosEnum.CONSULTA_CLIENTE.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST,
                                BEURI.API + BEURI.CC.CONTROLLER_CC_CLIENTE + "/buscarTelefono1Unico"))
                        .hasAuthority(GosPermisosEnum.CONSULTA_CLIENTE.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST,
                                BEURI.API + BEURI.CC.CONTROLLER_CC_CLIENTE + "/buscarTelefono2Unico"))
                        .hasAuthority(GosPermisosEnum.CONSULTA_CLIENTE.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.CC.CONTROLLER_CC_CLIENTE + "/buscarDNIUnico"))
                        .hasAuthority(GosPermisosEnum.CONSULTA_CLIENTE.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.CC.CONTROLLER_CC_CLIENTE + "/buscarCCCUnico"))
                        .hasAuthority(GosPermisosEnum.CONSULTA_CLIENTE.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.CC.CONTROLLER_CC_CLIENTE + "/buscarMAILUnico"))
                        .hasAuthority(GosPermisosEnum.CONSULTA_CLIENTE.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PUT,
                                BEURI.API + BEURI.CC.CONTROLLER_CC_CLIENTE + "/eliminarReferenciasSEPA/*"))
                        .hasAuthority(GosPermisosEnum.BORRAR_REFERENCIAS_SEPA.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.PUT, BEURI.API + BEURI.CC.CONTROLLER_CC_CLIENTE + "/deshacerJerarquia/*"))
                        .hasAuthority(GosPermisosEnum.EDITAR_CLIENTE.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST,
                                BEURI.API + BEURI.CC.CONTROLLER_CC_CLIENTE + "/existeClientePotencial"))
                        .hasAuthority(GosPermisosEnum.CONSULTA_CLIENTE.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST,
                                BEURI.API + BEURI.CC.CONTROLLER_CC_CLIENTE + "/existeDireccionClientePotencial"))
                        .hasAuthority(GosPermisosEnum.CONSULTA_CLIENTE.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST,
                                BEURI.API + BEURI.CC.CONTROLLER_CC_CLIENTE + "/altaClientePotencial"))
                        .hasAuthority(GosPermisosEnum.CLIENTE_POTENCIAL_CALL_CENTER.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.CC.CONTROLLER_CC_CLIENTE + "/search-basic"))
                        .hasAuthority(GosPermisosEnum.CONSULTA_CLIENTE.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.PUT, BEURI.API + BEURI.CC.CONTROLLER_CC_CLIENTE + "/reset-password/*"))
                        .hasAuthority(GosPermisosEnum.RESET_PASS_CLIENTE.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.CC.CONTROLLER_CC_CLIENTE + "/check-credentials"))
                        .hasAuthority(GosPermisosEnum.ACCESO.name())

                )

                // ControllerCCClienteAtributo
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.GET, BEURI.API + BEURI.CC.CONTROLLER_CC_CLIENTEATRIBUTO + "/**"))
                        .hasAuthority(GosPermisosEnum.CONSULTA_CLIENTE.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.CC.CONTROLLER_CC_CLIENTEATRIBUTO + "/"))
                        .hasAuthority(GosPermisosEnum.EDITAR_CLIENTE.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PUT, BEURI.API + BEURI.CC.CONTROLLER_CC_CLIENTEATRIBUTO + "/"))
                        .hasAuthority(GosPermisosEnum.EDITAR_CLIENTE.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.DELETE, BEURI.API + BEURI.CC.CONTROLLER_CC_CLIENTEATRIBUTO + "/**"))
                        .hasAuthority(GosPermisosEnum.ELIMINAR_ATR_CLI_AB.name())

                        // PATCH no implementado

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.CC.CONTROLLER_CC_CLIENTEATRIBUTO + "/search"))
                        .hasAuthority(GosPermisosEnum.CONSULTA_CLIENTE.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.CC.CONTROLLER_CC_CLIENTEATRIBUTO + "/persistir"))
                        .hasAuthority(GosPermisosEnum.EDITAR_CLIENTE.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST,
                                BEURI.API + BEURI.CC.CONTROLLER_CC_CLIENTEATRIBUTO + "/findMaxValue"))
                        .hasAuthority(GosPermisosEnum.CONSULTA_CLIENTE.name())

                )

                // ControllerCCClienteBloqueo
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.GET, BEURI.API + BEURI.CC.CONTROLLER_CC_CLIENTEBLOQUEO + "/**"))
                        .hasAuthority(GosPermisosEnum.CONSULTA_CLIENTE.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.CC.CONTROLLER_CC_CLIENTEBLOQUEO + "/"))
                        .hasAuthority(GosPermisosEnum.BLOQUEAR_CLIENTE.name())

                        // PUT no implementado

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.DELETE, BEURI.API + BEURI.CC.CONTROLLER_CC_CLIENTEBLOQUEO + "/*"))
                        .hasAuthority(GosPermisosEnum.DESBLOQUEAR_CLIENTE.name())

                // PATCH no implementado

                // search no implementado

                )

                // ControllerCCAtributos
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.GET, BEURI.API + BEURI.CC.CONTROLLER_CC_ATRIBUTOS + "/**"))
                        .hasAuthority(GosPermisosEnum.ACCESO.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.CC.CONTROLLER_CC_ATRIBUTOS + "/"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PUT, BEURI.API + BEURI.CC.CONTROLLER_CC_ATRIBUTOS + "/"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.DELETE, BEURI.API + BEURI.CC.CONTROLLER_CC_ATRIBUTOS + "/*"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PATCH, BEURI.API + BEURI.CC.CONTROLLER_CC_ATRIBUTOS + "/*"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.CC.CONTROLLER_CC_ATRIBUTOS + "/search"))
                        .hasAuthority(GosPermisosEnum.ACCESO.name())

                )

                // ControllerCCCATCliente
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.GET, BEURI.API + BEURI.CC.CONTROLLER_CC_CATCLIENTE + "/**"))
                        .hasAuthority(GosPermisosEnum.ACCESO.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.CC.CONTROLLER_CC_CATCLIENTE + "/"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PUT, BEURI.API + BEURI.CC.CONTROLLER_CC_CATCLIENTE + "/"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.DELETE, BEURI.API + BEURI.CC.CONTROLLER_CC_CATCLIENTE + "/*"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PATCH, BEURI.API + BEURI.CC.CONTROLLER_CC_CATCLIENTE + "/*"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.CC.CONTROLLER_CC_CATCLIENTE + "/search"))
                        .hasAuthority(GosPermisosEnum.ACCESO.name())

                )

                // ControllerCCGRPImpresion
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.GET, BEURI.API + BEURI.CC.CONTROLLER_CC_GRPIMPRESION + "/**"))
                        .hasAuthority(GosPermisosEnum.ACCESO.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.CC.CONTROLLER_CC_GRPIMPRESION + "/"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PUT, BEURI.API + BEURI.CC.CONTROLLER_CC_GRPIMPRESION + "/"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.DELETE, BEURI.API + BEURI.CC.CONTROLLER_CC_GRPIMPRESION + "/*"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PATCH, BEURI.API + BEURI.CC.CONTROLLER_CC_GRPIMPRESION + "/*"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.CC.CONTROLLER_CC_GRPIMPRESION + "/search"))
                        .hasAuthority(GosPermisosEnum.ACCESO.name())

                )

                // ControllerCCClienteFacturas
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.GET, BEURI.API + BEURI.CC.CONTROLLER_CC_CLIENTEFACTURAS + "/**"))
                        .hasAuthority(GosPermisosEnum.CONSULTA_CLIENTE.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.CC.CONTROLLER_CC_CLIENTEFACTURAS + "/"))
                        .hasAuthority(GosPermisosEnum.CONFIGURACION_FACTURAS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PUT, BEURI.API + BEURI.CC.CONTROLLER_CC_CLIENTEFACTURAS + "/"))
                        .hasAuthority(GosPermisosEnum.CONFIGURACION_FACTURAS.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.DELETE, BEURI.API + BEURI.CC.CONTROLLER_CC_CLIENTEFACTURAS + "/*/*"))
                        .hasAuthority(GosPermisosEnum.CONFIGURACION_FACTURAS.name())

                        // PATCH no implementado

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.CC.CONTROLLER_CC_CLIENTEFACTURAS + "/search"))
                        .hasAuthority(GosPermisosEnum.CONSULTA_CLIENTE.name())

                )

                // ControllerCCDireccionCliente
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        // GET no implementado

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.CC.CONTROLLER_CC_DIRECCIONCLIENTE + "/"))
                        .hasAuthority(GosPermisosEnum.EDITAR_CLIENTE.name())

                        // PUT no implementado

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.DELETE, BEURI.API + BEURI.CC.CONTROLLER_CC_DIRECCIONCLIENTE + "/*/*"))
                        .hasAuthority(GosPermisosEnum.EDITAR_CLIENTE.name())

                        // PATCH no implementado

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.CC.CONTROLLER_CC_DIRECCIONCLIENTE + "/search"))
                        .hasAuthority(GosPermisosEnum.CONSULTA_CLIENTE.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST,
                                BEURI.API + BEURI.CC.CONTROLLER_CC_DIRECCIONCLIENTE + "/existeDireccion"))
                        .hasAuthority(GosPermisosEnum.CONSULTA_CLIENTE.name())

                )

                // ControllerCCGestionDocumental
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.GET, BEURI.API + BEURI.CC.CONTROLLER_CC_GESTIONDOCUMENTAL + "/**"))
                        .hasAuthority(GosPermisosEnum.CONSULTA_GESTOR_DOCUMENTAL.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.CC.CONTROLLER_CC_GESTIONDOCUMENTAL + "/"))
                        .hasAuthority(GosPermisosEnum.ALTA_GESTOR_DOCUMENTAL.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PUT, BEURI.API + BEURI.CC.CONTROLLER_CC_GESTIONDOCUMENTAL + "/"))
                        .hasAuthority(GosPermisosEnum.ALTA_GESTOR_DOCUMENTAL.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.DELETE, BEURI.API + BEURI.CC.CONTROLLER_CC_GESTIONDOCUMENTAL + "/*"))
                        .hasAuthority(GosPermisosEnum.ELIMINAR_GESTOR_DOCUMENTAL.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.PATCH, BEURI.API + BEURI.CC.CONTROLLER_CC_GESTIONDOCUMENTAL + "/*"))
                        .hasAuthority(GosPermisosEnum.ALTA_GESTOR_DOCUMENTAL.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.CC.CONTROLLER_CC_GESTIONDOCUMENTAL + "/search"))
                        .hasAuthority(GosPermisosEnum.CONSULTA_GESTOR_DOCUMENTAL.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST,
                                BEURI.API + BEURI.CC.CONTROLLER_CC_GESTIONDOCUMENTAL + "/cambioCliente/*/*"))
                        .hasAuthority(GosPermisosEnum.CAMBIO_CLIENTE_GESTOR_DOCUMENTAL.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PUT,
                                BEURI.API + BEURI.CC.CONTROLLER_CC_GESTIONDOCUMENTAL + "/modificarEstado/*/*"))
                        .hasAuthority(GosPermisosEnum.ALTA_GESTOR_DOCUMENTAL.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.CC.CONTROLLER_CC_GESTIONDOCUMENTAL + "/sendfile"))
                        .hasAuthority(GosPermisosEnum.ENVIO_CORREO_GESTOR_DOCUMENTAL.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST,
                                BEURI.API + BEURI.CC.CONTROLLER_CC_GESTIONDOCUMENTAL + "/migraGDrive/**"))
                        .hasAuthority(GosPermisosEnum.MIGRA_GESTOR_DOCUMENTAL.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST,
                                BEURI.API + BEURI.CC.CONTROLLER_CC_GESTIONDOCUMENTAL + "/migraGDrive"))
                        .hasAuthority(GosPermisosEnum.MIGRA_GESTOR_DOCUMENTAL.name())

                )

                // ControllerCCTipoIdentificador
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(BEURI.API + BEURI.CC.CONTROLLER_CC_TIPOIDENTIFICADOR + "/**"))
                        .hasAuthority(GosPermisosEnum.CONSULTA_CLIENTE.name())

                )

                // ControllerCCAbonado
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.GET, BEURI.API + BEURI.CC.CONTROLLER_CC_ABONADO + "/**"))
                        .hasAuthority(GosPermisosEnum.CONSULTA_ABONADO.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.CC.CONTROLLER_CC_ABONADO + "/"))
                        .hasAnyAuthority(GosPermisosEnum.ALTA_ABONADO.name(), GosPermisosEnum.ALTA_ABONADO_SIN_INSTALAR.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PUT, BEURI.API + BEURI.CC.CONTROLLER_CC_ABONADO + "/"))
                        .hasAnyAuthority(GosPermisosEnum.EDITAR_ABONADO.name(), GosPermisosEnum.EDITAR_ABONADO_SIN_INSTALAR.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.DELETE, BEURI.API + BEURI.CC.CONTROLLER_CC_ABONADO + "/*"))
                        .hasAuthority(GosPermisosEnum.ELIMINAR_ABONADO.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PATCH, BEURI.API + BEURI.CC.CONTROLLER_CC_ABONADO + "/*"))
                        .hasAuthority(GosPermisosEnum.EDITAR_ABONADO.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.CC.CONTROLLER_CC_ABONADO + "/search"))
                        .hasAuthority(GosPermisosEnum.CONSULTA_ABONADO.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.CC.CONTROLLER_CC_ABONADO + "/desinstalar"))
                        .hasAuthority(GosPermisosEnum.DESINSTALAR_ABONADO.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.CC.CONTROLLER_CC_ABONADO + "/instalar"))
                        .hasAuthority(GosPermisosEnum.EDITAR_ABONADO.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.CC.CONTROLLER_CC_ABONADO + "/bajaAbonado"))
                        .hasAuthority(GosPermisosEnum.BAJA_ABONADO.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST,
                                BEURI.API + BEURI.CC.CONTROLLER_CC_ABONADO + "/modificarArticulosAbonados"))
                        .hasAuthority(GosPermisosEnum.EDITAR_ABONADO.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST,
                                BEURI.API + BEURI.CC.CONTROLLER_CC_ABONADO + "/actualizarAboandoIPTV"))
                        .hasAuthority(GosPermisosEnum.EDITAR_ABONADO.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST,
                                BEURI.API + BEURI.CC.CONTROLLER_CC_ABONADO + "/asignarArticulosAbonado"))
                        .hasAuthority(GosPermisosEnum.EDITAR_ABONADO.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.CC.CONTROLLER_CC_ABONADO + "/anularBajaAbonado"))
                        .hasAuthority(GosPermisosEnum.BAJA_ABONADO.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.CC.CONTROLLER_CC_ABONADO + "/rehabilitarAbonado"))
                        .hasAuthority(GosPermisosEnum.BAJA_ABONADO.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST,
                                BEURI.API + BEURI.CC.CONTROLLER_CC_ABONADO + "/cambiarAbonadoCliente"))
                        .hasAuthority(GosPermisosEnum.CAMBIAR_ABONADO_CLIENTE.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST,
                                BEURI.API + BEURI.CC.CONTROLLER_CC_ABONADO + "/cambiarAbonadoClienteMultiple"))
                        .hasAuthority(GosPermisosEnum.CAMBIAR_ABONADO_CLIENTE.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST,
                                BEURI.API + BEURI.CC.CONTROLLER_CC_ABONADO + "/costeTotalPaqueteContratado"))
                        .hasAuthority(GosPermisosEnum.CONSULTA_ABONADO.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST,
                                BEURI.API + BEURI.CC.CONTROLLER_CC_ABONADO + "/costeTotalPaqueteContratado/*"))
                        .hasAuthority(GosPermisosEnum.CONSULTA_ABONADO.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.CC.CONTROLLER_CC_ABONADO + "/avanced-search"))
                        .hasAuthority(GosPermisosEnum.CONSULTA_ABONADO.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.CC.CONTROLLER_CC_ABONADO + "/avanced-search/*"))
                        .hasAuthority(GosPermisosEnum.CONSULTA_ABONADO.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.CC.CONTROLLER_CC_ABONADO + "/find-basic"))
                        .hasAuthority(GosPermisosEnum.CONSULTA_ABONADO.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.CC.CONTROLLER_CC_ABONADO + "/lock-status"))
                        .hasAuthority(GosPermisosEnum.EDITAR_ABONADO.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.CC.CONTROLLER_CC_ABONADO + "/unLock-status"))
                        .hasAuthority(GosPermisosEnum.EDITAR_ABONADO.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST,
                                BEURI.API + BEURI.CC.CONTROLLER_CC_ABONADO + "/abonados-con-paquetes-relacinados"))
                        .hasAuthority(GosPermisosEnum.CONSULTA_ABONADO.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST,
                                BEURI.API + BEURI.CC.CONTROLLER_CC_ABONADO + "/search-servicios-clientes"))
                        .hasAuthority(GosPermisosEnum.CONSULTA_ABONADO.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.CC.CONTROLLER_CC_ABONADO + "/search-by-ids-omv"))
                        .hasAuthority(GosPermisosEnum.CONSULTA_ABONADO.name())

                )

                // ControllerCCAbonadoServicio
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.GET, BEURI.API + BEURI.CC.CONTROLLER_CC_ABONADOSERVICIO + "/**"))
                        .hasAuthority(GosPermisosEnum.CONSULTA_ABONADO.name())

                        // POST no implementado

                        // PUT no implementado

                        // DELETE no implementado

                        // PATCH no implemento

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.CC.CONTROLLER_CC_ABONADOSERVICIO + "/search"))
                        .hasAuthority(GosPermisosEnum.CONSULTA_ABONADO.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.CC.CONTROLLER_CC_ABONADOSERVICIO + "/suspension"))
                        .hasAuthority(GosPermisosEnum.ALTA_SUSPENSION.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST,
                                BEURI.API + BEURI.CC.CONTROLLER_CC_ABONADOSERVICIO + "/suspension/all"))
                        .hasAuthority(GosPermisosEnum.CONSULTA_SUSPENSION.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.PUT, BEURI.API + BEURI.CC.CONTROLLER_CC_ABONADOSERVICIO + "/suspension"))
                        .hasAuthority(GosPermisosEnum.EDITAR_SUSPENSION.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST,
                                BEURI.API + BEURI.CC.CONTROLLER_CC_ABONADOSERVICIO + "/suspension/search"))
                        .hasAuthority(GosPermisosEnum.CONSULTA_SUSPENSION.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.DELETE,
                                BEURI.API + BEURI.CC.CONTROLLER_CC_ABONADOSERVICIO + "/suspension/*/*"))
                        .hasAuthority(GosPermisosEnum.ELIMINAR_SUSPENSION.name())

                )

                // ControllerCCAbonadoArticulo
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.GET, BEURI.API + BEURI.CC.CONTROLLER_CC_ABONADOARTICULO + "/**"))
                        .hasAuthority(GosPermisosEnum.CONSULTA_ABONADO.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.CC.CONTROLLER_CC_ABONADOARTICULO + "/"))
                        .hasAuthority(GosPermisosEnum.EDITAR_ABONADO.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PUT, BEURI.API + BEURI.CC.CONTROLLER_CC_ABONADOARTICULO + "/"))
                        .hasAuthority(GosPermisosEnum.EDITAR_ABONADO.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.DELETE, BEURI.API + BEURI.CC.CONTROLLER_CC_ABONADOARTICULO + "/*/*/*"))
                        .hasAuthority(GosPermisosEnum.EDITAR_ABONADO.name())

                        // PATCH no implementado

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.CC.CONTROLLER_CC_ABONADOARTICULO + "/search"))
                        .hasAuthority(GosPermisosEnum.CONSULTA_ABONADO.name())

                        /*
                         * 2025-07-10 - La APP de técnicos requiere la barra final, mientras se modifica la APP permitimos el acceso.
                         */
                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.CC.CONTROLLER_CC_ABONADOARTICULO + "/search/"))
                        .hasAuthority(GosPermisosEnum.CONSULTA_ABONADO.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST,
                                BEURI.API + BEURI.CC.CONTROLLER_CC_ABONADOARTICULO + "/obtenerArticulosInstalados"))
                        .hasAuthority(GosPermisosEnum.CONSULTA_ABONADO.name())

                )

                // ControllerCCAbonadoAtributo
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.GET, BEURI.API + BEURI.CC.CONTROLLER_CC_ABONADOATRIBUTO + "/**"))
                        .hasAuthority(GosPermisosEnum.CONSULTA_ABONADO.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.CC.CONTROLLER_CC_ABONADOATRIBUTO + "/"))
                        .hasAuthority(GosPermisosEnum.EDITAR_ABONADO.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PUT, BEURI.API + BEURI.CC.CONTROLLER_CC_ABONADOATRIBUTO + "/"))
                        .hasAuthority(GosPermisosEnum.EDITAR_ABONADO.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.DELETE, BEURI.API + BEURI.CC.CONTROLLER_CC_ABONADOATRIBUTO + "/*/*"))
                        .hasAuthority(GosPermisosEnum.EDITAR_ABONADO.name())

                        // PATCH no implementado

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.CC.CONTROLLER_CC_ABONADOATRIBUTO + "/search"))
                        .hasAuthority(GosPermisosEnum.CONSULTA_ABONADO.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.CC.CONTROLLER_CC_ABONADOATRIBUTO + "/persistir"))
                        .hasAuthority(GosPermisosEnum.EDITAR_ABONADO.name())

                )

                // ControllerCCAbonadoConsumoMinimo
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.GET, BEURI.API + BEURI.CC.CONTROLLER_CC_ABONADOCONSUMOMINIMO + "/**"))
                        .hasAuthority(GosPermisosEnum.CONSULTA_ABONADO.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.CC.CONTROLLER_CC_ABONADOCONSUMOMINIMO + "/"))
                        .hasAuthority(GosPermisosEnum.EDITAR_ABONADO.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.PUT, BEURI.API + BEURI.CC.CONTROLLER_CC_ABONADOCONSUMOMINIMO + "/"))
                        .hasAuthority(GosPermisosEnum.EDITAR_ABONADO.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.DELETE,
                                BEURI.API + BEURI.CC.CONTROLLER_CC_ABONADOCONSUMOMINIMO + "/*/*/*"))
                        .hasAuthority(GosPermisosEnum.EDITAR_ABONADO.name())

                        // PATCH no implementado

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST,
                                BEURI.API + BEURI.CC.CONTROLLER_CC_ABONADOCONSUMOMINIMO + "/search"))
                        .hasAuthority(GosPermisosEnum.CONSULTA_ABONADO.name())

                )

                // ControllerCCAbonadoObs
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        // GET no implementado

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.CC.CONTROLLER_CC_ABONADOOBS + "/"))
                        .hasAuthority(GosPermisosEnum.EDITAR_ABONADO.name())

                        // PUT no implementado

                        // DELETE no implementado

                        // PATCH no implementado

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.CC.CONTROLLER_CC_ABONADOOBS + "/search"))
                        .hasAuthority(GosPermisosEnum.CONSULTA_ABONADO.name())

                )

                // ControllerCCAbonadosDescTarif
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        // GET no implementado

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.CC.CONTROLLER_CC_ABONADOSDESCTARIF + "/"))
                        .hasAuthority(GosPermisosEnum.EDITAR_ABONADO.name())

                        // PUT no implementado

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.DELETE, BEURI.API + BEURI.CC.CONTROLLER_CC_ABONADOSDESCTARIF + "/*/*/*"))
                        .hasAuthority(GosPermisosEnum.EDITAR_ABONADO.name())

                        // PATCH no implementado

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.CC.CONTROLLER_CC_ABONADOSDESCTARIF + "/search"))
                        .hasAuthority(GosPermisosEnum.CONSULTA_ABONADO.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST,
                                BEURI.API + BEURI.CC.CONTROLLER_CC_ABONADOSDESCTARIF + "/descuentosPorFechas"))
                        .hasAuthority(GosPermisosEnum.CONSULTA_ABONADO.name())

                )

                // ControllerCCIVAlmacen
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.GET, BEURI.API + BEURI.CC.CONTROLLER_CC_IVALMACEN + "/**"))
                        .hasAuthority(GosPermisosEnum.CONSULTA_ALMACEN.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.CC.CONTROLLER_CC_IVALMACEN + "/"))
                        .hasAuthority(GosPermisosEnum.ALTA_ALMACEN.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PUT, BEURI.API + BEURI.CC.CONTROLLER_CC_IVALMACEN + "/"))
                        .hasAuthority(GosPermisosEnum.EDITAR_ALMACEN.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.DELETE, BEURI.API + BEURI.CC.CONTROLLER_CC_IVALMACEN + "/*"))
                        .hasAuthority(GosPermisosEnum.ELIMINAR_ALMACEN.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PATCH, BEURI.API + BEURI.CC.CONTROLLER_CC_IVALMACEN + "/*"))
                        .hasAuthority(GosPermisosEnum.EDITAR_ALMACEN.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.CC.CONTROLLER_CC_IVALMACEN + "/search"))
                        .hasAuthority(GosPermisosEnum.CONSULTA_ALMACEN.name())

                )

                // ControllerCCIVArticulo
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.GET, BEURI.API + BEURI.CC.CONTROLLER_CC_IVARTICULO + "/**"))
                        .hasAuthority(GosPermisosEnum.CONSULTA_ARTICULO.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.CC.CONTROLLER_CC_IVARTICULO + "/"))
                        .hasAuthority(GosPermisosEnum.ALTA_ARTICULO.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PUT, BEURI.API + BEURI.CC.CONTROLLER_CC_IVARTICULO + "/"))
                        .hasAuthority(GosPermisosEnum.EDITAR_ARTICULO.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.DELETE, BEURI.API + BEURI.CC.CONTROLLER_CC_IVARTICULO + "/*"))
                        .hasAuthority(GosPermisosEnum.ELIMINAR_ARTICULO.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PATCH, BEURI.API + BEURI.CC.CONTROLLER_CC_IVARTICULO + "/*"))
                        .hasAuthority(GosPermisosEnum.EDITAR_ARTICULO.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.CC.CONTROLLER_CC_IVARTICULO + "/search"))
                        .hasAuthority(GosPermisosEnum.CONSULTA_ARTICULO.name())

                )

                // ControllerCCIVCATArticulos
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.GET, BEURI.API + BEURI.CC.CONTROLLER_CC_IVCATARTICULOS + "/**"))
                        .hasAuthority(GosPermisosEnum.CONSULTA_ARTICULO.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.CC.CONTROLLER_CC_IVCATARTICULOS + "/"))
                        .hasAuthority(GosPermisosEnum.ALTA_ARTICULO.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PUT, BEURI.API + BEURI.CC.CONTROLLER_CC_IVCATARTICULOS + "/"))
                        .hasAuthority(GosPermisosEnum.EDITAR_ARTICULO.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.DELETE, BEURI.API + BEURI.CC.CONTROLLER_CC_IVCATARTICULOS + "/*"))
                        .hasAuthority(GosPermisosEnum.ELIMINAR_ARTICULO.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PATCH, BEURI.API + BEURI.CC.CONTROLLER_CC_IVCATARTICULOS + "/*"))
                        .hasAuthority(GosPermisosEnum.EDITAR_ARTICULO.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.CC.CONTROLLER_CC_IVCATARTICULOS + "/search"))
                        .hasAuthority(GosPermisosEnum.CONSULTA_ARTICULO.name())

                )

                // ControllerCCIVCTO
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.GET, BEURI.API + BEURI.CC.CONTROLLER_CC_IVCTO + "/**"))
                        .hasAuthority(GosPermisosEnum.ACCESO.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.CC.CONTROLLER_CC_IVCTO + "/"))
                        .hasAuthority(GosPermisosEnum.MANAGER_CTO.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PUT, BEURI.API + BEURI.CC.CONTROLLER_CC_IVCTO + "/"))
                        .hasAuthority(GosPermisosEnum.MANAGER_CTO.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.DELETE, BEURI.API + BEURI.CC.CONTROLLER_CC_IVCTO + "/*"))
                        .hasAuthority(GosPermisosEnum.MANAGER_CTO.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PATCH, BEURI.API + BEURI.CC.CONTROLLER_CC_IVCTO + "/*"))
                        .hasAuthority(GosPermisosEnum.MANAGER_CTO.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.CC.CONTROLLER_CC_IVCTO + "/search"))
                        .hasAuthority(GosPermisosEnum.ACCESO.name())

                )

                // ControllerCCIVCTOModelo
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.GET, BEURI.API + BEURI.CC.CONTROLLER_CC_IVCTOMODELO + "/**"))
                        .hasAuthority(GosPermisosEnum.ACCESO.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.CC.CONTROLLER_CC_IVCTOMODELO + "/"))
                        .hasAuthority(GosPermisosEnum.MANAGER_CTO.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PUT, BEURI.API + BEURI.CC.CONTROLLER_CC_IVCTOMODELO + "/"))
                        .hasAuthority(GosPermisosEnum.MANAGER_CTO.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.DELETE, BEURI.API + BEURI.CC.CONTROLLER_CC_IVCTOMODELO + "/*"))
                        .hasAuthority(GosPermisosEnum.MANAGER_CTO.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PATCH, BEURI.API + BEURI.CC.CONTROLLER_CC_IVCTOMODELO + "/*"))
                        .hasAuthority(GosPermisosEnum.MANAGER_CTO.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.CC.CONTROLLER_CC_IVCTOMODELO + "/search"))
                        .hasAuthority(GosPermisosEnum.ACCESO.name())

                )

                // ControllerCCIVCTOTipoInstalacion
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.GET, BEURI.API + BEURI.CC.CONTROLLER_CC_IVCTOTIPOINSTALACION + "/**"))
                        .hasAuthority(GosPermisosEnum.ACCESO.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.CC.CONTROLLER_CC_IVCTOTIPOINSTALACION + "/"))
                        .hasAuthority(GosPermisosEnum.MANAGER_CTO.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.PUT, BEURI.API + BEURI.CC.CONTROLLER_CC_IVCTOTIPOINSTALACION + "/"))
                        .hasAuthority(GosPermisosEnum.MANAGER_CTO.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.DELETE, BEURI.API + BEURI.CC.CONTROLLER_CC_IVCTOTIPOINSTALACION + "/*"))
                        .hasAuthority(GosPermisosEnum.MANAGER_CTO.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.PATCH, BEURI.API + BEURI.CC.CONTROLLER_CC_IVCTOTIPOINSTALACION + "/*"))
                        .hasAuthority(GosPermisosEnum.MANAGER_CTO.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST,
                                BEURI.API + BEURI.CC.CONTROLLER_CC_IVCTOTIPOINSTALACION + "/search"))
                        .hasAuthority(GosPermisosEnum.ACCESO.name())

                )

                // ControllerCCIVCTOAbonado
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.GET, BEURI.API + BEURI.CC.CONTROLLER_CC_IVCTOABONADO + "/**"))
                        .hasAuthority(GosPermisosEnum.CONSULTA_ABONADO.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.CC.CONTROLLER_CC_IVCTOABONADO + "/"))
                        .hasAuthority(GosPermisosEnum.EDITAR_ABONADO.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PUT, BEURI.API + BEURI.CC.CONTROLLER_CC_IVCTOABONADO + "/"))
                        .hasAuthority(GosPermisosEnum.EDITAR_ABONADO.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.DELETE, BEURI.API + BEURI.CC.CONTROLLER_CC_IVCTOABONADO + "/*/*"))
                        .hasAuthority(GosPermisosEnum.EDITAR_ABONADO.name())

                        // PATCH no implementado

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.CC.CONTROLLER_CC_IVCTOABONADO + "/search"))
                        .hasAuthority(GosPermisosEnum.CONSULTA_ABONADO.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.CC.CONTROLLER_CC_IVCTOABONADO + "/saveAll"))
                        .hasAuthority(GosPermisosEnum.EDITAR_ABONADO.name())

                )

                // ControllerCCIVProveedor
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.GET, BEURI.API + BEURI.CC.CONTROLLER_CC_IVPROVEEDOR + "/**"))
                        .hasAuthority(GosPermisosEnum.BUSCAR_PROVEEDOR.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.CC.CONTROLLER_CC_IVPROVEEDOR + "/"))
                        .hasAuthority(GosPermisosEnum.ALTA_PROVEEDOR.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PUT, BEURI.API + BEURI.CC.CONTROLLER_CC_IVPROVEEDOR + "/"))
                        .hasAuthority(GosPermisosEnum.EDITAR_PROVEEDOR.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.DELETE, BEURI.API + BEURI.CC.CONTROLLER_CC_IVPROVEEDOR + "/*"))
                        .hasAuthority(GosPermisosEnum.ELIMINAR_PROVEEDOR.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PATCH, BEURI.API + BEURI.CC.CONTROLLER_CC_IVPROVEEDOR + "/*"))
                        .hasAuthority(GosPermisosEnum.EDITAR_PROVEEDOR.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.CC.CONTROLLER_CC_IVPROVEEDOR + "/search"))
                        .hasAuthority(GosPermisosEnum.BUSCAR_PROVEEDOR.name())

                )

                // ControllerCCIVOrdenes
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.GET, BEURI.API + BEURI.CC.CONTROLLER_CC_IVORDENES + "/**"))
                        .hasAuthority(GosPermisosEnum.BUSCAR_ORDEN.name())

                        // POST no implementado

                        // PUT no implementado

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.DELETE, BEURI.API + BEURI.CC.CONTROLLER_CC_IVORDENES + "/*"))
                        .hasAuthority(GosPermisosEnum.EDITAR_ORDEN.name())

                        // PATCH no implementado

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.CC.CONTROLLER_CC_IVORDENES + "/search"))
                        .hasAuthority(GosPermisosEnum.BUSCAR_ORDEN.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST,
                                BEURI.API + BEURI.CC.CONTROLLER_CC_IVORDENES + "/createAlmacenAlmacen"))
                        .hasAuthority(GosPermisosEnum.ALTA_ORDEN_ALMACEN.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST,
                                BEURI.API + BEURI.CC.CONTROLLER_CC_IVORDENES + "/createProveedorAlmacen"))
                        .hasAuthority(GosPermisosEnum.ALTA_ORDEN_PROVEEDOR.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PUT,
                                BEURI.API + BEURI.CC.CONTROLLER_CC_IVORDENES + "/updateProveedorAlmacen"))
                        .hasAuthority(GosPermisosEnum.EDITAR_ORDEN.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PATCH,
                                BEURI.API + BEURI.CC.CONTROLLER_CC_IVORDENES + "/updateProveedorAlmace/*"))
                        .hasAuthority(GosPermisosEnum.EDITAR_ORDEN.name())

                )

                // ControllerCCIVOrdenesLista
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.GET, BEURI.API + BEURI.CC.CONTROLLER_CC_IVORDENESLISTA + "/**"))
                        .hasAuthority(GosPermisosEnum.BUSCAR_ORDEN.name())

                        // POST no implementado

                        // PUT no implementado

                        // DELETE no implementado

                        // PATCH no implementado

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.CC.CONTROLLER_CC_IVORDENESLISTA + "/search"))
                        .hasAuthority(GosPermisosEnum.BUSCAR_ORDEN.name())

                )

                // ControllerCCIVStock
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.GET, BEURI.API + BEURI.CC.CONTROLLER_CC_IVSTOCK + "/**"))
                        .hasAuthority(GosPermisosEnum.ACCESO.name())

                        // POST no implementado

                        // PUT no implementado

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.DELETE, BEURI.API + BEURI.CC.CONTROLLER_CC_IVSTOCK + "/*/*"))
                        .hasAuthority(GosPermisosEnum.GESTION_STOCK.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.CC.CONTROLLER_CC_IVSTOCK + "/search"))
                        .hasAuthority(GosPermisosEnum.BUSCAR_ORDEN.name())

                )

                // ControllerCCIVStocksAtributos
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.GET, BEURI.API + BEURI.CC.CONTROLLER_CC_IVSTOCKSATRIBUTOS + "/**"))
                        .hasAuthority(GosPermisosEnum.ACCESO.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.CC.CONTROLLER_CC_IVSTOCKSATRIBUTOS + "/"))
                        .hasAuthority(GosPermisosEnum.GESTION_STOCK.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PUT, BEURI.API + BEURI.CC.CONTROLLER_CC_IVSTOCKSATRIBUTOS + "/"))
                        .hasAuthority(GosPermisosEnum.GESTION_STOCK.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.DELETE, BEURI.API + BEURI.CC.CONTROLLER_CC_IVSTOCKSATRIBUTOS + "/*/*/*"))
                        .hasAuthority(GosPermisosEnum.GESTION_STOCK.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.PATCH, BEURI.API + BEURI.CC.CONTROLLER_CC_IVSTOCKSATRIBUTOS + "/**"))
                        .hasAuthority(GosPermisosEnum.GESTION_STOCK.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.CC.CONTROLLER_CC_IVSTOCKSATRIBUTOS + "/search"))
                        .hasAuthority(GosPermisosEnum.ACCESO.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.PUT, BEURI.API + BEURI.CC.CONTROLLER_CC_IVSTOCKSATRIBUTOS + "/modifyAll"))
                        .hasAuthority(GosPermisosEnum.GESTION_STOCK.name())

                )

                // ControllerCCPenalizacion
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.GET, BEURI.API + BEURI.CC.CONTROLLER_CC_PENALIZACION + "/**"))
                        .hasAuthority(GosPermisosEnum.ACCESO.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.CC.CONTROLLER_CC_PENALIZACION + "/"))
                        .hasAuthority(GosPermisosEnum.MANAGER_PENALIZACIONES.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PUT, BEURI.API + BEURI.CC.CONTROLLER_CC_PENALIZACION + "/"))
                        .hasAuthority(GosPermisosEnum.MANAGER_PENALIZACIONES.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.DELETE, BEURI.API + BEURI.CC.CONTROLLER_CC_PENALIZACION + "/*"))
                        .hasAuthority(GosPermisosEnum.MANAGER_PENALIZACIONES.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.PATCH, BEURI.API + BEURI.CC.CONTROLLER_CC_IVSTOCKSATRIBUTOS + "/*"))
                        .hasAuthority(GosPermisosEnum.MANAGER_PENALIZACIONES.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.CC.CONTROLLER_CC_IVSTOCKSATRIBUTOS + "/search"))
                        .hasAuthority(GosPermisosEnum.ACCESO.name())

                )

                // ControllerCCPenalizacionAbonado
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.GET, BEURI.API + BEURI.CC.CONTROLLER_CC_PENALIZACIONABONADO + "/**"))
                        .hasAuthority(GosPermisosEnum.CONSULTA_ABONADO.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.CC.CONTROLLER_CC_PENALIZACIONABONADO + "/"))
                        .hasAuthority(GosPermisosEnum.EDITAR_ABONADO.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.PUT, BEURI.API + BEURI.CC.CONTROLLER_CC_PENALIZACIONABONADO + "/"))
                        .hasAuthority(GosPermisosEnum.EDITAR_ABONADO.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.DELETE, BEURI.API + BEURI.CC.CONTROLLER_CC_PENALIZACIONABONADO + "/*/*"))
                        .hasAuthority(GosPermisosEnum.EDITAR_ABONADO.name())

                        // PATCH no implementado

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.CC.CONTROLLER_CC_PENALIZACIONABONADO + "/search"))
                        .hasAuthority(GosPermisosEnum.CONSULTA_ABONADO.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST,
                                BEURI.API + BEURI.CC.CONTROLLER_CC_PENALIZACIONABONADO + "/calcular-importe-penalizacion/*"))
                        .hasAuthority(GosPermisosEnum.CONSULTA_ABONADO.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST,
                                BEURI.API + BEURI.CC.CONTROLLER_CC_PENALIZACIONABONADO + "/calcular-importe-penalizacion-sin-impuestos/*"))
                        .hasAuthority(GosPermisosEnum.CONSULTA_ABONADO.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST,
                                BEURI.API + BEURI.CC.CONTROLLER_CC_PENALIZACIONABONADO + "/calcular-fecha-fin-penalizacion"))
                        .hasAuthority(GosPermisosEnum.CONSULTA_ABONADO.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST,
                                BEURI.API + BEURI.CC.CONTROLLER_CC_PENALIZACIONABONADO + "/dias-restante-penalizacion/*"))
                        .hasAuthority(GosPermisosEnum.CONSULTA_ABONADO.name())

                )

                // ControllerCCLog
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.CC.CONTROLLER_CC_LOG + "/"))
                        .hasAuthority(GosPermisosEnum.EDITAR_CLIENTE.name())

                )

                // ControllerCOCajas
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.GET, BEURI.API + BEURI.CO.CONTROLLER_CO_CAJAS + "/**"))
                        .hasAnyAuthority(GosPermisosEnum.CAJA.name(), GosPermisosEnum.GESTION_CAJAS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.CO.CONTROLLER_CO_CAJAS + "/"))
                        .hasAuthority(GosPermisosEnum.GESTION_CAJAS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PUT, BEURI.API + BEURI.CO.CONTROLLER_CO_CAJAS + "/"))
                        .hasAuthority(GosPermisosEnum.GESTION_CAJAS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.DELETE, BEURI.API + BEURI.CO.CONTROLLER_CO_CAJAS + "/*"))
                        .hasAuthority(GosPermisosEnum.GESTION_CAJAS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PATCH, BEURI.API + BEURI.CO.CONTROLLER_CO_CAJAS + "/*"))
                        .hasAuthority(GosPermisosEnum.GESTION_CAJAS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.CO.CONTROLLER_CO_CAJAS + "/search"))
                        .hasAnyAuthority(GosPermisosEnum.CAJA.name(), GosPermisosEnum.GESTION_CAJAS.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.CO.CONTROLLER_CO_CAJAS + "/bloquearCajaActiva"))
                        .hasAuthority(GosPermisosEnum.GESTION_CAJAS.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.CO.CONTROLLER_CO_CAJAS + "/liberarCajaActiva"))
                        .hasAuthority(GosPermisosEnum.GESTION_CAJAS.name())

                )

                // ControllerCOCajaUsuario
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        // GET no implementado

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.CO.CONTROLLER_CO_CAJAUSUARIO + "/"))
                        .hasAuthority(GosPermisosEnum.GESTION_CAJAS.name())

                        // PUT no implementado

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.DELETE, BEURI.API + BEURI.CO.CONTROLLER_CO_CAJAUSUARIO + "/"))
                        .hasAuthority(GosPermisosEnum.GESTION_CAJAS.name())

                        // PATCH no implementado

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.CO.CONTROLLER_CO_CAJAUSUARIO + "/search"))
                        .hasAnyAuthority(GosPermisosEnum.CAJA.name(), GosPermisosEnum.GESTION_CAJAS.name())

                )

                // ControllerCOCabecerasCaja
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.GET, BEURI.API + BEURI.CO.CONTROLLER_CO_CABECERASCAJA + "/**"))
                        .hasAnyAuthority(GosPermisosEnum.CAJA.name(), GosPermisosEnum.GESTION_CAJAS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.CO.CONTROLLER_CO_CABECERASCAJA + "/"))
                        .hasAnyAuthority(GosPermisosEnum.CAJA.name(), GosPermisosEnum.GESTION_CAJAS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PUT, BEURI.API + BEURI.CO.CONTROLLER_CO_CABECERASCAJA + "/"))
                        .hasAnyAuthority(GosPermisosEnum.CAJA.name(), GosPermisosEnum.GESTION_CAJAS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.DELETE, BEURI.API + BEURI.CO.CONTROLLER_CO_CABECERASCAJA + "/*"))
                        .hasAnyAuthority(GosPermisosEnum.GESTION_CAJAS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PATCH, BEURI.API + BEURI.CO.CONTROLLER_CO_CABECERASCAJA + "/*"))
                        .hasAnyAuthority(GosPermisosEnum.CAJA.name(), GosPermisosEnum.GESTION_CAJAS.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.CO.CONTROLLER_CO_CABECERASCAJA + "/search"))
                        .hasAnyAuthority(GosPermisosEnum.CAJA.name(), GosPermisosEnum.GESTION_CAJAS.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.CO.CONTROLLER_CO_CABECERASCAJA + "/cerrarCaja"))
                        .hasAnyAuthority(GosPermisosEnum.CAJA.name(), GosPermisosEnum.GESTION_CAJAS.name())

                )

                // ControllerCOOperacionesCaja
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.GET, BEURI.API + BEURI.CO.CONTROLLER_CO_OPERACIONESCAJA + "/**"))
                        .hasAnyAuthority(GosPermisosEnum.CAJA.name(), GosPermisosEnum.GESTION_CAJAS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.CO.CONTROLLER_CO_OPERACIONESCAJA + "/"))
                        .hasAnyAuthority(GosPermisosEnum.CAJA.name(), GosPermisosEnum.GESTION_CAJAS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PUT, BEURI.API + BEURI.CO.CONTROLLER_CO_OPERACIONESCAJA + "/"))
                        .hasAnyAuthority(GosPermisosEnum.CAJA.name(), GosPermisosEnum.GESTION_CAJAS.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.DELETE, BEURI.API + BEURI.CO.CONTROLLER_CO_OPERACIONESCAJA + "/"))
                        .hasAuthority(GosPermisosEnum.GESTION_CAJAS.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.PATCH, BEURI.API + BEURI.CO.CONTROLLER_CO_OPERACIONESCAJA + "/*"))
                        .hasAnyAuthority(GosPermisosEnum.CAJA.name(), GosPermisosEnum.GESTION_CAJAS.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.CO.CONTROLLER_CO_OPERACIONESCAJA + "/search"))
                        .hasAnyAuthority(GosPermisosEnum.CAJA.name(), GosPermisosEnum.GESTION_CAJAS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST,
                                BEURI.API + BEURI.CO.CONTROLLER_CO_OPERACIONESCAJA + "/calcularTotalEnCaja"))
                        .hasAnyAuthority(GosPermisosEnum.CAJA.name(), GosPermisosEnum.GESTION_CAJAS.name())

                )

                // ControllerCOConceptosCaja
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.GET, BEURI.API + BEURI.CO.CONTROLLER_CO_CONCEPTOSCAJA + "/**"))
                        .hasAnyAuthority(GosPermisosEnum.CAJA.name(), GosPermisosEnum.GESTION_CAJAS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.CO.CONTROLLER_CO_CONCEPTOSCAJA + "/"))
                        .hasAuthority(GosPermisosEnum.GESTION_CAJAS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PUT, BEURI.API + BEURI.CO.CONTROLLER_CO_CONCEPTOSCAJA + "/"))
                        .hasAuthority(GosPermisosEnum.GESTION_CAJAS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.DELETE, BEURI.API + BEURI.CO.CONTROLLER_CO_CONCEPTOSCAJA + "/*"))
                        .hasAuthority(GosPermisosEnum.GESTION_CAJAS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PATCH, BEURI.API + BEURI.CO.CONTROLLER_CO_CONCEPTOSCAJA + "/*"))
                        .hasAnyAuthority(GosPermisosEnum.GESTION_CAJAS.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.CO.CONTROLLER_CO_CONCEPTOSCAJA + "/search"))
                        .hasAnyAuthority(GosPermisosEnum.CAJA.name(), GosPermisosEnum.GESTION_CAJAS.name())

                )

                // ControllerCOArqueos
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        // GET no implementado

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.CO.CONTROLLER_CO_ARQUEOS + "/"))
                        .hasAuthority(GosPermisosEnum.GESTION_CAJAS.name())

                // PUT no implementado

                // DELETE no implementado

                // PATCH no implementado

                // search no implemento

                )

                // ControllerCOCollection
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        // GET no implementado

                        // POST no implementado

                        // PUT no implementado

                        // DELETE no implementado

                        // PATCH no implementado

                        // search no implementado

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.CO.CONTROLLER_CO_COLLECTION + "/desaplicar-pago"))
                        .hasAuthority(GosPermisosEnum.DESAPLICAR_FACTURA.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST,
                                BEURI.API + BEURI.CO.CONTROLLER_CO_COLLECTION + "/refinanciar-deuda"))
                        .hasAuthority(GosPermisosEnum.REFINANCIAR_DEUDA.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.CO.CONTROLLER_CO_COLLECTION + "/pagar-deuda"))
                        .hasAuthority(GosPermisosEnum.PAGO_MANUAL.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST,
                                BEURI.API + BEURI.CO.CONTROLLER_CO_COLLECTION + "/ingreso-a-cuenta"))
                        .hasAuthority(GosPermisosEnum.INGRESO_A_CUENTA.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.CO.CONTROLLER_CO_COLLECTION + "/amortizar"))
                        .hasAuthority(GosPermisosEnum.AMORTIZAR.name())

                )

                // ControllerCOCartera
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.GET, BEURI.API + BEURI.CO.CONTROLLER_CO_CARTERA + "/**"))
                        .hasAnyAuthority(GosPermisosEnum.GESTION_COBROS.name(), GosPermisosEnum.CONSULTA_GESTION_COBROS.name())

                        // POST no implementado

                        // PUT no implementado

                        // DELETE no implemento

                        // PATCH no implemento

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.CO.CONTROLLER_CO_CARTERA + "/search"))
                        .hasAnyAuthority(GosPermisosEnum.GESTION_COBROS.name(), GosPermisosEnum.CONSULTA_GESTION_COBROS.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.PUT, BEURI.API + BEURI.CO.CONTROLLER_CO_CARTERA + "/updateCSBExtra"))
                        .hasAuthority(GosPermisosEnum.GESTION_COBROS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST,
                                BEURI.API + BEURI.CO.CONTROLLER_CO_CARTERA + "/findCSBExtraordinario"))
                        .hasAnyAuthority(GosPermisosEnum.GESTION_COBROS.name(), GosPermisosEnum.CONSULTA_GESTION_COBROS.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.PUT, BEURI.API + BEURI.CO.CONTROLLER_CO_CARTERA + "/cambiarSistemaPago"))
                        .hasAuthority(GosPermisosEnum.GESTION_COBROS.name())

                )

                // ControllerCOIntroCartera
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.GET, BEURI.API + BEURI.CO.CONTROLLER_CO_INTROCARTERA + "/**"))
                        .hasAnyAuthority(GosPermisosEnum.GESTION_COBROS.name(), GosPermisosEnum.CONSULTA_GESTION_COBROS.name())

                        // POST no implementado

                        // PUT no implementado

                        // DELETE no implemento

                        // PATCH no implemento

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.CO.CONTROLLER_CO_INTROCARTERA + "/search"))
                        .hasAnyAuthority(GosPermisosEnum.GESTION_COBROS.name(), GosPermisosEnum.CONSULTA_GESTION_COBROS.name())

                )

                // ControllerCOCancelado
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.GET, BEURI.API + BEURI.CO.CONTROLLER_CO_CANCELADO + "/**"))
                        .hasAnyAuthority(GosPermisosEnum.GESTION_COBROS.name(), GosPermisosEnum.CONSULTA_GESTION_COBROS.name())

                        // POST no implementado

                        // PUT no implementado

                        // DELETE no implemento

                        // PATCH no implemento

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.CO.CONTROLLER_CO_CANCELADO + "/search"))
                        .hasAnyAuthority(GosPermisosEnum.GESTION_COBROS.name(), GosPermisosEnum.CONSULTA_GESTION_COBROS.name())

                )

                // ControllerCOConcepto
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.GET, BEURI.API + BEURI.CO.CONTROLLER_CO_CONCEPTO + "/**"))
                        .hasAnyAuthority(GosPermisosEnum.ACCESO.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.CO.CONTROLLER_CO_CONCEPTO + "/"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PUT, BEURI.API + BEURI.CO.CONTROLLER_CO_CONCEPTO + "/"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.DELETE, BEURI.API + BEURI.CO.CONTROLLER_CO_CONCEPTO + "/*"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PATCH, BEURI.API + BEURI.CO.CONTROLLER_CO_CONCEPTO + "/*"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.CO.CONTROLLER_CO_CANCELADO + "/search"))
                        .hasAnyAuthority(GosPermisosEnum.ACCESO.name())

                )

                // ControllerCOCtasPagos
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.GET, BEURI.API + BEURI.CO.CONTROLLER_CO_CTASPAGOS + "/**"))
                        .hasAnyAuthority(GosPermisosEnum.ACCESO.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.CO.CONTROLLER_CO_CTASPAGOS + "/"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PUT, BEURI.API + BEURI.CO.CONTROLLER_CO_CTASPAGOS + "/"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.DELETE, BEURI.API + BEURI.CO.CONTROLLER_CO_CTASPAGOS + "/*"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PATCH, BEURI.API + BEURI.CO.CONTROLLER_CO_CTASPAGOS + "/*"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.CO.CONTROLLER_CO_CTASPAGOS + "/search"))
                        .hasAnyAuthority(GosPermisosEnum.ACCESO.name())

                )

                // ControllerCOFormaPago
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.GET, BEURI.API + BEURI.CO.CONTROLLER_CO_FORMAPAGO + "/**"))
                        .hasAnyAuthority(GosPermisosEnum.ACCESO.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.CO.CONTROLLER_CO_FORMAPAGO + "/"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PUT, BEURI.API + BEURI.CO.CONTROLLER_CO_FORMAPAGO + "/"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.DELETE, BEURI.API + BEURI.CO.CONTROLLER_CO_FORMAPAGO + "/*"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PATCH, BEURI.API + BEURI.CO.CONTROLLER_CO_FORMAPAGO + "/*"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.CO.CONTROLLER_CO_FORMAPAGO + "/search"))
                        .hasAnyAuthority(GosPermisosEnum.ACCESO.name())

                )

                // ControllerCODevoluciones
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.CO.CONTROLLER_CO_DEVOLUCIONES + "/devolver"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                )

                // ControllerCOMotivosDev
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.GET, BEURI.API + BEURI.CO.CONTROLLER_CO_MOTIVOSDEV + "/**"))
                        .hasAnyAuthority(GosPermisosEnum.ACCESO.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.CO.CONTROLLER_CO_MOTIVOSDEV + "/"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PUT, BEURI.API + BEURI.CO.CONTROLLER_CO_MOTIVOSDEV + "/"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.DELETE, BEURI.API + BEURI.CO.CONTROLLER_CO_MOTIVOSDEV + "/*"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PATCH, BEURI.API + BEURI.CO.CONTROLLER_CO_MOTIVOSDEV + "/*"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.CO.CONTROLLER_CO_MOTIVOSDEV + "/search"))
                        .hasAnyAuthority(GosPermisosEnum.ACCESO.name())

                )

                // ControllerCOReferenciasRemesas
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        // GET no implemento

                        // POST no implementado

                        // PUT no implementado

                        // DELETE no implemento

                        // PATCH no implemento

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.CO.CONTROLLER_CO_RE_FERENCIASREMESAS + "/search"))
                        .hasAnyAuthority(GosPermisosEnum.ACCESO.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST,
                                BEURI.API + BEURI.CO.CONTROLLER_CO_RE_FERENCIASREMESAS + "/establecer-mandato"))
                        .hasAuthority(GosPermisosEnum.ACCESO.name())

                )

                // ControllerCOPasarelaPago
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(BEURI.API + BEURI.CO.CONTROLLER_CO_PASARELA_PAGO + "/**"))
                        .hasAuthority(GosPermisosEnum.PASARELA_PAGO.name())

                )

                // ControllerCOCobros
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        // GET no implementado

                        // POST no implementado

                        // PUT no implementado

                        // DELETE no implemento

                        // PATCH no implemento

                        // search no implemento

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.CO.CONTROLLER_CO_COBROS + "/cargos-en-tarjeta"))
                        .hasAuthority(GosPermisosEnum.CARGOS_EN_TARJETA.name())

                )

                // ControllerMKPaquetes
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.GET, BEURI.API + BEURI.MK.CONTROLLER_MK_PAQUETES + "/**"))
                        .hasAuthority(GosPermisosEnum.CONSULTA_PAQUETE.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.MK.CONTROLLER_MK_PAQUETES + "/"))
                        .hasAuthority(GosPermisosEnum.CREAR_PAQUETE.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PUT, BEURI.API + BEURI.MK.CONTROLLER_MK_PAQUETES + "/"))
                        .hasAuthority(GosPermisosEnum.MODIFICAR_PAQUETE.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.DELETE, BEURI.API + BEURI.MK.CONTROLLER_MK_PAQUETES + "/*"))
                        .hasAuthority(GosPermisosEnum.ELIMINAR_PAQUETE.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PATCH, BEURI.API + BEURI.MK.CONTROLLER_MK_PAQUETES + "/*"))
                        .hasAuthority(GosPermisosEnum.MODIFICAR_PAQUETE.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.MK.CONTROLLER_MK_PAQUETES + "/search"))
                        .hasAnyAuthority(GosPermisosEnum.CONSULTA_PAQUETE.name())

                )

                // ControllerMKPaqueteCatCliente
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.GET, BEURI.API + BEURI.MK.CONTROLLER_MK_PAQUETECATCL_IENTE + "/**"))
                        .hasAuthority(GosPermisosEnum.CONSULTA_PAQUETE.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.MK.CONTROLLER_MK_PAQUETECATCL_IENTE + "/"))
                        .hasAuthority(GosPermisosEnum.MODIFICAR_PAQUETE.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.PUT, BEURI.API + BEURI.MK.CONTROLLER_MK_PAQUETECATCL_IENTE + "/"))
                        .hasAuthority(GosPermisosEnum.MODIFICAR_PAQUETE.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.DELETE, BEURI.API + BEURI.MK.CONTROLLER_MK_PAQUETECATCL_IENTE + "/*/*"))
                        .hasAuthority(GosPermisosEnum.MODIFICAR_PAQUETE.name())

                        // PATCH no implementado

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.MK.CONTROLLER_MK_PAQUETECATCL_IENTE + "/search"))
                        .hasAnyAuthority(GosPermisosEnum.CONSULTA_PAQUETE.name())

                )

                // ControllerMKPaqueteAgrupaciones
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.GET, BEURI.API + BEURI.MK.CONTROLLER_MK_PAQUETES_AGRUPACIONES + "/**"))
                        .hasAuthority(GosPermisosEnum.CONSULTA_PAQUETE.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.MK.CONTROLLER_MK_PAQUETES_AGRUPACIONES + "/"))
                        .hasAuthority(GosPermisosEnum.MODIFICAR_PAQUETE.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.PUT, BEURI.API + BEURI.MK.CONTROLLER_MK_PAQUETES_AGRUPACIONES + "/"))
                        .hasAuthority(GosPermisosEnum.MODIFICAR_PAQUETE.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.DELETE,
                                BEURI.API + BEURI.MK.CONTROLLER_MK_PAQUETES_AGRUPACIONES + "/*/*"))
                        .hasAuthority(GosPermisosEnum.MODIFICAR_PAQUETE.name())

                        // PATCH no implementado

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST,
                                BEURI.API + BEURI.MK.CONTROLLER_MK_PAQUETES_AGRUPACIONES + "/search"))
                        .hasAnyAuthority(GosPermisosEnum.CONSULTA_PAQUETE.name())

                )

                // ControllerMKPaqueteDominio
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.GET, BEURI.API + BEURI.MK.CONTROLLER_MK_PAQUETEDOMINIO + "/**"))
                        .hasAuthority(GosPermisosEnum.CONSULTA_PAQUETE.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.MK.CONTROLLER_MK_PAQUETEDOMINIO + "/"))
                        .hasAuthority(GosPermisosEnum.MODIFICAR_PAQUETE.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PUT, BEURI.API + BEURI.MK.CONTROLLER_MK_PAQUETEDOMINIO + "/"))
                        .hasAuthority(GosPermisosEnum.MODIFICAR_PAQUETE.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.DELETE, BEURI.API + BEURI.MK.CONTROLLER_MK_PAQUETEDOMINIO + "/*/*"))
                        .hasAuthority(GosPermisosEnum.MODIFICAR_PAQUETE.name())

                        // PATCH no implementado

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.MK.CONTROLLER_MK_PAQUETEDOMINIO + "/search"))
                        .hasAnyAuthority(GosPermisosEnum.CONSULTA_PAQUETE.name())

                )

                // ControllerMKPaqueteGRPImpresion
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.GET, BEURI.API + BEURI.MK.CONTROLLER_MK_PAQUETES_GRP_IMPRESION + "/**"))
                        .hasAuthority(GosPermisosEnum.CONSULTA_PAQUETE.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.MK.CONTROLLER_MK_PAQUETES_GRP_IMPRESION + "/"))
                        .hasAuthority(GosPermisosEnum.MODIFICAR_PAQUETE.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.PUT, BEURI.API + BEURI.MK.CONTROLLER_MK_PAQUETES_GRP_IMPRESION + "/"))
                        .hasAuthority(GosPermisosEnum.MODIFICAR_PAQUETE.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.DELETE,
                                BEURI.API + BEURI.MK.CONTROLLER_MK_PAQUETES_GRP_IMPRESION + "/*/*"))
                        .hasAuthority(GosPermisosEnum.MODIFICAR_PAQUETE.name())

                        // PATCH no implementado

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST,
                                BEURI.API + BEURI.MK.CONTROLLER_MK_PAQUETES_GRP_IMPRESION + "/search"))
                        .hasAnyAuthority(GosPermisosEnum.CONSULTA_PAQUETE.name())

                )

                // ControllerMKPaqueteIncidencia
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.GET, BEURI.API + BEURI.MK.CONTROLLER_MK_PAQUETE_INCIDENCIA + "/**"))
                        .hasAuthority(GosPermisosEnum.CONSULTA_PAQUETE.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.MK.CONTROLLER_MK_PAQUETE_INCIDENCIA + "/"))
                        .hasAuthority(GosPermisosEnum.MODIFICAR_PAQUETE.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.PUT, BEURI.API + BEURI.MK.CONTROLLER_MK_PAQUETE_INCIDENCIA + "/"))
                        .hasAuthority(GosPermisosEnum.MODIFICAR_PAQUETE.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.DELETE,
                                BEURI.API + BEURI.MK.CONTROLLER_MK_PAQUETES_GRP_IMPRESION + "/*/*"))
                        .hasAuthority(GosPermisosEnum.MODIFICAR_PAQUETE.name())

                        // PATCH no implementado

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST,
                                BEURI.API + BEURI.MK.CONTROLLER_MK_PAQUETES_GRP_IMPRESION + "/search"))
                        .hasAnyAuthority(GosPermisosEnum.CONSULTA_PAQUETE.name())

                )

                // ControllerMKPaqueteServicio
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.GET, BEURI.API + BEURI.MK.CONTROLLER_MK_PAQUETESERVICIO + "/**"))
                        .hasAuthority(GosPermisosEnum.CONSULTA_PAQUETE.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.MK.CONTROLLER_MK_PAQUETESERVICIO + "/"))
                        .hasAuthority(GosPermisosEnum.MODIFICAR_PAQUETE.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PUT, BEURI.API + BEURI.MK.CONTROLLER_MK_PAQUETESERVICIO + "/"))
                        .hasAuthority(GosPermisosEnum.MODIFICAR_PAQUETE.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.DELETE, BEURI.API + BEURI.MK.CONTROLLER_MK_PAQUETESERVICIO + "/**"))
                        .hasAuthority(GosPermisosEnum.MODIFICAR_PAQUETE.name())

                        // PATCH no implementado

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.MK.CONTROLLER_MK_PAQUETESERVICIO + "/search"))
                        .hasAnyAuthority(GosPermisosEnum.CONSULTA_PAQUETE.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.MK.CONTROLLER_MK_PAQUETESERVICIO + "/createAll"))
                        .hasAuthority(GosPermisosEnum.MODIFICAR_PAQUETE.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.PUT, BEURI.API + BEURI.MK.CONTROLLER_MK_PAQUETESERVICIO + "/modifyAll"))
                        .hasAuthority(GosPermisosEnum.MODIFICAR_PAQUETE.name())

                )

                // ControllerMKPaqueteRelacion
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.MK.CONTROLLER_MK_PAQUETE_RELACION + "/search"))
                        .hasAnyAuthority(GosPermisosEnum.CONSULTA_PAQUETE.name())

                )

                // ControllerPRServicioGolix
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.GET, BEURI.API + BEURI.PR.CONTROLLER_PR_SERVICIO_GOLIX + "/**"))
                        .hasAuthority(GosPermisosEnum.CONSULTA_PAQUETE.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.PR.CONTROLLER_PR_SERVICIO_GOLIX + "/"))
                        .hasAuthority(GosPermisosEnum.MODIFICAR_PAQUETE.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PUT, BEURI.API + BEURI.PR.CONTROLLER_PR_SERVICIO_GOLIX + "/"))
                        .hasAuthority(GosPermisosEnum.MODIFICAR_PAQUETE.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.DELETE, BEURI.API + BEURI.PR.CONTROLLER_PR_SERVICIO_GOLIX + "/*"))
                        .hasAuthority(GosPermisosEnum.MODIFICAR_PAQUETE.name())

                        // PATCH no implementado

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.PR.CONTROLLER_PR_SERVICIO_GOLIX + "/search"))
                        .hasAnyAuthority(GosPermisosEnum.CONSULTA_PAQUETE.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.PR.CONTROLLER_PR_SERVICIO_GOLIX + "/createAll"))
                        .hasAnyAuthority(GosPermisosEnum.MODIFICAR_PAQUETE.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.PUT, BEURI.API + BEURI.PR.CONTROLLER_PR_SERVICIO_GOLIX + "/modifyAll"))
                        .hasAnyAuthority(GosPermisosEnum.MODIFICAR_PAQUETE.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.DELETE, BEURI.API + BEURI.PR.CONTROLLER_PR_SERVICIO_GOLIX + "/deleteAll"))
                        .hasAnyAuthority(GosPermisosEnum.MODIFICAR_PAQUETE.name())

                )

                // ControllerMKServicios
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.GET, BEURI.API + BEURI.MK.CONTROLLER_MK_SERVICIOS + "/**"))
                        .hasAuthority(GosPermisosEnum.CONSULTA_SERVICIOS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.MK.CONTROLLER_MK_SERVICIOS + "/"))
                        .hasAuthority(GosPermisosEnum.CREAR_SERVICIO.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PUT, BEURI.API + BEURI.MK.CONTROLLER_MK_SERVICIOS + "/"))
                        .hasAuthority(GosPermisosEnum.MODIFICAR_SERVICIO.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.DELETE, BEURI.API + BEURI.MK.CONTROLLER_MK_SERVICIOS + "/*"))
                        .hasAuthority(GosPermisosEnum.ELIMINAR_SERVICIO.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PATCH, BEURI.API + BEURI.MK.CONTROLLER_MK_SERVICIOS + "/*"))
                        .hasAuthority(GosPermisosEnum.MODIFICAR_SERVICIO.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.MK.CONTROLLER_MK_SERVICIOS + "/search"))
                        .hasAnyAuthority(GosPermisosEnum.CONSULTA_SERVICIOS.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.PUT, BEURI.API + BEURI.MK.CONTROLLER_MK_SERVICIOS + "/modifyAll"))
                        .hasAnyAuthority(GosPermisosEnum.MODIFICAR_SERVICIO.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST,
                                BEURI.API + BEURI.MK.CONTROLLER_MK_SERVICIOS + "/obtenerServiciosSinAsignar"))
                        .hasAnyAuthority(GosPermisosEnum.CONSULTA_SERVICIOS.name())

                )

                // ControllerMKAgrupaciones
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.GET, BEURI.API + BEURI.MK.CONTROLLER_MK_AGRUPACIONES + "/**"))
                        .hasAuthority(GosPermisosEnum.ACCESO.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.MK.CONTROLLER_MK_AGRUPACIONES + "/"))
                        .hasAuthority(GosPermisosEnum.MODIFICAR_DESCUENTO_COMERCIAL.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PUT, BEURI.API + BEURI.MK.CONTROLLER_MK_AGRUPACIONES + "/"))
                        .hasAuthority(GosPermisosEnum.MODIFICAR_DESCUENTO_COMERCIAL.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.DELETE, BEURI.API + BEURI.MK.CONTROLLER_MK_AGRUPACIONES + "/*"))
                        .hasAuthority(GosPermisosEnum.MODIFICAR_DESCUENTO_COMERCIAL.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PATCH, BEURI.API + BEURI.MK.CONTROLLER_MK_AGRUPACIONES + "/*"))
                        .hasAuthority(GosPermisosEnum.MODIFICAR_DESCUENTO_COMERCIAL.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.MK.CONTROLLER_MK_AGRUPACIONES + "/search"))
                        .hasAnyAuthority(GosPermisosEnum.ACCESO.name())

                        .requestMatchers(AntPathRequestMatcher
                                .antMatcher(HttpMethod.POST, BEURI.API + BEURI.MK.CONTROLLER_MK_AGRUPACIONES + "/obtenerOfertas"))
                        .hasAuthority(GosPermisosEnum.ACCESO.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST,
                                BEURI.API + BEURI.MK.CONTROLLER_MK_AGRUPACIONES + "/obtenerOfertasPorServicio"))
                        .hasAuthority(GosPermisosEnum.ACCESO.name())

                )

                // ControllerMKGRPServicio
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.GET, BEURI.API + BEURI.MK.CONTROLLER_MK_GRPSERVICIO + "/**"))
                        .hasAuthority(GosPermisosEnum.ACCESO.name())

                )

                // ControllerMKCuadranteDescuento
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.GET, BEURI.API + BEURI.MK.CONTROLLER_MK_CUADRANTE_DESCUENTO + "/**"))
                        .hasAuthority(GosPermisosEnum.MODIFICAR_DESCUENTO_COMERCIAL.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.MK.CONTROLLER_MK_CUADRANTE_DESCUENTO + "/"))
                        .hasAuthority(GosPermisosEnum.MODIFICAR_DESCUENTO_COMERCIAL.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.PUT, BEURI.API + BEURI.MK.CONTROLLER_MK_CUADRANTE_DESCUENTO + "/"))
                        .hasAuthority(GosPermisosEnum.MODIFICAR_DESCUENTO_COMERCIAL.name())

                        // DELETE no implementado

                        // PATCH no implementado

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.MK.CONTROLLER_MK_CUADRANTE_DESCUENTO + "/search"))
                        .hasAnyAuthority(GosPermisosEnum.ACCESO.name())

                )

                // ControllerMKComercial
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.GET, BEURI.API + BEURI.MK.CONTROLLER_MK_COMERCIAL + "/**"))
                        .hasAuthority(GosPermisosEnum.ACCESO.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.MK.CONTROLLER_MK_COMERCIAL + "/"))
                        .hasAuthority(GosPermisosEnum.ALTA_COMERCIAL.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PUT, BEURI.API + BEURI.MK.CONTROLLER_MK_COMERCIAL + "/"))
                        .hasAuthority(GosPermisosEnum.EDITAR_COMERCIAL.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.DELETE, BEURI.API + BEURI.MK.CONTROLLER_MK_COMERCIAL + "/*"))
                        .hasAuthority(GosPermisosEnum.ELIMINAR_COMERCIAL.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PATCH, BEURI.API + BEURI.MK.CONTROLLER_MK_COMERCIAL + "/*"))
                        .hasAuthority(GosPermisosEnum.EDITAR_COMERCIAL.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.MK.CONTROLLER_MK_COMERCIAL + "/search"))
                        .hasAnyAuthority(GosPermisosEnum.ACCESO.name())

                )

                // ControllerMKGRPServicioConcepto
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.GET, BEURI.API + BEURI.MK.CONTROLLER_MK_GRP_SERVICIO_CONCEPTO + "/**"))
                        .hasAuthority(GosPermisosEnum.ACCESO.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.MK.CONTROLLER_MK_GRP_SERVICIO_CONCEPTO + "/"))
                        .hasAuthority(GosPermisosEnum.MODIFICAR_SERVICIO.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.PUT, BEURI.API + BEURI.MK.CONTROLLER_MK_GRP_SERVICIO_CONCEPTO + "/"))
                        .hasAuthority(GosPermisosEnum.MODIFICAR_SERVICIO.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.DELETE,
                                BEURI.API + BEURI.MK.CONTROLLER_MK_GRP_SERVICIO_CONCEPTO + "/*/*/*"))
                        .hasAuthority(GosPermisosEnum.MODIFICAR_SERVICIO.name())

                        // PATCH no implementado

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST,
                                BEURI.API + BEURI.MK.CONTROLLER_MK_GRP_SERVICIO_CONCEPTO + "/search"))
                        .hasAnyAuthority(GosPermisosEnum.ACCESO.name())

                )

                // ControllerMKPlanComisiones
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.GET, BEURI.API + BEURI.MK.CONTROLLER_MK_PLAN_COMISIONES + "/**"))
                        .hasAuthority(GosPermisosEnum.ACCESO.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.MK.CONTROLLER_MK_PLAN_COMISIONES + "/"))
                        .hasAuthority(GosPermisosEnum.ACCESO.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PUT, BEURI.API + BEURI.MK.CONTROLLER_MK_PLAN_COMISIONES + "/"))
                        .hasAuthority(GosPermisosEnum.ACCESO.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.DELETE, BEURI.API + BEURI.MK.CONTROLLER_MK_PLAN_COMISIONES + "/*"))
                        .hasAuthority(GosPermisosEnum.ACCESO.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.PATCH, BEURI.API + BEURI.MK.CONTROLLER_MK_PLAN_COMISIONES + "/*"))
                        .hasAuthority(GosPermisosEnum.ACCESO.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.MK.CONTROLLER_MK_PLAN_COMISIONES + "/search"))
                        .hasAnyAuthority(GosPermisosEnum.ACCESO.name())

                )

                // ControllerMKRangoComisiones
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.GET, BEURI.API + BEURI.MK.CONTROLLER_MK_RANGO_COMISIONES + "/**"))
                        .hasAuthority(GosPermisosEnum.ACCESO.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.MK.CONTROLLER_MK_RANGO_COMISIONES + "/"))
                        .hasAuthority(GosPermisosEnum.ACCESO.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PUT, BEURI.API + BEURI.MK.CONTROLLER_MK_RANGO_COMISIONES + "/"))
                        .hasAuthority(GosPermisosEnum.ACCESO.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.DELETE, BEURI.API + BEURI.MK.CONTROLLER_MK_RANGO_COMISIONES + "/*"))
                        .hasAuthority(GosPermisosEnum.ACCESO.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.PATCH, BEURI.API + BEURI.MK.CONTROLLER_MK_RANGO_COMISIONES + "/*"))
                        .hasAuthority(GosPermisosEnum.ACCESO.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.MK.CONTROLLER_MK_RANGO_COMISIONES + "/search"))
                        .hasAnyAuthority(GosPermisosEnum.ACCESO.name())

                )

                // ControllerCLPantalla
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.GET, BEURI.API + BEURI.CL.CONTROLLER_CL_PANTALLA + "/**"))
                        .hasAnyAuthority(GosPermisosEnum.ASISTENTE_CALL_CENTER.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.CL.CONTROLLER_CL_PANTALLA + "/"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PUT, BEURI.API + BEURI.CL.CONTROLLER_CL_PANTALLA + "/"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.DELETE, BEURI.API + BEURI.CL.CONTROLLER_CL_PANTALLA + "/*"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PATCH, BEURI.API + BEURI.CL.CONTROLLER_CL_PANTALLA + "/*"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.CL.CONTROLLER_CL_PANTALLA + "/search"))
                        .hasAnyAuthority(GosPermisosEnum.ASISTENTE_CALL_CENTER.name())

                )

                // ControllerCLAsistente
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.GET, BEURI.API + BEURI.CL.CONTROLLER_CL_ASISTENTE + "/**"))
                        .hasAnyAuthority(GosPermisosEnum.ASISTENTE_CALL_CENTER.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.CL.CONTROLLER_CL_ASISTENTE + "/"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PUT, BEURI.API + BEURI.CL.CONTROLLER_CL_ASISTENTE + "/"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.DELETE, BEURI.API + BEURI.CL.CONTROLLER_CL_ASISTENTE + "/*"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PATCH, BEURI.API + BEURI.CL.CONTROLLER_CL_ASISTENTE + "/*"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.CL.CONTROLLER_CL_ASISTENTE + "/search"))
                        .hasAnyAuthority(GosPermisosEnum.ASISTENTE_CALL_CENTER.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PUT,
                                BEURI.API + BEURI.CL.CONTROLLER_CL_ASISTENTE + "/actualizarPantallaInicio"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                )

                // ControllerCLAsistenteAsignaciones
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.GET, BEURI.API + BEURI.CL.CONTROLLER_CL_ASISTENTEASIGNACIONES + "/**"))
                        .hasAnyAuthority(GosPermisosEnum.ASISTENTE_CALL_CENTER.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.CL.CONTROLLER_CL_ASISTENTEASIGNACIONES + "/"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.PUT, BEURI.API + BEURI.CL.CONTROLLER_CL_ASISTENTEASIGNACIONES + "/"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.DELETE, BEURI.API + BEURI.CL.CONTROLLER_CL_ASISTENTEASIGNACIONES + "/*"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.PATCH, BEURI.API + BEURI.CL.CONTROLLER_CL_ASISTENTEASIGNACIONES + "/*"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST,
                                BEURI.API + BEURI.CL.CONTROLLER_CL_ASISTENTEASIGNACIONES + "/search"))
                        .hasAnyAuthority(GosPermisosEnum.ASISTENTE_CALL_CENTER.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.DELETE,
                                BEURI.API + BEURI.CL.CONTROLLER_CL_ASISTENTEASIGNACIONES + "/*/*"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                )

                // ControllerCLAccionAsignaciones
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.GET, BEURI.API + BEURI.CL.CONTROLLER_CL_ACC_IONASIGNACIONES + "/**"))
                        .hasAnyAuthority(GosPermisosEnum.ASISTENTE_CALL_CENTER.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.CL.CONTROLLER_CL_ACC_IONASIGNACIONES + "/"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.PUT, BEURI.API + BEURI.CL.CONTROLLER_CL_ACC_IONASIGNACIONES + "/"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.DELETE, BEURI.API + BEURI.CL.CONTROLLER_CL_ACC_IONASIGNACIONES + "/*/*"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        // PATCH no implementado

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.CL.CONTROLLER_CL_ACC_IONASIGNACIONES + "/search"))
                        .hasAnyAuthority(GosPermisosEnum.ASISTENTE_CALL_CENTER.name())

                )

                // ControllerCLBlackList
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.GET, BEURI.API + BEURI.CL.CONTROLLER_CL_BLACKLIST + "/**"))
                        .hasAnyAuthority(GosPermisosEnum.CONSULTA_CLIENTE.name(), GosPermisosEnum.ASISTENTE_CALL_CENTER.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.CL.CONTROLLER_CL_BLACKLIST + "/"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PUT, BEURI.API + BEURI.CL.CONTROLLER_CL_BLACKLIST + "/"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.DELETE, BEURI.API + BEURI.CL.CONTROLLER_CL_BLACKLIST + "/*"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PATCH, BEURI.API + BEURI.CL.CONTROLLER_CL_BLACKLIST + "/*"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.CL.CONTROLLER_CL_BLACKLIST + "/search"))
                        .hasAnyAuthority(GosPermisosEnum.CONSULTA_CLIENTE.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.CL.CONTROLLER_CL_BLACKLIST + "/findOR"))
                        .hasAnyAuthority(GosPermisosEnum.CONSULTA_CLIENTE.name())

                )

                // ControllerGEQuery
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.GET, BEURI.API + BEURI.GE.CONTROLLER_GE_QUERY + "/**"))
                        .hasAuthority(GosPermisosEnum.ACCESO.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.GE.CONTROLLER_GE_QUERY + "/"))
                        .hasAuthority(GosPermisosEnum.GESTION_INFORMES.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PUT, BEURI.API + BEURI.GE.CONTROLLER_GE_QUERY + "/"))
                        .hasAuthority(GosPermisosEnum.GESTION_INFORMES.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.DELETE, BEURI.API + BEURI.GE.CONTROLLER_GE_QUERY + "/*"))
                        .hasAuthority(GosPermisosEnum.GESTION_INFORMES.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PATCH, BEURI.API + BEURI.GE.CONTROLLER_GE_QUERY + "/*"))
                        .hasAuthority(GosPermisosEnum.GESTION_INFORMES.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.GE.CONTROLLER_GE_QUERY + "/search"))
                        .hasAnyAuthority(GosPermisosEnum.ACCESO.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.GE.CONTROLLER_GE_QUERY + "/execute/**"))
                        .hasAuthority(GosPermisosEnum.GENERAR_INFORME.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST,
                                BEURI.API + BEURI.GE.CONTROLLER_GE_QUERY + "/execute-with-params/*"))
                        .hasAuthority(GosPermisosEnum.GENERAR_INFORME.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST,
                                BEURI.API + BEURI.GE.CONTROLLER_GE_QUERY + "/excel-execute-with-params/*"))
                        .hasAuthority(GosPermisosEnum.GENERAR_INFORME.name())

                )

                // ControllerGEQueryActions
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.GET, BEURI.API + BEURI.GE.CONTROLLER_GE_QUERY_ACTIONS + "/**"))
                        .hasAuthority(GosPermisosEnum.ACCESO.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.GE.CONTROLLER_GE_QUERY_ACTIONS + "/"))
                        .hasAuthority(GosPermisosEnum.GESTION_INFORMES.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PUT, BEURI.API + BEURI.GE.CONTROLLER_GE_QUERY_ACTIONS + "/"))
                        .hasAuthority(GosPermisosEnum.GESTION_INFORMES.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.DELETE, BEURI.API + BEURI.GE.CONTROLLER_GE_QUERY_ACTIONS + "/*"))
                        .hasAuthority(GosPermisosEnum.GESTION_INFORMES.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PATCH, BEURI.API + BEURI.GE.CONTROLLER_GE_QUERY_ACTIONS + "/*"))
                        .hasAuthority(GosPermisosEnum.GESTION_INFORMES.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.GE.CONTROLLER_GE_QUERY_ACTIONS + "/search"))
                        .hasAnyAuthority(GosPermisosEnum.ACCESO.name())

                )

                // ControllerGETipoQuery
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.GET, BEURI.API + BEURI.GE.CONTROLLER_GE_TIPOQUERY + "/**"))
                        .hasAuthority(GosPermisosEnum.ACCESO.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.GE.CONTROLLER_GE_TIPOQUERY + "/"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PUT, BEURI.API + BEURI.GE.CONTROLLER_GE_TIPOQUERY + "/"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.DELETE, BEURI.API + BEURI.GE.CONTROLLER_GE_TIPOQUERY + "/*"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PATCH, BEURI.API + BEURI.GE.CONTROLLER_GE_TIPOQUERY + "/*"))
                        .hasAuthority(GosPermisosEnum.GESTION_INFORMES.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.GE.CONTROLLER_GE_TIPOQUERY + "/search"))
                        .hasAnyAuthority(GosPermisosEnum.ACCESO.name())

                )

                // ControllerGEQueryProcess
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.GET, BEURI.API + BEURI.GE.CONTROLLER_GE_QUERYPROCESS + "/**"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                )

                // ControllerREInformes
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.GET, BEURI.API + BEURI.RE.CONTROLLER_RE_INFORMES + "/**"))
                        .hasAuthority(GosPermisosEnum.ACCESO.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.RE.CONTROLLER_RE_INFORMES + "/"))
                        .hasAuthority(GosPermisosEnum.GESTION_INFORMES.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PUT, BEURI.API + BEURI.RE.CONTROLLER_RE_INFORMES + "/"))
                        .hasAuthority(GosPermisosEnum.GESTION_INFORMES.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.DELETE, BEURI.API + BEURI.RE.CONTROLLER_RE_INFORMES + "/*"))
                        .hasAuthority(GosPermisosEnum.GESTION_INFORMES.name())

                        // PATCH no implementado

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.RE.CONTROLLER_RE_INFORMES + "/search"))
                        .hasAnyAuthority(GosPermisosEnum.ACCESO.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.RE.CONTROLLER_RE_INFORMES + "/search-id"))
                        .hasAnyAuthority(GosPermisosEnum.ACCESO.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.RE.CONTROLLER_RE_INFORMES + "/anadirPermiso"))
                        .hasAuthority(GosPermisosEnum.GESTION_INFORMES.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.DELETE, BEURI.API + BEURI.RE.CONTROLLER_RE_INFORMES + "/eliminarPermiso"))
                        .hasAuthority(GosPermisosEnum.GESTION_INFORMES.name())

                )

                // ControllerRETipoInforme
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.GET, BEURI.API + BEURI.RE.CONTROLLER_RE_TIPOINFORME + "/**"))
                        .hasAuthority(GosPermisosEnum.ACCESO.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.RE.CONTROLLER_RE_TIPOINFORME + "/"))
                        .hasAuthority(GosPermisosEnum.GESTION_TIPO_INFORME.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PUT, BEURI.API + BEURI.RE.CONTROLLER_RE_TIPOINFORME + "/"))
                        .hasAuthority(GosPermisosEnum.GESTION_TIPO_INFORME.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.DELETE, BEURI.API + BEURI.RE.CONTROLLER_RE_TIPOINFORME + "/*"))
                        .hasAuthority(GosPermisosEnum.GESTION_TIPO_INFORME.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PATCH, BEURI.API + BEURI.RE.CONTROLLER_RE_TIPOINFORME + "/*"))
                        .hasAuthority(GosPermisosEnum.GESTION_TIPO_INFORME.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.RE.CONTROLLER_RE_TIPOINFORME + "/search"))
                        .hasAnyAuthority(GosPermisosEnum.ACCESO.name())

                )

                // ControllerREReporting
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher
                                .antMatcher(HttpMethod.POST, BEURI.API + BEURI.RE.CONTROLLER_RE_REPORTING + "/obtenerParametros/**"))
                        .hasAuthority(GosPermisosEnum.ACCESO.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.RE.CONTROLLER_RE_REPORTING + "/generarInforme"))
                        .hasAuthority(GosPermisosEnum.GENERAR_INFORME.name())

                        /*
                         * 2025-07-10 - La APP de técnicos requiere la barra final, mientras se modifica la APP permitimos el acceso.
                         */
                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.RE.CONTROLLER_RE_REPORTING + "/generarInforme/"))
                        .hasAuthority(GosPermisosEnum.GENERAR_INFORME.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.GET, BEURI.API + BEURI.RE.CONTROLLER_RE_REPORTING + "/generarRecibo/**"))
                        .hasAuthority(GosPermisosEnum.CONSULTA_FACTURA.name())

                )

                // ControllerREContratos
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.RE.CONTROLLER_RE_CONTRATOS + "/"))
                        .hasAuthority(GosPermisosEnum.CONSULTA_CLIENTE.name())

                )

                // ControllerRESignature
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(BEURI.API + BEURI.RE.CONTROLLER_RE_SIGNATURE + "/**"))
                        .hasAuthority(GosPermisosEnum.CONSULTA_CLIENTE.name())

                )

                // ControllerSPAsignaciones
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.GET, BEURI.API + BEURI.SP.CONTROLLER_SP_ASIGNACIONES + "/**"))
                        .hasAuthority(GosPermisosEnum.CONSULTA_INCIDENCIAS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.SP.CONTROLLER_SP_ASIGNACIONES + "/"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PUT, BEURI.API + BEURI.SP.CONTROLLER_SP_ASIGNACIONES + "/"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.DELETE, BEURI.API + BEURI.SP.CONTROLLER_SP_ASIGNACIONES + "/*"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PATCH, BEURI.API + BEURI.SP.CONTROLLER_SP_ASIGNACIONES + "/*"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.SP.CONTROLLER_SP_ASIGNACIONES + "/search"))
                        .hasAnyAuthority(GosPermisosEnum.CONSULTA_INCIDENCIAS.name())

                )

                // ControllerSPAsignacionesUsuarios
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        // GET no implementado

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.SP.CONTROLLER_SP_ASIGNACIONESUSUARIOS + "/"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.PUT, BEURI.API + BEURI.SP.CONTROLLER_SP_ASIGNACIONESUSUARIOS + "/"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.DELETE, BEURI.API + BEURI.SP.CONTROLLER_SP_ASIGNACIONESUSUARIOS + "/*/*"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        // PATCH no implementado

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST,
                                BEURI.API + BEURI.SP.CONTROLLER_SP_ASIGNACIONESUSUARIOS + "/search"))
                        .hasAnyAuthority(GosPermisosEnum.CONSULTA_INCIDENCIAS.name())

                )

                // ControllerSPEstados
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.GET, BEURI.API + BEURI.SP.CONTROLLER_SP_ESTADOS + "/**"))
                        .hasAuthority(GosPermisosEnum.CONSULTA_INCIDENCIAS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.SP.CONTROLLER_SP_ESTADOS + "/"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PUT, BEURI.API + BEURI.SP.CONTROLLER_SP_ESTADOS + "/"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.DELETE, BEURI.API + BEURI.SP.CONTROLLER_SP_ESTADOS + "/*"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PATCH, BEURI.API + BEURI.SP.CONTROLLER_SP_ESTADOS + "/*"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.SP.CONTROLLER_SP_ESTADOS + "/search"))
                        .hasAnyAuthority(GosPermisosEnum.CONSULTA_INCIDENCIAS.name())

                )

                // ControllerSPGeoPositionPDA
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(BEURI.API + BEURI.SP.CONTROLLER_SP_GE_OPOSITIONPDA + "/**"))
                        .hasAuthority(GosPermisosEnum.PDA_SEGUIMIENTO.name())

                )

                // ControllerSPMensajes
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.GET, BEURI.API + BEURI.SP.CONTROLLER_SP_MENSAJES + "/**"))
                        .hasAuthority(GosPermisosEnum.CONSULTA_INCIDENCIAS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.SP.CONTROLLER_SP_MENSAJES + "/"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PUT, BEURI.API + BEURI.SP.CONTROLLER_SP_MENSAJES + "/"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.DELETE, BEURI.API + BEURI.SP.CONTROLLER_SP_MENSAJES + "/*"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PATCH, BEURI.API + BEURI.SP.CONTROLLER_SP_MENSAJES + "/*"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.SP.CONTROLLER_SP_MENSAJES + "/search"))
                        .hasAnyAuthority(GosPermisosEnum.CONSULTA_INCIDENCIAS.name())

                )

                // ControllerSPNotificaciones
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.GET, BEURI.API + BEURI.SP.CONTROLLER_SP_NOTIFICACIONES + "/**"))
                        .hasAuthority(GosPermisosEnum.CONSULTA_INCIDENCIAS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.SP.CONTROLLER_SP_NOTIFICACIONES + "/"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PUT, BEURI.API + BEURI.SP.CONTROLLER_SP_NOTIFICACIONES + "/"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.DELETE, BEURI.API + BEURI.SP.CONTROLLER_SP_NOTIFICACIONES + "/*"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PATCH, BEURI.API + BEURI.SP.CONTROLLER_SP_NOTIFICACIONES + "/*"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.SP.CONTROLLER_SP_NOTIFICACIONES + "/search"))
                        .hasAnyAuthority(GosPermisosEnum.CONSULTA_INCIDENCIAS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST,
                                BEURI.API + BEURI.SP.CONTROLLER_SP_NOTIFICACIONES + "/obtenerNotificacion"))
                        .hasAnyAuthority(GosPermisosEnum.CONSULTA_INCIDENCIAS.name())

                )

                // ControllerSPPDARertorno
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(BEURI.API + BEURI.SP.CONTROLLER_SP_PDARERTORNO + "/**"))
                        .hasAuthority(GosPermisosEnum.CONSULTA_INCIDENCIAS.name())

                )

                // ControllerSPPrioridades
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.GET, BEURI.API + BEURI.SP.CONTROLLER_SP_PRIORIDADES + "/**"))
                        .hasAuthority(GosPermisosEnum.CONSULTA_INCIDENCIAS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.SP.CONTROLLER_SP_PRIORIDADES + "/"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PUT, BEURI.API + BEURI.SP.CONTROLLER_SP_PRIORIDADES + "/"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.DELETE, BEURI.API + BEURI.SP.CONTROLLER_SP_PRIORIDADES + "/*"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PATCH, BEURI.API + BEURI.SP.CONTROLLER_SP_PRIORIDADES + "/*"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.SP.CONTROLLER_SP_PRIORIDADES + "/search"))
                        .hasAnyAuthority(GosPermisosEnum.CONSULTA_INCIDENCIAS.name())

                )

                // ControllerSPResultadoFinal
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.GET, BEURI.API + BEURI.SP.CONTROLLER_SP_RESULTADOFINAL + "/**"))
                        .hasAuthority(GosPermisosEnum.CONSULTA_INCIDENCIAS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.SP.CONTROLLER_SP_RESULTADOFINAL + "/"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PUT, BEURI.API + BEURI.SP.CONTROLLER_SP_RESULTADOFINAL + "/"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.DELETE, BEURI.API + BEURI.SP.CONTROLLER_SP_RESULTADOFINAL + "/*"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PATCH, BEURI.API + BEURI.SP.CONTROLLER_SP_RESULTADOFINAL + "/*"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.SP.CONTROLLER_SP_RESULTADOFINAL + "/search"))
                        .hasAnyAuthority(GosPermisosEnum.CONSULTA_INCIDENCIAS.name())

                )

                // ControllerSPTipos
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.GET, BEURI.API + BEURI.SP.CONTROLLER_SP_TIPOS + "/**"))
                        .hasAuthority(GosPermisosEnum.CONSULTA_INCIDENCIAS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.SP.CONTROLLER_SP_TIPOS + "/"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PUT, BEURI.API + BEURI.SP.CONTROLLER_SP_TIPOS + "/"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.DELETE, BEURI.API + BEURI.SP.CONTROLLER_SP_TIPOS + "/*"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PATCH, BEURI.API + BEURI.SP.CONTROLLER_SP_TIPOS + "/*"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.SP.CONTROLLER_SP_TIPOS + "/search"))
                        .hasAnyAuthority(GosPermisosEnum.CONSULTA_INCIDENCIAS.name())

                )

                // ControllerSPTrabajos
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.GET, BEURI.API + BEURI.SP.CONTROLLER_SP_TRABAJOS + "/**"))
                        .hasAuthority(GosPermisosEnum.CONSULTA_INCIDENCIAS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.SP.CONTROLLER_SP_TRABAJOS + "/"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PUT, BEURI.API + BEURI.SP.CONTROLLER_SP_TRABAJOS + "/"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.DELETE, BEURI.API + BEURI.SP.CONTROLLER_SP_TRABAJOS + "/*"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PATCH, BEURI.API + BEURI.SP.CONTROLLER_SP_TRABAJOS + "/*"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.SP.CONTROLLER_SP_TRABAJOS + "/search"))
                        .hasAnyAuthority(GosPermisosEnum.CONSULTA_INCIDENCIAS.name())

                )

                // ControllerSPPlantilla
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.GET, BEURI.API + BEURI.SP.CONTROLLER_SP_PLANTILLA + "/**"))
                        .hasAuthority(GosPermisosEnum.CONSULTA_INCIDENCIAS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.SP.CONTROLLER_SP_PLANTILLA + "/"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PUT, BEURI.API + BEURI.SP.CONTROLLER_SP_PLANTILLA + "/"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.DELETE, BEURI.API + BEURI.SP.CONTROLLER_SP_PLANTILLA + "/*"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PATCH, BEURI.API + BEURI.SP.CONTROLLER_SP_PLANTILLA + "/*"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.SP.CONTROLLER_SP_PLANTILLA + "/search"))
                        .hasAnyAuthority(GosPermisosEnum.CONSULTA_INCIDENCIAS.name())

                )

                // ControllerSPPlantillaIncidencia
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.GET, BEURI.API + BEURI.SP.CONTROLLER_SP_PLANTILLAINCIDENCIA + "/**"))
                        .hasAuthority(GosPermisosEnum.CONSULTA_INCIDENCIAS.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.SP.CONTROLLER_SP_PLANTILLAINCIDENCIA + "/"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.PUT, BEURI.API + BEURI.SP.CONTROLLER_SP_PLANTILLAINCIDENCIA + "/"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.DELETE, BEURI.API + BEURI.SP.CONTROLLER_SP_PLANTILLAINCIDENCIA + "/*"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.PATCH, BEURI.API + BEURI.SP.CONTROLLER_SP_PLANTILLAINCIDENCIA + "/*"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.SP.CONTROLLER_SP_PLANTILLAINCIDENCIA + "/search"))
                        .hasAnyAuthority(GosPermisosEnum.CONSULTA_INCIDENCIAS.name())

                )

                // ControllerSPIncidencias
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.GET, BEURI.API + BEURI.SP.CONTROLLER_SP_INCIDENCIAS + "/**"))
                        .hasAuthority(GosPermisosEnum.CONSULTA_INCIDENCIAS.name())

                )

                // ControllerSPIncidenciasPasos
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.GET, BEURI.API + BEURI.SP.CONTROLLER_SP_INCIDENCIASPASOS + "/**"))
                        .hasAuthority(GosPermisosEnum.CONSULTA_INCIDENCIAS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.SP.CONTROLLER_SP_INCIDENCIASPASOS + "/"))
                        .hasAuthority(GosPermisosEnum.ALTA_INCIDENCIAS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PUT, BEURI.API + BEURI.SP.CONTROLLER_SP_INCIDENCIASPASOS + "/"))
                        .hasAuthority(GosPermisosEnum.EDITAR_INCIDENCIAS.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.DELETE, BEURI.API + BEURI.SP.CONTROLLER_SP_INCIDENCIASPASOS + "/*"))
                        .hasAuthority(GosPermisosEnum.ELIMINAR_INCIDENCIAS.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.PATCH, BEURI.API + BEURI.SP.CONTROLLER_SP_INCIDENCIASPASOS + "/*"))
                        .hasAuthority(GosPermisosEnum.EDITAR_INCIDENCIAS.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.SP.CONTROLLER_SP_INCIDENCIASPASOS + "/search"))
                        .hasAnyAuthority(GosPermisosEnum.CONSULTA_INCIDENCIAS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST,
                                BEURI.API + BEURI.SP.CONTROLLER_SP_INCIDENCIASPASOS + "/lanzarNotificaciones"))
                        .hasAuthority(GosPermisosEnum.ALTA_INCIDENCIAS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST,
                                BEURI.API + BEURI.SP.CONTROLLER_SP_INCIDENCIASPASOS + "/lanzarNotificaciones/*"))
                        .hasAuthority(GosPermisosEnum.ALTA_INCIDENCIAS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST,
                                BEURI.API + BEURI.SP.CONTROLLER_SP_INCIDENCIASPASOS + "/generarInformeNotificacion"))
                        .hasAuthority(GosPermisosEnum.ALTA_INCIDENCIAS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST,
                                BEURI.API + BEURI.SP.CONTROLLER_SP_INCIDENCIASPASOS + "/envioInformeNotificacion"))
                        .hasAuthority(GosPermisosEnum.ALTA_INCIDENCIAS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST,
                                BEURI.API + BEURI.SP.CONTROLLER_SP_INCIDENCIASPASOS + "/firmarIncidencia"))
                        .hasAuthority(GosPermisosEnum.ALTA_GESTOR_DOCUMENTAL.name())

                        /*
                         * 2025-07-10 - La APP de técnicos requiere la barra final, mientras se modifica la APP permitimos el acceso.
                         */
                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST,
                                BEURI.API + BEURI.SP.CONTROLLER_SP_INCIDENCIASPASOS + "/firmarIncidencia/"))
                        .hasAuthority(GosPermisosEnum.ALTA_GESTOR_DOCUMENTAL.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PUT,
                                BEURI.API + BEURI.SP.CONTROLLER_SP_INCIDENCIASPASOS + "/avanzarIncidencia"))
                        .hasAuthority(GosPermisosEnum.EDITAR_INCIDENCIAS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST,
                                BEURI.API + BEURI.SP.CONTROLLER_SP_INCIDENCIASPASOS + "/calendarioIncidencias"))
                        .hasAuthority(GosPermisosEnum.CONSULTA_INCIDENCIAS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST,
                                BEURI.API + BEURI.SP.CONTROLLER_SP_INCIDENCIASPASOS + "/search/info-extra/*"))
                        .hasAuthority(GosPermisosEnum.CONSULTA_INCIDENCIAS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST,
                                BEURI.API + BEURI.SP.CONTROLLER_SP_INCIDENCIASPASOS + "/search/tech"))
                        .hasAuthority(GosPermisosEnum.CONSULTA_INCIDENCIAS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST,
                                BEURI.API + BEURI.SP.CONTROLLER_SP_INCIDENCIASPASOS + "/loadExtraData"))
                        .hasAuthority(GosPermisosEnum.CONSULTA_INCIDENCIAS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST,
                                BEURI.API + BEURI.SP.CONTROLLER_SP_INCIDENCIASPASOS + "/anvanzarIncidenciaTrabajo"))
                        .hasAuthority(GosPermisosEnum.EDITAR_INCIDENCIAS.name())

                )

                // ControllerSPIncidenciasAtributos
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.GET, BEURI.API + BEURI.SP.CONTROLLER_SP_INCIDENCIASATRIBUTOS + "/**"))
                        .hasAuthority(GosPermisosEnum.CONSULTA_INCIDENCIAS.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.SP.CONTROLLER_SP_INCIDENCIASATRIBUTOS + "/"))
                        .hasAnyAuthority(GosPermisosEnum.ALTA_INCIDENCIAS.name(), GosPermisosEnum.EDITAR_INCIDENCIAS.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.PUT, BEURI.API + BEURI.SP.CONTROLLER_SP_INCIDENCIASATRIBUTOS + "/"))
                        .hasAnyAuthority(GosPermisosEnum.EDITAR_INCIDENCIAS.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.DELETE, BEURI.API + BEURI.SP.CONTROLLER_SP_INCIDENCIASATRIBUTOS + "/*/*"))
                        .hasAuthority(GosPermisosEnum.EDITAR_INCIDENCIAS.name())

                        // PATCH no implementado

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST,
                                BEURI.API + BEURI.SP.CONTROLLER_SP_INCIDENCIASATRIBUTOS + "/search"))
                        .hasAnyAuthority(GosPermisosEnum.CONSULTA_INCIDENCIAS.name())

                )

                // ControllerSPIncidenciasAtributosMast
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.GET, BEURI.API + BEURI.SP.CONTROLLER_SP_INCIDENCIASATRIBUTOSMAST + "/**"))
                        .hasAuthority(GosPermisosEnum.CONSULTA_INCIDENCIAS.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.SP.CONTROLLER_SP_INCIDENCIASATRIBUTOSMAST + "/"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.PUT, BEURI.API + BEURI.SP.CONTROLLER_SP_INCIDENCIASATRIBUTOSMAST + "/"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.DELETE,
                                BEURI.API + BEURI.SP.CONTROLLER_SP_INCIDENCIASATRIBUTOSMAST + "/*"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PATCH,
                                BEURI.API + BEURI.SP.CONTROLLER_SP_INCIDENCIASATRIBUTOSMAST + "/*"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST,
                                BEURI.API + BEURI.SP.CONTROLLER_SP_INCIDENCIASATRIBUTOSMAST + "/search"))
                        .hasAnyAuthority(GosPermisosEnum.CONSULTA_INCIDENCIAS.name())

                )

                // ControllerSPIncidenciasFirmas
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST,
                                BEURI.API + BEURI.SP.CONTROLLER_SP_INCIDENCIASATRIBUTOSMAST + "/search"))
                        .hasAnyAuthority(GosPermisosEnum.CONSULTA_INCIDENCIAS.name())

                )

                // ControllerRAProvision
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(BEURI.API + BEURI.RA.CONTROLLER_RA_PROVISION + "/**"))
                        .hasAuthority(GosPermisosEnum.CONSULTA_LLAMADAS.name())

                )

                // ControllerRAAcumulado
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(BEURI.API + BEURI.RA.CONTROLLER_RA_ACUMULADO + "/**"))
                        .hasAuthority(GosPermisosEnum.CONSULTA_LLAMADAS.name())

                )

                // ControllerRALlamadas
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(BEURI.API + BEURI.RA.CONTROLLER_RA_LLAMADAS + "/**"))
                        .hasAuthority(GosPermisosEnum.CONSULTA_LLAMADAS.name())

                )

                // ControllerRABolsasMinutos
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(BEURI.API + BEURI.RA.CONTROLLER_RA_BOLSASMINUTOS + "/**"))
                        .hasAuthority(GosPermisosEnum.CONSULTA_LLAMADAS.name())

                )

                // ControllerRAPatDescuLlamMK
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.GET, BEURI.API + BEURI.RA.CONTROLLER_RA_PATDESCULLAMMK + "/**"))
                        .hasAuthority(GosPermisosEnum.ACCESO.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.RA.CONTROLLER_RA_PATDESCULLAMMK + "/"))
                        .hasAuthority(GosPermisosEnum.CREAR_DESCUENTO_TARIFARIO.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PUT, BEURI.API + BEURI.RA.CONTROLLER_RA_PATDESCULLAMMK + "/"))
                        .hasAuthority(GosPermisosEnum.MODIFICAR_DESCUENTO_TARIFARIO.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.DELETE, BEURI.API + BEURI.RA.CONTROLLER_RA_PATDESCULLAMMK + "/*"))
                        .hasAuthority(GosPermisosEnum.MODIFICAR_DESCUENTO_TARIFARIO.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PATCH, BEURI.API + BEURI.RA.CONTROLLER_RA_PATDESCULLAMMK + "/*"))
                        .hasAuthority(GosPermisosEnum.MODIFICAR_DESCUENTO_TARIFARIO.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.RA.CONTROLLER_RA_PATDESCULLAMMK + "/search"))
                        .hasAnyAuthority(GosPermisosEnum.ACCESO.name())

                )

                // ControllerRAPTarifDTarifServicios
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.GET, BEURI.API + BEURI.RA.CONTROLLER_RA_PTARIFDTARIFSERVICIOS + "/**"))
                        .hasAuthority(GosPermisosEnum.ACCESO.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.RA.CONTROLLER_RA_PTARIFDTARIFSERVICIOS + "/"))
                        .hasAuthority(GosPermisosEnum.CREAR_DESCUENTO_TARIFARIO.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.PUT, BEURI.API + BEURI.RA.CONTROLLER_RA_PTARIFDTARIFSERVICIOS + "/"))
                        .hasAuthority(GosPermisosEnum.MODIFICAR_DESCUENTO_TARIFARIO.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.DELETE, BEURI.API + BEURI.RA.CONTROLLER_RA_PTARIFDTARIFSERVICIOS + "/*"))
                        .hasAuthority(GosPermisosEnum.MODIFICAR_DESCUENTO_TARIFARIO.name())

                        // PATCH no implementado

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST,
                                BEURI.API + BEURI.RA.CONTROLLER_RA_PTARIFDTARIFSERVICIOS + "/search"))
                        .hasAnyAuthority(GosPermisosEnum.ACCESO.name())

                )

                // ControllerRABolsasMK
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.GET, BEURI.API + BEURI.RA.CONTROLLER_RA_BOLSASMK + "/**"))
                        .hasAuthority(GosPermisosEnum.MODIFICAR_DESCUENTO_TARIFARIO.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.RA.CONTROLLER_RA_BOLSASMK + "/"))
                        .hasAuthority(GosPermisosEnum.CREAR_DESCUENTO_TARIFARIO.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PUT, BEURI.API + BEURI.RA.CONTROLLER_RA_BOLSASMK + "/"))
                        .hasAuthority(GosPermisosEnum.MODIFICAR_DESCUENTO_TARIFARIO.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.DELETE, BEURI.API + BEURI.RA.CONTROLLER_RA_BOLSASMK + "/*"))
                        .hasAuthority(GosPermisosEnum.MODIFICAR_DESCUENTO_TARIFARIO.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PATCH, BEURI.API + BEURI.RA.CONTROLLER_RA_BOLSASMK + "/*"))
                        .hasAuthority(GosPermisosEnum.MODIFICAR_DESCUENTO_TARIFARIO.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.RA.CONTROLLER_RA_BOLSASMK + "/search"))
                        .hasAnyAuthority(GosPermisosEnum.ACCESO.name())

                )

                // ControllerRADescuLlamadaMK
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.GET, BEURI.API + BEURI.RA.CONTROLLER_RA_DESCULLAMADAMK + "/**"))
                        .hasAuthority(GosPermisosEnum.MODIFICAR_DESCUENTO_TARIFARIO.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.RA.CONTROLLER_RA_DESCULLAMADAMK + "/"))
                        .hasAuthority(GosPermisosEnum.CREAR_DESCUENTO_TARIFARIO.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PUT, BEURI.API + BEURI.RA.CONTROLLER_RA_DESCULLAMADAMK + "/"))
                        .hasAuthority(GosPermisosEnum.MODIFICAR_DESCUENTO_TARIFARIO.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.DELETE, BEURI.API + BEURI.RA.CONTROLLER_RA_DESCULLAMADAMK + "/*"))
                        .hasAuthority(GosPermisosEnum.MODIFICAR_DESCUENTO_TARIFARIO.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PATCH, BEURI.API + BEURI.RA.CONTROLLER_RA_DESCULLAMADAMK + "/*"))
                        .hasAuthority(GosPermisosEnum.MODIFICAR_DESCUENTO_TARIFARIO.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.RA.CONTROLLER_RA_DESCULLAMADAMK + "/search"))
                        .hasAnyAuthority(GosPermisosEnum.ACCESO.name())

                )

                // ControllerRATipValorMK
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.GET, BEURI.API + BEURI.RA.CONTROLLER_RA_TIPVALOR + "/**"))
                        .hasAuthority(GosPermisosEnum.MODIFICAR_DESCUENTO_TARIFARIO.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.RA.CONTROLLER_RA_TIPVALOR + "/"))
                        .hasAuthority(GosPermisosEnum.CREAR_DESCUENTO_TARIFARIO.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PUT, BEURI.API + BEURI.RA.CONTROLLER_RA_TIPVALOR + "/"))
                        .hasAuthority(GosPermisosEnum.MODIFICAR_DESCUENTO_TARIFARIO.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.DELETE, BEURI.API + BEURI.RA.CONTROLLER_RA_TIPVALOR + "/*"))
                        .hasAuthority(GosPermisosEnum.MODIFICAR_DESCUENTO_TARIFARIO.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PATCH, BEURI.API + BEURI.RA.CONTROLLER_RA_TIPVALOR + "/*"))
                        .hasAuthority(GosPermisosEnum.MODIFICAR_DESCUENTO_TARIFARIO.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.RA.CONTROLLER_RA_TIPVALOR + "/search"))
                        .hasAnyAuthority(GosPermisosEnum.ACCESO.name())

                )

                // ControllerRAAsigImportes
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(BEURI.API + BEURI.RA.CONTROLLER_RA_ASIG_IMPORTES + "/**"))
                        .hasAuthority(GosPermisosEnum.EDITAR_PLAN_TARIFARIO.name())

                )

                // ControllerRADesFranHorAsoc
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(BEURI.API + BEURI.RA.CONTROLLER_RA_DESFRANHORASOC + "/**"))
                        .hasAuthority(GosPermisosEnum.EDITAR_PLAN_TARIFARIO.name())

                )

                // ControllerRACarrier
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(BEURI.API + BEURI.RA.CONTROLLER_RA_CARRIER + "/**"))
                        .hasAuthority(GosPermisosEnum.EDITAR_PLAN_TARIFARIO.name())

                )

                // ControllerRARedondeo
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(BEURI.API + BEURI.RA.CONTROLLER_RA_REDONDEO + "/**"))
                        .hasAuthority(GosPermisosEnum.EDITAR_PLAN_TARIFARIO.name())

                )

                // ControllerRATipPlanTarif
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(BEURI.API + BEURI.RA.CONTROLLER_RA_TIP_PLAN_TARIF + "/**"))
                        .hasAuthority(GosPermisosEnum.EDITAR_PLAN_TARIFARIO.name())

                )

                // ControllerRATipLlamada
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(BEURI.API + BEURI.RA.CONTROLLER_RA_TIPLLAMADA + "/**"))
                        .hasAuthority(GosPermisosEnum.EDITAR_PLAN_TARIFARIO.name())

                )

                // ControllerRAPlanTarif
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.GET, BEURI.API + BEURI.RA.CONTROLLER_RA_PLANTARIF + "/**"))
                        .hasAnyAuthority(GosPermisosEnum.CONSULTA_ABONADO.name(), GosPermisosEnum.BUSCAR_PLAN_TARIFARIO.name())

                        // POST no implementado

                        // PUT no implementado

                        // DELETE no implementado

                        // PATCH no implementado

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.RA.CONTROLLER_RA_PLANTARIF + "/search"))
                        .hasAnyAuthority(GosPermisosEnum.CONSULTA_ABONADO.name(), GosPermisosEnum.BUSCAR_PLAN_TARIFARIO.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST,
                                BEURI.API + BEURI.RA.CONTROLLER_RA_PLANTARIF + "/exportarPlanTarifarioCSV"))
                        .hasAuthority(GosPermisosEnum.EXPORTAR_PLAN_TARIFARIO.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST,
                                BEURI.API + BEURI.RA.CONTROLLER_RA_PLANTARIF + "/exportarPlanTarifario"))
                        .hasAuthority(GosPermisosEnum.EXPORTAR_PLAN_TARIFARIO.name())

                )

                // ControllerRAAnomalias
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.GET, BEURI.API + BEURI.RA.CONTROLLER_RA_ANOMALIAS + "/**"))
                        .hasAuthority(GosPermisosEnum.CONSULTA_ANOMALIAS.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.RA.CONTROLLER_RA_ANOMALIAS + "/prepararRetasa"))
                        .hasAuthority(GosPermisosEnum.GESTIONAR_ANOMALIAS.name())

                )

                // ControllerRAAlarma
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.GET, BEURI.API + BEURI.RA.CONTROLLER_RA_ALARMA + "/**"))
                        .hasAuthority(GosPermisosEnum.CONSULTA_CLIENTE.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.RA.CONTROLLER_RA_ALARMA + "/"))
                        .hasAuthority(GosPermisosEnum.GESTION_ALARMAS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PUT, BEURI.API + BEURI.RA.CONTROLLER_RA_ALARMA + "/"))
                        .hasAuthority(GosPermisosEnum.GESTION_ALARMAS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.DELETE, BEURI.API + BEURI.RA.CONTROLLER_RA_ALARMA + "/*"))
                        .hasAuthority(GosPermisosEnum.GESTION_ALARMAS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PATCH, BEURI.API + BEURI.RA.CONTROLLER_RA_ALARMA + "/*"))
                        .hasAuthority(GosPermisosEnum.GESTION_ALARMAS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.RA.CONTROLLER_RA_ALARMA + "/search"))
                        .hasAuthority(GosPermisosEnum.CONSULTA_CLIENTE.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.PUT, BEURI.API + BEURI.RA.CONTROLLER_RA_ALARMA + "/marcarEjecutada"))
                        .hasAuthority(GosPermisosEnum.GESTION_ALARMAS.name())

                )

                // ControllerRACdrClase
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.GET, BEURI.API + BEURI.RA.CONTROLLER_RA_CDRCLASE + "/**"))
                        .hasAuthority(GosPermisosEnum.CONSULTA_CDRS_CLASES.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.RA.CONTROLLER_RA_CDRCLASE + "/"))
                        .hasAuthority(GosPermisosEnum.GESTION_ALARMAS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PUT, BEURI.API + BEURI.RA.CONTROLLER_RA_CDRCLASE + "/"))
                        .hasAuthority(GosPermisosEnum.GESTION_ALARMAS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.DELETE, BEURI.API + BEURI.RA.CONTROLLER_RA_CDRCLASE + "/*"))
                        .hasAuthority(GosPermisosEnum.GESTION_ALARMAS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PATCH, BEURI.API + BEURI.RA.CONTROLLER_RA_CDRCLASE + "/*"))
                        .hasAuthority(GosPermisosEnum.GESTION_ALARMAS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.RA.CONTROLLER_RA_CDRCLASE + "/search"))
                        .hasAuthority(GosPermisosEnum.GESTION_ALARMAS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.RA.CONTROLLER_RA_CDRCLASE + "/cargar"))
                        .hasAuthority(GosPermisosEnum.CONSULTA_CDRS_CLASES.name())

                )

                // ControllerPRCalix
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(BEURI.API + BEURI.PR.CONTROLLER_PR_CALIX + "/**"))
                        .hasAuthority(GosPermisosEnum.CALIX.name())

                )

                // ControllerPRFelixTemplate
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(BEURI.API + BEURI.PR.CONTROLLER_PR_FELIXTEMPLATE + "/**"))
                        .hasAuthority(GosPermisosEnum.ALEA_FELIX_TEMPLATE.name())

                )

                // ControllerPRIPTV
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(BEURI.API + BEURI.PR.CONTROLLER_PR_IPTV + "/**"))
                        .hasAuthority(GosPermisosEnum.IPTV_CONSULTA.name())

                )

                // ControllerPRSistemasProvision
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(BEURI.API + BEURI.PR.CONTROLLER_PR_SISTEMASPROVISION + "/**"))
                        .hasAuthority(GosPermisosEnum.PROVISION.name())

                )

                // ControllerPRSIILogManual
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(BEURI.API + BEURI.PR.CONTROLLER_PR_SIILOGMANUAL + "/**"))
                        .hasAuthority(GosPermisosEnum.GENERAR_MANUAL_SII.name())

                )

                // ControllerPRServicioMasMovil
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(BEURI.API + BEURI.PR.CONTROLLER_PR_SERVICIO_MASMOVIL + "/**"))
                        .hasAuthority(GosPermisosEnum.PROVISION.name())

                ) // ControllerPRServicioPTVZapi

                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(BEURI.API + BEURI.PR.CONTROLLER_PR_SERVICIO_PTV_ZAPI + "/**"))
                        .hasAuthority(GosPermisosEnum.PROVISION.name())

                )

                // ControllerPRServicioFinetwork
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(BEURI.API + BEURI.PR.CONTROLLER_PR_SERVICIO_FINETWORK + "/**"))
                        .hasAuthority(GosPermisosEnum.PROVISION.name())

                )

                // ControllerPRServicioOpencable
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(BEURI.API + BEURI.PR.CONTROLLER_PR_SERVICIO_OPENCABLE + "/**"))
                        .hasAuthority(GosPermisosEnum.PROVISION.name())

                )

                // ControllerPRServicioPTVMovil
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(BEURI.API + BEURI.PR.CONTROLLER_PR_SERVICIO_PTV_MOVIL + "/**"))
                        .hasAuthority(GosPermisosEnum.PROVISION.name())

                )

                // ControllerPRServicioPTVFijo
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(BEURI.API + BEURI.PR.CONTROLLER_PR_SERVICIO_PTV_FIJO + "/**"))
                        .hasAuthority(GosPermisosEnum.PROVISION.name())

                )

                // ControllerPRServicioPTVFtth
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(BEURI.API + BEURI.PR.CONTROLLER_PR_SERVICIO_PTV_FTTH + "/**"))
                        .hasAuthority(GosPermisosEnum.PROVISION.name())

                )

                // ControllerGEPais
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.GET, BEURI.API + BEURI.GE.CONTROLLER_GE_PAIS + "/**"))
                        .hasAuthority(GosPermisosEnum.ACCESO.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.GE.CONTROLLER_GE_PAIS + "/"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PUT, BEURI.API + BEURI.GE.CONTROLLER_GE_PAIS + "/"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.DELETE, BEURI.API + BEURI.GE.CONTROLLER_GE_PAIS + "/*"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PATCH, BEURI.API + BEURI.GE.CONTROLLER_GE_PAIS + "/*"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.GE.CONTROLLER_GE_PAIS + "/search"))
                        .hasAuthority(GosPermisosEnum.ACCESO.name())

                )

                // ControllerGEProvincia
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.GET, BEURI.API + BEURI.GE.CONTROLLER_GE_PR_OVINCIA + "/**"))
                        .hasAuthority(GosPermisosEnum.ACCESO.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.GE.CONTROLLER_GE_PR_OVINCIA + "/"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PUT, BEURI.API + BEURI.GE.CONTROLLER_GE_PR_OVINCIA + "/"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.DELETE, BEURI.API + BEURI.GE.CONTROLLER_GE_PR_OVINCIA + "/*"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PATCH, BEURI.API + BEURI.GE.CONTROLLER_GE_PR_OVINCIA + "/*"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.GE.CONTROLLER_GE_PR_OVINCIA + "/search"))
                        .hasAuthority(GosPermisosEnum.ACCESO.name())

                )

                // ControllerGELocalidad
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.GET, BEURI.API + BEURI.GE.CONTROLLER_GE_LOCALIDAD + "/**"))
                        .hasAuthority(GosPermisosEnum.ACCESO.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.GE.CONTROLLER_GE_LOCALIDAD + "/"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PUT, BEURI.API + BEURI.GE.CONTROLLER_GE_LOCALIDAD + "/"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.DELETE, BEURI.API + BEURI.GE.CONTROLLER_GE_LOCALIDAD + "/*"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PATCH, BEURI.API + BEURI.GE.CONTROLLER_GE_LOCALIDAD + "/*"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.GE.CONTROLLER_GE_LOCALIDAD + "/search"))
                        .hasAuthority(GosPermisosEnum.ACCESO.name())

                )

                // ControllerGECallCalles
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.GET, BEURI.API + BEURI.GE.CONTROLLER_GE_CALLCALLES + "/**"))
                        .hasAuthority(GosPermisosEnum.ACCESO.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.GE.CONTROLLER_GE_CALLCALLES + "/"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        // PUT no implementado

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.DELETE, BEURI.API + BEURI.GE.CONTROLLER_GE_CALLCALLES + "/"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        // PATCH no implementado

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.GE.CONTROLLER_GE_CALLCALLES + "/search"))
                        .hasAuthority(GosPermisosEnum.ACCESO.name())

                )

                // ControllerGECallejero
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.GET, BEURI.API + BEURI.GE.CONTROLLER_GE_CALLEJERO + "/**"))
                        .hasAuthority(GosPermisosEnum.ACCESO.name())

                        // POST no implementado

                        // PUT no implementado

                        // DELETE no implementado

                        // PATCH no implementado

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.GE.CONTROLLER_GE_CALLEJERO + "/search"))
                        .hasAuthority(GosPermisosEnum.ACCESO.name()))

                // ControllerGEDireccion
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.GET, BEURI.API + BEURI.GE.CONTROLLER_GE_DIRECCION + "/**"))
                        .hasAuthority(GosPermisosEnum.ACCESO.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.GE.CONTROLLER_GE_DIRECCION + "/"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PUT, BEURI.API + BEURI.GE.CONTROLLER_GE_DIRECCION + "/"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.DELETE, BEURI.API + BEURI.GE.CONTROLLER_GE_DIRECCION + "/*"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PATCH, BEURI.API + BEURI.GE.CONTROLLER_GE_DIRECCION + "/*"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.GE.CONTROLLER_GE_DIRECCION + "/search"))
                        .hasAuthority(GosPermisosEnum.ACCESO.name())

                )

                // ControllerGECodigoPostal
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.GET, BEURI.API + BEURI.GE.CONTROLLER_GE_CODIGO_POSTAL + "/**"))
                        .hasAuthority(GosPermisosEnum.ACCESO.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.GE.CONTROLLER_GE_CODIGO_POSTAL + "/"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PUT, BEURI.API + BEURI.GE.CONTROLLER_GE_CODIGO_POSTAL + "/"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.DELETE, BEURI.API + BEURI.GE.CONTROLLER_GE_CODIGO_POSTAL + "/*/*"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        // PATCH no implementado

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.GE.CONTROLLER_GE_CODIGO_POSTAL + "/search"))
                        .hasAuthority(GosPermisosEnum.ACCESO.name())

                )

                // ControllerGETipoCalle
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.GET, BEURI.API + BEURI.GE.CONTROLLER_GE_TIPOCALLE + "/**"))
                        .hasAuthority(GosPermisosEnum.ACCESO.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.GE.CONTROLLER_GE_TIPOCALLE + "/"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PUT, BEURI.API + BEURI.GE.CONTROLLER_GE_TIPOCALLE + "/"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.DELETE, BEURI.API + BEURI.GE.CONTROLLER_GE_TIPOCALLE + "/*"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PATCH, BEURI.API + BEURI.GE.CONTROLLER_GE_TIPOCALLE + "/*"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.GE.CONTROLLER_GE_TIPOCALLE + "/search"))
                        .hasAuthority(GosPermisosEnum.ACCESO.name())

                )

                // ControllerGETipoDireccion
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.GET, BEURI.API + BEURI.GE.CONTROLLER_GE_TIPODIRECCION + "/**"))
                        .hasAuthority(GosPermisosEnum.ACCESO.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.GE.CONTROLLER_GE_TIPODIRECCION + "/"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PUT, BEURI.API + BEURI.GE.CONTROLLER_GE_TIPODIRECCION + "/"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.DELETE, BEURI.API + BEURI.GE.CONTROLLER_GE_TIPODIRECCION + "/*"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PATCH, BEURI.API + BEURI.GE.CONTROLLER_GE_TIPODIRECCION + "/*"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.GE.CONTROLLER_GE_TIPODIRECCION + "/search"))
                        .hasAuthority(GosPermisosEnum.ACCESO.name())

                )

                // ControllerGETipoImpresion
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.GET, BEURI.API + BEURI.GE.CONTROLLER_GE_TIPOIMPRESION + "/**"))
                        .hasAuthority(GosPermisosEnum.ACCESO.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.GE.CONTROLLER_GE_TIPOIMPRESION + "/"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PUT, BEURI.API + BEURI.GE.CONTROLLER_GE_TIPOIMPRESION + "/"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.DELETE, BEURI.API + BEURI.GE.CONTROLLER_GE_TIPOIMPRESION + "/*"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PATCH, BEURI.API + BEURI.GE.CONTROLLER_GE_TIPOIMPRESION + "/*"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.GE.CONTROLLER_GE_TIPOIMPRESION + "/search"))
                        .hasAuthority(GosPermisosEnum.ACCESO.name())

                )

                // ControllerGEMotivosOper
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.GET, BEURI.API + BEURI.GE.CONTROLLER_GE_MOTIVOSOPER + "/**"))
                        .hasAuthority(GosPermisosEnum.ACCESO.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.GE.CONTROLLER_GE_MOTIVOSOPER + "/"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PUT, BEURI.API + BEURI.GE.CONTROLLER_GE_MOTIVOSOPER + "/"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.DELETE, BEURI.API + BEURI.GE.CONTROLLER_GE_MOTIVOSOPER + "/*"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PATCH, BEURI.API + BEURI.GE.CONTROLLER_GE_MOTIVOSOPER + "/*"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.GE.CONTROLLER_GE_MOTIVOSOPER + "/search"))
                        .hasAuthority(GosPermisosEnum.ACCESO.name())

                )

                // ControllerGEProducto
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.GET, BEURI.API + BEURI.GE.CONTROLLER_GE_PR_ODUCTO + "/**"))
                        .hasAuthority(GosPermisosEnum.ACCESO.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.GE.CONTROLLER_GE_PR_ODUCTO + "/"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PUT, BEURI.API + BEURI.GE.CONTROLLER_GE_PR_ODUCTO + "/"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.DELETE, BEURI.API + BEURI.GE.CONTROLLER_GE_PR_ODUCTO + "/*"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PATCH, BEURI.API + BEURI.GE.CONTROLLER_GE_PR_ODUCTO + "/*"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.GE.CONTROLLER_GE_PR_ODUCTO + "/search"))
                        .hasAuthority(GosPermisosEnum.ACCESO.name())

                )

                // ControllerGETecnologia
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.GET, BEURI.API + BEURI.GE.CONTROLLER_GE_TECNOLOGIA + "/**"))
                        .hasAuthority(GosPermisosEnum.ACCESO.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.GE.CONTROLLER_GE_TECNOLOGIA + "/"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PUT, BEURI.API + BEURI.GE.CONTROLLER_GE_TECNOLOGIA + "/"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.DELETE, BEURI.API + BEURI.GE.CONTROLLER_GE_TECNOLOGIA + "/*"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PATCH, BEURI.API + BEURI.GE.CONTROLLER_GE_TECNOLOGIA + "/*"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.GE.CONTROLLER_GE_TECNOLOGIA + "/search"))
                        .hasAuthority(GosPermisosEnum.ACCESO.name())

                )

                // ControllerGETecnologiaAtributo
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.GET, BEURI.API + BEURI.GE.CONTROLLER_GE_TECNOLOGIAATRIBUTO + "/**"))
                        .hasAuthority(GosPermisosEnum.ACCESO.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.GE.CONTROLLER_GE_TECNOLOGIAATRIBUTO + "/"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.PUT, BEURI.API + BEURI.GE.CONTROLLER_GE_TECNOLOGIAATRIBUTO + "/"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.DELETE, BEURI.API + BEURI.GE.CONTROLLER_GE_TECNOLOGIAATRIBUTO + "/*"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.PATCH, BEURI.API + BEURI.GE.CONTROLLER_GE_TECNOLOGIAATRIBUTO + "/*"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.GE.CONTROLLER_GE_TECNOLOGIAATRIBUTO + "/search"))
                        .hasAuthority(GosPermisosEnum.ACCESO.name())

                )

                // ControllerGEBancos
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.GET, BEURI.API + BEURI.GE.CONTROLLER_GE_BANCOS + "/**"))
                        .hasAuthority(GosPermisosEnum.ACCESO.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.GE.CONTROLLER_GE_BANCOS + "/"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PUT, BEURI.API + BEURI.GE.CONTROLLER_GE_BANCOS + "/"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.DELETE, BEURI.API + BEURI.GE.CONTROLLER_GE_BANCOS + "/*"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        // PATCH no implementado

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.GE.CONTROLLER_GE_BANCOS + "/search"))
                        .hasAuthority(GosPermisosEnum.ACCESO.name())

                )

                // ControllerGEComunicaciones
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.DELETE, BEURI.API + BEURI.GE.CONTROLLER_GE_COMUNICACIONES + "/**"))
                        .hasAuthority(GosPermisosEnum.COMUNICACIONES.name())

                )

                // ControllerInfoSystem
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.SYSTEM.CONTROLLER_INFOSYSTEM))
                        .hasAuthority(GosPermisosEnum.CONSULTA_DATOS_SISTEMA.name())

                )

                // ControllerTest
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.GET, BEURI.API + BEURI.SYSTEM.CONTROLLER_TEST + "/**"))
                        .authenticated()

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.SYSTEM.CONTROLLER_TEST + "/**"))
                        .authenticated()

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PUT, BEURI.API + BEURI.SYSTEM.CONTROLLER_TEST + "/**"))
                        .authenticated()

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PATCH, BEURI.API + BEURI.SYSTEM.CONTROLLER_TEST + "/**"))
                        .authenticated()

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.DELETE, BEURI.API + BEURI.SYSTEM.CONTROLLER_TEST + "/**"))
                        .authenticated()

                )

                // ControllerUserManager
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(BEURI.API + BEURI.SYSTEM.CONTROLLER_USERMANAGER + "/**"))
                        .hasAuthority(GosPermisosEnum.GESTION_USUARIOS.name())

                )

                // ControllerGSParam
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.GET, BEURI.API + BEURI.SYSTEM.CONTROLLER_GSPARAM + "/**"))
                        .hasAuthority(GosPermisosEnum.ACCESO.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.SYSTEM.CONTROLLER_GSPARAM + "/"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PUT, BEURI.API + BEURI.SYSTEM.CONTROLLER_GSPARAM + "/"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.DELETE, BEURI.API + BEURI.SYSTEM.CONTROLLER_GSPARAM + "/*"))
                        .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                        // PATCH no implementado

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.SYSTEM.CONTROLLER_GSPARAM + "/search"))
                        .hasAuthority(GosPermisosEnum.ACCESO.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.SYSTEM.CONTROLLER_GSPARAM + "/refresh"))
                        .hasAuthority(GosPermisosEnum.ACCESO.name())

                )

                // ControllerInstallInfo
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(BEURI.API + BEURI.SYSTEM.CONTROLLER_INSTALLINFO + "/**"))
                        .hasAuthority(GosPermisosEnum.PARAMETROS_SISTEMA.name())

                )

                // ControllerSMS
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(BEURI.API + BEURI.SYSTEM.CONTROLLER_SMS + "/**"))
                        .hasAuthority(GosPermisosEnum.ENVIO_SMS.name())

                )

                // ControllerMAIL
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(BEURI.API + BEURI.SYSTEM.CONTROLLER_MAIL + "/**"))
                        .hasAuthority(GosPermisosEnum.ENVIO_MAIL.name())

                )

                // ControllerLucene
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.GET, BEURI.API + BEURI.SYSTEM.CONTROLLER_LUCENE + "/**"))
                        .hasAuthority(GosPermisosEnum.BUSCADOR.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.SYSTEM.CONTROLLER_LUCENE + "/search"))
                        .hasAuthority(GosPermisosEnum.BUSCADOR.name())

                )

                // ControllerITMasMovil
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.IT.TELEFONIA_MASMOVIL + "/**"))
                        .hasAuthority(GosPermisosEnum.PROCESOS_IT_MASMOVIL.name())

                )

                // ControllerEmagina
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.GET, BEURI.API + BEURI.GOSCLI.CONTROLLER_EMAGINA + "/**"))
                        .hasAuthority(GosPermisosEnum.EJECUCION_PROCESOS_SISTEMA.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST,
                                BEURI.API + BEURI.GOSCLI.CONTROLLER_EMAGINA + "/confirmacion-contrato"))
                        .hasAuthority(GosPermisosEnum.EJECUCION_PROCESO_LLEIDANET.name())

                        .requestMatchers(AntPathRequestMatcher
                                .antMatcher(HttpMethod.POST, BEURI.API + BEURI.GOSCLI.CONTROLLER_EMAGINA + "/tv-up/instalacion/*"))
                        .hasAuthority(GosPermisosEnum.ACCESO.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.GET, BEURI.API + BEURI.GOSCLI.CONTROLLER_EMAGINA + "/gen-pay-sign/*"))
                        .hasAuthority(GosPermisosEnum.PASARELA_PAGO.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.GOSCLI.CONTROLLER_EMAGINA + "/process-pay-sign"))
                        .hasAuthority(GosPermisosEnum.PASARELA_PAGO.name())

                        .requestMatchers(
                                AntPathRequestMatcher.antMatcher(HttpMethod.POST, BEURI.API + BEURI.GOSCLI.CONTROLLER_EMAGINA + "/impagados/gestion"))
                        .hasAuthority(GosPermisosEnum.ACCESO.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST,
                                BEURI.API + BEURI.GOSCLI.CONTROLLER_EMAGINA + "/impagados/gestion-no-alarmado"))
                        .hasAuthority(GosPermisosEnum.ACCESO.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST,
                                BEURI.API + BEURI.GOSCLI.CONTROLLER_EMAGINA + "/fin-de-semana/contratacion-diaria"))
                        .hasAuthority(GosPermisosEnum.ACCESO.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST,
                                BEURI.API + BEURI.GOSCLI.CONTROLLER_EMAGINA + "/fin-de-semana/contratacion-servicio-diario"))
                        .hasAuthority(GosPermisosEnum.ACCESO.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST,
                                BEURI.API + BEURI.GOSCLI.CONTROLLER_EMAGINA + "/fin-de-semana/anular-contratacion-servicio-diario"))
                        .hasAuthority(GosPermisosEnum.ACCESO.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST,
                                BEURI.API + BEURI.GOSCLI.CONTROLLER_EMAGINA + "/tv-up/contratar-emagina-tv-nadal-21/*"))
                        .hasAuthority(GosPermisosEnum.ACCESO.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST,
                                BEURI.API + BEURI.GOSCLI.CONTROLLER_EMAGINA + "/tv-up/control-emagina-tv-nadal-21/*/*"))
                        .hasAuthority(GosPermisosEnum.ACCESO.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST,
                                BEURI.API + BEURI.GOSCLI.CONTROLLER_EMAGINA + "/gestion-documental/migracion"))
                        .hasAuthority(GosPermisosEnum.ACCESO.name())

                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST,
                                BEURI.API + BEURI.GOSCLI.CONTROLLER_EMAGINA + "/gestion-documental/migracion/*"))
                        .hasAuthority(GosPermisosEnum.ACCESO.name())

                )

                // ControllerParlem
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(BEURI.API + BEURI.GOSCLI.CONTROLLER_PARLEM + "/**"))
                        .hasAuthority(GosPermisosEnum.ACCESO.name())

                )

                // ControllerCOPasarelaPago
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(BEURI.API + BEURI.CO.CONTROLLER_CO_PASARELA_PAGO + "/**"))
                        .hasAuthority(GosPermisosEnum.PASARELA_PAGO.name())

                )

                // ControllerLuceneIncidenceBusinessIndex
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(BEURI.API + BEURI.SYSTEM.CONTROLLER_LUCENE_INCIDENCE_INDEX + "/**"))
                        .hasAuthority(GosPermisosEnum.ACCESO.name())

                )

                // ControllerLuceneIncidenceBusinessSearch
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(BEURI.API + BEURI.SYSTEM.CONTROLLER_LUCENE_INCIDENCE_SEARCH + "/**"))
                        .hasAuthority(GosPermisosEnum.ACCESO.name())

                )

                // ControllerCORemesas
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(BEURI.API + BEURI.CO.CONTROLLER_CO_REMESAS + "/**"))
                        .hasAuthority(GosPermisosEnum.ACCESO.name())

                )

                // ControllerGEActions
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(BEURI.API + BEURI.GE.CONTROLLER_GE_ACTIONS + "/**"))
                        .hasAuthority(GosPermisosEnum.ACCESO.name())

                )

                // ControllerProcessVerifactuValidateEventosVF
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(BEURI.API + BEURI.PROCESS_VERIFACTU_VALIDATE_EVENTOS.BASE + "/**"))
                        .hasAuthority(GosPermisosEnum.ACCESO.name())

                )

                // ControllerProcessVerifactuValidateRegistrosVF
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(BEURI.API + BEURI.PROCESS_VERIFACTU_VALIDATE_REGISTROS.BASE + "/**"))
                        .hasAuthority(GosPermisosEnum.ACCESO.name())

                )

                // ControllerProcessVerifactuRequerimientosVF
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(BEURI.API + BEURI.PROCESS_VERIFACTU_REQUERIMIENTOS.BASE + "/**"))
                        .hasAuthority(GosPermisosEnum.ACCESO.name())

                )

                // ControllerProcessLuceneIncidenceIndexar
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(BEURI.API + BEURI.PROCESS_LUCENE_INCIDENCE_INDEX.BASE + "/**"))
                        .hasAuthority(GosPermisosEnum.ACCESO.name())

                )

                // ControllerProcessLuceneIncidenceIndexar
                .authorizeHttpRequests(authorizeHttpRequestsCustomizer -> authorizeHttpRequestsCustomizer
                        .requestMatchers(AntPathRequestMatcher.antMatcher(BEURI.API + BEURI.PROCESS_LUCENE_CLIENT_INDEX.BASE + "/**"))
                        .hasAuthority(GosPermisosEnum.ACCESO.name())

                )

                // Custom JWT based security filter
                .addFilterBefore(authenticationTokenFilterBean(), UsernamePasswordAuthenticationFilter.class)

                .build();
    }

    @Bean
    public AuthenticationTokenFilter authenticationTokenFilterBean() {
        return new AuthenticationTokenFilter();
    }

    @Bean(name = BeanIds.AUTHENTICATION_MANAGER)
    public AuthenticationManager authenticationManagerBean(AuthenticationConfiguration authenticationConfiguration) throws Exception {
        return authenticationConfiguration.getAuthenticationManager();
    }
}
