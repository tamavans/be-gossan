package es.gossan.be.clients.avatel.atenea.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.clients.avatel.atenea.business.AvatelAteneaMigrationBusiness;
import es.gossan.be.clients.avatel.atenea.dto.MigrationService;
import es.gossan.be.clients.avatel.atenea.dto.MigrationSubscriber;
import es.gossan.be.core.BasicController;
import es.gossan.common.utils.BEURI;
import es.gossan.common.utils.IUtilsMessages;
import springfox.documentation.annotations.ApiIgnore;

@ApiIgnore
@RestController
@Scope("prototype")
@RequestMapping(BEURI.GOSCLI.CONTROLLER_AVATEL_ATENEA)
public class ControllerAvatelMigraAtenea {

    private static final Logger logger = LoggerFactory.getLogger(ControllerAvatelMigraAtenea.class);

    @Autowired
    private AvatelAteneaMigrationBusiness avatelAteneaMigrationBusiness;
    @Autowired
    protected IUtilsMessages utilsMessages;

    @PostMapping(path = "/subscriber-migra")
    public void subscriberMigra(@RequestBody MigrationSubscriber migrationSubscriber) {
        if (logger.isInfoEnabled())
            logger.info(migrationSubscriberToString(migrationSubscriber));

        try {
            avatelAteneaMigrationBusiness.packageChange(migrationSubscriber);
        } catch (Exception e) {
            BasicController.managerException(e, logger, utilsMessages);

            throw new IllegalStateException();
        }
    }

    private String migrationSubscriberToString(MigrationSubscriber migrationSubscriber) {
        StringBuilder sbuild = new StringBuilder();
        sbuild.append(migrationSubscriber.getCustomerId()).append(",");
        sbuild.append(migrationSubscriber.getSubscriberId()).append(",");
        sbuild.append(migrationSubscriber.getOperationDate()).append(",");
        sbuild.append(migrationSubscriber.getPackageId()).append(",");
        sbuild.append(migrationSubscriber.getSubscriberFtthId()).append(",");
        sbuild.append(migrationSubscriber.getSubscriberPrincipalLineId()).append(",[");
        if (migrationSubscriber.getOptionalService() != null && !migrationSubscriber.getOptionalService().isEmpty()) {
            for (MigrationService service : migrationSubscriber.getOptionalService()) {
                sbuild.append("(").append(service.getIdService()).append(",").append(service.getAmount()).append(",").append(service.getName())
                        .append("),");
            }
        }

        return sbuild.append("]").toString();
    }

}
