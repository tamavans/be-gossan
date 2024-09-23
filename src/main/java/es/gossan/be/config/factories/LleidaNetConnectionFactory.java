package es.gossan.be.config.factories;

import java.util.Map;
import java.util.TreeMap;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Scope;
import org.springframework.web.context.ContextLoader;

import es.gossan.be.app.it.lleidaNet.connector.LleidaNetConnector;
import es.gossan.be.config.ContextApp;
import es.gossan.kernel.security.dto.GosUserDTO;
import es.gossan.kernel.system.param.business.IParamGSBusiness;
import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.app.gs.param.ParamGSDTO;
import es.gossan.common.utils.Constantes;
import es.gossan.common.utils.conn.ConnectionProfileEnum;

@Configuration
public class LleidaNetConnectionFactory {

    private static final Logger logger = LoggerFactory.getLogger(LleidaNetConnectionFactory.class);

    private static final Map<ConnectionProfileEnum, LleidaNetConnector> cache;

    @Autowired
    private ContextApp contextApp;

    static {
        cache = new TreeMap<ConnectionProfileEnum, LleidaNetConnector>();
    }

    @Bean
    @Scope("prototype")
    public LleidaNetConnector lleidaNetConnector() {
        LleidaNetConnector conn = null;
        GosUserDTO user = contextApp.getUser();
        if (user != null) {
            conn = cache.get(user.getConnectionProfile());
            if (conn == null) {
                conn = createConnector();
                if (conn != null)
                    cache.put(user.getConnectionProfile(), conn);
            }
        }
        return conn;
    }

    private LleidaNetConnector createConnector() {
        LleidaNetConnector conn = null;
        try {
            IParamGSBusiness paramBusiness = (IParamGSBusiness) ContextLoader.getCurrentWebApplicationContext()
                    .getBean(Constantes.ContextObjectName.GS_PARAM_BUSINESS);

            ParamGSDTO param = paramBusiness.obtenerParametro(FinalParamGSEnum.LLEIDA_NET_URL);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                String url = param.getValor();
                String user = null;
                String password = null;

                param = paramBusiness.obtenerParametro(FinalParamGSEnum.LLEIDA_NET_USER);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    user = param.getValor();
                }
                param = paramBusiness.obtenerParametro(FinalParamGSEnum.LLEIDA_NET_PASSWORD);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    password = param.getValor();
                }

                param = null;
                conn = new LleidaNetConnector(url, user, password);
            }
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        }
        return conn;
    }
}
