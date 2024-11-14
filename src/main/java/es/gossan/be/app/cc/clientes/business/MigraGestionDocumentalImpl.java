package es.gossan.be.app.cc.clientes.business;

import java.util.List;

import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.kernel.app.cc.clientes.business.IGestionDocumentalCCBusiness;
import es.gossan.kernel.app.cc.clientes.business.IGestionDocumentalFactory;
import es.gossan.kernel.app.cc.clientes.business.IGestionDocumentalStrategy;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.common.dto.app.cc.clientes.GestionDocumentalCCDTO;
import es.gossan.common.dto.app.cc.clientes.MigraGestionDocumentalCCDTO;
import es.gossan.common.utils.Constantes;

@Component("migraGestionDocumental")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.SUPPORTS)
public class MigraGestionDocumentalImpl implements IMigraGestionDocumental {

    private static final Logger logger = LoggerFactory.getLogger(MigraGestionDocumentalImpl.class);

    @Autowired
    private IGestionDocumentalCCBusiness gestionDocumentalCCBusiness;
    @Autowired
    private IGestionDocumentalFactory gestionDocumentalFactory;

    @Override
    public void migra(MigraGestionDocumentalCCDTO filtroMigracion) throws RuleException, BusinessException, ApiException {
        IGestionDocumentalStrategy googleDriveStrategy = gestionDocumentalFactory.getStrategy(Constantes.GestionDocumental.GOOGLE_DRIVE_STRATEGY);
        IGestionDocumentalStrategy diskStrategy = gestionDocumentalFactory.getStrategy(Constantes.GestionDocumental.DISK_STRATEGY);
        logger.info(String.format("Migrando de disco a GoogleDrive. Filtros [ %s , %s ]", String.valueOf(filtroMigracion.getIdMin()),
                String.valueOf(filtroMigracion.getIdMax())));
        List<GestionDocumentalCCDTO> list = gestionDocumentalCCBusiness.obtenerDocumentosMigracion(filtroMigracion);
        if (list != null && !list.isEmpty()) {
            int totalDocuments = list.size();
            int indexDocuments = 1;
            logger.info(String.format("Documentos %d", totalDocuments));
            for (GestionDocumentalCCDTO document : list) {
                try {
                    if (!googleDriveStrategy.exists(document)) {
                        logger.info(String.format("Obteniendo fichero %d", document.getId()));
                        document.setBinFichero(diskStrategy.readFile(document));
                        logger.info(String.format("Subiendo fichero %d", document.getId()));
                        googleDriveStrategy.persistFile(document);
                        logger.info(String.format("Subido  fichero %d [%d / %d]", document.getId(), indexDocuments, totalDocuments));
                    } else {
                        logger.info(String.format("Error ya existe el fichero %d [%d / %d]", document.getId(), indexDocuments, totalDocuments));
                    }
                } catch (Exception ex) {
                    logger.info(String.format("Error  fichero %d [%d / %d]", document.getId(), indexDocuments, totalDocuments));
                    logger.error(ex.getMessage(), ex);
                }
                document.setBinFichero(null);
                indexDocuments++;
            }
        } else {
            logger.info("Nada que migrar");
        }

    }

}
