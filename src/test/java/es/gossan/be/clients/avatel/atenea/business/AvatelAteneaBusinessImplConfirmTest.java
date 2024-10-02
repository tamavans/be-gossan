package es.gossan.be.clients.avatel.atenea.business;

import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

import java.util.Collections;
import java.util.Date;
import java.util.UUID;

import org.assertj.core.api.Assertions;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import es.gossan.be.app.bi.facturacion.business.ICargosBIBusiness;
import es.gossan.be.app.cc.abonados.business.IAbonadosCCBusiness;
import es.gossan.be.clients.avatel.atenea.dto.MigrationService;
import es.gossan.be.clients.avatel.atenea.dto.MigrationSubscriber;
import es.gossan.be.clients.avatel.atenea.dto.PhoneTransactionInfo;
import es.gossan.common.dto.app.cc.abonados.AbonadoAtributoCCDTO;
import es.gossan.common.dto.app.cc.abonados.AbonadoLockStatus;
import es.gossan.common.dto.app.cc.abonados.AbonadosCCDTO;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.app.mk.comercial.PaqueteServicioMKDTO;
import es.gossan.common.dto.app.mk.comercial.PaquetesMKDTO;
import es.gossan.common.dto.app.mk.comercial.ServiciosMKDTO;
import es.gossan.common.utils.Constantes;
import es.gossan.common.utils.IUtilsMessages;
import es.gossan.common.utils.UtilsEnum;
import es.gossan.kernel.app.bi.facturacion.business.IConceptosBIBusiness;
import es.gossan.kernel.app.bi.facturacion.business.IPeriodosBIBusiness;
import es.gossan.kernel.app.cc.abonados.business.IAbonadoAtributoCCBusiness;
import es.gossan.kernel.app.mk.business.IPaqueteServicioMKBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;

@RunWith(MockitoJUnitRunner.class)
public class AvatelAteneaBusinessImplConfirmTest {

    @InjectMocks
    private AvatelAteneaBusinessImpl avatelAteneaBusiness;

    @Mock
    private AvatelAteneaMigrationBusiness avatelAteneaMigrationBusiness;

    @Mock
    private IPaqueteServicioMKBusiness paqueteServicioMKBusiness;

    @Mock
    private IAbonadosCCBusiness abonadosCCBusiness;

    @Mock
    private IAbonadoAtributoCCBusiness abonadoAtributoCCBusiness;

    @Mock
    private IConceptosBIBusiness conceptosBIBusiness;

    @Mock
    private ICargosBIBusiness cargosBIBusiness;

    @Mock
    private IPeriodosBIBusiness periodosBIBusiness;

    @Mock
    private IUtilsMessages utilsMessages;

    @Test
    public void shouldGetMigrateSubscriberWhenSubscriberConfirm() throws RuleException, BusinessException, ApiException {

        // given
        final PhoneTransactionInfo phoneInfo = new PhoneTransactionInfo();
        phoneInfo.setCustomerId(1l);
        phoneInfo.setMsisdn("741852963");
        phoneInfo.setOperationDate(new Date());
        phoneInfo.setTransactionId(UUID.randomUUID().toString());

        final long packageId = 5l;
        final long fatherSubscriber = 11l;

        final AbonadosCCDTO subscriberEntity = new AbonadosCCDTO(23l);
        subscriberEntity.setTxtTerminal(phoneInfo.getMsisdn());
        subscriberEntity.setCliente(new ClienteCCDTO(phoneInfo.getCustomerId()));
        subscriberEntity.setLockStatus(AbonadoLockStatus.MIGRATING.getValue());

        // get subscriber
        given(abonadosCCBusiness
                .find(argThat(ab -> ab.getCliente().getId().equals(phoneInfo.getCustomerId()) && ab.getTxtTerminal().equals(phoneInfo.getMsisdn()))))
                        .willReturn(Collections.singletonList(subscriberEntity));

        // add order, add packageId
        given(abonadoAtributoCCBusiness.findById(argThat(attr -> attr.getAbonado().getId().equals(subscriberEntity.getId()))))
                .willReturn(new AbonadoAtributoCCDTO(subscriberEntity.getId(), Constantes.Atributos.Telefonia.MOVIL_ORDEN_ID,
                        phoneInfo.getTransactionId()))
                .willReturn(new AbonadoAtributoCCDTO(subscriberEntity.getId(), Constantes.Atributos.Telefonia.MOVIL_MIGRATED_OFFER_ID,
                        String.valueOf(packageId)))
                .willReturn(new AbonadoAtributoCCDTO(subscriberEntity.getId(), Constantes.Atributos.Telefonia.MOVIL_MIGRATED_FATHER_ID,
                        String.valueOf(fatherSubscriber)));

        // add optional services
        final PaqueteServicioMKDTO selectedService = new PaqueteServicioMKDTO(new PaquetesMKDTO(packageId));
        selectedService.setIndSelected(1);
        selectedService.setServicio(new ServiciosMKDTO(45l));
        selectedService.setIndOpcional(true);
        given(paqueteServicioMKBusiness.find(argThat(ps -> ps.getPaquete().getId().equals(packageId))))
                .willReturn(Collections.singletonList(selectedService));

        avatelAteneaBusiness.subscriberConfirm(phoneInfo);

        // then
        ArgumentCaptor<MigrationSubscriber> migrationCapture = ArgumentCaptor.forClass(MigrationSubscriber.class);
        verify(avatelAteneaMigrationBusiness).packageChange(migrationCapture.capture());
        MigrationSubscriber expectedMigration = migrationCapture.getValue();

        Assertions.assertThat(expectedMigration.getCustomerId()).isEqualTo(phoneInfo.getCustomerId());
        Assertions.assertThat(expectedMigration.getOperationDate()).isEqualTo(UtilsEnum.instance.limpiarFecha(phoneInfo.getOperationDate()));
        Assertions.assertThat(expectedMigration.getSubscriberId()).isEqualTo(subscriberEntity.getId());
        Assertions.assertThat(expectedMigration.getSubscriberFtthId()).isEqualTo(fatherSubscriber);
        Assertions.assertThat(expectedMigration.getSubscriberPrincipalLineId()).isNull();
        Assertions.assertThat(expectedMigration.getPackageId()).isEqualTo(packageId);
        Assertions.assertThat(expectedMigration.getOptionalService()).isNotEmpty().asList()
                .allMatch(item -> ((MigrationService) item).getIdService().equals(selectedService.getServicio().getId()));

    }

}
