package es.gossan.be.tasks.business;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.process.business.ProcessLuceneClientIndexar;
import es.gossan.common.dto.core.BasicDTO;
import es.gossan.kernel.config.IContextApp;

@Component("luceneIndexClienteBusiness")
@RequestScope
public class LuceneIndexClienteBusiness implements ITasksBusiness {

    private static final Logger logger = LoggerFactory.getLogger(LuceneIndexClienteBusiness.class);

    @Autowired
    private IContextApp contextApp;
    @Autowired
    @Lazy
    private ProcessLuceneClientIndexar processLuceneClientIndexar;

    @Override
    public void run() {
        try {
            if (!contextApp.isValidConnectionProfile()) {
                logger.info("Perfil de conexión no válido {}", contextApp.getProfile());
                return;
            }

            try {
                logger.info("Inicio perfil {}.", contextApp.getProfile().name());

                logger.info("Estado inicial del proceso: {}", processLuceneClientIndexar.status());

                processLuceneClientIndexar.start(new BasicDTO());

                logger.info("Estado final del proceso: {}", processLuceneClientIndexar.status());
                // TODO
                processLuceneClientIndexar.getFailedItems();
            } catch (Exception e) {
                logger.error(e.getMessage(), e);
            } finally {
                processLuceneClientIndexar.resetStatus();
                logger.info("Fin perfil {}.", contextApp.getProfile().name());
            }
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }
    }
}
