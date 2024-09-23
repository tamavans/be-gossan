package es.gossan.be.clients.avatel.atenea.controller;

import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.clients.avatel.atenea.business.AvatelAteneaMigrationBusiness;
import es.gossan.be.clients.avatel.atenea.dto.MigrationService;
import es.gossan.be.clients.avatel.atenea.dto.MigrationSubscriber;
import es.gossan.be.config.ContextApp;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.kernel.security.dto.GosUserDTO;
import es.gossan.common.utils.BEURI;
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
    private ContextApp contextApp;

    @PostMapping(path = "/subscriber-migra")
    public void subscriberMigra(@RequestBody MigrationSubscriber migrationSubscriber) {
        logger.info(migrationSubscriberToString(migrationSubscriber));

        try {
            avatelAteneaMigrationBusiness.packageChange(migrationSubscriber);
        } catch (RuleException re) {
            writeUserInLog();
            logger.warn(re.getMessage(), re);
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            writeUserInLog();
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    private void writeUserInLog() {
        GosUserDTO user = contextApp.getUser();
        if (user != null) {
            logger.warn(String.format("User: %s PF: %s", user.getUsername(), user.getConnectionProfile().name()));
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
