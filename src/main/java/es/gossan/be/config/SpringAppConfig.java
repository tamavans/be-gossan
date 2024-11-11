package es.gossan.be.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.ImportResource;
import org.springframework.http.converter.json.Jackson2ObjectMapperBuilder;
import org.springframework.web.context.ContextLoader;
import org.springframework.web.context.annotation.RequestScope;

import com.fasterxml.jackson.annotation.JsonInclude.Include;

import es.gossan.be.app.st.personalizacion.acciones.AccionEntidades;
import es.gossan.be.app.st.personalizacion.asignar.valores.AsignarValoresEntidades;
import es.gossan.be.app.st.personalizacion.validaciones.ValidarEntidades;
import es.gossan.be.core.SystemConfig;
import es.gossan.be.core.utils.UtilsMessagesEnum;
import es.gossan.common.dto.app.cc.abonados.AbonadosCCDTO;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.utils.Constantes;
import es.gossan.common.utils.conn.ClientList;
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

    @Autowired
    private SystemConfig systemConfig;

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

    /**
     * Añade validaciones especificas para el cliente en función de la instalación
     * 
     * @return
     */
    @SuppressWarnings("unchecked")
    @Bean(name = "validarEntidadesClientes")
    @RequestScope
    public ValidarEntidades<ClienteCCDTO> contextoValidacionCliente() {
        ValidarEntidades<ClienteCCDTO> validador = null;
        switch (ClientList.build(systemConfig.value(Constantes.SystemConfig.CLIENTE_ID))) {
            case ONLYCABLE:
                validador = (ValidarEntidades<ClienteCCDTO>) ContextLoader.getCurrentWebApplicationContext()
                        .getBean(Constantes.ContextObjectName.VALIDACION_CLIENTE_ONLYCABLE);
                break;
            case SOLANA:
                validador = (ValidarEntidades<ClienteCCDTO>) ContextLoader.getCurrentWebApplicationContext()
                        .getBean(Constantes.ContextObjectName.VALIDACION_CLIENTE_SOLANA);
                break;
            case PALENCIANA:
                validador = (ValidarEntidades<ClienteCCDTO>) ContextLoader.getCurrentWebApplicationContext()
                        .getBean(Constantes.ContextObjectName.VALIDACION_CLIENTE_PALENCIANA);
                break;
            case PILAS:
                validador = (ValidarEntidades<ClienteCCDTO>) ContextLoader.getCurrentWebApplicationContext()
                        .getBean(Constantes.ContextObjectName.VALIDACION_CLIENTE_PILAS);
                break;
            case FIBERPLUS:
                validador = (ValidarEntidades<ClienteCCDTO>) ContextLoader.getCurrentWebApplicationContext()
                        .getBean(Constantes.ContextObjectName.VALIDACION_CLIENTE_FIBERPLUS);
                break;
            case GRANOLLERS:
                validador = (ValidarEntidades<ClienteCCDTO>) ContextLoader.getCurrentWebApplicationContext()
                        .getBean(Constantes.ContextObjectName.VALIDACION_CLIENTE_GRANOLLERS);
                break;
            default:
                validador = (ValidarEntidades<ClienteCCDTO>) ContextLoader.getCurrentWebApplicationContext()
                        .getBean(Constantes.ContextObjectName.VALIDACION_CLIENTE_GENERICO);
                break;
        }

        return validador;
    }

    /**
     * Añade validaciones específicas para el abonado en función de la instalación del cliente
     * 
     * @return
     */
    @SuppressWarnings("unchecked")
    @Bean(name = "validarEntidadesAbonado")
    @RequestScope
    public ValidarEntidades<AbonadosCCDTO> contextoValidacionAbonado() {
        ValidarEntidades<AbonadosCCDTO> validador = null;
        switch (ClientList.build(systemConfig.value(Constantes.SystemConfig.CLIENTE_ID))) {
            case ONLYCABLE:
                validador = (ValidarEntidades<AbonadosCCDTO>) ContextLoader.getCurrentWebApplicationContext()
                        .getBean(Constantes.ContextObjectName.VALIDACION_ABONADO_ONLYCABLE);
                break;
            default:
                validador = (ValidarEntidades<AbonadosCCDTO>) ContextLoader.getCurrentWebApplicationContext()
                        .getBean(Constantes.ContextObjectName.VALIDACION_ABONADO_GENERICO);
                break;
        }

        return validador;
    }

    @SuppressWarnings("unchecked")
    @Bean(name = "asignarValoresEntidadesAbonado")
    @RequestScope
    public AsignarValoresEntidades<AbonadosCCDTO> ContextoAsignarValoresAbonado() {
        AsignarValoresEntidades<AbonadosCCDTO> asignadorValores = null;
        switch (ClientList.build(systemConfig.value(Constantes.SystemConfig.CLIENTE_ID))) {
            case ONLYCABLE:
                asignadorValores = (AsignarValoresEntidades<AbonadosCCDTO>) ContextLoader.getCurrentWebApplicationContext()
                        .getBean(Constantes.ContextObjectName.ASIGNACION_VALORES_ABONADO_ONLYCABLE);
                break;
            default:
                asignadorValores = (AsignarValoresEntidades<AbonadosCCDTO>) ContextLoader.getCurrentWebApplicationContext()
                        .getBean(Constantes.ContextObjectName.ASIGNACION_VALORES_ABONADO_GENERICO);
                break;
        }

        return asignadorValores;
    }

    @SuppressWarnings("unchecked")
    @Bean(name = "accionAltaAbonado")
    @RequestScope
    public AccionEntidades<AbonadosCCDTO> factoryAccionAltaAbonado() {
        AccionEntidades<AbonadosCCDTO> validador = null;
        switch (ClientList.build(systemConfig.value(Constantes.SystemConfig.CLIENTE_ID))) {
            case GRANOLLERS:
                validador = (AccionEntidades<AbonadosCCDTO>) ContextLoader.getCurrentWebApplicationContext()
                        .getBean(Constantes.ContextObjectName.ACCION_ALTA_ABONADO_GRANOLLERS);
                break;
            case PROMECOM:
                validador = (AccionEntidades<AbonadosCCDTO>) ContextLoader.getCurrentWebApplicationContext()
                        .getBean(Constantes.ContextObjectName.ACCION_ALTA_ABONADO_PROMECOM);
                break;
            default:
                validador = (AccionEntidades<AbonadosCCDTO>) ContextLoader.getCurrentWebApplicationContext()
                        .getBean(Constantes.ContextObjectName.ACCION_ALTA_ABONADO_GENERICO);
        }

        return validador;
    }

    @SuppressWarnings("unchecked")
    @Bean(name = "accionBajaAbonado")
    @RequestScope
    public AccionEntidades<AbonadosCCDTO> factoryAccionBajaAbonado() {
        AccionEntidades<AbonadosCCDTO> validador = null;
        switch (ClientList.build(systemConfig.value(Constantes.SystemConfig.CLIENTE_ID))) {
            case GRANOLLERS:
                validador = (AccionEntidades<AbonadosCCDTO>) ContextLoader.getCurrentWebApplicationContext()
                        .getBean(Constantes.ContextObjectName.ACCION_BAJA_ABONADO_GRANOLLERS);
                break;
            case PROMECOM:
                validador = (AccionEntidades<AbonadosCCDTO>) ContextLoader.getCurrentWebApplicationContext()
                        .getBean(Constantes.ContextObjectName.ACCION_BAJA_ABONADO_PROMECOM);
                break;
            default:
                validador = (AccionEntidades<AbonadosCCDTO>) ContextLoader.getCurrentWebApplicationContext()
                        .getBean(Constantes.ContextObjectName.ACCION_BAJA_ABONADO_GENERICO);
        }

        return validador;
    }

}
