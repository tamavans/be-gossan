package es.gossan.be.tasks.business;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.process.business.ProcessLuceneClientIndexar;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.process.dto.FailedItemDTO;
import es.gossan.common.process.dto.ManagedAsyncProcessDTO;
import es.gossan.kernel.config.IContextApp;

@Component("luceneIndexClienteBusiness")
@RequestScope
public class LuceneIndexClienteBusiness implements ITasksBusiness {

    private static final Logger logger = LoggerFactory.getLogger(LuceneIndexClienteBusiness.class);

    private final IContextApp contextApp;
    private final ProcessLuceneClientIndexar processLuceneClientIndexar;

    @Autowired
    public LuceneIndexClienteBusiness(//
            IContextApp contextApp, //
            ProcessLuceneClientIndexar processLuceneClientIndexar //
    ) {
        super();
        this.contextApp = contextApp;
        this.processLuceneClientIndexar = processLuceneClientIndexar;
    }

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

                processLuceneClientIndexar.start(new ManagedAsyncProcessDTO<>());

                logger.info("Estado final del proceso: {}", processLuceneClientIndexar.status());

                List<FailedItemDTO<ClienteCCDTO>> failedItems = processLuceneClientIndexar.getFailedItems();

                for (FailedItemDTO<ClienteCCDTO> failedItemLoop : failedItems) {
                    logger.error("Cliente: {}, Error: {}", failedItemLoop.getObject().getId(), failedItemLoop.getException());
                }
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
