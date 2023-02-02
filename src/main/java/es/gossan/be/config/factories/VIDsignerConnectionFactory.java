package es.gossan.be.config.factories;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Scope;
import org.springframework.web.context.ContextLoader;

import es.gossan.be.app.it.vidsigner.connector.VIDsignerConnector;
import es.gossan.be.core.exceptions.BusinessErrorCode;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.utils.CachePool;
import es.gossan.be.system.param.business.IParamGSBusiness;
import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.app.gs.param.ParamGSDTO;
import es.gossan.common.utils.Constantes;

@Configuration
public class VIDsignerConnectionFactory {

    private static final String FALTA_PARAMETRO = "Falta parámetro ";

    private static final int MAX_TIME_ALIVE = 1000 * 60 * 30; // 30 minutos

    private static final Logger logger = Logger.getLogger(VIDsignerConnectionFactory.class);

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

            ParamGSDTO param = paramBusiness.obtenerParametro(FinalParamGSEnum.VID_SIGNER_URL);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                String url = param.getValor();
                String clientId = null;
                String clientSecret = null;
                String username = null;
                String password = null;

                param = paramBusiness.obtenerParametro(FinalParamGSEnum.VID_SIGNER_CLIENT_ID);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    clientId = param.getValor();
                } else {
                    throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), FALTA_PARAMETRO + FinalParamGSEnum.VID_SIGNER_CLIENT_ID);
                }

                param = paramBusiness.obtenerParametro(FinalParamGSEnum.VID_SIGNER_CLIENT_SECRET);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    clientSecret = param.getValor();
                } else {
                    throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                            FALTA_PARAMETRO + FinalParamGSEnum.VID_SIGNER_CLIENT_SECRET);
                }

                param = paramBusiness.obtenerParametro(FinalParamGSEnum.VID_SIGNER_USERNAME);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    username = param.getValor();
                } else {
                    throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), FALTA_PARAMETRO + FinalParamGSEnum.VID_SIGNER_USERNAME);
                }

                param = paramBusiness.obtenerParametro(FinalParamGSEnum.VID_SIGNER_PASSWORD);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    password = param.getValor();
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