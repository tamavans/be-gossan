package es.gossan.be.tasks.business;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.common.utils.conn.ConnectionProfileEnum;
import es.gossan.kernel.config.IContextApp;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.system.util.FSync;

@Component("verifactuValidateBusiness")
@RequestScope
public class VerifactuValidateBusiness implements ITasksBusiness {

    private static final Logger logger = LoggerFactory.getLogger(VerifactuValidateBusiness.class);

    @Autowired
    private IContextApp contextApp;

    private static final FSync<ConnectionProfileEnum, ConnectionProfileEnum, Object> runSync = new FSync<>();

    @Override
    public void run() {
        try {
            if (!contextApp.isValidConnectionProfile()) {
                logger.info("Perfil de conexión no válido {}", contextApp.getProfile());
                return;
            }

            runSync.execute(contextApp.getProfile(), contextApp.getProfile(), connectionProfile -> {
                try {
                    logger.info("Inicio perfil {}.", connectionProfile.name());

                    doAction();
                } catch (Exception e) {
                    logger.error(e.getMessage(), e);
                } finally {
                    logger.info("Fin perfil {}.", connectionProfile.name());
                }

                return null;
            });
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }
    }

    private void doAction() throws BusinessException, RuleException, ApiException {

    }

}
