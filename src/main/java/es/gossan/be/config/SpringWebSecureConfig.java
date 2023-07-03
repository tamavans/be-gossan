package es.gossan.be.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.BeanIds;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.method.configuration.EnableGlobalMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.config.annotation.web.configurers.ExpressionUrlAuthorizationConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;

import es.gossan.be.security.AuthenticationTokenFilter;
import es.gossan.be.security.UnAuthenticationEntryPoint;
import es.gossan.common.utils.BEURI;
import es.gossan.common.utils.security.GosPermisosEnum;

@Configuration
@EnableWebMvc
@EnableWebSecurity
@EnableGlobalMethodSecurity(prePostEnabled = true)
@ComponentScan(basePackages = "es.gossan.be.*")
public class SpringWebSecureConfig extends WebSecurityConfigurerAdapter {
    public SpringWebSecureConfig() {
        System.out.println("------------------ SpringSecureConfig ------------------");
        System.out.println("------------------");
        System.out.println("------------------");
        System.out.println("------------------");
    }

    @Autowired
    private UnAuthenticationEntryPoint unauthorizedHandler;

    @Autowired
    private UserDetailsService userDetailsService;

    @Autowired
    public void configureAuthentication(AuthenticationManagerBuilder authenticationManagerBuilder) throws Exception {
        authenticationManagerBuilder.userDetailsService(this.userDetailsService);
        // .passwordEncoder(passwordEncoder());
    }

    @Bean(name = BeanIds.AUTHENTICATION_MANAGER)
    @Override
    public AuthenticationManager authenticationManagerBean() throws Exception {
        return super.authenticationManagerBean();
    }

    // @Bean
    // public UserDetailsService userDetailsService() {
    //// InMemoryUserDetailsManager manager = new InMemoryUserDetailsManager();
    //// manager.createUser(GosUserDTO.build(new ArrayList<>()).withUsername("user").withPassword("password")));
    //// // GosUserDTO
    //// // .create(User.withUsername("user").password(new BCryptPasswordEncoder().encode("password")).roles("USER").roles("ADMIN").build()));
    ////
    //// manager.createUser(null);
    //// return manager;
    // return new GossanUserDetailsBusiness();
    // }

    // @Bean
    // public PasswordEncoder passwordEncoder() {
    // return new BCryptPasswordEncoder();
    // }

    @Bean
    public AuthenticationTokenFilter authenticationTokenFilterBean() throws Exception {
        return new AuthenticationTokenFilter();
    }

    @Override
    protected void configure(HttpSecurity httpSecurity) throws Exception {
        ExpressionUrlAuthorizationConfigurer<HttpSecurity>.ExpressionInterceptUrlRegistry registry = httpSecurity
                // we don't need CSRF because our token is invulnerable
                .csrf().disable()

                .exceptionHandling().authenticationEntryPoint(unauthorizedHandler).and()

                // don't create session
                .sessionManagement().sessionCreationPolicy(SessionCreationPolicy.STATELESS).and()

                .authorizeRequests();

        // .antMatchers(HttpMethod.OPTIONS, "/**").permitAll()

        // deshabilitamos los index no nos funcionan por que todo esta bajo /api
        registry.antMatchers("/swagger-ui.html", "/swagger-ui.html/**", "/swagger-resources/**").denyAll()

                // # ACCESO LIBRE
                .antMatchers(HttpMethod.GET, "/", "/*.html").permitAll().antMatchers(HttpMethod.POST, "/api/login").permitAll()
                .antMatchers(HttpMethod.GET, "/api/install-info/").permitAll()

                // # GUI SWAGGER
                .antMatchers("/api/v2/api-docs", "/api/v2/api-docs/**", "/webjars/**", "/api/webjars/**", "/api/swagger-resources/**",
                        "/api/swagger-ui.html", "/api/swagger-ui.html/**")
                .permitAll();

        // # APP BI ##########################################################
        registry

                // ControllerBICargos
                .antMatchers(HttpMethod.POST, new StringBuilder(BEURI.API).append(BEURI.BI.CONTROLLER_BI_CARGOS).append("/").toString())
                .hasAuthority(GosPermisosEnum.GESTIONAR_CARGOS_EXTRA.name())
                .antMatchers(HttpMethod.PUT, new StringBuilder(BEURI.API).append(BEURI.BI.CONTROLLER_BI_CARGOS).append("/").toString())
                .hasAuthority(GosPermisosEnum.GESTIONAR_CARGOS_EXTRA.name())
                .antMatchers(HttpMethod.DELETE, new StringBuilder(BEURI.API).append(BEURI.BI.CONTROLLER_BI_CARGOS).append("/*").toString())
                .hasAuthority(GosPermisosEnum.GESTIONAR_CARGOS_EXTRA.name())
                .antMatchers(new StringBuilder(BEURI.API).append(BEURI.BI.CONTROLLER_BI_CARGOS).append("/**").toString())
                .hasAuthority(GosPermisosEnum.CONSULTA_CARGOS_EXTRA.name())

                // ControllerBICatImpositiva
                .antMatchers(HttpMethod.POST, new StringBuilder(BEURI.API).append(BEURI.BI.CONTROLLER_BI_CATIMPOSITIVA).append("/").toString())
                .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())
                .antMatchers(HttpMethod.PUT, new StringBuilder(BEURI.API).append(BEURI.BI.CONTROLLER_BI_CATIMPOSITIVA).append("/").toString())
                .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())
                .antMatchers(HttpMethod.DELETE, new StringBuilder(BEURI.API).append(BEURI.BI.CONTROLLER_BI_CATIMPOSITIVA).append("/*").toString())
                .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                // ControllerBICiclos
                .antMatchers(HttpMethod.POST, new StringBuilder(BEURI.API).append(BEURI.BI.CONTROLLER_BI_CICLOS).append("/").toString())
                .hasAuthority(GosPermisosEnum.GESTION_CICLOS.name())
                .antMatchers(HttpMethod.PUT, new StringBuilder(BEURI.API).append(BEURI.BI.CONTROLLER_BI_CICLOS).append("/").toString())
                .hasAuthority(GosPermisosEnum.GESTION_CICLOS.name())
                .antMatchers(HttpMethod.DELETE, new StringBuilder(BEURI.API).append(BEURI.BI.CONTROLLER_BI_CICLOS).append("/*").toString())
                .hasAuthority(GosPermisosEnum.GESTION_CICLOS.name())

                // ControllerBIPeriodos
                .antMatchers(HttpMethod.POST, new StringBuilder(BEURI.API).append(BEURI.BI.CONTROLLER_BI_PERIODOS).append("/").toString())
                .hasAuthority(GosPermisosEnum.GESTION_CICLOS.name())
                .antMatchers(HttpMethod.POST,
                        new StringBuilder(BEURI.API).append(BEURI.BI.CONTROLLER_BI_PERIODOS).append("/generarPeriodos").toString())
                .hasAuthority(GosPermisosEnum.GESTION_CICLOS.name())
                .antMatchers(HttpMethod.PUT, new StringBuilder(BEURI.API).append(BEURI.BI.CONTROLLER_BI_PERIODOS).append("/").toString())
                .hasAuthority(GosPermisosEnum.GESTION_CICLOS.name())
                .antMatchers(HttpMethod.DELETE, new StringBuilder(BEURI.API).append(BEURI.BI.CONTROLLER_BI_PERIODOS).append("/*").toString())
                .hasAuthority(GosPermisosEnum.GESTION_CICLOS.name())

                // ControllerBIClienteDescuentoTotal
                .antMatchers(new StringBuilder(BEURI.API).append(BEURI.BI.CONTROLLER_BI_CLIENTEDESCUENTOTOTAL).append("/**").toString())
                .hasAuthority(GosPermisosEnum.DESCUENTOS_TOTALES.name())

                // ControllerBIClientes
                .antMatchers(new StringBuilder(BEURI.API).append(BEURI.BI.CONTROLLER_BI_CLIENTES).append("/**").toString())
                .hasAuthority(GosPermisosEnum.CONSULTA_CLIENTE.name())

                // ControllerBIConcepto
                .antMatchers(HttpMethod.POST, new StringBuilder(BEURI.API).append(BEURI.BI.CONTROLLER_BI_CONCEPTO).append("/").toString())
                .hasAuthority(GosPermisosEnum.GESTION_CONCEPTOS.name())
                .antMatchers(HttpMethod.PUT, new StringBuilder(BEURI.API).append(BEURI.BI.CONTROLLER_BI_CONCEPTO).append("/").toString())
                .hasAuthority(GosPermisosEnum.GESTION_CONCEPTOS.name())
                .antMatchers(HttpMethod.DELETE, new StringBuilder(BEURI.API).append(BEURI.BI.CONTROLLER_BI_CONCEPTO).append("/*").toString())
                .hasAuthority(GosPermisosEnum.GESTION_CONCEPTOS.name())

                // ControllerBINumSerie
                .antMatchers(HttpMethod.POST, new StringBuilder(BEURI.API).append(BEURI.BI.CONTROLLER_BI_NUM_SERIE).append("/").toString())
                .hasAuthority(GosPermisosEnum.FACTURACION_NUM_SERIE.name())
                .antMatchers(HttpMethod.PUT, new StringBuilder(BEURI.API).append(BEURI.BI.CONTROLLER_BI_NUM_SERIE).append("/").toString())
                .hasAuthority(GosPermisosEnum.FACTURACION_NUM_SERIE.name())
                .antMatchers(HttpMethod.DELETE, new StringBuilder(BEURI.API).append(BEURI.BI.CONTROLLER_BI_NUM_SERIE).append("/*").toString())
                .hasAuthority(GosPermisosEnum.FACTURACION_NUM_SERIE.name())

                // ControllerBIFactura
                .antMatchers(HttpMethod.PUT,
                        new StringBuilder(BEURI.API).append(BEURI.BI.CONTROLLER_BI_FACTURA).append("/actualizarPorDatosActuales").toString())
                .hasAuthority(GosPermisosEnum.EDITAR_FACTURA.name())
                .antMatchers(HttpMethod.PUT,
                        new StringBuilder(BEURI.API).append(BEURI.BI.CONTROLLER_BI_FACTURA).append("/modificarFactura").toString())
                .hasAuthority(GosPermisosEnum.EDITAR_FACTURA.name())
                .antMatchers(HttpMethod.PUT,
                        new StringBuilder(BEURI.API).append(BEURI.BI.CONTROLLER_BI_FACTURA).append("/modificarDatosFactura").toString())
                .hasAuthority(GosPermisosEnum.EDITAR_FACTURA.name())
                .antMatchers(HttpMethod.POST,
                        new StringBuilder(BEURI.API).append(BEURI.BI.CONTROLLER_BI_FACTURA).append("/proforma-inmediata/*").toString())
                .hasAuthority(GosPermisosEnum.EDITAR_FACTURA.name())
                .antMatchers(HttpMethod.POST, new StringBuilder(BEURI.API).append(BEURI.BI.CONTROLLER_BI_FACTURA).append("/pasoACobros").toString())
                .hasAnyAuthority(GosPermisosEnum.PASO_COBROS_FACTURA.name(), GosPermisosEnum.PASO_COBRO.name())
                .antMatchers(HttpMethod.POST, new StringBuilder(BEURI.API).append(BEURI.BI.CONTROLLER_BI_FACTURA).append("/enviarFactura").toString())
                .hasAuthority(GosPermisosEnum.ENVIO_FACTURA_CORREO.name())
                .antMatchers(HttpMethod.POST,
                        new StringBuilder(BEURI.API).append(BEURI.BI.CONTROLLER_BI_FACTURA).append("/envioMasivoFactura").toString())
                .hasAuthority(GosPermisosEnum.PROC_ENVIO_FACTURA_CORREO.name())
                .antMatchers(HttpMethod.PUT,
                        new StringBuilder(BEURI.API).append(BEURI.BI.CONTROLLER_BI_FACTURA).append("/cambioCliente/**").toString())
                .hasAuthority(GosPermisosEnum.EDITAR_FACTURA.name())
                .antMatchers(HttpMethod.DELETE, new StringBuilder(BEURI.API).append(BEURI.BI.CONTROLLER_BI_FACTURA).append("/*").toString())
                .hasAuthority(GosPermisosEnum.ELIMINAR_FACTURA.name())
                .antMatchers(new StringBuilder(BEURI.API).append(BEURI.BI.CONTROLLER_BI_FACTURA).append("/**").toString())
                .hasAuthority(GosPermisosEnum.CONSULTA_FACTURA.name())

                // ControllerBIFacturaSimulacion
                .antMatchers(HttpMethod.POST, new StringBuilder(BEURI.API).append(BEURI.BI.CONTROLLER_BI_FACTURASIMULACION).append("/").toString())
                .hasAuthority(GosPermisosEnum.FACTURA_SIMULADA.name())
                .antMatchers(new StringBuilder(BEURI.API).append(BEURI.BI.CONTROLLER_BI_FACTURASIMULACION).append("/**").toString())
                .hasAuthority(GosPermisosEnum.CONSULTA_FACTURA.name())

                // ControllerBIViewFactura
                .antMatchers(new StringBuilder(BEURI.API).append(BEURI.BI.CONTROLLER_BI_VIEWFACTURA).append("/**").toString())
                .hasAuthority(GosPermisosEnum.CONSULTA_FACTURA.name())

                // ControllerBIZonaImpositiva
                .antMatchers(HttpMethod.POST, new StringBuilder(BEURI.API).append(BEURI.BI.CONTROLLER_BI_ZONAIMPOSITIVA).append("/").toString())
                .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())
                .antMatchers(HttpMethod.PUT, new StringBuilder(BEURI.API).append(BEURI.BI.CONTROLLER_BI_ZONAIMPOSITIVA).append("/").toString())
                .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())
                .antMatchers(HttpMethod.DELETE, new StringBuilder(BEURI.API).append(BEURI.BI.CONTROLLER_BI_ZONAIMPOSITIVA).append("/*").toString())
                .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                // ControllerBIImpuesto
                .antMatchers(HttpMethod.POST, new StringBuilder(BEURI.API).append(BEURI.BI.CONTROLLER_BI_IMPUESTO).append("/").toString())
                .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())
                .antMatchers(HttpMethod.PUT, new StringBuilder(BEURI.API).append(BEURI.BI.CONTROLLER_BI_IMPUESTO).append("/").toString())
                .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())
                .antMatchers(HttpMethod.DELETE, new StringBuilder(BEURI.API).append(BEURI.BI.CONTROLLER_BI_IMPUESTO).append("/*").toString())
                .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                // ControllerBIAEATSII
                .antMatchers(new StringBuilder(BEURI.API).append(BEURI.BI.CONTROLLER_BI_AEATSII).append("/**").toString())
                .hasAuthority(GosPermisosEnum.GENERAR_MANUAL_SII.name())

                // ControllerBIEmpresa
                .antMatchers(HttpMethod.POST, new StringBuilder(BEURI.API).append(BEURI.BI.CONTROLLER_BI_EMPRESA).append("/").toString())
                .hasAuthority(GosPermisosEnum.GESTION_EMPRESAS.name())
                .antMatchers(HttpMethod.PUT, new StringBuilder(BEURI.API).append(BEURI.BI.CONTROLLER_BI_EMPRESA).append("/").toString())
                .hasAuthority(GosPermisosEnum.GESTION_EMPRESAS.name())
                .antMatchers(HttpMethod.DELETE, new StringBuilder(BEURI.API).append(BEURI.BI.CONTROLLER_BI_EMPRESA).append("/*").toString())
                .hasAuthority(GosPermisosEnum.GESTION_EMPRESAS.name());

        // # APP CC ##########################################################
        registry

                // ControllerCCCliente
                .antMatchers(HttpMethod.POST, new StringBuilder(BEURI.API).append(BEURI.CC.CONTROLLER_CC_CLIENTE).append("/").toString())
                .hasAuthority(GosPermisosEnum.ALTA_CLIENTE.name())
                .antMatchers(HttpMethod.PUT, new StringBuilder(BEURI.API).append(BEURI.CC.CONTROLLER_CC_CLIENTE).append("/").toString())
                .hasAuthority(GosPermisosEnum.EDITAR_CLIENTE.name())
                .antMatchers(HttpMethod.DELETE, new StringBuilder(BEURI.API).append(BEURI.CC.CONTROLLER_CC_CLIENTE).append("/*").toString())
                .hasAuthority(GosPermisosEnum.ELIMINAR_CLIENTE.name())
                .antMatchers(HttpMethod.PUT,
                        new StringBuilder(BEURI.API).append(BEURI.CC.CONTROLLER_CC_CLIENTE).append("/bajaLogicaCliente/*").toString())
                .hasAuthority(GosPermisosEnum.BAJA_CLIENTE.name())
                .antMatchers(HttpMethod.PUT,
                        new StringBuilder(BEURI.API).append(BEURI.CC.CONTROLLER_CC_CLIENTE).append("/rehabilitarClienteEnBaja").toString())
                .hasAuthority(GosPermisosEnum.REHABILITAR_CLIENTE.name())
                .antMatchers(HttpMethod.PUT,
                        new StringBuilder(BEURI.API).append(BEURI.CC.CONTROLLER_CC_CLIENTE).append("/eliminarReferenciasSEPA/*").toString())
                .hasAuthority(GosPermisosEnum.BORRAR_REFERENCIAS_SEPA.name())
                // QUE HACER CON VER_CCC Sólo presentación o incluirlo en be??
                .antMatchers(HttpMethod.PUT,
                        new StringBuilder(BEURI.API).append(BEURI.CC.CONTROLLER_CC_CLIENTE).append("/deshacerJerarquia/*").toString())
                .hasAuthority(GosPermisosEnum.EDITAR_CLIENTE.name())
                .antMatchers(HttpMethod.PUT,
                        new StringBuilder(BEURI.API).append(BEURI.CC.CONTROLLER_CC_CLIENTE).append("/altaClientePotencial").toString())
                .hasAuthority(GosPermisosEnum.CLIENTE_POTENCIAL_CALL_CENTER.name())

                .antMatchers(new StringBuilder(BEURI.API).append(BEURI.CC.CONTROLLER_CC_CLIENTE).append("/**").toString())
                .hasAuthority(GosPermisosEnum.CONSULTA_CLIENTE.name())

                // ControllerCCClienteAtributo
                .antMatchers(HttpMethod.POST, new StringBuilder(BEURI.API).append(BEURI.CC.CONTROLLER_CC_CLIENTEATRIBUTO).append("/").toString())
                .hasAuthority(GosPermisosEnum.EDITAR_CLIENTE.name())
                .antMatchers(HttpMethod.PUT, new StringBuilder(BEURI.API).append(BEURI.CC.CONTROLLER_CC_CLIENTEATRIBUTO).append("/").toString())
                .hasAuthority(GosPermisosEnum.EDITAR_CLIENTE.name())
                .antMatchers(HttpMethod.POST,
                        new StringBuilder(BEURI.API).append(BEURI.CC.CONTROLLER_CC_CLIENTEATRIBUTO).append("/persistir").toString())
                .hasAuthority(GosPermisosEnum.EDITAR_CLIENTE.name())
                .antMatchers(HttpMethod.DELETE, new StringBuilder(BEURI.API).append(BEURI.CC.CONTROLLER_CC_CLIENTEATRIBUTO).append("/**").toString())
                .hasAuthority(GosPermisosEnum.ELIMINAR_ATR_CLI_AB.name())
                .antMatchers(new StringBuilder(BEURI.API).append(BEURI.CC.CONTROLLER_CC_CLIENTEATRIBUTO).append("/**").toString())
                .hasAuthority(GosPermisosEnum.CONSULTA_CLIENTE.name())

                // ControllerCCClienteBloqueo
                .antMatchers(HttpMethod.POST, "/api/app/cc/cliente-bloqueo/").hasAuthority(GosPermisosEnum.BLOQUEAR_CLIENTE.name())
                .antMatchers(HttpMethod.DELETE, "/api/app/cc/cliente-bloqueo/*").hasAuthority(GosPermisosEnum.DESBLOQUEAR_CLIENTE.name())
                // .antMatchers(HttpMethod.GET, "/api/app/cc/cliente-bloqueo/bloqueado/*").hasAuthority(GosPermisosEnum.CONSULTA_CLIENTE.name())
                // .antMatchers(HttpMethod.GET, "/api/app/cc/cliente-bloqueo/bloqueado/incidencia/*")
                // .hasAuthority(GosPermisosEnum.CONSULTA_CLIENTE.name())
                .antMatchers("/api/app/cc/cliente-bloqueo/**").hasAuthority(GosPermisosEnum.CONSULTA_CLIENTE.name())

                // ControllerCCAtributos
                .antMatchers(HttpMethod.POST, new StringBuilder(BEURI.API).append(BEURI.CC.CONTROLLER_CC_ATRIBUTOS).append("/").toString())
                .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())
                .antMatchers(HttpMethod.PUT, new StringBuilder(BEURI.API).append(BEURI.CC.CONTROLLER_CC_ATRIBUTOS).append("/").toString())
                .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())
                .antMatchers(HttpMethod.DELETE, new StringBuilder(BEURI.API).append(BEURI.CC.CONTROLLER_CC_ATRIBUTOS).append("/*").toString())
                .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                // ControllerCCCATCliente
                .antMatchers(HttpMethod.POST, new StringBuilder(BEURI.API).append(BEURI.CC.CONTROLLER_CC_CATCLIENTE).append("/").toString())
                .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())
                .antMatchers(HttpMethod.PUT, new StringBuilder(BEURI.API).append(BEURI.CC.CONTROLLER_CC_CATCLIENTE).append("/").toString())
                .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())
                .antMatchers(HttpMethod.DELETE, new StringBuilder(BEURI.API).append(BEURI.CC.CONTROLLER_CC_CATCLIENTE).append("/*").toString())
                .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                // ControllerCCGRPImpresion
                .antMatchers(HttpMethod.POST, "/api/app/cc/grp-impresion/").hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())
                .antMatchers(HttpMethod.PUT, "/api/app/cc/grp-impresion/").hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())
                .antMatchers(HttpMethod.DELETE, "/api/app/cc/grp-impresion/*").hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                // ControllerCCClienteFacturas
                .antMatchers(HttpMethod.POST, "/api/app/cc/cliente-facturas/").hasAuthority(GosPermisosEnum.CONFIGURACION_FACTURAS.name())
                .antMatchers(HttpMethod.PUT, "/api/app/cc/cliente-facturas/").hasAuthority(GosPermisosEnum.CONFIGURACION_FACTURAS.name())
                .antMatchers(HttpMethod.DELETE, "/api/app/cc/cliente-facturas/*/*").hasAuthority(GosPermisosEnum.CONFIGURACION_FACTURAS.name())
                .antMatchers("/api/app/cc/cliente-facturas/**").hasAuthority(GosPermisosEnum.CONSULTA_CLIENTE.name())

                // ControllerCCDireccionCliente
                .antMatchers(HttpMethod.POST, "/api/app/cc/direccion-cliente/").hasAuthority(GosPermisosEnum.EDITAR_CLIENTE.name())
                .antMatchers(HttpMethod.PUT, "/api/app/cc/direccion-cliente/").hasAuthority(GosPermisosEnum.EDITAR_CLIENTE.name())
                .antMatchers(HttpMethod.DELETE, "/api/app/cc/direccion-cliente/*/*").hasAuthority(GosPermisosEnum.EDITAR_CLIENTE.name())
                .antMatchers("/api/app/cc/direccion-cliente/**").hasAuthority(GosPermisosEnum.CONSULTA_CLIENTE.name())

                // ControllerCCGestionDocumental
                .antMatchers(HttpMethod.POST, "/api/app/cc/gestion-documental/").hasAuthority(GosPermisosEnum.ALTA_GESTOR_DOCUMENTAL.name())
                .antMatchers(HttpMethod.POST, "/api/app/cc/gestion-documental/cambioCliente/*/*")
                .hasAuthority(GosPermisosEnum.CAMBIO_CLIENTE_GESTOR_DOCUMENTAL.name())

                .antMatchers(HttpMethod.POST, "/api/app/cc/gestion-documental/migraGDrive/**")
                .hasAuthority(GosPermisosEnum.MIGRA_GESTOR_DOCUMENTAL.name())

                .antMatchers(HttpMethod.POST, "/api/app/cc/gestion-documental/migraGDrive")
                .hasAuthority(GosPermisosEnum.MIGRA_GESTOR_DOCUMENTAL.name())

                .antMatchers(HttpMethod.POST, "/api/app/cc/gestion-documental/sendfile")
                .hasAuthority(GosPermisosEnum.ENVIO_CORREO_GESTOR_DOCUMENTAL.name())

                .antMatchers(HttpMethod.PUT, "/api/app/cc/gestion-documental/").hasAuthority(GosPermisosEnum.ALTA_GESTOR_DOCUMENTAL.name())
                .antMatchers(HttpMethod.PUT, "/api/app/cc/gestion-documental/modificarEstado/*/*")
                .hasAuthority(GosPermisosEnum.ALTA_GESTOR_DOCUMENTAL.name())

                .antMatchers(HttpMethod.DELETE, "/api/app/cc/gestion-documental/*/*").hasAuthority(GosPermisosEnum.ELIMINAR_GESTOR_DOCUMENTAL.name())
                .antMatchers("/api/app/cc/gestion-documental/**").hasAuthority(GosPermisosEnum.CONSULTA_GESTOR_DOCUMENTAL.name())

                // ControllerCCTipoIdentificador
                .antMatchers(new StringBuilder(BEURI.API).append(BEURI.CC.CONTROLLER_CC_TIPOIDENTIFICADOR).append("/**").toString())
                .hasAuthority(GosPermisosEnum.CONSULTA_CLIENTE.name())

                // ControllerCCAbonado
                .antMatchers(HttpMethod.POST, new StringBuilder(BEURI.API).append(BEURI.CC.CONTROLLER_CC_ABONADO).append("/").toString())
                .hasAnyAuthority(GosPermisosEnum.ALTA_ABONADO.name() + "," + GosPermisosEnum.ALTA_ABONADO_SIN_INSTALAR)
                .antMatchers(HttpMethod.PUT, new StringBuilder(BEURI.API).append(BEURI.CC.CONTROLLER_CC_ABONADO).append("/").toString())
                .hasAnyAuthority(GosPermisosEnum.EDITAR_ABONADO.name() + "," + GosPermisosEnum.EDITAR_ABONADO_SIN_INSTALAR)
                .antMatchers(HttpMethod.DELETE, new StringBuilder(BEURI.API).append(BEURI.CC.CONTROLLER_CC_ABONADO).append("/*").toString())
                .hasAuthority(GosPermisosEnum.ELIMINAR_ABONADO.name())
                .antMatchers(HttpMethod.POST, new StringBuilder(BEURI.API).append(BEURI.CC.CONTROLLER_CC_ABONADO).append("/desinstalar").toString())
                .hasAuthority(GosPermisosEnum.DESINSTALAR_ABONADO.name())
                .antMatchers(HttpMethod.POST, new StringBuilder(BEURI.API).append(BEURI.CC.CONTROLLER_CC_ABONADO).append("/bajaAbonado").toString())
                .hasAuthority(GosPermisosEnum.BAJA_ABONADO.name())
                .antMatchers(HttpMethod.POST,
                        new StringBuilder(BEURI.API).append(BEURI.CC.CONTROLLER_CC_ABONADO).append("/modificarArticulosAbonados").toString())
                .hasAuthority(GosPermisosEnum.EDITAR_ABONADO.name())
                .antMatchers(HttpMethod.POST,
                        new StringBuilder(BEURI.API).append(BEURI.CC.CONTROLLER_CC_ABONADO).append("/actualizarAboandoIPTV").toString())
                .hasAuthority(GosPermisosEnum.EDITAR_ABONADO.name())
                .antMatchers(HttpMethod.POST,
                        new StringBuilder(BEURI.API).append(BEURI.CC.CONTROLLER_CC_ABONADO).append("/asignarArticulosAbonado").toString())
                .hasAuthority(GosPermisosEnum.EDITAR_ABONADO.name())
                .antMatchers(HttpMethod.POST,
                        new StringBuilder(BEURI.API).append(BEURI.CC.CONTROLLER_CC_ABONADO).append("/anularBajaAbonado").toString())
                .hasAuthority(GosPermisosEnum.BAJA_ABONADO.name())
                .antMatchers(HttpMethod.POST,
                        new StringBuilder(BEURI.API).append(BEURI.CC.CONTROLLER_CC_ABONADO).append("/rehabilitarAbonado").toString())
                .hasAuthority(GosPermisosEnum.BAJA_ABONADO.name())
                .antMatchers(HttpMethod.POST,
                        new StringBuilder(BEURI.API).append(BEURI.CC.CONTROLLER_CC_ABONADO).append("/cambiarAbonadoCliente").toString())
                .hasAuthority(GosPermisosEnum.CAMBIAR_ABONADO_CLIENTE.name())
                .antMatchers(HttpMethod.POST,
                        new StringBuilder(BEURI.API).append(BEURI.CC.CONTROLLER_CC_ABONADO).append("/cambiarAbonadoClienteMultiple").toString())
                .hasAuthority(GosPermisosEnum.CAMBIAR_ABONADO_CLIENTE.name())
                .antMatchers(new StringBuilder(BEURI.API).append(BEURI.CC.CONTROLLER_CC_ABONADO).append("/**").toString())
                .hasAuthority(GosPermisosEnum.CONSULTA_ABONADO.name())

                // ControllerCCAbonadoServicio
                .antMatchers(HttpMethod.POST,
                        new StringBuilder(BEURI.API).append(BEURI.CC.CONTROLLER_CC_ABONADOSERVICIO).append("/suspension").toString())
                .hasAuthority(GosPermisosEnum.ALTA_SUSPENSION.name())
                .antMatchers(HttpMethod.POST,
                        new StringBuilder(BEURI.API).append(BEURI.CC.CONTROLLER_CC_ABONADOSERVICIO).append("/suspension/all").toString())
                .hasAuthority(GosPermisosEnum.CONSULTA_SUSPENSION.name())
                .antMatchers(HttpMethod.POST,
                        new StringBuilder(BEURI.API).append(BEURI.CC.CONTROLLER_CC_ABONADOSERVICIO).append("/suspension/search").toString())
                .hasAuthority(GosPermisosEnum.CONSULTA_SUSPENSION.name())

                .antMatchers(HttpMethod.PUT,
                        new StringBuilder(BEURI.API).append(BEURI.CC.CONTROLLER_CC_ABONADOSERVICIO).append("/suspension").toString())
                .hasAuthority(GosPermisosEnum.EDITAR_SUSPENSION.name())
                .antMatchers(HttpMethod.DELETE,
                        new StringBuilder(BEURI.API).append(BEURI.CC.CONTROLLER_CC_ABONADOSERVICIO).append("/suspension/*/*").toString())
                .hasAuthority(GosPermisosEnum.ELIMINAR_SUSPENSION.name())

                .antMatchers(HttpMethod.POST, new StringBuilder(BEURI.API).append(BEURI.CC.CONTROLLER_CC_ABONADOSERVICIO).append("/").toString())
                .hasAuthority(GosPermisosEnum.EDITAR_ABONADO.name())
                .antMatchers(HttpMethod.PUT, new StringBuilder(BEURI.API).append(BEURI.CC.CONTROLLER_CC_ABONADOSERVICIO).append("/").toString())
                .hasAuthority(GosPermisosEnum.EDITAR_ABONADO.name())
                .antMatchers(HttpMethod.DELETE,
                        new StringBuilder(BEURI.API).append(BEURI.CC.CONTROLLER_CC_ABONADOSERVICIO).append("/*/*/*").toString())
                .hasAuthority(GosPermisosEnum.EDITAR_ABONADO.name())
                .antMatchers(new StringBuilder(BEURI.API).append(BEURI.CC.CONTROLLER_CC_ABONADOSERVICIO).append("/**").toString())
                .hasAuthority(GosPermisosEnum.CONSULTA_ABONADO.name())

                // ControllerCCAbonadoArticulo
                .antMatchers(HttpMethod.POST, new StringBuilder(BEURI.API).append(BEURI.CC.CONTROLLER_CC_ABONADOARTICULO).append("/").toString())
                .hasAuthority(GosPermisosEnum.EDITAR_ABONADO.name())
                .antMatchers(HttpMethod.PUT, new StringBuilder(BEURI.API).append(BEURI.CC.CONTROLLER_CC_ABONADOARTICULO).append("/").toString())
                .hasAuthority(GosPermisosEnum.EDITAR_ABONADO.name())
                .antMatchers(HttpMethod.DELETE,
                        new StringBuilder(BEURI.API).append(BEURI.CC.CONTROLLER_CC_ABONADOARTICULO).append("/*/*/*").toString())
                .hasAuthority(GosPermisosEnum.EDITAR_ABONADO.name())
                .antMatchers(new StringBuilder(BEURI.API).append(BEURI.CC.CONTROLLER_CC_ABONADOARTICULO).append("/**").toString())
                .hasAuthority(GosPermisosEnum.CONSULTA_ABONADO.name())

                // ControllerCCAbonadoAtributo
                .antMatchers(HttpMethod.POST, new StringBuilder(BEURI.API).append(BEURI.CC.CONTROLLER_CC_ABONADOATRIBUTO).append("/").toString())
                .hasAuthority(GosPermisosEnum.EDITAR_ABONADO.name())
                .antMatchers(HttpMethod.POST,
                        new StringBuilder(BEURI.API).append(BEURI.CC.CONTROLLER_CC_ABONADOATRIBUTO).append("/persistir").toString())
                .hasAuthority(GosPermisosEnum.EDITAR_ABONADO.name())
                .antMatchers(HttpMethod.PUT, new StringBuilder(BEURI.API).append(BEURI.CC.CONTROLLER_CC_ABONADOATRIBUTO).append("/").toString())
                .hasAuthority(GosPermisosEnum.EDITAR_ABONADO.name())
                .antMatchers(HttpMethod.DELETE, new StringBuilder(BEURI.API).append(BEURI.CC.CONTROLLER_CC_ABONADOATRIBUTO).append("/*/*").toString())
                .hasAuthority(GosPermisosEnum.EDITAR_ABONADO.name())
                .antMatchers(new StringBuilder(BEURI.API).append(BEURI.CC.CONTROLLER_CC_ABONADOATRIBUTO).append("/**").toString())
                .hasAuthority(GosPermisosEnum.CONSULTA_ABONADO.name())

                // ControllerCCAbonadoConsumoMinimo
                .antMatchers(HttpMethod.POST, new StringBuilder(BEURI.API).append(BEURI.CC.CONTROLLER_CC_ABONADOCONSUMOMINIMO).append("/").toString())
                .hasAuthority(GosPermisosEnum.EDITAR_ABONADO.name())
                .antMatchers(HttpMethod.PUT, new StringBuilder(BEURI.API).append(BEURI.CC.CONTROLLER_CC_ABONADOCONSUMOMINIMO).append("/").toString())
                .hasAuthority(GosPermisosEnum.EDITAR_ABONADO.name())
                .antMatchers(HttpMethod.DELETE,
                        new StringBuilder(BEURI.API).append(BEURI.CC.CONTROLLER_CC_ABONADOCONSUMOMINIMO).append("/*/*/*").toString())
                .hasAuthority(GosPermisosEnum.EDITAR_ABONADO.name())
                .antMatchers(new StringBuilder(BEURI.API).append(BEURI.CC.CONTROLLER_CC_ABONADOCONSUMOMINIMO).append("/**").toString())
                .hasAuthority(GosPermisosEnum.CONSULTA_ABONADO.name())

                // ControllerCCAbonadoObs
                .antMatchers(HttpMethod.POST, new StringBuilder(BEURI.API).append(BEURI.CC.CONTROLLER_CC_ABONADOOBS).append("/").toString())
                .hasAuthority(GosPermisosEnum.EDITAR_ABONADO.name())
                .antMatchers(HttpMethod.PUT, new StringBuilder(BEURI.API).append(BEURI.CC.CONTROLLER_CC_ABONADOOBS).append("/").toString())
                .hasAuthority(GosPermisosEnum.EDITAR_ABONADO.name())
                .antMatchers(HttpMethod.DELETE, new StringBuilder(BEURI.API).append(BEURI.CC.CONTROLLER_CC_ABONADOOBS).append("/*").toString())
                .hasAuthority(GosPermisosEnum.EDITAR_ABONADO.name())
                .antMatchers(new StringBuilder(BEURI.API).append(BEURI.CC.CONTROLLER_CC_ABONADOOBS).append("/**").toString())
                .hasAuthority(GosPermisosEnum.CONSULTA_ABONADO.name())

                // ControllerCCAbonadosDescTarif
                .antMatchers(HttpMethod.POST, new StringBuilder(BEURI.API).append(BEURI.CC.CONTROLLER_CC_ABONADOSDESCTARIF).append("/").toString())
                .hasAuthority(GosPermisosEnum.EDITAR_ABONADO.name())
                .antMatchers(HttpMethod.PUT, new StringBuilder(BEURI.API).append(BEURI.CC.CONTROLLER_CC_ABONADOSDESCTARIF).append("/").toString())
                .hasAuthority(GosPermisosEnum.EDITAR_ABONADO.name())
                .antMatchers(HttpMethod.DELETE,
                        new StringBuilder(BEURI.API).append(BEURI.CC.CONTROLLER_CC_ABONADOSDESCTARIF).append("/*/*/*").toString())
                .hasAuthority(GosPermisosEnum.EDITAR_ABONADO.name())
                .antMatchers(new StringBuilder(BEURI.API).append(BEURI.CC.CONTROLLER_CC_ABONADOSDESCTARIF).append("/**").toString())
                .hasAuthority(GosPermisosEnum.CONSULTA_ABONADO.name())

                // ControllerCCIVAlmacen
                .antMatchers(HttpMethod.POST, "/api/app/cc/iv-almacen/").hasAuthority(GosPermisosEnum.ALTA_ALMACEN.name())
                .antMatchers(HttpMethod.PUT, "/api/app/cc/iv-almacen/").hasAuthority(GosPermisosEnum.EDITAR_ALMACEN.name())
                .antMatchers(HttpMethod.DELETE, "/api/app/cc/iv-almacen/*").hasAuthority(GosPermisosEnum.ELIMINAR_ALMACEN.name())
                .antMatchers("/api/app/cc/iv-almacen/**").hasAuthority(GosPermisosEnum.CONSULTA_ALMACEN.name())

                // ControllerCCIVArticulo
                .antMatchers(HttpMethod.POST, "/api/app/cc/iv-articulo/").hasAuthority(GosPermisosEnum.ALTA_ARTICULO.name())
                .antMatchers(HttpMethod.PUT, "/api/app/cc/iv-articulo/").hasAuthority(GosPermisosEnum.EDITAR_ARTICULO.name())
                .antMatchers(HttpMethod.DELETE, "/api/app/cc/iv-articulo/*").hasAuthority(GosPermisosEnum.ELIMINAR_ARTICULO.name())
                .antMatchers("/api/app/cc/iv-articulo/**").hasAuthority(GosPermisosEnum.CONSULTA_ARTICULO.name())

                // ControllerCCIVCATArticulos
                .antMatchers(HttpMethod.POST, "/api/app/cc/iv-cat-articulos/").hasAuthority(GosPermisosEnum.ALTA_ARTICULO.name())
                .antMatchers(HttpMethod.PUT, "/api/app/cc/iv-cat-articulos/").hasAuthority(GosPermisosEnum.EDITAR_ARTICULO.name())
                .antMatchers(HttpMethod.DELETE, "/api/app/cc/iv-cat-articulos/*").hasAuthority(GosPermisosEnum.ELIMINAR_ARTICULO.name())
                .antMatchers("/api/app/cc/iv-cat-articulos/**").hasAuthority(GosPermisosEnum.CONSULTA_ARTICULO.name())

                // ControllerCCIVCTO
                .antMatchers(HttpMethod.POST, "/api/app/cc/iv-cto/").hasAuthority(GosPermisosEnum.MANAGER_CTO.name())
                .antMatchers(HttpMethod.PUT, "/api/app/cc/iv-cto/").hasAuthority(GosPermisosEnum.MANAGER_CTO.name())
                .antMatchers(HttpMethod.DELETE, "/api/app/cc/iv-cto/*").hasAuthority(GosPermisosEnum.MANAGER_CTO.name())

                // ControllerCCIVCTOModelo
                .antMatchers(HttpMethod.POST, "/api/app/cc/iv-cto-modelo/").hasAuthority(GosPermisosEnum.MANAGER_CTO.name())
                .antMatchers(HttpMethod.PUT, "/api/app/cc/iv-cto-modelo/").hasAuthority(GosPermisosEnum.MANAGER_CTO.name())
                .antMatchers(HttpMethod.DELETE, "/api/app/cc/iv-cto-modelo/*").hasAuthority(GosPermisosEnum.MANAGER_CTO.name())

                // ControllerCCIVCTOTipoInstalacion
                .antMatchers(HttpMethod.POST, "/api/app/cc/iv-cto-tipo-instalacion/").hasAuthority(GosPermisosEnum.MANAGER_CTO.name())
                .antMatchers(HttpMethod.PUT, "/api/app/cc/iv-cto-tipo-instalacion/").hasAuthority(GosPermisosEnum.MANAGER_CTO.name())
                .antMatchers(HttpMethod.DELETE, "/api/app/cc/iv-cto-tipo-instalacion/*").hasAuthority(GosPermisosEnum.MANAGER_CTO.name())

                // ControllerCCIVCTOAbonado
                .antMatchers(HttpMethod.POST, "/api/app/cc/iv-cto-abonado/").hasAuthority(GosPermisosEnum.EDITAR_ABONADO.name())
                .antMatchers(HttpMethod.POST, "/api/app/cc/iv-cto-abonado/saveAll").hasAuthority(GosPermisosEnum.EDITAR_ABONADO.name())
                .antMatchers(HttpMethod.PUT, "/api/app/cc/iv-cto-abonado/").hasAuthority(GosPermisosEnum.EDITAR_ABONADO.name())
                .antMatchers(HttpMethod.DELETE, "/api/app/cc/iv-cto-abonado/*/*").hasAuthority(GosPermisosEnum.EDITAR_ABONADO.name())
                .antMatchers("/api/app/cc/iv-cto-abonado/**").hasAuthority(GosPermisosEnum.CONSULTA_ABONADO.name())

                // ControllerCCIVProveedor
                .antMatchers(HttpMethod.POST, "/api/app/cc/iv-proveedor/").hasAuthority(GosPermisosEnum.ALTA_PROVEEDOR.name())
                .antMatchers(HttpMethod.PUT, "/api/app/cc/iv-proveedor/").hasAuthority(GosPermisosEnum.EDITAR_PROVEEDOR.name())
                .antMatchers(HttpMethod.DELETE, "/api/app/cc/iv-proveedor/*").hasAuthority(GosPermisosEnum.ELIMINAR_PROVEEDOR.name())
                .antMatchers("/api/app/cc/iv-proveedor/**").hasAuthority(GosPermisosEnum.CONSULTA_CLIENTE.name())

                // ControllerCCIVOrdenes
                .antMatchers(HttpMethod.POST, "/api/app/cc/iv-orden/")
                .hasAnyAuthority(GosPermisosEnum.ALTA_ORDEN_ALMACEN.name(), GosPermisosEnum.ALTA_ORDEN_PROVEEDOR.name())
                .antMatchers(HttpMethod.PUT, "/api/app/cc/iv-orden/").hasAuthority(GosPermisosEnum.EDITAR_ORDEN.name())
                .antMatchers("/api/app/cc/iv-orden/**").hasAuthority(GosPermisosEnum.CONSULTA_CLIENTE.name())

                // ControllerCCIVOrdenesLista
                .antMatchers(HttpMethod.POST, "/api/app/cc/iv-orden-lista/")
                .hasAnyAuthority(GosPermisosEnum.ALTA_ORDEN_ALMACEN.name(), GosPermisosEnum.ALTA_ORDEN_PROVEEDOR.name())
                .antMatchers(HttpMethod.PUT, "/api/app/cc/iv-orden-lista/").hasAuthority(GosPermisosEnum.EDITAR_ORDEN.name())
                .antMatchers(HttpMethod.DELETE, "/api/app/cc/iv-orden-lista/*/*").hasAuthority(GosPermisosEnum.EDITAR_ORDEN.name())
                .antMatchers("/api/app/cc/iv-orden-lista/**").hasAuthority(GosPermisosEnum.CONSULTA_CLIENTE.name())

                // ControllerCCIVStock
                .antMatchers(HttpMethod.POST, "/api/app/cc/iv-stock/").hasAuthority(GosPermisosEnum.GESTION_STOCK.name())
                .antMatchers(HttpMethod.PUT, "/api/app/cc/iv-stock/").hasAuthority(GosPermisosEnum.GESTION_STOCK.name())
                .antMatchers(HttpMethod.DELETE, "/api/app/cc/iv-stock/*/*").hasAuthority(GosPermisosEnum.GESTION_STOCK.name())
                .antMatchers("/api/app/cc/iv-stock/**").hasAuthority(GosPermisosEnum.CONSULTA_CLIENTE.name())

                // ControllerCCIVStocksAtributos
                .antMatchers(HttpMethod.POST, "/api/app/cc/iv-stock-atributos/").hasAuthority(GosPermisosEnum.GESTION_STOCK.name())
                .antMatchers(HttpMethod.PUT, "/api/app/cc/iv-stock-atributos/").hasAuthority(GosPermisosEnum.GESTION_STOCK.name())
                .antMatchers(HttpMethod.DELETE, "/api/app/cc/iv-stock-atributos/*/*/*").hasAuthority(GosPermisosEnum.GESTION_STOCK.name())
                .antMatchers("/api/app/cc/iv-stock-atributos/**").hasAuthority(GosPermisosEnum.CONSULTA_CLIENTE.name())

                // ControllerCCPenalizacion
                .antMatchers(HttpMethod.POST, "/api/app/cc/penalizacion/").hasAuthority(GosPermisosEnum.MANAGER_PENALIZACIONES.name())
                .antMatchers(HttpMethod.PUT, "/api/app/cc/penalizacion/").hasAuthority(GosPermisosEnum.MANAGER_PENALIZACIONES.name())
                .antMatchers(HttpMethod.DELETE, "/api/app/cc/penalizacion/*").hasAuthority(GosPermisosEnum.MANAGER_PENALIZACIONES.name())
                .antMatchers("/api/app/cc/penalizacion/**").hasAuthority(GosPermisosEnum.CONSULTA_CLIENTE.name())

                // ControllerCCPenalizacionAbonado
                .antMatchers(HttpMethod.POST, "/api/app/cc/penalizacion-abonado/").hasAuthority(GosPermisosEnum.EDITAR_ABONADO.name())
                .antMatchers(HttpMethod.PUT, "/api/app/cc/penalizacion-abonado/").hasAuthority(GosPermisosEnum.EDITAR_ABONADO.name())
                .antMatchers(HttpMethod.DELETE, "/api/app/cc/penalizacion-abonado/*").hasAuthority(GosPermisosEnum.EDITAR_ABONADO.name())
                .antMatchers("/api/app/cc/penalizacion-abonado/**").hasAuthority(GosPermisosEnum.CONSULTA_ABONADO.name())

                // ControllerCCLog
                .antMatchers(HttpMethod.POST, "/api/app/cc/log/").hasAuthority(GosPermisosEnum.EDITAR_CLIENTE.name());

        // # CO GESTION COBROS ###########################################################
        registry

                // ControllerCOCajas
                .antMatchers(HttpMethod.POST, "/api/app/co/caja/").hasAuthority(GosPermisosEnum.GESTION_CAJAS.name())
                .antMatchers(HttpMethod.PUT, "/api/app/co/caja/").hasAuthority(GosPermisosEnum.GESTION_CAJAS.name())
                .antMatchers(HttpMethod.DELETE, "/api/app/co/caja/*").hasAuthority(GosPermisosEnum.GESTION_CAJAS.name())
                .antMatchers("/api/app/co/caja/**").hasAnyAuthority(GosPermisosEnum.CAJA.name(), GosPermisosEnum.GESTION_CAJAS.name())

                // ControllerCOCajaUsuario
                .antMatchers(HttpMethod.POST, "/api/app/co/caja-usuario/").hasAuthority(GosPermisosEnum.GESTION_CAJAS.name())
                .antMatchers(HttpMethod.PUT, "/api/app/co/caja-usuario/").hasAuthority(GosPermisosEnum.GESTION_CAJAS.name())
                .antMatchers(HttpMethod.DELETE, "/api/app/co/caja-usuario/").hasAuthority(GosPermisosEnum.GESTION_CAJAS.name())
                .antMatchers("/api/app/co/caja-usuario/**").hasAnyAuthority(GosPermisosEnum.CAJA.name(), GosPermisosEnum.GESTION_CAJAS.name())

                // ControllerCOCabecerasCaja
                .antMatchers(HttpMethod.POST, "/api/app/co/cabeceras-caja/").hasAuthority(GosPermisosEnum.CAJA.name())
                .antMatchers(HttpMethod.POST, "/api/app/co/cabeceras-caja/cerrarCaja").hasAuthority(GosPermisosEnum.CAJA.name())
                .antMatchers(HttpMethod.PUT, "/api/app/co/cabeceras-caja/").hasAuthority(GosPermisosEnum.CAJA.name())
                .antMatchers(HttpMethod.DELETE, "/api/app/co/cabeceras-caja/").hasAuthority(GosPermisosEnum.GESTION_CAJAS.name())
                .antMatchers("/api/app/co/cabeceras-caja/**").hasAnyAuthority(GosPermisosEnum.CAJA.name(), GosPermisosEnum.GESTION_CAJAS.name())

                // ControllerCOOperacionesCaja
                .antMatchers(HttpMethod.POST, "/api/app/co/operaciones-caja/").hasAuthority(GosPermisosEnum.CAJA.name())
                .antMatchers(HttpMethod.POST, "/api/app/co/operaciones-caja/calcularTotalEnCaja").hasAuthority(GosPermisosEnum.CAJA.name())
                .antMatchers(HttpMethod.PUT, "/api/app/co/operaciones-caja/").hasAuthority(GosPermisosEnum.CAJA.name())
                .antMatchers(HttpMethod.DELETE, "/api/aapp/co/operaciones-caja/").hasAuthority(GosPermisosEnum.GESTION_CAJAS.name())
                .antMatchers("/api/app/co/operaciones-caja/**").hasAnyAuthority(GosPermisosEnum.CAJA.name(), GosPermisosEnum.GESTION_CAJAS.name())

                // ControllerCOConceptosCaja
                .antMatchers(HttpMethod.POST, "/api/app/co/conceptos-caja/").hasAuthority(GosPermisosEnum.GESTION_CAJAS.name())
                .antMatchers(HttpMethod.PUT, "/api/app/co/conceptos-caja/").hasAuthority(GosPermisosEnum.GESTION_CAJAS.name())
                .antMatchers(HttpMethod.DELETE, "/api/app/co/conceptos-caja/*").hasAuthority(GosPermisosEnum.GESTION_CAJAS.name())
                .antMatchers("/api/app/co/conceptos-caja/**").hasAnyAuthority(GosPermisosEnum.CAJA.name(), GosPermisosEnum.GESTION_CAJAS.name())

                // ControllerCOArqueos
                .antMatchers(HttpMethod.POST, "/api/app/co/arqueo/").hasAuthority(GosPermisosEnum.GESTION_CAJAS.name())
                .antMatchers(HttpMethod.PUT, "/api/app/co/arqueo/").hasAuthority(GosPermisosEnum.GESTION_CAJAS.name())
                .antMatchers(HttpMethod.DELETE, "/api/app/co/arqueo/*").hasAuthority(GosPermisosEnum.GESTION_CAJAS.name())
                .antMatchers("/api/app/co/arqueo/**").hasAnyAuthority(GosPermisosEnum.CAJA.name(), GosPermisosEnum.GESTION_CAJAS.name())

                // ControllerCOCollection
                .antMatchers(HttpMethod.POST, "/api/app/co/collection/desaplicar-pago").hasAuthority(GosPermisosEnum.DESAPLICAR_FACTURA.name())
                .antMatchers(HttpMethod.POST, "/api/app/co/collection/refinanciar-deuda").hasAuthority(GosPermisosEnum.REFINANCIAR_DEUDA.name())
                .antMatchers(HttpMethod.POST, "/api/app/co/collection/pagar-deuda").hasAuthority(GosPermisosEnum.PAGO_MANUAL.name())
                .antMatchers(HttpMethod.POST, "/api/app/co/collection/ingreso-a-cuenta").hasAuthority(GosPermisosEnum.INGRESO_A_CUENTA.name())
                .antMatchers(HttpMethod.POST, "/api/app/co/collection/amortizar").hasAuthority(GosPermisosEnum.AMORTIZAR.name())
                .antMatchers("/api/app/co/collection/**").hasAnyAuthority(GosPermisosEnum.GESTION_COBROS.name())

                // ControllerCOCartera
                .antMatchers(HttpMethod.POST, "/api/app/co/cartera/").hasAuthority(GosPermisosEnum.GESTION_COBROS.name())
                .antMatchers(HttpMethod.PUT, "/api/app/co/cartera/").hasAuthority(GosPermisosEnum.GESTION_COBROS.name())
                .antMatchers(HttpMethod.PUT, "/api/app/co/cartera/updateCSBExtra").hasAuthority(GosPermisosEnum.GESTION_COBROS.name())
                .antMatchers(HttpMethod.PUT, "/api/app/co/cartera/cambiarSistemaPago").hasAuthority(GosPermisosEnum.GESTION_COBROS.name())
                .antMatchers(HttpMethod.DELETE, "/api/app/co/cartera/*").hasAuthority(GosPermisosEnum.GESTION_COBROS.name())
                .antMatchers("/api/app/co/cartera/**")
                .hasAnyAuthority(GosPermisosEnum.GESTION_COBROS.name(), GosPermisosEnum.CONSULTA_GESTION_COBROS.name())

                // ControllerCOIntroCartera
                .antMatchers(HttpMethod.POST, "/api/app/co/intro-cartera/").hasAuthority(GosPermisosEnum.GESTION_COBROS.name())
                .antMatchers(HttpMethod.PUT, "/api/app/co/intro-cartera/").hasAuthority(GosPermisosEnum.GESTION_COBROS.name())
                .antMatchers(HttpMethod.DELETE, "/api/app/co/intro-cartera/*").hasAuthority(GosPermisosEnum.GESTION_COBROS.name())
                .antMatchers("/api/app/co/intro-cartera/**")
                .hasAnyAuthority(GosPermisosEnum.GESTION_COBROS.name(), GosPermisosEnum.CONSULTA_GESTION_COBROS.name())

                // ControllerCOCancelado
                .antMatchers(HttpMethod.POST, "/api/app/co/cancelado/").hasAuthority(GosPermisosEnum.GESTION_COBROS.name())
                .antMatchers(HttpMethod.PUT, "/api/app/co/cancelado/").hasAuthority(GosPermisosEnum.GESTION_COBROS.name())
                .antMatchers(HttpMethod.DELETE, "/api/app/co/cancelado/").hasAuthority(GosPermisosEnum.GESTION_COBROS.name())
                .antMatchers(HttpMethod.DELETE, "/api/app/co/cancelado/*").hasAuthority(GosPermisosEnum.GESTION_COBROS.name())
                .antMatchers("/api/app/co/cancelado/**")
                .hasAnyAuthority(GosPermisosEnum.GESTION_COBROS.name(), GosPermisosEnum.CONSULTA_GESTION_COBROS.name())

                // ControllerCOConcepto
                .antMatchers(HttpMethod.POST, "/api/app/co/concepto/").hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())
                .antMatchers(HttpMethod.PUT, "/api/app/co/concepto/").hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())
                .antMatchers(HttpMethod.DELETE, "/api/app/co/concepto/*").hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                // ControllerCOCtasPagos
                .antMatchers(HttpMethod.POST, "/api/app/co/ctas-pagos/").hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())
                .antMatchers(HttpMethod.PUT, "/api/app/co/ctas-pagos/").hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())
                .antMatchers(HttpMethod.DELETE, "/api/app/co/ctas-pagos/*").hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                // ControllerCOFormaPago
                .antMatchers(HttpMethod.POST, "/api/app/co/forma-pago/").hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())
                .antMatchers(HttpMethod.PUT, "/api/app/co/forma-pago/").hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())
                .antMatchers(HttpMethod.DELETE, "/api/app/co/forma-pago/*").hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                // ControllerCOMotivosDev
                .antMatchers(HttpMethod.POST, "/api/app/co/motivos-devolucion/").hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())
                .antMatchers(HttpMethod.PUT, "/api/app/co/motivos-devolucion/").hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())
                .antMatchers(HttpMethod.DELETE, "/api/app/co/motivos-devolucion/*").hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                // ControllerCOReferenciasRemesas
                .antMatchers(HttpMethod.POST, "/api/app/co/referencias-remesas/").hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())
                .antMatchers(HttpMethod.PUT, "/api/app/co/referencias-remesas/").hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())
                .antMatchers(HttpMethod.DELETE, "/api/app/co/referencias-remesas/*").hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                // ControllerCOPasarelaPago
                .antMatchers("/api/app/co/pasarela-pago/**").hasAuthority(GosPermisosEnum.PASARELA_PAGO.name())

                // ControllerCOCobros
                .antMatchers(HttpMethod.POST, "/api/app/co/cobros/cargos-en-tarjeta").hasAuthority(GosPermisosEnum.CARGOS_EN_TARJETA.name())
                .antMatchers("/api/app/co/cobros/**")
                .hasAnyAuthority(GosPermisosEnum.GESTION_COBROS.name(), GosPermisosEnum.CONSULTA_GESTION_COBROS.name());

        // # MK CLIENTE POTENCIAL ###########################################################
        registry

                // ControllerMKPaquetes
                .antMatchers(HttpMethod.POST, "/api/app/mk/paquetes/").hasAuthority(GosPermisosEnum.CREAR_PAQUETE.name())
                .antMatchers(HttpMethod.PUT, "/api/app/mk/paquetes/").hasAuthority(GosPermisosEnum.MODIFICAR_PAQUETE.name())
                .antMatchers(HttpMethod.DELETE, "/api/app/mk/paquetes/*").hasAuthority(GosPermisosEnum.ELIMINAR_PAQUETE.name())
                .antMatchers("/api/app/mk/paquetes/**").hasAuthority(GosPermisosEnum.CONSULTA_PAQUETE.name())

                // ControllerMKPaqueteCatCliente
                .antMatchers(HttpMethod.POST, "/api/app/mk/paquetes-cat-cliente/").hasAuthority(GosPermisosEnum.MODIFICAR_PAQUETE.name())
                .antMatchers(HttpMethod.PUT, "/api/app/mk/paquetes-cat-cliente/").hasAuthority(GosPermisosEnum.MODIFICAR_PAQUETE.name())
                .antMatchers(HttpMethod.DELETE, "/api/app/mk/paquetes-cat-cliente/*").hasAuthority(GosPermisosEnum.MODIFICAR_PAQUETE.name())
                .antMatchers("/api/app/mk/paquetes-cat-cliente/**").hasAuthority(GosPermisosEnum.CONSULTA_PAQUETE.name())

                // ControllerMKPaqueteAgrupaciones
                .antMatchers(HttpMethod.POST, "/api/app/mk/paquetes-agrupaciones/").hasAuthority(GosPermisosEnum.MODIFICAR_PAQUETE.name())
                .antMatchers(HttpMethod.PUT, "/api/app/mk/paquetes-agrupaciones/").hasAuthority(GosPermisosEnum.MODIFICAR_PAQUETE.name())
                .antMatchers(HttpMethod.DELETE, "/api/app/mk/paquetes-agrupaciones/*").hasAuthority(GosPermisosEnum.MODIFICAR_PAQUETE.name())
                .antMatchers("/api/app/mk/paquetes-agrupaciones/**").hasAuthority(GosPermisosEnum.CONSULTA_PAQUETE.name())

                // ControllerMKPaqueteGRPImpresion
                .antMatchers(HttpMethod.POST, "/api/app/mk/paquetes-grp-impresion/").hasAuthority(GosPermisosEnum.MODIFICAR_PAQUETE.name())
                .antMatchers(HttpMethod.PUT, "/api/app/mk/paquetes-grp-impresion/").hasAuthority(GosPermisosEnum.MODIFICAR_PAQUETE.name())
                .antMatchers(HttpMethod.DELETE, "/api/app/mk/paquetes-grp-impresion/*").hasAuthority(GosPermisosEnum.MODIFICAR_PAQUETE.name())
                .antMatchers("/api/app/mk/paquetes-grp-impresion/**").hasAuthority(GosPermisosEnum.CONSULTA_PAQUETE.name())

                // ControllerMKPaqueteServicio
                .antMatchers(HttpMethod.POST, "/api/app/mk/paquete-servicio/").hasAuthority(GosPermisosEnum.MODIFICAR_PAQUETE.name())
                .antMatchers(HttpMethod.PUT, "/api/app/mk/paquete-servicio/").hasAuthority(GosPermisosEnum.MODIFICAR_PAQUETE.name())
                .antMatchers(HttpMethod.DELETE, "/api/app/mk/paquete-servicio/*").hasAuthority(GosPermisosEnum.MODIFICAR_PAQUETE.name())
                .antMatchers("/api/app/mk/paquete-servicio/**").hasAuthority(GosPermisosEnum.CONSULTA_PAQUETE.name())

                // ControllerPRServicioGolix
                .antMatchers(HttpMethod.POST, new StringBuilder(BEURI.API).append(BEURI.PR.CONTROLLER_PR_SERVICIO_GOLIX).append("/").toString())
                .hasAuthority(GosPermisosEnum.MODIFICAR_PAQUETE.name())
                .antMatchers(HttpMethod.PUT, new StringBuilder(BEURI.API).append(BEURI.PR.CONTROLLER_PR_SERVICIO_GOLIX).append("/").toString())
                .hasAuthority(GosPermisosEnum.MODIFICAR_PAQUETE.name())
                .antMatchers(HttpMethod.DELETE, new StringBuilder(BEURI.API).append(BEURI.PR.CONTROLLER_PR_SERVICIO_GOLIX).append("/*").toString())
                .hasAuthority(GosPermisosEnum.MODIFICAR_PAQUETE.name())
                .antMatchers(new StringBuilder(BEURI.API).append(BEURI.PR.CONTROLLER_PR_SERVICIO_GOLIX).append("/**").toString())
                .hasAuthority(GosPermisosEnum.CONSULTA_PAQUETE.name())

                // ControllerMKServicios
                .antMatchers(HttpMethod.POST, "/api/app/mk/servicios/").hasAuthority(GosPermisosEnum.CREAR_SERVICIO.name())
                .antMatchers(HttpMethod.PUT, "/api/app/mk/servicios/").hasAuthority(GosPermisosEnum.MODIFICAR_SERVICIO.name())
                .antMatchers(HttpMethod.DELETE, "/api/app/mk/servicios/*").hasAuthority(GosPermisosEnum.ELIMINAR_SERVICIO.name())
                .antMatchers("/api/app/mk/servicios/**").hasAuthority(GosPermisosEnum.CONSULTA_SERVICIOS.name())

                // ControllerMKAgrupaciones
                .antMatchers(HttpMethod.POST, "/api/app/mk/agrupaciones/").hasAuthority(GosPermisosEnum.MODIFICAR_DESCUENTO_COMERCIAL.name())
                .antMatchers(HttpMethod.PUT, "/api/app/mk/agrupaciones/").hasAuthority(GosPermisosEnum.MODIFICAR_DESCUENTO_COMERCIAL.name())
                .antMatchers(HttpMethod.PUT, "/api/app/mk/agrupaciones/aplicarModificaciones")
                .hasAuthority(GosPermisosEnum.MODIFICAR_DESCUENTO_COMERCIAL.name()).antMatchers(HttpMethod.DELETE, "/api/app/mk/agrupaciones/*")
                .hasAuthority(GosPermisosEnum.MODIFICAR_DESCUENTO_COMERCIAL.name())
                // .antMatchers("/api/app/mk/agrupaciones/**").hasAuthority(GosPermisosEnum.CONSULTA_SERVICIOS.name())

                // ControllerMKGRPServicio
                .antMatchers(HttpMethod.POST, "/api/app/mk/grp-servicio/").hasAuthority(GosPermisosEnum.MODIFICAR_SERVICIO.name())
                .antMatchers(HttpMethod.PUT, "/api/app/mk/grp-servicio/").hasAuthority(GosPermisosEnum.MODIFICAR_SERVICIO.name())
                .antMatchers(HttpMethod.DELETE, "/api/app/mk/grp-servicio/*").hasAuthority(GosPermisosEnum.MODIFICAR_SERVICIO.name())

                // ControllerMKCuadranteDescuento
                .antMatchers(HttpMethod.POST, "/api/app/mk/cuadrante-descuento/").hasAuthority(GosPermisosEnum.MODIFICAR_DESCUENTO_COMERCIAL.name())
                .antMatchers(HttpMethod.PUT, "/api/app/mk/cuadrante-descuento/").hasAuthority(GosPermisosEnum.MODIFICAR_DESCUENTO_COMERCIAL.name())
                .antMatchers("/api/app/mk/cuadrante-descuento/**").hasAuthority(GosPermisosEnum.MODIFICAR_DESCUENTO_COMERCIAL.name())

                // ControllerMKComercial
                .antMatchers(HttpMethod.POST, "/api/app/mk/comercial/").hasAuthority(GosPermisosEnum.ALTA_COMERCIAL.name())
                .antMatchers(HttpMethod.PUT, "/api/app/mk/comercial/").hasAuthority(GosPermisosEnum.EDITAR_COMERCIAL.name())
                .antMatchers(HttpMethod.DELETE, "/api/app/mk/comercial/*").hasAuthority(GosPermisosEnum.ELIMINAR_COMERCIAL.name())

                // ControllerMKGRPServicioConcepto
                .antMatchers(HttpMethod.POST, "/api/app/mk/grp-servicio-concepto/").hasAuthority(GosPermisosEnum.MODIFICAR_SERVICIO.name())
                .antMatchers(HttpMethod.PUT, "/api/app/mk/grp-servicio-concepto/").hasAuthority(GosPermisosEnum.MODIFICAR_SERVICIO.name())
                .antMatchers(HttpMethod.DELETE, "/api/app/mk/grp-servicio-concepto/*").hasAuthority(GosPermisosEnum.MODIFICAR_SERVICIO.name());
        // .antMatchers("/api/app/mk/comercial/**").hasAuthority(GosPermisosEnum.CONSULTA_C.name())

        // # CL CLIENTE POTENCIAL ###########################################################
        registry

                // ControllerCLPantalla
                .antMatchers(HttpMethod.POST, "/api/app/cl/pantalla/").hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())
                .antMatchers(HttpMethod.PUT, "/api/app/cl/pantalla/").hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())
                .antMatchers(HttpMethod.DELETE, "/api/app/cl/pantalla/*").hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())
                .antMatchers("/api/app/cl/pantalla/**").hasAnyAuthority(GosPermisosEnum.ASISTENTE_CALL_CENTER.name())

                // ControllerCLAsistente
                .antMatchers(HttpMethod.POST, "/api/app/cl/asistente/").hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())
                .antMatchers(HttpMethod.PUT, "/api/app/cl/asistente/").hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())
                .antMatchers(HttpMethod.PUT, "/api/app/cl/asistente/actualizarPantallaInicio").hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())
                .antMatchers(HttpMethod.DELETE, "/api/app/cl/asistente/*").hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())
                .antMatchers("/api/app/cl/asistente/**").hasAnyAuthority(GosPermisosEnum.ASISTENTE_CALL_CENTER.name())

                // ControllerCLAsistenteAsignaciones
                .antMatchers(HttpMethod.POST, "/api/app/cl/asistente-asignaciones/").hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())
                .antMatchers(HttpMethod.PUT, "/api/app/cl/asistente-asignaciones/").hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())
                .antMatchers(HttpMethod.DELETE, "/api/app/cl/asistente-asignaciones/*").hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())
                .antMatchers(HttpMethod.DELETE, "/api/app/cl/asistente-asignaciones/*/*").hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())
                .antMatchers("/api/app/cl/asistente-asignaciones/**").hasAnyAuthority(GosPermisosEnum.ASISTENTE_CALL_CENTER.name())

                // ControllerCLAccionAsignaciones
                .antMatchers(HttpMethod.POST, "/api/app/cl/accion-asignaciones/").hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())
                .antMatchers(HttpMethod.PUT, "/api/app/cl/accion-asignaciones/").hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())
                .antMatchers(HttpMethod.DELETE, "/api/app/cl/accion-asignaciones/*").hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())
                .antMatchers(HttpMethod.DELETE, "/api/app/cl/accion-asignaciones/*/*").hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())
                .antMatchers("/api/app/cl/accion-asignaciones/**").hasAnyAuthority(GosPermisosEnum.ASISTENTE_CALL_CENTER.name())

                // ControllerCLBlackList
                .antMatchers(HttpMethod.POST, "/api/app/cl/blacklist/").hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())
                .antMatchers(HttpMethod.PUT, "/api/app/cl/blacklist/").hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())
                .antMatchers(HttpMethod.DELETE, "/api/app/cl/blacklist/*").hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())
                .antMatchers("/api/app/cl/blacklist/**")
                .hasAnyAuthority(GosPermisosEnum.CONSULTA_CLIENTE.name(), GosPermisosEnum.ASISTENTE_CALL_CENTER.name());

        // # RE INFORMES ###########################################################
        registry
                // ControllerGEQuery
                .antMatchers(HttpMethod.POST, "/api/app/ge/query/").hasAuthority(GosPermisosEnum.GESTION_INFORMES.name())
                .antMatchers(HttpMethod.PUT, "/api/app/ge/query/").hasAuthority(GosPermisosEnum.GESTION_INFORMES.name())
                .antMatchers(HttpMethod.DELETE, "/api/app/ge/query/*").hasAuthority(GosPermisosEnum.GESTION_INFORMES.name())
                .antMatchers(HttpMethod.POST, "/api/app/ge/query/execute/**").hasAuthority(GosPermisosEnum.GENERAR_INFORME.name())
                .antMatchers(HttpMethod.POST, "/api/app/ge/query/execute-with-params/*").hasAuthority(GosPermisosEnum.GENERAR_INFORME.name())

                .antMatchers(HttpMethod.POST, "/api/app/ge/query-actions/").hasAuthority(GosPermisosEnum.GESTION_INFORMES.name())
                .antMatchers(HttpMethod.PUT, "/api/app/ge/query-actions/").hasAuthority(GosPermisosEnum.GESTION_INFORMES.name())
                .antMatchers(HttpMethod.DELETE, "/api/app/ge/query-actions/*").hasAuthority(GosPermisosEnum.GESTION_INFORMES.name())

                // ControllerGETipoQuery
                .antMatchers(HttpMethod.POST, "/api/app/ge/tipo-query/").hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())
                .antMatchers(HttpMethod.PUT, "/api/app/ge/tipo-query/").hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())
                .antMatchers(HttpMethod.DELETE, "/api/app/ge/tipo-query/*").hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                // ControllerGEQueryProcess
                .antMatchers(HttpMethod.POST, "/api/app/ge/query-process/").hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())
                .antMatchers(HttpMethod.PUT, "/api/app/ge/query-process/").hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())
                .antMatchers(HttpMethod.DELETE, "/api/app/ge/query-process/*").hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())
                .antMatchers(HttpMethod.GET, "/api/app/ge/query-process/").hasAuthority(GosPermisosEnum.EJECUCION_PROCESOS_SISTEMA.name())

                // ControllerREInformes
                .antMatchers(HttpMethod.POST, "/api/app/re/informe/").hasAuthority(GosPermisosEnum.GESTION_INFORMES.name())
                .antMatchers(HttpMethod.PUT, "/api/app/re/informe/").hasAuthority(GosPermisosEnum.GESTION_INFORMES.name())
                .antMatchers(HttpMethod.DELETE, "/api/app/re/informe/*").hasAuthority(GosPermisosEnum.GESTION_INFORMES.name())
                .antMatchers(HttpMethod.POST, "/api/app/re/informe/anadirPermiso").hasAuthority(GosPermisosEnum.GESTION_INFORMES.name())
                .antMatchers(HttpMethod.DELETE, "/api/app/re/informe/eliminarPermiso").hasAuthority(GosPermisosEnum.GESTION_INFORMES.name())

                // ControllerRETipoInforme
                .antMatchers(HttpMethod.POST, "/api/app/re/tipo-informe/").hasAuthority(GosPermisosEnum.GESTION_TIPO_INFORME.name())
                .antMatchers(HttpMethod.PUT, "/api/app/re/tipo-informe/").hasAuthority(GosPermisosEnum.GESTION_TIPO_INFORME.name())
                .antMatchers(HttpMethod.DELETE, "/api/app/re/tipo-informe/*").hasAuthority(GosPermisosEnum.GESTION_TIPO_INFORME.name())

                // ControllerREReporting
                .antMatchers(HttpMethod.POST, "/api/app/re/reporting/generarInforme").hasAuthority(GosPermisosEnum.GENERAR_INFORME.name())
                .antMatchers(HttpMethod.GET, "/api/app/re/reporting/generarRecibo/*").hasAuthority(GosPermisosEnum.CONSULTA_FACTURA.name())
                .antMatchers(HttpMethod.GET, "/api/app/re/reporting/generarRecibo/*/*").hasAuthority(GosPermisosEnum.CONSULTA_FACTURA.name())

                // ControllerREContratos
                .antMatchers(HttpMethod.POST, new StringBuilder(BEURI.API).append(BEURI.RE.CONTROLLER_RE_CONTRATOS).append("/").toString())
                .hasAuthority(GosPermisosEnum.CONSULTA_CLIENTE.name())

                // ControllerRESignature
                .antMatchers(HttpMethod.POST, new StringBuilder(BEURI.API).append(BEURI.RE.CONTROLLER_RE_SIGNATURE).append("/**").toString())
                .hasAuthority(GosPermisosEnum.CONSULTA_CLIENTE.name());

        // # SP INCIDENCIAS ###########################################################
        registry
                // ControllerSPAsignaciones
                .antMatchers(HttpMethod.POST, "/api/app/sp/asignacion/").hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())
                .antMatchers(HttpMethod.PUT, "/api/app/sp/asignacion/").hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())
                .antMatchers(HttpMethod.DELETE, "/api/app/sp/asignacion/*").hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())
                .antMatchers("/api/app/sp/asignacion/*").hasAuthority(GosPermisosEnum.CONSULTA_INCIDENCIAS.name())

                // ControllerSPAsignacionesUsuarios
                .antMatchers(HttpMethod.POST, "/api/app/sp/asignaciones-usuarios/").hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())
                .antMatchers(HttpMethod.PUT, "/api/app/sp/asignaciones-usuarios/").hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())
                .antMatchers(HttpMethod.DELETE, "/api/app/sp/asignaciones-usuarios/*/*").hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())
                .antMatchers("/api/app/sp/asignaciones-usuarios/**").hasAuthority(GosPermisosEnum.CONSULTA_INCIDENCIAS.name())

                // ControllerSPEstados
                .antMatchers(HttpMethod.POST, "/api/app/sp/estados/").hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())
                .antMatchers(HttpMethod.PUT, "/api/app/sp/estados/").hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())
                .antMatchers(HttpMethod.DELETE, "/api/app/sp/estados/*").hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())
                .antMatchers("/api/app/sp/estados/**").hasAuthority(GosPermisosEnum.CONSULTA_INCIDENCIAS.name())

                // ControllerSPGeoPositionPDA
                .antMatchers("/api/app/sp/geo-position-pda/**").hasAuthority(GosPermisosEnum.PDA_SEGUIMIENTO.name())

                // ControllerSPMensajes
                .antMatchers(HttpMethod.POST, "/api/app/sp/mensajes/").hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())
                .antMatchers(HttpMethod.PUT, "/api/app/sp/mensajes/").hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())
                .antMatchers(HttpMethod.DELETE, "/api/app/sp/mensajes/*").hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())
                .antMatchers("/api/app/sp/mensajes/**").hasAuthority(GosPermisosEnum.CONSULTA_INCIDENCIAS.name())

                // ControllerSPNotificaciones
                .antMatchers(HttpMethod.POST, "/api/app/sp/notificacion/").hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())
                .antMatchers(HttpMethod.PUT, "/api/app/sp/notificacion/").hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())
                .antMatchers(HttpMethod.DELETE, "/api/app/sp/notificacion/*").hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())
                .antMatchers("/api/app/sp/notificacion/**").hasAuthority(GosPermisosEnum.CONSULTA_INCIDENCIAS.name())

                // ControllerSPPDARertorno
                .antMatchers("/api/app/sp/pda-retorno/**").hasAuthority(GosPermisosEnum.CONSULTA_INCIDENCIAS.name())

                // ControllerSPPrioridades
                .antMatchers(HttpMethod.POST, "/api/app/sp/prioridad/").hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())
                .antMatchers(HttpMethod.PUT, "/api/app/sp/prioridad/").hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())
                .antMatchers(HttpMethod.DELETE, "/api/app/sp/prioridad/*").hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())
                .antMatchers("/api/app/sp/prioridad/*").hasAuthority(GosPermisosEnum.CONSULTA_INCIDENCIAS.name())

                // ControllerSPResultadoFinal
                .antMatchers(HttpMethod.POST, "/api/app/sp/resultados/").hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())
                .antMatchers(HttpMethod.PUT, "/api/app/sp/resultados/").hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())
                .antMatchers(HttpMethod.DELETE, "/api/app/sp/resultados/*").hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())
                .antMatchers("/api/app/sp/resultados/**").hasAuthority(GosPermisosEnum.CONSULTA_INCIDENCIAS.name())

                // ControllerSPTipos
                .antMatchers(HttpMethod.POST, "/api/app/sp/tipo/").hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())
                .antMatchers(HttpMethod.PUT, "/api/app/sp/tipo/").hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())
                .antMatchers(HttpMethod.DELETE, "/api/app/sp/tipo/*").hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())
                .antMatchers("/api/app/sp/tipo/**").hasAuthority(GosPermisosEnum.CONSULTA_INCIDENCIAS.name())

                // ControllerSPTrabajos
                .antMatchers(HttpMethod.POST, "/api/app/sp/trabajo/").hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())
                .antMatchers(HttpMethod.PUT, "/api/app/sp/trabajo/").hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())
                .antMatchers(HttpMethod.DELETE, "/api/app/sp/trabajo/*").hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())
                .antMatchers("/api/app/sp/trabajo/**").hasAuthority(GosPermisosEnum.CONSULTA_INCIDENCIAS.name())

                // ControllerSPPlantilla
                .antMatchers(HttpMethod.POST, "/api/app/sp/plantilla/").hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())
                .antMatchers(HttpMethod.PUT, "/api/app/sp/plantilla/").hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())
                .antMatchers(HttpMethod.DELETE, "/api/app/sp/plantilla/*").hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())
                .antMatchers("/api/app/sp/plantilla/**").hasAuthority(GosPermisosEnum.CONSULTA_INCIDENCIAS.name())

                // ControllerSPPlantillaIncidencia
                .antMatchers(HttpMethod.POST, "/api/app/sp/plantilla-incidencia/").hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())
                .antMatchers(HttpMethod.PUT, "/api/app/sp/plantilla-incidencia/").hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())
                .antMatchers(HttpMethod.DELETE, "/api/app/sp/plantilla-incidencia/*").hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())
                .antMatchers("/api/app/sp/plantilla-incidencia/**").hasAuthority(GosPermisosEnum.CONSULTA_INCIDENCIAS.name())

                // ControllerSPIncidencias
                .antMatchers(HttpMethod.POST, "/api/app/sp/incidencia/").hasAuthority(GosPermisosEnum.ALTA_INCIDENCIAS.name())
                .antMatchers(HttpMethod.PUT, "/api/app/sp/incidencia/").hasAuthority(GosPermisosEnum.EDITAR_INCIDENCIAS.name())
                .antMatchers(HttpMethod.DELETE, "/api/app/sp/incidencia/*").hasAuthority(GosPermisosEnum.ELIMINAR_INCIDENCIAS.name())
                .antMatchers("/api/app/sp/incidencia/**").hasAuthority(GosPermisosEnum.CONSULTA_INCIDENCIAS.name())

                // ControllerSPIncidenciasPasos
                .antMatchers(HttpMethod.POST, "/api/app/sp/incidencias-pasos/").hasAuthority(GosPermisosEnum.ALTA_INCIDENCIAS.name())
                .antMatchers(HttpMethod.POST, "/api/app/sp/incidencias-pasos/lanzarNotificaciones")
                .hasAuthority(GosPermisosEnum.ALTA_INCIDENCIAS.name())
                .antMatchers(HttpMethod.POST, "/api/app/sp/incidencias-pasos/lanzarNotificaciones/*")
                .hasAuthority(GosPermisosEnum.ALTA_INCIDENCIAS.name())
                .antMatchers(HttpMethod.POST, "/api/app/sp/incidencias-pasos/generarInformeNotificacion")
                .hasAuthority(GosPermisosEnum.ALTA_INCIDENCIAS.name())
                .antMatchers(HttpMethod.POST, "/api/app/sp/incidencias-pasos/envioInformeNotificacion")
                .hasAuthority(GosPermisosEnum.ALTA_INCIDENCIAS.name())

                .antMatchers(HttpMethod.POST, "/api/app/sp/incidencias-pasos/firmarIncidencia")
                .hasAuthority(GosPermisosEnum.ALTA_GESTOR_DOCUMENTAL.name()).antMatchers(HttpMethod.PUT, "/api/app/sp/incidencias-pasos/")
                .hasAuthority(GosPermisosEnum.EDITAR_INCIDENCIAS.name())
                .antMatchers(HttpMethod.PUT, "/api/app/sp/incidencias-pasos/avanzarIncidencia")
                .hasAuthority(GosPermisosEnum.EDITAR_INCIDENCIAS.name())

                .antMatchers(HttpMethod.DELETE, "/api/app/sp/incidencias-pasos/*").hasAuthority(GosPermisosEnum.ELIMINAR_INCIDENCIAS.name())
                .antMatchers("/api/app/sp/incidencias-pasos/**").hasAuthority(GosPermisosEnum.CONSULTA_INCIDENCIAS.name())

                // ControllerSPIncidenciasAtributos
                .antMatchers(HttpMethod.POST, "/api/app/sp/incidencia-atributo/")
                .hasAnyAuthority(GosPermisosEnum.ALTA_INCIDENCIAS.name(), GosPermisosEnum.EDITAR_INCIDENCIAS.name())
                .antMatchers(HttpMethod.PUT, "/api/app/sp/incidencia-atributo/").hasAnyAuthority(GosPermisosEnum.EDITAR_INCIDENCIAS.name())
                .antMatchers(HttpMethod.DELETE, "/api/app/sp/incidencia-atributo/*/*").hasAuthority(GosPermisosEnum.EDITAR_INCIDENCIAS.name())
                .antMatchers("/api/app/sp/incidencia-atributo/**").hasAuthority(GosPermisosEnum.CONSULTA_INCIDENCIAS.name())

                // ControllerSPIncidenciasAtributosMast
                .antMatchers(HttpMethod.POST, "/api/app/sp/incidencia-atributos-mast/").hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())
                .antMatchers(HttpMethod.PUT, "/api/app/sp/incidencia-atributos-mast/").hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())
                .antMatchers(HttpMethod.DELETE, "/api/app/sp/incidencia-atributos-mast/*").hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())
                .antMatchers("/api/app/sp/incidencia-atributos-mast/**").hasAuthority(GosPermisosEnum.CONSULTA_INCIDENCIAS.name())

                // ControllerSPIncidenciasFirmas
                .antMatchers(HttpMethod.POST, "/api/app/sp/incidencia-firma/")
                .hasAnyAuthority(GosPermisosEnum.ALTA_INCIDENCIAS.name(), GosPermisosEnum.EDITAR_INCIDENCIAS.name())
                .antMatchers(HttpMethod.PUT, "/api/app/sp/incidencia-firma/").hasAuthority(GosPermisosEnum.EDITAR_INCIDENCIAS.name())
                .antMatchers(HttpMethod.DELETE, "/api/app/sp/incidencia-firma/*").hasAuthority(GosPermisosEnum.EDITAR_INCIDENCIAS.name())
                .antMatchers("/api/app/sp/incidencia-firma/**").hasAuthority(GosPermisosEnum.CONSULTA_INCIDENCIAS.name());

        // # RA TELEFONIA ###########################################################
        registry
                // ControllerRAProvision
                .antMatchers("/api/app/ra/provision/**").hasAuthority(GosPermisosEnum.CONSULTA_LLAMADAS.name())

                // ControllerRAAcumulado
                .antMatchers("/api/app/ra/acumulado/**").hasAuthority(GosPermisosEnum.CONSULTA_LLAMADAS.name())

                // ControllerRALlamadas
                .antMatchers("/api/app/ra/llamadas/**").hasAuthority(GosPermisosEnum.CONSULTA_LLAMADAS.name())

                // ControllerRABolsasMinutos
                .antMatchers("/api/app/ra/bolsas-minutos/**").hasAuthority(GosPermisosEnum.CONSULTA_LLAMADAS.name())

                // ControllerRAPatDescuLlamMK
                .antMatchers(HttpMethod.POST, "/api/app/ra/pat-descu-llamada/**").hasAuthority(GosPermisosEnum.CREAR_DESCUENTO_TARIFARIO.name())
                .antMatchers("/api/app/ra/pat-descu-llamada/**").hasAuthority(GosPermisosEnum.MODIFICAR_DESCUENTO_TARIFARIO.name())

                // ControllerRAPTarifDTarifServicios
                .antMatchers(HttpMethod.POST, "/api/app/ra/ptarif-dtarif-servicios/**").hasAuthority(GosPermisosEnum.CREAR_DESCUENTO_TARIFARIO.name())
                .antMatchers("/api/app/ra/ptarif-dtarif-servicios/**").hasAuthority(GosPermisosEnum.MODIFICAR_DESCUENTO_TARIFARIO.name())

                // ControllerRABolsasMK
                .antMatchers(HttpMethod.POST, new StringBuilder(BEURI.API).append(BEURI.RA.CONTROLLER_RA_BOLSASMK).append("/**").toString())
                .hasAuthority(GosPermisosEnum.CREAR_DESCUENTO_TARIFARIO.name())
                .antMatchers(new StringBuilder(BEURI.API).append(BEURI.RA.CONTROLLER_RA_BOLSASMK).append("/**").toString())
                .hasAuthority(GosPermisosEnum.MODIFICAR_DESCUENTO_TARIFARIO.name())

                // ControllerRADescuLlamadaMK
                .antMatchers(HttpMethod.POST, new StringBuilder(BEURI.API).append(BEURI.RA.CONTROLLER_RA_DESCULLAMADAMK).append("/**").toString())
                .hasAuthority(GosPermisosEnum.CREAR_DESCUENTO_TARIFARIO.name())
                .antMatchers(new StringBuilder(BEURI.API).append(BEURI.RA.CONTROLLER_RA_DESCULLAMADAMK).append("/**").toString())
                .hasAuthority(GosPermisosEnum.MODIFICAR_DESCUENTO_TARIFARIO.name())

                // ControllerRATipValorMK
                .antMatchers(HttpMethod.POST, new StringBuilder(BEURI.API).append(BEURI.RA.CONTROLLER_RA_TIPVALOR).append("/**").toString())
                .hasAuthority(GosPermisosEnum.CREAR_DESCUENTO_TARIFARIO.name())
                .antMatchers(new StringBuilder(BEURI.API).append(BEURI.RA.CONTROLLER_RA_TIPVALOR).append("/**").toString())
                .hasAuthority(GosPermisosEnum.MODIFICAR_DESCUENTO_TARIFARIO.name())

                // ControllerRAAsigImportes
                .antMatchers(new StringBuilder(BEURI.API).append(BEURI.RA.CONTROLLER_RA_ASIG_IMPORTES).append("/**").toString())
                .hasAuthority(GosPermisosEnum.EDITAR_PLAN_TARIFARIO.name())

                // ControllerRADesFranHorAsoc
                .antMatchers(new StringBuilder(BEURI.API).append(BEURI.RA.CONTROLLER_RA_DESFRANHORASOC).append("/**").toString())
                .hasAuthority(GosPermisosEnum.EDITAR_PLAN_TARIFARIO.name())

                // ControllerRACarrier
                .antMatchers(new StringBuilder(BEURI.API).append(BEURI.RA.CONTROLLER_RA_CARRIER).append("/**").toString())
                .hasAuthority(GosPermisosEnum.EDITAR_PLAN_TARIFARIO.name())

                // ControllerRARedondeo
                .antMatchers(new StringBuilder(BEURI.API).append(BEURI.RA.CONTROLLER_RA_REDONDEO).append("/**").toString())
                .hasAuthority(GosPermisosEnum.EDITAR_PLAN_TARIFARIO.name())

                // ControllerRATipPlanTarif
                .antMatchers(new StringBuilder(BEURI.API).append(BEURI.RA.CONTROLLER_RA_TIP_PLAN_TARIF).append("/**").toString())
                .hasAuthority(GosPermisosEnum.EDITAR_PLAN_TARIFARIO.name())

                // ControllerRATipLlamada
                .antMatchers(new StringBuilder(BEURI.API).append(BEURI.RA.CONTROLLER_RA_TIPLLAMADA).append("/**").toString())
                .hasAuthority(GosPermisosEnum.EDITAR_PLAN_TARIFARIO.name())

                // ControllerRAPlanTarif
                .antMatchers(HttpMethod.POST, "/api/app/ra/plantarif/").hasAuthority(GosPermisosEnum.EDITAR_PLAN_TARIFARIO.name())
                .antMatchers(HttpMethod.POST, "/api/app/ra/plantarif/exportarPlanTarifarioCSV")
                .hasAuthority(GosPermisosEnum.EXPORTAR_PLAN_TARIFARIO.name())
                .antMatchers(HttpMethod.POST, "/api/app/ra/plantarif/exportarPlanTarifario")
                .hasAuthority(GosPermisosEnum.EXPORTAR_PLAN_TARIFARIO.name()).antMatchers(HttpMethod.PUT, "/api/app/ra/plantarif/")
                .hasAuthority(GosPermisosEnum.EDITAR_PLAN_TARIFARIO.name()).antMatchers(HttpMethod.DELETE, "/api/app/ra/plantarif/*")
                .hasAuthority(GosPermisosEnum.EDITAR_PLAN_TARIFARIO.name()).antMatchers("/api/app/ra/plantarif/**")
                .hasAnyAuthority(GosPermisosEnum.CONSULTA_ABONADO.name(), GosPermisosEnum.BUSCAR_PLAN_TARIFARIO.name())

                // ControllerRAAnomalias
                .antMatchers(HttpMethod.POST, "/api/app/ra/anomalias/prepararRetasa").hasAuthority(GosPermisosEnum.GESTIONAR_ANOMALIAS.name())
                .antMatchers(HttpMethod.GET, "/api/app/ra/anomalias/consultaAgrupadaAnomalias").hasAuthority(GosPermisosEnum.ACCESO.name())
                .antMatchers("/api/app/ra/anomalias/**").hasAuthority(GosPermisosEnum.CONSULTA_ANOMALIAS.name())

                // ControllerRAAlarma
                .antMatchers(HttpMethod.POST, "/api/app/ra/alarma/").hasAuthority(GosPermisosEnum.GESTION_ALARMAS.name())
                .antMatchers(HttpMethod.PUT, "/api/app/ra/alarma/").hasAuthority(GosPermisosEnum.GESTION_ALARMAS.name())
                .antMatchers(HttpMethod.DELETE, "/api/app/ra/alarma/*").hasAuthority(GosPermisosEnum.GESTION_ALARMAS.name())
                .antMatchers("/api/app/ra/alarma/**").hasAuthority(GosPermisosEnum.CONSULTA_CLIENTE.name())

                // ControllerRACdrClase
                .antMatchers(HttpMethod.POST, new StringBuilder(BEURI.API).append(BEURI.RA.CONTROLLER_RA_CDRCLASE).append("/cargar").toString())
                .hasAuthority(GosPermisosEnum.CARGAR_CDRS.name())
                .antMatchers(HttpMethod.POST, new StringBuilder(BEURI.API).append(BEURI.RA.CONTROLLER_RA_CDRCLASE).append("/").toString())
                .hasAuthority(GosPermisosEnum.GESTION_ALARMAS.name())
                .antMatchers(HttpMethod.PUT, new StringBuilder(BEURI.API).append(BEURI.RA.CONTROLLER_RA_CDRCLASE).append("/").toString())
                .hasAuthority(GosPermisosEnum.GESTION_ALARMAS.name())
                .antMatchers(HttpMethod.DELETE, new StringBuilder(BEURI.API).append(BEURI.RA.CONTROLLER_RA_CDRCLASE).append("/*").toString())
                .hasAuthority(GosPermisosEnum.GESTION_ALARMAS.name())
                .antMatchers(new StringBuilder(BEURI.API).append(BEURI.RA.CONTROLLER_RA_CDRCLASE).append("/**").toString())
                .hasAuthority(GosPermisosEnum.CONSULTA_CDRS_CLASES.name());

        // # PR PROVISION ###########################################################
        registry
                // ControllerPRCalix
                .antMatchers("/api/app/pr/calix/**").hasAuthority(GosPermisosEnum.CALIX.name())

                // ControllerPRFelixTemplate
                .antMatchers("/api/app/pr/felix-template/**").hasAuthority(GosPermisosEnum.ALEA_FELIX_TEMPLATE.name())

                // ControllerPRIPTV
                .antMatchers("/api/app/pr/iptv/**").hasAuthority(GosPermisosEnum.IPTV_CONSULTA.name())

                // ControllerPRSistemasProvision
                .antMatchers("/api/app/pr/sistemas-provision/**").hasAuthority(GosPermisosEnum.PROVISION.name())

                // ControllerPRSIILogManual
                .antMatchers(new StringBuilder(BEURI.API).append(BEURI.PR.CONTROLLER_PR_SIILOGMANUAL).append("/**").toString())
                .hasAuthority(GosPermisosEnum.GENERAR_MANUAL_SII.name())

                // CONTROLLER_PR_SERVICIO_MASMOVIL
                .antMatchers(new StringBuilder(BEURI.API).append(BEURI.PR.CONTROLLER_PR_SERVICIO_MASMOVIL).append("/**").toString())
                .hasAuthority(GosPermisosEnum.PROVISION.name())

                // CONTROLLER_PR_SERVICIO_PTV_ZAPI
                .antMatchers(new StringBuilder(BEURI.API).append(BEURI.PR.CONTROLLER_PR_SERVICIO_PTV_ZAPI).append("/**").toString())
                .hasAuthority(GosPermisosEnum.PROVISION.name())

                // CONTROLLER_PR_SERVICIO_FINETWORK
                .antMatchers(new StringBuilder(BEURI.API).append(BEURI.PR.CONTROLLER_PR_SERVICIO_FINETWORK).append("/**").toString())
                .hasAuthority(GosPermisosEnum.PROVISION.name())

                // CONTROLLER_PR_SERVICIO_OPENCABLE
                .antMatchers(new StringBuilder(BEURI.API).append(BEURI.PR.CONTROLLER_PR_SERVICIO_OPENCABLE).append("/**").toString())
                .hasAuthority(GosPermisosEnum.PROVISION.name())

                // CONTROLLER_PR_SERVICIO_PTV_MOVIL
                .antMatchers(new StringBuilder(BEURI.API).append(BEURI.PR.CONTROLLER_PR_SERVICIO_PTV_MOVIL).append("/**").toString())
                .hasAuthority(GosPermisosEnum.PROVISION.name())

                // CONTROLLER_PR_SERVICIO_PTV_FIJO
                .antMatchers(new StringBuilder(BEURI.API).append(BEURI.PR.CONTROLLER_PR_SERVICIO_PTV_FIJO).append("/**").toString())
                .hasAuthority(GosPermisosEnum.PROVISION.name());

        // # GE PARAMETRIZACION ###########################################################
        registry
                // ControllerGEPais
                .antMatchers(HttpMethod.POST, "/api/app/ge/direccion/pais/").hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())
                .antMatchers(HttpMethod.PUT, "/api/app/ge/direccion/pais/").hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())
                .antMatchers(HttpMethod.DELETE, "/api/app/ge/direccion/pais/*").hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                // ControllerGEProvincia
                .antMatchers(HttpMethod.POST, "/api/app/ge/direccion/provincia/").hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())
                .antMatchers(HttpMethod.PUT, "/api/app/ge/direccion/provincia/").hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())
                .antMatchers(HttpMethod.DELETE, "/api/app/ge/direccion/provincia/*").hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                // ControllerGELocalidad
                .antMatchers(HttpMethod.POST, "/api/app/ge/direccion/localidad/").hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())
                .antMatchers(HttpMethod.PUT, "/api/app/ge/direccion/localidad/").hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())
                .antMatchers(HttpMethod.DELETE, "/api/app/ge/direccion/localidad/*").hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                // ControllerGECallCalles
                .antMatchers(HttpMethod.POST, "/api/app/ge/direccion/call-calles/").hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())
                .antMatchers(HttpMethod.PUT, "/api/app/ge/direccion/call-calles/").hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())
                .antMatchers(HttpMethod.DELETE, "/api/app/ge/direccion/call-calles/").hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                // ControllerGECallejero
                .antMatchers(HttpMethod.POST, "/api/app/ge/direccion/callejero/").hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())
                .antMatchers(HttpMethod.PUT, "/api/app/ge/direccion/callejero/").hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())
                .antMatchers(HttpMethod.DELETE, "/api/app/ge/direccion/callejero/*").hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                // ControllerGEDireccion
                .antMatchers(HttpMethod.POST, "/api/app/ge/direccion/").hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())
                .antMatchers(HttpMethod.PUT, "/api/app/ge/direccion/").hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())
                .antMatchers(HttpMethod.DELETE, "/api/app/ge/direccion/*").hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                // ControllerGETipoCalle
                .antMatchers(HttpMethod.POST, "/api/app/ge/direccion/tipo-calle/").hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())
                .antMatchers(HttpMethod.PUT, "/api/app/ge/direccion/tipo-calle/").hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())
                .antMatchers(HttpMethod.DELETE, "/api/app/ge/direccion/tipo-calle/*").hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                // ControllerGETipoDireccion
                .antMatchers(HttpMethod.POST, "/api/app/ge/direccion/tipo-direccion/").hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())
                .antMatchers(HttpMethod.PUT, "/api/app/ge/direccion/tipo-direccion/").hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())
                .antMatchers(HttpMethod.DELETE, "/api/app/ge/direccion/tipo-direccion/*").hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                // ControllerGETipoImpresion
                .antMatchers(HttpMethod.POST, "/api/app/ge/tipo-impresion/").hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())
                .antMatchers(HttpMethod.PUT, "/api/app/ge/tipo-impresion/").hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())
                .antMatchers(HttpMethod.DELETE, "/api/app/ge/tipo-impresion/*").hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                // ControllerGEMotivosOper
                .antMatchers(HttpMethod.POST, new StringBuilder(BEURI.API).append(BEURI.GE.CONTROLLER_GE_MOTIVOSOPER).append("/").toString())
                .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())
                .antMatchers(HttpMethod.PUT, new StringBuilder(BEURI.API).append(BEURI.GE.CONTROLLER_GE_MOTIVOSOPER).append("/").toString())
                .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())
                .antMatchers(HttpMethod.DELETE, new StringBuilder(BEURI.API).append(BEURI.GE.CONTROLLER_GE_MOTIVOSOPER).append("/*").toString())
                .hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                // ControllerGEProducto
                .antMatchers(HttpMethod.POST, "/api/app/ge/producto/").hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())
                .antMatchers(HttpMethod.PUT, "/api/app/ge/producto/").hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())
                .antMatchers(HttpMethod.DELETE, "/api/app/ge/producto/*").hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                // ControllerGETecnologia
                .antMatchers(HttpMethod.POST, "/api/app/ge/tecnologia/").hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())
                .antMatchers(HttpMethod.PUT, "/api/app/ge/tecnologia/").hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())
                .antMatchers(HttpMethod.DELETE, "/api/app/ge/tecnologia/*").hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                // ControllerGETecnologiaAtributo
                .antMatchers(HttpMethod.POST, "/api/app/ge/tecnologia-atributo/").hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())
                .antMatchers(HttpMethod.PUT, "/api/app/ge/tecnologia-atributo/").hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())
                .antMatchers(HttpMethod.DELETE, "/api/app/ge/tecnologia-atributo/*").hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                // ControllerGEBancos
                .antMatchers(HttpMethod.POST, "/api/app/ge/bancos/").hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())
                .antMatchers(HttpMethod.PUT, "/api/app/ge/bancos/").hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())
                .antMatchers(HttpMethod.DELETE, "/api/app/ge/bancos/*").hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name());

        // # COMUNICACIONES #############################################################
        registry
                // ControllerComunicaciones
                .antMatchers(HttpMethod.DELETE, new StringBuilder(BEURI.API).append(BEURI.GE.CONTROLLER_GE_COMUNICACIONES).append("/**").toString())
                .hasAuthority(GosPermisosEnum.COMUNICACIONES.name());

        // # SISTEMA #############################################################
        registry
                // ControllerInfoSystem
                .antMatchers(HttpMethod.POST, "/api/system/info").hasAuthority(GosPermisosEnum.CONSULTA_DATOS_SISTEMA.name())

                // ControllerUserManager.java
                .antMatchers("/api/system/admin/**").hasAuthority(GosPermisosEnum.GESTION_USUARIOS.name())

                // ControllerGSParam
                .antMatchers(HttpMethod.POST, "/api/system/gsparam/").hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())
                .antMatchers(HttpMethod.PUT, "/api/system/gsparam/").hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())
                .antMatchers(HttpMethod.DELETE, "/api/system/gsparam/*").hasAuthority(GosPermisosEnum.GESTION_PARAMETROS.name())

                // ControllerUserData --> Acceso total, modifica contraseña y datos personales del propio usuario

                // ControllerInstallInfo
                .antMatchers("/api/install-info/**").hasAuthority(GosPermisosEnum.PARAMETROS_SISTEMA.name())

                // ControllerSMS
                .antMatchers("/api/system/comunicacion/sms/**").hasAuthority(GosPermisosEnum.ENVIO_SMS.name())

                // ControllerMAIL
                .antMatchers(new StringBuilder(BEURI.API).append(BEURI.SYSTEM.CONTROLLER_MAIL).append("/**").toString())
                .hasAuthority(GosPermisosEnum.ENVIO_MAIL.name());

        // # LUCENE BUSCADOR ###########################################################
        registry.antMatchers(HttpMethod.POST, "/api/system/lucene/index/all").hasAuthority(GosPermisosEnum.INDEXACION.name())
                .antMatchers("/api/system/lucene/**").hasAuthority(GosPermisosEnum.BUSCADOR.name());

        // # INTEGRACIONES #######################################################
        registry.antMatchers(HttpMethod.POST, "/app/it/telefonia/masmovil/**").hasAuthority(GosPermisosEnum.PROCESOS_IT_MASMOVIL.name());

        // # INSTALACIONES PARTICULARES ###########################################################
        registry
                // ControllerEmagina
                .antMatchers("/app/clients/emagina/confirmacion-contrato").hasAuthority(GosPermisosEnum.EJECUCION_PROCESO_LLEIDANET.name())
                .antMatchers("/app/clients/emagina/gen-pay-sign/*").hasAuthority(GosPermisosEnum.PASARELA_PAGO.name())
                .antMatchers("/app/clients/emagina/process-pay-sign").hasAuthority(GosPermisosEnum.PASARELA_PAGO.name())
                .antMatchers("/app/clients/emagina/**").hasAuthority(GosPermisosEnum.EJECUCION_PROCESOS_SISTEMA.name())

                // ControllerParlem
                .antMatchers(new StringBuilder(BEURI.API).append(BEURI.GOSCLI.CONTROLLER_PARLEM).append("/pagar-deuda-factura/*").toString())
                .hasAuthority(GosPermisosEnum.CONSULTA_FACTURA.name())
                .antMatchers(new StringBuilder(BEURI.API).append(BEURI.GOSCLI.CONTROLLER_PARLEM).append("/**").toString())
                .hasAuthority(GosPermisosEnum.EJECUCION_PROCESOS_SISTEMA.name())

                // Controller Horadada Avatel /app/clients/horadada
                .antMatchers("/api/app/clients/horadada/**").hasAuthority(GosPermisosEnum.CONTRATACION_IPD.name())

                // ControllerAvatel
                .antMatchers(new StringBuilder(BEURI.API).append(BEURI.GOSCLI.CONTROLLER_AVATEL).append("/**").toString())
                .hasAuthority(GosPermisosEnum.EJECUCION_PROCESOS_SISTEMA.name())

                // # GENERAL ###########################################################
                .antMatchers("/api/**").hasAuthority(GosPermisosEnum.ACCESO.name())

        // .antMatchers("/api/user/**").authenticated()

        ;

        // # PASARELA DE PAGO ###########################################################
        registry

                .antMatchers("/app/co/pasarela-pago/gen-pay-sign/*").hasAuthority(GosPermisosEnum.PASARELA_PAGO.name())

                .antMatchers("/app/co/pasarela-pago/send-pay-email-sms/*").hasAuthority(GosPermisosEnum.PASARELA_PAGO.name())

                .antMatchers("/app/co/pasarela-pago/process-pay-sign").hasAuthority(GosPermisosEnum.PASARELA_PAGO.name())

                .antMatchers("/app/co/pasarela-pago/send-massive-pay-email-sms").hasAuthority(GosPermisosEnum.PASARELA_PAGO.name())

                .antMatchers("/app/co/pasarela-pago/gen-create-reference-sign").hasAuthority(GosPermisosEnum.PASARELA_PAGO.name())

                .antMatchers("/app/co/pasarela-pago/delete-reference").hasAuthority(GosPermisosEnum.PASARELA_PAGO.name())

                .antMatchers("/app/co/pasarela-pago/send-charge").hasAuthority(GosPermisosEnum.PASARELA_PAGO.name());

        // Custom JWT based security filter
        httpSecurity.addFilterBefore(authenticationTokenFilterBean(), UsernamePasswordAuthenticationFilter.class);

        // disable page caching
        httpSecurity.headers().cacheControl();
    }

}
