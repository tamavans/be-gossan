package es.gossan.be.clients.avatel.atenea.business;

import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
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

import es.gossan.be.app.cc.abonados.business.IAbonadosCCBusiness;
import es.gossan.be.clients.avatel.atenea.dto.MigrationService;
import es.gossan.be.clients.avatel.atenea.dto.MigrationSubscriber;
import es.gossan.common.dto.app.cc.abonados.AbonadoLockStatus;
import es.gossan.common.dto.app.cc.abonados.AbonadoServicioCCDTO;
import es.gossan.common.dto.app.cc.abonados.AbonadosCCDTO;
import es.gossan.common.dto.app.mk.comercial.PaqueteServicioMKDTO;
import es.gossan.common.dto.app.mk.comercial.PaquetesMKDTO;
import es.gossan.common.dto.app.mk.comercial.ServiciosMKDTO;
import es.gossan.common.dto.app.pr.ProvisionEnum;
import es.gossan.common.utils.IUtilsMessages;
import es.gossan.common.utils.UtilsEnum;
import es.gossan.kernel.app.mk.business.IPaqueteServicioMKBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;

@RunWith(MockitoJUnitRunner.class)
public class MigrationAvatelAteneaBusinessTest {

    @InjectMocks
    private AvatelAteneaMigrationBusinessImpl avatelAteneaMigrationBusiness;

    @Mock
    private IAbonadosCCBusiness abonadosCCBusiness;
    @Mock
    private IUtilsMessages utilsMessages;
    @Mock
    private IPaqueteServicioMKBusiness paqueteServicioMKBusiness;

    @Test
    public void shouldMigrateSubscriberWhenSubscriber_NoOptional_NoFather_NoDefaultService_NoDismissOldServices()
            throws RuleException, BusinessException, ApiException {

        // given
        final MigrationSubscriber migrationSubscriber = new MigrationSubscriber();
        migrationSubscriber.setCustomerId(1l);
        migrationSubscriber.setSubscriberId(1l);
        migrationSubscriber.setPackageId(1l);
        migrationSubscriber.setOperationDate(Date.from(LocalDate.of(2021, 4, 9).atStartOfDay().atZone(ZoneId.systemDefault()).toInstant()));

        final AbonadosCCDTO subscriberEntity = new AbonadosCCDTO(migrationSubscriber.getSubscriberId());
        subscriberEntity.setFecInstalacion(Date.from(LocalDate.of(2021, 1, 1).atStartOfDay().atZone(ZoneId.systemDefault()).toInstant()));
        subscriberEntity.setId(migrationSubscriber.getSubscriberId());
        subscriberEntity.setPaquete(new PaquetesMKDTO(1l));

        given(abonadosCCBusiness.findByIdWithServices(argThat(ab -> ab.getId().equals(migrationSubscriber.getSubscriberId()))))
                .willReturn(subscriberEntity);

        // when
        avatelAteneaMigrationBusiness.packageChange(migrationSubscriber);

        // then
        ArgumentCaptor<AbonadosCCDTO> updateSubscriber = ArgumentCaptor.forClass(AbonadosCCDTO.class);
        verify(abonadosCCBusiness).modify(updateSubscriber.capture());

        Assertions.assertThat(updateSubscriber.getValue().getCodProvision()).isEqualTo(ProvisionEnum.ATENEA.getValue());
        Assertions.assertThat(updateSubscriber.getValue().isHistorico()).isEqualTo(Boolean.TRUE);
        Assertions.assertThat(updateSubscriber.getValue().getPaquete().getId()).isEqualTo(migrationSubscriber.getPackageId());
        Assertions.assertThat(updateSubscriber.getValue().getFechaOperacion())
                .isEqualTo(UtilsEnum.instance.limpiarFecha(migrationSubscriber.getOperationDate()));

    }

    @Test
    public void shouldMigrateSubscriberNoLockWhenSubscriber_NoOptional_NoFather_NoDefaultService_NoDismissOldServices()
            throws RuleException, BusinessException, ApiException {

        // given
        final MigrationSubscriber migrationSubscriber = new MigrationSubscriber();
        migrationSubscriber.setCustomerId(1l);
        migrationSubscriber.setSubscriberId(1l);
        migrationSubscriber.setPackageId(1l);
        migrationSubscriber.setOperationDate(Date.from(LocalDate.of(2021, 4, 9).atStartOfDay().atZone(ZoneId.systemDefault()).toInstant()));

        final AbonadosCCDTO subscriberEntity = new AbonadosCCDTO(migrationSubscriber.getSubscriberId());
        subscriberEntity.setFecInstalacion(Date.from(LocalDate.of(2021, 1, 1).atStartOfDay().atZone(ZoneId.systemDefault()).toInstant()));
        subscriberEntity.setId(migrationSubscriber.getSubscriberId());
        subscriberEntity.setPaquete(new PaquetesMKDTO(1l));
        subscriberEntity.setLockStatus(AbonadoLockStatus.MIGRATING.getValue());

        given(abonadosCCBusiness.findByIdWithServices(argThat(ab -> ab.getId().equals(migrationSubscriber.getSubscriberId()))))
                .willReturn(subscriberEntity);

        // when
        avatelAteneaMigrationBusiness.packageChange(migrationSubscriber);

        // then
        ArgumentCaptor<AbonadosCCDTO> updateSubscriber = ArgumentCaptor.forClass(AbonadosCCDTO.class);
        verify(abonadosCCBusiness).modify(updateSubscriber.capture());

        Assertions.assertThat(updateSubscriber.getValue().getCodProvision()).isEqualTo(ProvisionEnum.ATENEA.getValue());
        Assertions.assertThat(updateSubscriber.getValue().isHistorico()).isEqualTo(Boolean.TRUE);
        Assertions.assertThat(updateSubscriber.getValue().getPaquete().getId()).isEqualTo(migrationSubscriber.getPackageId());
        Assertions.assertThat(updateSubscriber.getValue().getFechaOperacion())
                .isEqualTo(UtilsEnum.instance.limpiarFecha(migrationSubscriber.getOperationDate()));
        Assertions.assertThat(updateSubscriber.getValue().getLockStatus()).isNull();

    }

    @Test
    public void shouldMigrateSubscriberWhenSubscriber_NoOptional_NoFather_NoDefault_ServiceDismissOldServices()
            throws RuleException, BusinessException, ApiException {

        // given
        final MigrationSubscriber migrationSubscriber = new MigrationSubscriber();
        migrationSubscriber.setCustomerId(1l);
        migrationSubscriber.setSubscriberId(1l);
        migrationSubscriber.setPackageId(1l);
        migrationSubscriber.setOperationDate(Date.from(LocalDate.of(2021, 4, 9).atStartOfDay().atZone(ZoneId.systemDefault()).toInstant()));

        final AbonadosCCDTO subscriberEntity = new AbonadosCCDTO(migrationSubscriber.getSubscriberId());
        subscriberEntity.setFecInstalacion(Date.from(LocalDate.of(2021, 1, 1).atStartOfDay().atZone(ZoneId.systemDefault()).toInstant()));
        subscriberEntity.setId(migrationSubscriber.getSubscriberId());
        subscriberEntity.setPaquete(new PaquetesMKDTO(1l));
        subscriberEntity.setServicios(new ArrayList<>());
        AbonadoServicioCCDTO optionalService = new AbonadoServicioCCDTO();
        subscriberEntity.getServicios().add(optionalService);

        given(abonadosCCBusiness.findByIdWithServices(argThat(ab -> ab.getId().equals(migrationSubscriber.getSubscriberId()))))
                .willReturn(subscriberEntity);

        // when
        avatelAteneaMigrationBusiness.packageChange(migrationSubscriber);

        // then
        ArgumentCaptor<AbonadosCCDTO> updateSubscriber = ArgumentCaptor.forClass(AbonadosCCDTO.class);
        verify(abonadosCCBusiness).modify(updateSubscriber.capture());

        Assertions.assertThat(updateSubscriber.getValue().getServicios()).isNotEmpty();
        Assertions.assertThat(updateSubscriber.getValue().getServicios().get(0).getFinalizar()).isEqualTo(Boolean.TRUE);
        Assertions.assertThat(updateSubscriber.getValue().getServicios().get(0).getFecHasta())
                .isEqualTo(UtilsEnum.instance.limpiarFecha(migrationSubscriber.getOperationDate()));

    }

    @Test
    public void shouldMigrateSubscriberWhenSubscriber_Optional_NoFather_NoDefaultService_NoDismissOldServices_CustomAmmount_CustomName()
            throws RuleException, BusinessException, ApiException {

        // given
        final long idOptionalService = 1l;
        final MigrationSubscriber migrationSubscriber = new MigrationSubscriber();
        migrationSubscriber.setCustomerId(1l);
        migrationSubscriber.setSubscriberId(1l);
        migrationSubscriber.setPackageId(1l);
        migrationSubscriber.setOperationDate(Date.from(LocalDate.of(2021, 4, 9).atStartOfDay().atZone(ZoneId.systemDefault()).toInstant()));
        final MigrationService service = new MigrationService();
        service.setIdService(idOptionalService);
        service.setAmount(20.4d);
        service.setName(UUID.randomUUID().toString());
        migrationSubscriber.setOptionalService(Collections.singletonList(service));

        final AbonadosCCDTO subscriberEntity = new AbonadosCCDTO(migrationSubscriber.getSubscriberId());
        subscriberEntity.setFecInstalacion(Date.from(LocalDate.of(2021, 1, 1).atStartOfDay().atZone(ZoneId.systemDefault()).toInstant()));
        subscriberEntity.setId(migrationSubscriber.getSubscriberId());
        subscriberEntity.setPaquete(new PaquetesMKDTO(1l));

        final PaqueteServicioMKDTO paqueteServicio = new PaqueteServicioMKDTO(new PaquetesMKDTO(migrationSubscriber.getPackageId()));
        paqueteServicio.setIndSelected(0);
        paqueteServicio.setIndOpcional(true);
        paqueteServicio.setServicio(new ServiciosMKDTO(idOptionalService, "service_name"));
        paqueteServicio.setIndFacturable(true);
        paqueteServicio.setImpPrecio(10d);
        paqueteServicio.setNumCiclosAplicar(1l);
        paqueteServicio.setNumCiclosFact(2l);

        given(abonadosCCBusiness.findByIdWithServices(argThat(ab -> ab.getId().equals(migrationSubscriber.getSubscriberId()))))
                .willReturn(subscriberEntity);

        given(paqueteServicioMKBusiness.find(argThat(paquete -> paquete.getPaquete().getId().equals(migrationSubscriber.getPackageId()))))
                .willReturn(Collections.singletonList(paqueteServicio));

        // when
        avatelAteneaMigrationBusiness.packageChange(migrationSubscriber);

        // then
        ArgumentCaptor<AbonadosCCDTO> updateSubscriber = ArgumentCaptor.forClass(AbonadosCCDTO.class);
        verify(abonadosCCBusiness).modify(updateSubscriber.capture());

        Assertions.assertThat(updateSubscriber.getValue().getServicios()).isNotEmpty();

        AbonadoServicioCCDTO newService = updateSubscriber.getValue().getServicios().get(0);

        Assertions.assertThat(newService.getFecDesde()).isEqualTo(UtilsEnum.instance.limpiarFecha(migrationSubscriber.getOperationDate()));
        Assertions.assertThat(newService.getFecHasta()).isNull();
        Assertions.assertThat(newService.getIndFacturable()).isEqualTo(paqueteServicio.getIndFacturable() ? 1 : 0);
        Assertions.assertThat(newService.getIndProrrateo()).isEqualTo(1);
        Assertions.assertThat(newService.getImpPrecio()).isEqualTo(service.getAmount());
        Assertions.assertThat(newService.getNumCiclosAplicar()).isEqualTo(paqueteServicio.getNumCiclosAplicar());
        Assertions.assertThat(newService.getNumCiclosFact()).isEqualTo(paqueteServicio.getNumCiclosFact());
        Assertions.assertThat(newService.getTxtConcepto()).isEqualTo(service.getName());

    }

    @Test
    public void shouldMigrateSubscriberWhenSubscriber_Optional_NoFather_NoDefaultService_NoDismissOldServices_NoName_NoAmount()
            throws RuleException, BusinessException, ApiException {

        // given
        final long idOptionalService = 1l;
        final MigrationSubscriber migrationSubscriber = new MigrationSubscriber();
        migrationSubscriber.setCustomerId(1l);
        migrationSubscriber.setSubscriberId(1l);
        migrationSubscriber.setPackageId(1l);
        migrationSubscriber.setOperationDate(Date.from(LocalDate.of(2021, 4, 9).atStartOfDay().atZone(ZoneId.systemDefault()).toInstant()));
        final MigrationService service = new MigrationService();
        service.setIdService(idOptionalService);
        migrationSubscriber.setOptionalService(Collections.singletonList(service));

        final AbonadosCCDTO subscriberEntity = new AbonadosCCDTO(migrationSubscriber.getSubscriberId());
        subscriberEntity.setFecInstalacion(Date.from(LocalDate.of(2021, 1, 1).atStartOfDay().atZone(ZoneId.systemDefault()).toInstant()));
        subscriberEntity.setId(migrationSubscriber.getSubscriberId());
        subscriberEntity.setPaquete(new PaquetesMKDTO(1l));

        final PaqueteServicioMKDTO paqueteServicio = new PaqueteServicioMKDTO(new PaquetesMKDTO(migrationSubscriber.getPackageId()));
        paqueteServicio.setIndSelected(0);
        paqueteServicio.setIndOpcional(true);
        paqueteServicio.setServicio(new ServiciosMKDTO(idOptionalService, "service_name"));
        paqueteServicio.setIndFacturable(true);
        paqueteServicio.setImpPrecio(10d);
        paqueteServicio.setName(UUID.randomUUID().toString());
        paqueteServicio.setNumCiclosAplicar(1l);
        paqueteServicio.setNumCiclosFact(2l);

        given(abonadosCCBusiness.findByIdWithServices(argThat(ab -> ab.getId().equals(migrationSubscriber.getSubscriberId()))))
                .willReturn(subscriberEntity);

        given(paqueteServicioMKBusiness.find(argThat(paquete -> paquete.getPaquete().getId().equals(migrationSubscriber.getPackageId()))))
                .willReturn(Collections.singletonList(paqueteServicio));

        // when
        avatelAteneaMigrationBusiness.packageChange(migrationSubscriber);

        // then
        ArgumentCaptor<AbonadosCCDTO> updateSubscriber = ArgumentCaptor.forClass(AbonadosCCDTO.class);
        verify(abonadosCCBusiness).modify(updateSubscriber.capture());

        Assertions.assertThat(updateSubscriber.getValue().getServicios()).isNotEmpty();

        AbonadoServicioCCDTO newService = updateSubscriber.getValue().getServicios().get(0);

        Assertions.assertThat(newService.getFecDesde()).isEqualTo(UtilsEnum.instance.limpiarFecha(migrationSubscriber.getOperationDate()));
        Assertions.assertThat(newService.getFecHasta()).isNull();
        Assertions.assertThat(newService.getIndFacturable()).isEqualTo(paqueteServicio.getIndFacturable() ? 1 : 0);
        Assertions.assertThat(newService.getIndProrrateo()).isEqualTo(1);
        Assertions.assertThat(newService.getImpPrecio()).isEqualTo(paqueteServicio.getImpPrecio());
        Assertions.assertThat(newService.getNumCiclosAplicar()).isEqualTo(paqueteServicio.getNumCiclosAplicar());
        Assertions.assertThat(newService.getNumCiclosFact()).isEqualTo(paqueteServicio.getNumCiclosFact());
        Assertions.assertThat(newService.getTxtConcepto()).isEqualTo(paqueteServicio.getServicio().getName());

    }
}
