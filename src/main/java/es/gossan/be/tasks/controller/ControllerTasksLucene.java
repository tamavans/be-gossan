package es.gossan.be.tasks.controller;

import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.config.ContextApp;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.system.lucene.business.IGosLuceneBusiness;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.TASKS.LUCENE)
public class ControllerTasksLucene {

    private static Logger logger = LoggerFactory.getLogger(ControllerTasksLucene.class);

    @Autowired
    private IGosLuceneBusiness gosLuceneBusiness;
    @Autowired
    private ContextApp contextApp;

    @PostMapping(value = "/index-clients")
    public void indexClients() {
        try {
            // Solo podemos ejectuar la funcionalidad si el perfil de conexión es válido.
            if (contextApp.isValidConnectionProfile()) {
                gosLuceneBusiness.indexar();
            } else {
                logger.info(String.format("Perfil de conexión no válido (%s), no se ejecuta la idexación de los clientes.", contextApp.getProfile()));
            }
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }
}
