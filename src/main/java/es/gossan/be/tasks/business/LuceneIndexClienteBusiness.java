package es.gossan.be.tasks.business;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.kernel.config.IContextApp;
import es.gossan.kernel.system.lucene.business.IGosLuceneBusiness;

@Component("luceneIndexClienteBusiness")
@RequestScope
public class LuceneIndexClienteBusiness implements ITasksBusiness {

    private static final Logger logger = LoggerFactory.getLogger(LuceneIndexClienteBusiness.class);

    @Autowired
    private IContextApp contextApp;
    @Autowired
    @Lazy
    private IGosLuceneBusiness gosLuceneBusiness;

    @Override
    public void run() {
        try {
            if (!contextApp.isValidConnectionProfile()) {
                logger.info("Perfil de conexión no válido {}", contextApp.getProfile());
                return;
            }

            try {
                logger.info("Inicio perfil {}.", contextApp.getProfile().name());

                gosLuceneBusiness.indexar();
            } catch (Exception e) {
                logger.error(e.getMessage(), e);
            } finally {
                logger.info("Fin perfil {}.", contextApp.getProfile().name());
            }
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }
    }
}
