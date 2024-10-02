package es.gossan.be.clients.avatel.atenea.business;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.cc.abonados.business.IAbonadosCCBusiness;
import es.gossan.be.clients.avatel.atenea.dto.MigrationService;
import es.gossan.be.clients.avatel.atenea.dto.MigrationSubscriber;
import es.gossan.common.dto.app.cc.abonados.AbonadoServicioCCDTO;
import es.gossan.common.dto.app.cc.abonados.AbonadosCCDTO;
import es.gossan.common.dto.app.mk.comercial.PaqueteServicioMKDTO;
import es.gossan.common.dto.app.mk.comercial.PaquetesMKDTO;
import es.gossan.common.dto.app.pr.ProvisionEnum;
import es.gossan.common.lang.FinalKeyPropertiesEnum;
import es.gossan.common.utils.IUtilsMessages;
import es.gossan.common.utils.UtilsEnum;
import es.gossan.kernel.app.mk.business.IPaqueteServicioMKBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;

@Component("avatelAteneaMigrationBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class AvatelAteneaMigrationBusinessImpl implements AvatelAteneaMigrationBusiness {

    @Autowired
    private IAbonadosCCBusiness abonadosCCBusiness;
    @Autowired
    private IPaqueteServicioMKBusiness paqueteServicioMKBusiness;
    @Autowired
    private IUtilsMessages utilsMessages;

    @Override
    public void packageChange(MigrationSubscriber migrationData) throws RuleException, BusinessException, ApiException {

        validateDataMigration(migrationData);

        Map<Long, PaqueteServicioMKDTO> contractableOptionalServices = getOptionalServices(migrationData.getPackageId());

        validateOptionalServices(migrationData, contractableOptionalServices);

        AbonadosCCDTO subscriber = abonadosCCBusiness.findByIdWithServices(new AbonadosCCDTO(migrationData.getSubscriberId()));

        validateSubscriber(subscriber, migrationData);

        subscriber.setCodProvision(ProvisionEnum.ATENEA.getValue());
        subscriber.setFechaOperacion(UtilsEnum.instance.limpiarFecha(migrationData.getOperationDate()));
        subscriber.setHistorico(Boolean.TRUE);
        subscriber.setPaquete(new PaquetesMKDTO(migrationData.getPackageId()));
        subscriber.setLockStatus(null);
        subscriber.setPlanTarifario(null);

        if (migrationData.getSubscriberFtthId() != null)
            subscriber.setCodAbonadoPadre(migrationData.getSubscriberFtthId());

        if (migrationData.getSubscriberPrincipalLineId() != null)
            subscriber.setCodAbonadoPadre(migrationData.getSubscriberPrincipalLineId());

        if (subscriber.getServicios() != null && !subscriber.getServicios().isEmpty()) {
            for (AbonadoServicioCCDTO service : subscriber.getServicios()) {
                service.setFinalizar(Boolean.TRUE);
                service.setFecHasta(subscriber.getFechaOperacion());
            }
        }

        addOptionalServices(migrationData, subscriber, contractableOptionalServices);

        abonadosCCBusiness.modify(subscriber);
    }

    private void validateDataMigration(MigrationSubscriber migrationData) throws RuleException {
        if (migrationData.getCustomerId() == null)
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "customerId"));

        if (migrationData.getSubscriberId() == null)
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "subscriberId"));

        if (migrationData.getPackageId() == null)
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "packageId"));

        if (migrationData.getOperationDate() == null)
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "operationDate"));
    }

    private void validateOptionalServices(MigrationSubscriber migrationData, Map<Long, PaqueteServicioMKDTO> contractableOptionalServices)
            throws RuleException {
        if (migrationData.getOptionalService() != null && !migrationData.getOptionalService().isEmpty()) {
            for (MigrationService service : migrationData.getOptionalService())
                if (!contractableOptionalServices.containsKey(service.getIdService()))
                    throw new RuleException(
                            utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_ABONADO_VALIDAR_OP_REJECTED_NOT_SERVICE_AVAILABLE));
        }
    }

    private void validateSubscriber(AbonadosCCDTO subscriber, MigrationSubscriber migrationData) throws RuleException {
        if (subscriber.getFecBaja() != null)
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_ABONADO_VALIDAR_OP_REJECTED_STATUS_DISMISS));

        if (!subscriber.isInstalled())
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_ABONADO_VALIDAR_OP_REJECTED_STATUS_NOT_INSTALL));

        if (!subscriber.getFecInstalacion().before(migrationData.getOperationDate()))
            throw new RuleException(
                    utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_ABONADO_VALIDAR_OP_REJECTED_INSTALL_EQUAL_AFTER_OPERATION));
    }

    private Map<Long, PaqueteServicioMKDTO> getOptionalServices(Long packageId) throws BusinessException, RuleException, ApiException {
        Map<Long, PaqueteServicioMKDTO> optionalServices = new TreeMap<>();

        List<PaqueteServicioMKDTO> allServices = paqueteServicioMKBusiness.find(new PaqueteServicioMKDTO(new PaquetesMKDTO(packageId)));

        if (allServices != null && !allServices.isEmpty()) {
            for (PaqueteServicioMKDTO packService : allServices)
                if (Boolean.TRUE.equals(packService.getbIndOpcional()))
                    optionalServices.put(packService.getServicio().getId(), packService);
        }

        return optionalServices;
    }

    private void addOptionalServices(MigrationSubscriber migrationData, AbonadosCCDTO subscriber,
            Map<Long, PaqueteServicioMKDTO> contractableOptionalServices) {
        if (migrationData.getOptionalService() != null && !migrationData.getOptionalService().isEmpty()) {

            if (subscriber.getServicios() == null) {
                subscriber.setServicios(new ArrayList<>());
            }

            AbonadoServicioCCDTO newService = null;
            PaqueteServicioMKDTO entityService = null;
            for (MigrationService contractableService : migrationData.getOptionalService()) {

                entityService = contractableOptionalServices.get(contractableService.getIdService());

                newService = new AbonadoServicioCCDTO();
                newService.addService(entityService.getServicio());
                newService.setAbonado(new AbonadosCCDTO(subscriber.getId()));
                newService.setIndFacturable(Boolean.TRUE.equals(entityService.getIndFacturable()) ? 1 : 0);
                newService.setFecDesde(subscriber.getFechaOperacion());
                newService.setIndProrrateo(1);
                newService.setNumCiclosAplicar(entityService.getNumCiclosAplicar());
                newService.setNumCiclosFact(entityService.getNumCiclosFact());

                if (contractableService.getAmount() != null) {
                    newService.setImpPrecio(contractableService.getAmount());
                } else {
                    newService.setImpPrecio(entityService.getImpPrecio());
                }

                if (StringUtils.isNotBlank(contractableService.getName())) {
                    newService.setTxtConcepto(contractableService.getName());
                } else {
                    newService.setTxtConcepto(entityService.getServicio().getName());
                }

                subscriber.getServicios().add(newService);
            }
        }
    }
}
