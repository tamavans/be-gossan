package es.gossan.be.clients.avatel.atenea.business;

import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.BDDMockito.given;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Collections;
import java.util.Date;
import java.util.UUID;

import org.assertj.core.api.Assertions;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import es.gossan.be.app.cc.abonados.business.IAbonadosCCBusiness;
import es.gossan.be.clients.avatel.atenea.dto.MigrationService;
import es.gossan.be.clients.avatel.atenea.dto.MigrationSubscriber;
import es.gossan.common.dto.app.cc.abonados.AbonadosCCDTO;
import es.gossan.common.dto.app.mk.comercial.PaqueteServicioMKDTO;
import es.gossan.common.dto.app.mk.comercial.PaquetesMKDTO;
import es.gossan.common.dto.app.mk.comercial.ServiciosMKDTO;
import es.gossan.common.lang.FinalKeyPropertiesEnum;
import es.gossan.common.utils.IUtilsMessages;
import es.gossan.kernel.app.mk.business.IPaqueteServicioMKBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;

@RunWith(MockitoJUnitRunner.class)
public class MigrationAvatelAteneaBusinessValidationTest {

    @InjectMocks
    private AvatelAteneaMigrationBusinessImpl avatelAteneaMigrationBusiness;

    @Mock
    private IAbonadosCCBusiness abonadosCCBusiness;

    @Mock
    private IPaqueteServicioMKBusiness paqueteServicioMKBusiness;

    @Mock
    private IUtilsMessages utilsMessages;

    @Test
    public void shouldThrowRuleWhen_CustomerIdIsNull() {
        // given
        final MigrationSubscriber migrationSubscriber = new MigrationSubscriber();
        migrationSubscriber.setCustomerId(null);

        final String expectedMessage = "Customer Id is Required";

        given(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "customerId")).willReturn(expectedMessage);
        // when
        Assertions.assertThatThrownBy(() -> avatelAteneaMigrationBusiness.packageChange(migrationSubscriber)).isInstanceOf(RuleException.class)
                .hasMessage(expectedMessage);
    }

    @Test
    public void shouldThrowRuleWhen_SubscriberIdIsNull() {
        // given
        final MigrationSubscriber migrationSubscriber = new MigrationSubscriber();
        migrationSubscriber.setCustomerId(1l);
        migrationSubscriber.setSubscriberId(null);

        final String expectedMessage = "Subscriber Id is Required";

        given(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "subscriberId")).willReturn(expectedMessage);
        // when
        Assertions.assertThatThrownBy(() -> avatelAteneaMigrationBusiness.packageChange(migrationSubscriber)).isInstanceOf(RuleException.class)
                .hasMessage(expectedMessage);
    }

    @Test
    public void shouldThrowRuleWhenPackageIdIsNull() {
        // given
        final MigrationSubscriber migrationSubscriber = new MigrationSubscriber();
        migrationSubscriber.setCustomerId(1l);
        migrationSubscriber.setSubscriberId(1l);
        migrationSubscriber.setPackageId(null);

        final String expectedMessage = "Package Id is Required";

        given(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "packageId")).willReturn(expectedMessage);
        // when
        Assertions.assertThatThrownBy(() -> avatelAteneaMigrationBusiness.packageChange(migrationSubscriber)).isInstanceOf(RuleException.class)
                .hasMessage(expectedMessage);
    }

    @Test
    public void shouldThrowRuleWhen_OperationDateIsNull() {
        // given
        final MigrationSubscriber migrationSubscriber = new MigrationSubscriber();
        migrationSubscriber.setCustomerId(1l);
        migrationSubscriber.setSubscriberId(1l);
        migrationSubscriber.setPackageId(1l);
        migrationSubscriber.setOperationDate(null);

        final String expectedMessage = "Operation Date is Required";

        given(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "operationDate")).willReturn(expectedMessage);
        // when
        Assertions.assertThatThrownBy(() -> avatelAteneaMigrationBusiness.packageChange(migrationSubscriber)).isInstanceOf(RuleException.class)
                .hasMessage(expectedMessage);
    }

    @Test
    public void shouldThrowRuleWhen_SubscriberIsDismiss() throws RuleException, BusinessException, ApiException {
        // given
        final MigrationSubscriber migrationSubscriber = new MigrationSubscriber();
        migrationSubscriber.setCustomerId(1l);
        migrationSubscriber.setSubscriberId(1l);
        migrationSubscriber.setPackageId(1l);
        migrationSubscriber.setOperationDate(new Date());

        final AbonadosCCDTO dismissSubscriber = new AbonadosCCDTO();
        dismissSubscriber.setFecBaja(new Date());

        given(abonadosCCBusiness.findByIdWithServices(argThat(ab -> ab.getId().equals(migrationSubscriber.getSubscriberId()))))
                .willReturn(dismissSubscriber);

        final String expectedMessage = "Operation Rejected, subscriber is dismiss.";
        given(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_ABONADO_VALIDAR_OP_REJECTED_STATUS_DISMISS)).willReturn(expectedMessage);

        // when
        Assertions.assertThatThrownBy(() -> avatelAteneaMigrationBusiness.packageChange(migrationSubscriber)).isInstanceOf(RuleException.class)
                .hasMessage(expectedMessage);
    }

    @Test
    public void shouldThrowRuleWhen_SubscriberIsNotInstall() throws RuleException, BusinessException, ApiException {
        // given
        final MigrationSubscriber migrationSubscriber = new MigrationSubscriber();
        migrationSubscriber.setCustomerId(1l);
        migrationSubscriber.setSubscriberId(1l);
        migrationSubscriber.setPackageId(1l);
        migrationSubscriber.setOperationDate(new Date());

        final AbonadosCCDTO notInstallSubscriber = new AbonadosCCDTO();
        notInstallSubscriber.setFecInstalacion(null);
        notInstallSubscriber.setPaquete(null);
        notInstallSubscriber.setPlanTarifario(null);
        given(abonadosCCBusiness.findByIdWithServices(argThat(ab -> ab.getId().equals(migrationSubscriber.getSubscriberId()))))
                .willReturn(notInstallSubscriber);

        final String expectedMessage = "Operation Rejected, subscriber is not install.";
        given(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_ABONADO_VALIDAR_OP_REJECTED_STATUS_NOT_INSTALL)).willReturn(expectedMessage);

        // when
        Assertions.assertThatThrownBy(() -> avatelAteneaMigrationBusiness.packageChange(migrationSubscriber)).isInstanceOf(RuleException.class)
                .hasMessage(expectedMessage);
    }

    @Test
    public void shouldThrowRuleWhen_SubscriberInstallAndOperationDateIsEqualBefore() throws RuleException, BusinessException, ApiException {
        // given
        final MigrationSubscriber migrationSubscriber = new MigrationSubscriber();
        migrationSubscriber.setCustomerId(1l);
        migrationSubscriber.setSubscriberId(1l);
        migrationSubscriber.setPackageId(1l);
        migrationSubscriber.setOperationDate(Date.from(LocalDate.of(2021, 4, 9).atStartOfDay().atZone(ZoneId.systemDefault()).toInstant()));

        final AbonadosCCDTO installSubscriber = new AbonadosCCDTO();
        installSubscriber.setId(migrationSubscriber.getSubscriberId());
        installSubscriber.setFecInstalacion(migrationSubscriber.getOperationDate());
        installSubscriber.setPaquete(new PaquetesMKDTO(1l));

        given(abonadosCCBusiness.findByIdWithServices(argThat(ab -> ab.getId().equals(migrationSubscriber.getSubscriberId()))))
                .willReturn(installSubscriber);

        final String expectedMessage = "Operation Rejected, operation date must be after install date.";
        given(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_ABONADO_VALIDAR_OP_REJECTED_INSTALL_EQUAL_AFTER_OPERATION))
                .willReturn(expectedMessage);

        // when
        Assertions.assertThatThrownBy(() -> avatelAteneaMigrationBusiness.packageChange(migrationSubscriber)).isInstanceOf(RuleException.class)
                .hasMessage(expectedMessage);

        installSubscriber.setFecInstalacion(Date.from(LocalDate.of(2021, 4, 10).atStartOfDay().atZone(ZoneId.systemDefault()).toInstant()));

        // when
        Assertions.assertThatThrownBy(() -> avatelAteneaMigrationBusiness.packageChange(migrationSubscriber)).isInstanceOf(RuleException.class)
                .hasMessage(expectedMessage);
    }

    @Test
    public void shouldThrowRuleWhen_OptionalServicesNotExistsInSelectedPackage() throws RuleException, BusinessException, ApiException {
        // given
        final MigrationSubscriber migrationSubscriber = new MigrationSubscriber();
        migrationSubscriber.setCustomerId(1l);
        migrationSubscriber.setSubscriberId(1l);
        migrationSubscriber.setPackageId(1l);
        migrationSubscriber.setOperationDate(Date.from(LocalDate.of(2021, 4, 9).atStartOfDay().atZone(ZoneId.systemDefault()).toInstant()));

        final MigrationService service = new MigrationService();
        service.setIdService(2l);
        service.setAmount(20.4d);
        migrationSubscriber.setOptionalService(Collections.singletonList(service));

        final PaqueteServicioMKDTO paqueteServicio = new PaqueteServicioMKDTO(new PaquetesMKDTO(migrationSubscriber.getPackageId()));
        paqueteServicio.setIndSelected(0);
        paqueteServicio.setIndOpcional(true);
        paqueteServicio.setServicio(new ServiciosMKDTO(1l, UUID.randomUUID().toString()));
        paqueteServicio.setIndFacturable(true);
        paqueteServicio.setImpPrecio(10d);
        paqueteServicio.setNumCiclosAplicar(1l);
        paqueteServicio.setNumCiclosFact(2l);

        given(paqueteServicioMKBusiness.find(argThat(paquete -> paquete.getPaquete().getId().equals(migrationSubscriber.getPackageId()))))
                .willReturn(Collections.singletonList(paqueteServicio));

        final String expectedMessage = "Operation Rejected, service not available";
        given(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_ABONADO_VALIDAR_OP_REJECTED_NOT_SERVICE_AVAILABLE))
                .willReturn(expectedMessage);

        // when
        Assertions.assertThatThrownBy(() -> avatelAteneaMigrationBusiness.packageChange(migrationSubscriber)).isInstanceOf(RuleException.class)
                .hasMessage(expectedMessage);

    }
}
