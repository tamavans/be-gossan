package es.gossan.be.clients.avatel.atenea.business;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.bi.facturacion.business.ICargosBIBusiness;
import es.gossan.be.app.bi.facturacion.business.IConceptosBIBusiness;
import es.gossan.be.app.bi.facturacion.business.IPeriodosBIBusiness;
import es.gossan.be.app.cc.abonados.business.IAbonadoAtributoCCBusiness;
import es.gossan.be.app.cc.abonados.business.IAbonadosCCBusiness;
import es.gossan.be.app.mk.business.IPaqueteServicioMKBusiness;
import es.gossan.be.clients.avatel.atenea.dto.MigrationService;
import es.gossan.be.clients.avatel.atenea.dto.MigrationSubscriber;
import es.gossan.be.clients.avatel.atenea.dto.PhoneTransactionInfo;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.be.mq.business.IMessageMQBusiness;
import es.gossan.common.dto.app.bi.facturacion.CargosBIDTO;
import es.gossan.common.dto.app.bi.facturacion.ConceptosBIDTO;
import es.gossan.common.dto.app.bi.facturacion.PeriodosBIDTO;
import es.gossan.common.dto.app.cc.abonados.AbonadoAtributoCCDTO;
import es.gossan.common.dto.app.cc.abonados.AbonadoLockStatus;
import es.gossan.common.dto.app.cc.abonados.AbonadoObsCCDTO;
import es.gossan.common.dto.app.cc.abonados.AbonadoObsOperacionEnum;
import es.gossan.common.dto.app.cc.abonados.AbonadosCCDTO;
import es.gossan.common.dto.app.cc.clientes.AtributosDTO;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.app.ge.MotivosOperEnum;
import es.gossan.common.dto.app.ge.MotivosOperGEDTO;
import es.gossan.common.dto.app.mk.comercial.PaqueteServicioMKDTO;
import es.gossan.common.dto.app.mk.comercial.PaquetesMKDTO;
import es.gossan.common.dto.mq.ConstantesMQ;
import es.gossan.common.dto.mq.MessageMQDTO;
import es.gossan.common.dto.mq.QueueMQDTO;
import es.gossan.common.dto.mq.StatusMessageMQ;
import es.gossan.common.lang.FinalKeyPropertiesEnum;
import es.gossan.common.utils.Constantes;
import es.gossan.common.utils.Constantes.Atributos.Telefonia;
import es.gossan.common.utils.IUtilsMessages;
import es.gossan.common.utils.UtilsEnum;
import es.gossan.common.utils.formatters.GosFormatter;

@Component("avatelAteneaBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class AvatelAteneaBusinessImpl implements AvatelAteneaBusiness {

    /**
     * 
     */
    private static final long serialVersionUID = 4719391733548051510L;

    private static final Logger logger = Logger.getLogger(AvatelAteneaBusiness.class);

    @Autowired
    private AvatelAteneaMigrationBusiness avatelAteneaMigrationBusiness;

    @Autowired
    private IPaqueteServicioMKBusiness paqueteServicioMKBusiness;

    @Autowired
    private IAbonadosCCBusiness abonadosCCBusiness;

    @Autowired
    private IAbonadoAtributoCCBusiness abonadoAtributoCCBusiness;

    @Autowired
    private IConceptosBIBusiness conceptosBIBusiness;

    @Autowired
    private ICargosBIBusiness cargosBIBusiness;

    @Autowired
    private IPeriodosBIBusiness periodosBIBusiness;

    @Autowired
    private IUtilsMessages utilsMessages;

    @Autowired
    private IMessageMQBusiness messageMQBusiness;

    @Override
    public void subscriberConfirm(PhoneTransactionInfo phoneTransaction) throws RuleException, BusinessException, ApiException {
        AbonadosCCDTO filtroTxtTerminalCliente = new AbonadosCCDTO();

        filtroTxtTerminalCliente.setCliente(new ClienteCCDTO(phoneTransaction.getCustomerId()));
        filtroTxtTerminalCliente.setTxtTerminal(phoneTransaction.getMsisdn());

        List<AbonadosCCDTO> list = abonadosCCBusiness.find(filtroTxtTerminalCliente);

        if (list == null || list.isEmpty()) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_RECURSO_NO_ENCONTRADO));
        }
        AbonadosCCDTO abonado = list.get(0);

        Optional<String> ordenId = getOrdenId(abonado);

        if (ordenId.isPresent() && !ordenId.get().equalsIgnoreCase(phoneTransaction.getTransactionId()))
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_ABONADO_ATENEA_VALIDAR_TX));

        else if (!ordenId.isPresent()) {
            saveOrdenId(abonado, phoneTransaction.getTransactionId());
        }

        if (abonado.getLockStatus() != null && abonado.getLockStatus().intValue() == AbonadoLockStatus.MIGRATING.value()) {
            migration(abonado, UtilsEnum.instance.limpiarFecha(phoneTransaction.getOperationDate()));
        } else {
            install(abonado, UtilsEnum.instance.limpiarFecha(phoneTransaction.getOperationDate()));
        }

    }

    private void saveOrdenId(AbonadosCCDTO abonado, String transactionId) {
        try {
            AbonadoAtributoCCDTO ordenAttr = abonadoAtributoCCBusiness.findById(
                    new AbonadoAtributoCCDTO(new AbonadosCCDTO(abonado.getId()), new AtributosDTO(Constantes.Atributos.Telefonia.MOVIL_ORDEN_ID)));

            if (ordenAttr != null) {
                ordenAttr.setValue(transactionId);
                abonadoAtributoCCBusiness.modify(ordenAttr);
            } else {
                abonadoAtributoCCBusiness.persistir(new AbonadoAtributoCCDTO(abonado.getId(), Telefonia.MOVIL_ORDEN_ID, transactionId));
            }
        } catch (Exception ex) {
            logger.warn(ex.getMessage(), ex);
        }

    }

    private void install(AbonadosCCDTO abonado, Date install) throws RuleException, BusinessException, ApiException {

        if (abonado.getFecInstalacion() != null)
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_ABONADO_VALIDAR_INSTALADO));

        Date fechaInstall = null;
        Date fechaLimite = abonadosCCBusiness.fechaMenorRALLamadas(abonado);

        // Nos quedamos con la menor
        if (fechaLimite != null && UtilsEnum.instance.limpiarFecha(install).after(UtilsEnum.instance.limpiarFecha(fechaLimite))) {
            fechaInstall = fechaLimite;
        } else {
            fechaInstall = UtilsEnum.instance.limpiarFecha(install);
        }
        abonado.setPropagateMQ(Boolean.FALSE);
        abonado.setFecInstalacion(UtilsEnum.instance.limpiarFecha(fechaInstall));
        abonadosCCBusiness.instalar(abonado);

        addCharges(abonado);
    }

    private void addCharges(AbonadosCCDTO abonado) throws BusinessException, RuleException, ApiException {
        AbonadoAtributoCCDTO atributoNumeracion = abonadoAtributoCCBusiness.findById(
                new AbonadoAtributoCCDTO(new AbonadosCCDTO(abonado.getId()), new AtributosDTO(Constantes.Atributos.Telefonia.MOVIL_TIPO_NUMERACION)));
        if (atributoNumeracion != null) {
            String numeracion = atributoNumeracion.getValue();
            if ("1".equals(numeracion)) {
                // gold
                cargosBIBusiness.create(getCargo(abonado, Constantes.Conceptos.ATENENA_NUMERACION_GOLD));
            } else if ("2".equals(numeracion)) {
                // plantinum
                cargosBIBusiness.create(getCargo(abonado, Constantes.Conceptos.ATENENA_NUMERACION_PLATINUM));
            }
        }
    }

    private CargosBIDTO getCargo(AbonadosCCDTO subscriber, long conceptoNumeracion) throws BusinessException, RuleException, ApiException {

        CargosBIDTO cargo = new CargosBIDTO();
        cargo.setCodAbonado(subscriber.getId());
        cargo.setCodCliente(subscriber.getCliente().getId());
        cargo.setFecCargos(new java.util.Date());
        cargo.setPeriodo(obtenerPeriodoActual(subscriber.getCliente().getId()));

        ConceptosBIDTO concepto = conceptosBIBusiness.findById(new ConceptosBIDTO(conceptoNumeracion));
        cargo.setConcepto(concepto);
        cargo.setTxtConcepto(concepto.getName());
        cargo.setImpCargo(concepto.getImporte());
        cargo.setNumUnidades(1d);

        return cargo;
    }

    private void migration(AbonadosCCDTO subscriber, Date migrationDate) throws RuleException, BusinessException, ApiException {

        MigrationSubscriber migrationSubscriber = new MigrationSubscriber();
        migrationSubscriber.setCustomerId(subscriber.getCliente().getId());
        migrationSubscriber.setSubscriberId(subscriber.getId());
        migrationSubscriber.setOperationDate(migrationDate);

        Optional<Long> packageId = getPackageMigration(subscriber.getId());
        if (!packageId.isPresent())
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "Attr Migrated offer Id"));

        migrationSubscriber.setPackageId(packageId.get());

        List<MigrationService> migrationService = getOptionalService(subscriber.getId(), packageId.get());
        if (!migrationService.isEmpty()) {
            migrationSubscriber.setOptionalService(migrationService);
        }

        Optional<Long> fatherSubscriber = getFatherMigration(subscriber.getId());
        if (fatherSubscriber.isPresent())
            migrationSubscriber.setSubscriberFtthId(fatherSubscriber.get());

        avatelAteneaMigrationBusiness.packageChange(migrationSubscriber);
    }

    private Optional<Long> getPackageMigration(Long subscriberId) throws BusinessException, RuleException, ApiException {
        AbonadoAtributoCCDTO packageMigration = abonadoAtributoCCBusiness.findById(
                new AbonadoAtributoCCDTO(new AbonadosCCDTO(subscriberId), new AtributosDTO(Constantes.Atributos.Telefonia.MOVIL_MIGRATED_OFFER_ID)));
        if (packageMigration != null)
            return Optional.of(Long.parseLong(StringUtils.trim(packageMigration.getValue())));
        return Optional.empty();
    }

    private Optional<Long> getFatherMigration(Long subscriberId) throws BusinessException, RuleException, ApiException {
        AbonadoAtributoCCDTO fatherMigration = abonadoAtributoCCBusiness.findById(
                new AbonadoAtributoCCDTO(new AbonadosCCDTO(subscriberId), new AtributosDTO(Constantes.Atributos.Telefonia.MOVIL_MIGRATED_FATHER_ID)));
        if (fatherMigration != null)
            return Optional.of(Long.parseLong(StringUtils.trim(fatherMigration.getValue())));
        return Optional.empty();
    }

    private List<MigrationService> getOptionalService(Long subscriberId, Long packageId) throws BusinessException, RuleException, ApiException {

        List<PaqueteServicioMKDTO> servicios = paqueteServicioMKBusiness.find(new PaqueteServicioMKDTO(new PaquetesMKDTO(packageId)));

        Set<Long> servicesSelecteds = getUserSelectedServices(subscriberId);
        if (servicios != null) {
            List<MigrationService> createNewServices = new ArrayList<>();
            for (PaqueteServicioMKDTO item : servicios) {
                if (servicesSelecteds.contains(item.getServicio().getId())
                        || Boolean.TRUE.equals(item.getbIndOpcional()) && item.getIndSelected() != null && item.getIndSelected().intValue() == 1) {
                    MigrationService migrationService = new MigrationService();
                    migrationService.setIdService(item.getServicio().getId());
                    createNewServices.add(migrationService);
                }
            }
            return createNewServices;
        }
        return Collections.emptyList();
    }

    private Set<Long> getUserSelectedServices(Long subscriberId) {
        try {
            AbonadoAtributoCCDTO packageMigration = abonadoAtributoCCBusiness.findById(new AbonadoAtributoCCDTO(new AbonadosCCDTO(subscriberId),
                    new AtributosDTO(Constantes.Atributos.Telefonia.MOVIL_MIGRATED_SERVICES_ID)));
            if (packageMigration != null && !StringUtils.isBlank(packageMigration.getValue())) {
                Set<Long> servicesId = new TreeSet<>();
                for (String item : UtilsEnum.instance.tokenizer(packageMigration.getValue())) {
                    servicesId.add(Long.parseLong(item));
                }
                return servicesId;
            }
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        }

        return Collections.emptySet();
    }

    public PeriodosBIDTO obtenerPeriodoActual(Long codCliente) throws BusinessException, RuleException, ApiException {
        PeriodosBIDTO periodoActual = null;
        PeriodosBIDTO filtroPeriodoCliente = new PeriodosBIDTO();
        filtroPeriodoCliente.setCodCliente(codCliente);
        periodoActual = periodosBIBusiness.obtenerSiguientePeriodoAFacturarCliente(filtroPeriodoCliente);
        if (periodoActual == null) {

            PeriodosBIDTO primerPeridoNoFacturado = new PeriodosBIDTO();
            primerPeridoNoFacturado.setFecDesde(new Date());
            primerPeridoNoFacturado.setIndFacturado(0);
            List<PeriodosBIDTO> resultados = periodosBIBusiness.find(primerPeridoNoFacturado);
            if (resultados != null && !resultados.isEmpty()) {
                periodoActual = resultados.get(0);
            }
        }

        return periodoActual;
    }

    private Optional<String> getOrdenId(AbonadosCCDTO subscriber) {
        try {
            AbonadoAtributoCCDTO ordenAttr = abonadoAtributoCCBusiness.findById(
                    new AbonadoAtributoCCDTO(new AbonadosCCDTO(subscriber.getId()), new AtributosDTO(Constantes.Atributos.Telefonia.MOVIL_ORDEN_ID)));
            if (ordenAttr != null) {
                if (StringUtils.isNotBlank(ordenAttr.getValue())) {
                    return Optional.of(ordenAttr.getValue());
                }
            }
        } catch (Exception ex) {
            logger.warn(ex.getMessage(), ex);
        }
        return Optional.empty();
    }

    @Override
    public void subscriberDismiss(PhoneTransactionInfo phoneTransaction) throws RuleException, BusinessException, ApiException {
        AbonadosCCDTO filtroTxtTerminalCliente = new AbonadosCCDTO();
        filtroTxtTerminalCliente.setCliente(new ClienteCCDTO(phoneTransaction.getCustomerId()));
        filtroTxtTerminalCliente.setTxtTerminal(phoneTransaction.getMsisdn());

        List<AbonadosCCDTO> list = abonadosCCBusiness.find(filtroTxtTerminalCliente);

        if (list == null || list.isEmpty()) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_RECURSO_NO_ENCONTRADO));
        }

        AbonadosCCDTO abonado = list.get(0);

        if (abonado.getFecBaja() == null) {
            AbonadosCCDTO abn = new AbonadosCCDTO();
            abn.setId(abonado.getId());

            GregorianCalendar now = new GregorianCalendar();
            now.set(Calendar.DAY_OF_MONTH, 1);
            now.add(Calendar.MONTH, 1);
            abn.setFecBaja(UtilsEnum.instance.limpiarFecha(now.getTime()));

            abn.setFecDesde(abonado.getFecDesde());
            abn.setFecInstalacion(abonado.getFecInstalacion());

            abn.setTxtTerminal(abonado.getTxtTerminal());
            abn.setPaquete(abonado.getPaquete());
            abn.setPlanTarifario(abonado.getPlanTarifario());
            abn.setCliente(abonado.getCliente());
            abn.setAbonadoObs(new AbonadoObsCCDTO());
            abn.getAbonadoObs().setAbonado(abn);
            abn.getAbonadoObs().setMotivo(new MotivosOperGEDTO());
            abn.getAbonadoObs().getMotivo().setId(9000001l);
            abn.getAbonadoObs().getMotivo().setCodOperacion(MotivosOperEnum.BAJA_ABONADO.getValue());
            abn.getAbonadoObs().setOperacion(AbonadoObsOperacionEnum.BAJA);
            abn.getAbonadoObs().setTxtObservacion(String.format("Portabilidad Donante, fecha solicitud %s",
                    new SimpleDateFormat(GosFormatter.Date.DATE_FORMAT).format(phoneTransaction.getOperationDate())));
            abn.setPropagateMQ(false);
            abonadosCCBusiness.bajaAbonado(abn);

        } else {
            MessageMQDTO mssg = new MessageMQDTO();
            mssg.setStatus(StatusMessageMQ.NO_READ);
            mssg.setQueue(new QueueMQDTO(ConstantesMQ.Queues.BAJA_ABONADO));
            mssg.setMessage(new StringBuilder().append("%\"").append(ConstantesMQ.AttributesJSON.COD_ABONADO).append("\": ").append(abonado.getId())
                    .append("%").toString());

            List<MessageMQDTO> listMessage = messageMQBusiness.find(mssg);
            if (listMessage != null) {
                for (MessageMQDTO message : listMessage) {
                    messageMQBusiness.delete(message);
                }

            }
        }

    }

}
