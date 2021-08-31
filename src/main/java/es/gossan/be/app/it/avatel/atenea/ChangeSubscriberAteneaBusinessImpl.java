package es.gossan.be.app.it.avatel.atenea;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.cc.abonados.business.CambiaAbonadosCCBusiness;
import es.gossan.be.app.cc.abonados.business.IAbonadosCCBusiness;
import es.gossan.be.app.cc.clientes.business.IClienteCCBusiness;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.BusinessInternalException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.system.communication.mail.business.IClienteMailBusiness;
import es.gossan.be.system.communication.mail.exception.MailGosException;
import es.gossan.be.system.param.business.IParamGSBusiness;
import es.gossan.common.dto.app.cc.abonados.AbonadosCCDTO;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.app.gs.param.ParamGSDTO;
import es.gossan.common.dto.app.pr.ProvisionEnum;
import es.gossan.common.dto.mail.MailDTO;
import es.gossan.common.lang.FinalKeyPropertiesEnum;
import es.gossan.common.utils.IUtilsMessages;
import es.gossan.common.utils.UtilsEnum;
import es.gossan.it.atenea.AteneaDataException;
import es.gossan.it.atenea.AteneaServiceFactory;
import es.gossan.it.atenea.model.customer.UpdateCustomer;
import es.gossan.it.atenea.service.line.ChangeCustomerLineService;
import es.gossan.it.atenea.service.line.ServicesLineService;

@Component("changeSubscriberAteneaBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class ChangeSubscriberAteneaBusinessImpl implements ChangeSubscriberAteneaBusiness {

    /**
     * 
     */
    private static final long serialVersionUID = -9087531114544966915L;

    private static final Logger logger = Logger.getLogger(ChangeSubscriberAteneaBusinessImpl.class);

    @Autowired
    private CreateAteneaFactory createAteneaFactory;
    @Autowired
    private IAbonadosCCBusiness abonadosCCBusiness;
    @Autowired
    private RollbackIndexChangeSubscriberAtenea rollbackIndexChangeSubscriberAtenea;
    @Autowired
    private CambiaAbonadosCCBusiness cambiaAbonadosCCBusiness;
    @Autowired
    private IClienteCCBusiness clienteCCBusiness;
    @Autowired
    private transient IUtilsMessages utilsMessages;
    @Autowired
    private IClienteMailBusiness clienteMailBusiness;
    @Autowired
    private IParamGSBusiness paramGSBusiness;

    public void changeCustomer(AbonadosCCDTO subscriber) throws RuleException, BusinessException {

        ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.FUNC_ACTIVE_ATENEA_CHANGE);
        if (param != null && !StringUtils.isBlank(param.getValor())) {

            AbonadosCCDTO origenSubscriber = abonadosCCBusiness.findById(new AbonadosCCDTO(subscriber.getId()));
            ClienteCCDTO destinoCustomer = clienteCCBusiness.findById(new ClienteCCDTO(subscriber.getCliente().getId()));
            ClienteCCDTO origenCustomer = clienteCCBusiness.clienteBasicoPorID(new ClienteCCDTO(origenSubscriber.getCliente().getId()));

            validarNoTienenMismoDominio(origenCustomer, destinoCustomer);

            List<AbonadosCCDTO> listChilds = abonadosCCBusiness.getChilds(new AbonadosCCDTO(origenSubscriber.getId()));

            Optional<AteneaServiceFactory> serviceFactory = createAteneaFactory
                    .getInstance(abonadosCCBusiness.obtenerDominio(new AbonadosCCDTO(subscriber.getId())));

            if (serviceFactory.isPresent()) {
                ChangeCustomerLineService ateneaLineChangeCustomerService = serviceFactory.get().createChangeCustomerLineService();
                ServicesLineService ateneaLineService = serviceFactory.get().createServicesLineService();

                validarNoHayTransaccionEnCursoParaLaOperacion(ateneaLineService, origenSubscriber, listChilds);

                cambiaAbonadosCCBusiness.cambiarAbonoCliente(subscriber);

                changeAteneaSubscriber(ateneaLineChangeCustomerService, destinoCustomer, origenSubscriber, listChilds);

                enviarMailParaMovilNoAteneaEnMigracion(ateneaLineService, origenCustomer, destinoCustomer, origenSubscriber, listChilds);
            } else {
                cambiaAbonadosCCBusiness.cambiarAbonoCliente(subscriber);
            }

        } else {
            cambiaAbonadosCCBusiness.cambiarAbonoCliente(subscriber);
        }

    }

    private void validarNoTienenMismoDominio(ClienteCCDTO origen, ClienteCCDTO destino) throws RuleException {
        if (origen.getDomain() == null && destino.getDomain() != null
                || origen.getDomain() != null && !origen.getDomain().equals(destino.getDomain())) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGES_ABONADO_CAMBIO_CLIENTE_DIFERENTES_DOMINIOS));
        }
    }

    private void validarNoHayTransaccionEnCursoParaLaOperacion(ServicesLineService ateneaService, AbonadosCCDTO subscriber,
            List<AbonadosCCDTO> childs) throws RuleException {

        validarTelefonoSinTransaccionEnCurso(ateneaService, subscriber);

        if (childs != null && !childs.isEmpty()) {
            for (AbonadosCCDTO item : childs) {
                validarTelefonoSinTransaccionEnCurso(ateneaService, item);
            }
        }

    }

    private void validarTelefonoSinTransaccionEnCurso(ServicesLineService ateneaService, AbonadosCCDTO subscriber) throws RuleException {
        if (esMovilSinProvisionAtenea(subscriber)) {
            try {
                Optional<String> transaction = ateneaService.hasActiveTransaction(subscriber.getTxtTerminal());
                if (transaction.isPresent()) {
                    throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGES_ATENEA_CANCEL_ACTION_TX_IN_PROGRESS,
                            subscriber.getTxtTerminal()));
                }
            } catch (AteneaDataException e) {
                throw new RuleException(e.getMessage(), e);
            }
        }
    }

    private void changeAteneaSubscriber(ChangeCustomerLineService ateneaLineChangeCustomerService, ClienteCCDTO destinoCustomer,
            AbonadosCCDTO origenSubscriber, List<AbonadosCCDTO> listChilds) throws RuleException {

        try {
            // TODO si es provision atenea sólo puede tener hijos --> regla de negocio un abonado atenea de telefono hijo no puede tener otro hijo!!!
            if (origenSubscriber.getCodProvision() != null && origenSubscriber.getCodProvision().intValue() == ProvisionEnum.ATENEA.getValue()) {
                ateneaLineChangeCustomerService
                        .update(Collections.singletonList(GetUpdateCustomerRequest.from.customer(destinoCustomer, origenSubscriber)));
            } else {
                List<UpdateCustomer> updateLineCustomer = getUpdateCustomers(destinoCustomer, listChilds);
                if (!updateLineCustomer.isEmpty()) {
                    ateneaLineChangeCustomerService.update(updateLineCustomer);
                }
            }

        } catch (AteneaDataException e) {
            rollbackIndexChangeSubscriberAtenea.rollbackIndexlucene(origenSubscriber.getCliente().getId(), destinoCustomer.getId());
            throw new RuleException(e.getMessage(), e);
        }
    }

    private List<UpdateCustomer> getUpdateCustomers(ClienteCCDTO destinoCustomer, List<AbonadosCCDTO> listChilds) {
        List<UpdateCustomer> data = new ArrayList<>(listChilds.size());
        for (AbonadosCCDTO item : listChilds) {
            if (item.getCodProvision() != null && item.getCodProvision().intValue() == ProvisionEnum.ATENEA.getValue()) {
                data.add(GetUpdateCustomerRequest.from.customer(destinoCustomer, item));
            }
        }
        return data;
    }

    private void enviarMailParaMovilNoAteneaEnMigracion(ServicesLineService ateneaService, ClienteCCDTO origenCustomer, ClienteCCDTO destinoCustomer,
            AbonadosCCDTO subscriber, List<AbonadosCCDTO> childs) {

        try {
            ParamGSDTO mailFrom = paramGSBusiness.obtenerParametro(FinalParamGSEnum.CAMBIO_ABONADO_CLIENTE_EN_MIGRA_ATENEA_MAIL);

            if (mailFrom != null && !StringUtils.isBlank(mailFrom.getValor())) {
                ParamGSDTO mailSubject = paramGSBusiness.obtenerParametro(FinalParamGSEnum.CAMBIO_ABONADO_CLIENTE_EN_MIGRA_ATENEA_SUBJECT);
                ParamGSDTO mailMessage = paramGSBusiness.obtenerParametro(FinalParamGSEnum.CAMBIO_ABONADO_CLIENTE_EN_MIGRA_ATENEA_MESSAGE);
                ParamGSDTO nombrePerfil = paramGSBusiness.obtenerParametro(FinalParamGSEnum.NOMBRE_PERFIL);

                List<AbonadosCCDTO> list = new ArrayList<>(childs.size() + 1);
                list.add(subscriber);
                list.addAll(childs);

                StringBuilder txtTerminals = new StringBuilder();
                boolean isPendingToMigration = false;

                for (AbonadosCCDTO item : list) {
                    try {
                        if (esMovilSinProvisionAtenea(item) && ateneaService.isPendingToMigration(item.getTxtTerminal())) {
                            isPendingToMigration = true;
                            txtTerminals.append(", ").append(item.getTxtTerminal()).append("(").append(item.getId()).append(")");
                        }
                    } catch (Exception ex) {
                        logger.error(ex.getMessage(), ex);
                    }
                }

                if (isPendingToMigration) {
                    MailDTO mailConfig = new MailDTO();
                    mailConfig.setSubject(mailSubject.getValor());
                    mailConfig.setMails(Arrays.asList(UtilsEnum.instance.tokenizer(mailFrom.getValor())));
                    mailConfig.setTemplate("notificacion_generico.vm");

                    Map<String, Object> data = new HashMap<>();
                    Map<String, String> values = new HashMap<>();

                    data.put("title", mailMessage.getValor());
                    data.put("values", values);

                    values.put("APPId: ", nombrePerfil.getValor());
                    values.put("Cliente origen: ", String.valueOf(origenCustomer.getId()));
                    values.put("Cliente destino: ", String.valueOf(destinoCustomer.getId()));
                    values.put("MSISDN Afectados: ", txtTerminals.toString());

                    try {
                        clienteMailBusiness.sendMail(mailConfig, values);
                    } catch (MailGosException e) {
                        logger.error(e.getMessage(), e);
                    }
                }
            }
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        }
    }

    private boolean esMovilSinProvisionAtenea(AbonadosCCDTO subscriber) {
        return UtilsEnum.instance.esTelefonoMovil(subscriber.getTxtTerminal())
                && (subscriber.getCodProvision() == null || subscriber.getCodProvision().intValue() != ProvisionEnum.ATENEA.getValue());
    }

}
