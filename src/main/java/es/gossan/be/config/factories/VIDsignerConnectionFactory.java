package es.gossan.be.config.factories;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Scope;
import org.springframework.web.context.ContextLoader;

import es.gossan.be.app.it.vidsigner.connector.VIDsignerConnector;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.be.core.utils.CachePool;
import es.gossan.kernel.system.param.business.IParamGSBusiness;
import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.utils.Constantes;

@Configuration
public class VIDsignerConnectionFactory {

    private static final String FALTA_PARAMETRO = "Falta parámetro ";

    private static final int MAX_TIME_ALIVE = 1000 * 60 * 30; // 30 minutos

    private static final Logger logger = LoggerFactory.getLogger(VIDsignerConnectionFactory.class);

    @Bean
    @Scope("prototype")
    public VIDsignerConnector vIDsignerConnector() {
        VIDsignerConnector connector = (VIDsignerConnector) CachePool.service.getResource(this.getClass().getName(),
                VIDsignerConnector.class.getName());

        if (connector == null) {
            connector = createConnector();

            if (connector != null)
                CachePool.service.addResource(this.getClass().getName(), VIDsignerConnector.class.getName(), connector, MAX_TIME_ALIVE);
        }

        return connector;
    }

    private VIDsignerConnector createConnector() {
        VIDsignerConnector connector = null;
        try {
            IParamGSBusiness paramBusiness = (IParamGSBusiness) ContextLoader.getCurrentWebApplicationContext()
                    .getBean(Constantes.ContextObjectName.GS_PARAM_BUSINESS);

            String param = paramBusiness.obtenerValor(FinalParamGSEnum.VID_SIGNER_URL);
            if (!StringUtils.isBlank(param)) {
                String url = param;
                String clientId = null;
                String clientSecret = null;
                String username = null;
                String password = null;

                param = paramBusiness.obtenerValor(FinalParamGSEnum.VID_SIGNER_CLIENT_ID);
                if (param != null && !StringUtils.isBlank(param)) {
                    clientId = param;
                } else {
                    throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), FALTA_PARAMETRO + FinalParamGSEnum.VID_SIGNER_CLIENT_ID);
                }

                param = paramBusiness.obtenerValor(FinalParamGSEnum.VID_SIGNER_CLIENT_SECRET);
                if (param != null && !StringUtils.isBlank(param)) {
                    clientSecret = param;
                } else {
                    throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                            FALTA_PARAMETRO + FinalParamGSEnum.VID_SIGNER_CLIENT_SECRET);
                }

                param = paramBusiness.obtenerValor(FinalParamGSEnum.VID_SIGNER_USERNAME);
                if (param != null && !StringUtils.isBlank(param)) {
                    username = param;
                } else {
                    throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), FALTA_PARAMETRO + FinalParamGSEnum.VID_SIGNER_USERNAME);
                }

                param = paramBusiness.obtenerValor(FinalParamGSEnum.VID_SIGNER_PASSWORD);
                if (param != null && !StringUtils.isBlank(param)) {
                    password = param;
                } else {
                    throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), FALTA_PARAMETRO + FinalParamGSEnum.VID_SIGNER_PASSWORD);
                }

                connector = new VIDsignerConnector(url, username, password, clientId, clientSecret);
            }
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        }
        return connector;
    }
}