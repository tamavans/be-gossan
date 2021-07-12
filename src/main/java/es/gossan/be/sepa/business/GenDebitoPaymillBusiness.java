package es.gossan.be.sepa.business;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.annotation.PostConstruct;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import com.paymill.context.PaymillContext;
import com.paymill.models.Client;
import com.paymill.models.Payment;
import com.paymill.models.Payment.Type;
import com.paymill.models.PaymillList;
import com.paymill.models.Transaction;
import com.paymill.services.ClientService;
import com.paymill.services.TransactionService;

import es.gossan.be.app.cc.clientes.business.IClienteCCBusiness;
import es.gossan.be.app.co.cobros.business.ICarteraCOBusiness;
import es.gossan.be.app.co.cobros.business.ICollectionCOBusiness;
import es.gossan.be.app.co.cobros.business.IRemesaCOBusiness;
import es.gossan.be.config.ContextApp;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.BusinessInternalException;
import es.gossan.be.security.dto.GosUserDTO;
import es.gossan.be.system.communication.mail.business.IMailBusiness;
import es.gossan.be.system.communication.mail.exception.MailGosException;
import es.gossan.be.system.param.business.IParamGSBusiness;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.app.co.cobros.CarteraCODTO;
import es.gossan.common.dto.app.co.cobros.CodigoProcesoPagoEnum;
import es.gossan.common.dto.app.co.cobros.CollectionsCODTO;
import es.gossan.common.dto.app.co.cobros.GenDebitoDTO;
import es.gossan.common.dto.app.co.cobros.RemesaCODTO;
import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.app.gs.param.ParamGSDTO;
import es.gossan.common.dto.mail.AttachementDTO;
import es.gossan.common.utils.IUtilsMessages;

@Component("genDebitoPaymillBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class GenDebitoPaymillBusiness implements IGenDebitoBusiness {

    private static final Logger logger = Logger.getLogger(GenDebitoPaymillBusiness.class);

    @Autowired
    private ICarteraCOBusiness carteraCOBusiness;
    @Autowired
    private IClienteCCBusiness clienteCCBusiness;
    @Autowired
    private IParamGSBusiness paramGSBusiness;
    @Autowired
    private ICollectionCOBusiness collectionCOBusiness;
    @Autowired
    private IMailBusiness mailBusiness;
    @Autowired
    private IRemesaCOBusiness remesaCOBusiness;
    @Autowired(required = true)
    protected IUtilsMessages utilsMessages;
    @Autowired
    private ContextApp contextApp;

    private String tokenId;
    private String directorioBase;
    private double cargo;

    @PostConstruct
    public void init() {
        try {
            ParamGSDTO p = paramGSBusiness.obtenerParametro(FinalParamGSEnum.CO_DIR_GENDEBITO);
            if (p != null)
                directorioBase = StringUtils.trim(p.getValor());

            p = paramGSBusiness.obtenerParametro(FinalParamGSEnum.CO_PAYMILL);
            if (p != null)
                tokenId = p.getValor();

            p = paramGSBusiness.obtenerParametro(FinalParamGSEnum.CO_PAYMILL_CARGO);
            if (p != null)
                try {
                    cargo = Double.parseDouble(p.getValor());
                } catch (Exception ex) {
                    cargo = 1;
                }
            else {
                cargo = 1;
            }

        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
        }
    }

    @Override
    public void doRemesa(GenDebitoDTO dto) throws BusinessException {
        GosUserDTO user = contextApp.getUser();
        long time = System.currentTimeMillis();
        SimpleDateFormat formatoFechaLarga = new SimpleDateFormat("yyyyMMddHHmmss");
        SimpleDateFormat formatoFechaEnRemesa = new SimpleDateFormat("yyyyMMdd");
        DecimalFormat df = new DecimalFormat("#0.00");

        List<Path> remesasFiles = new ArrayList<Path>();

        logger.info("GENDEBITO-GB Iniciado");
        logger.info("GENDEBITO-GB params {nombre_fichero: '" + String.valueOf(dto.getNombreFichero()) + "'}");
        logger.info("GENDEBITO-GB params {forma_pago: '" + String.valueOf(dto.getCodFormaPago()) + "'}");
        logger.info("GENDEBITO-GB params {simulacion: '" + String.valueOf(dto.isSimulacion()) + "'}");
        logger.info("GENDEBITO-GB params {remesa_express: '" + String.valueOf(dto.isRemesaExpress()) + "'}");
        logger.info("GENDEBITO-GB params {usuario: '" + String.valueOf(user != null ? user.getUsername() : "") + "'}");

        String fileName = "";
        BufferedWriter writer = null;
        try {

            List<CarteraCODTO> listadoCobros = carteraCOBusiness.remesaPaymill(
                    new CarteraCODTO().setIndFormapagoObject(dto.getCodFormaPago()).setIndRemesaExtraObject(dto.isRemesaExpress() ? 1 : null));

            if (listadoCobros != null && !listadoCobros.isEmpty()) {

                fileName = ((dto.isSimulacion()) ? "SIM_" : "") + "PM" + formatoFechaLarga.format(new Date()) + dto.getNombreFichero() + ".csv";
                Path path = Paths.get(directorioBase + System.getProperty("file.separator") + fileName);

                writer = new BufferedWriter(new FileWriter(path.toFile()));

                StringBuilder sbuild = null;
                Integer codIntro = null;
                Integer codError = null;
                String desError = "";
                ClienteCCDTO cliente = null;
                CollectionsCODTO pago = null;
                RemesaCODTO remesa = null;

                PaymillContext paymillContext = new PaymillContext(tokenId);
                ClientService clientService = paymillContext.getClientService();
                TransactionService ts = paymillContext.getTransactionService();
                paymillContext = null;

                if (!dto.isSimulacion()) {
                    remesa = new RemesaCODTO();
                    remesa.setFicheroRemesa(fileName);
                    remesa.setFecEnRemesa(formatoFechaEnRemesa.format(new Date()));
                    remesa.setUsuario(user.getUsername());
                    remesaCOBusiness.create(remesa);
                } else {
                    remesa = new RemesaCODTO();
                    remesa.setId(-1l);
                }

                // cabecera fichero status
                writer.write(
                        "Estado;Codigo Error;Desc. Error;Referencia;NFactura;Fecha Generacion;Importe;Importe Con Recargo;Codigo Cliente;Nombre Cliente;Paymill ID;Paymill Forma Pago;Id Transaccion;Estado Transaccion;");
                writer.newLine();

                Payment card = null;
                Client c = null;
                Transaction tx = null;
                PaymillList<Client> clients = null;
                List<Client> clist = null;
                String descripcion = "";
                for (CarteraCODTO cartera : listadoCobros) {

                    try {
                        cliente = clienteCCBusiness.obtenerClienteMail(new ClienteCCDTO(cartera.getCodCliente()));

                        clients = clientService.list(Client.createFilter().byEmail(cliente.getTxtEmail()), Client.createOrder().asc());
                        clist = null;
                        if (clients != null && clients.getDataCount() == 1) {
                            clist = clients.getData();
                            if (clist != null && !clist.isEmpty()) {
                                c = clist.get(0);
                                // recuperamos la forma de pago

                                if (c.getPayments() != null && !c.getPayments().isEmpty()) {
                                    for (Payment p : c.getPayments()) {
                                        if (p.getType() == Type.CREDITCARD) {
                                            card = p;
                                            break;
                                        }
                                    }
                                }

                                if (dto.getCodFormaPago() != null) {
                                    if (!dto.isSimulacion()) {

                                        descripcion = "";
                                        if (cartera.getFactura() != null && !StringUtils.isEmpty(cartera.getFactura().getNumFactura())) {
                                            descripcion = "NF " + cartera.getFactura().getNumFactura() + " - ";
                                        }
                                        descripcion += String.valueOf(cartera.getId());
                                        tx = ts.createWithPaymentAndClient(card, c, (int) Math.round(cartera.getImpDebe() * cargo * 100), "EUR",
                                                descripcion);
                                        // tx = new Transaction();
                                        // tx.setId("P " + String.valueOf(cartera.getId()));
                                        // tx.setResponseCode(20000);
                                        // tx.setStatus(Transaction.Status.CLOSED);

                                        if (!tx.isSuccessful()) {
                                            codError = tx.getResponseCode();
                                            desError = tx.getResponseCodeDetail();
                                        } else {
                                            if (tx.getStatus() == Transaction.Status.CLOSED) {
                                                codError = null;
                                                desError = "";
                                                pago = new CollectionsCODTO();
                                                pago.setCodIntroCartera(cartera.getId());
                                                pago.setImporte(cartera.getImpDebe());
                                                pago.setCodRemesa(remesa.getId());
                                                pago.setCodCliente(cartera.getCodCliente());
                                                pago.setCodProceso(CodigoProcesoPagoEnum.PAYMILL.getId());

                                                pago.setCodFormaPago(cartera.getIndFormapago());
                                                pago.setTxtFormaPago(cartera.getTxtNumformatopago());
                                                if (cartera.getFactura() != null) {
                                                    pago.setNumfactinterno(cartera.getFactura().getId());
                                                    pago.setNumFact(cartera.getFactura().getNumFactura());
                                                }
                                                pago.setCodtipdocum(cartera.getTipDocum() != null ? cartera.getTipDocum().intValue() : null);
                                                pago.setFecCargo(new Date());
                                                pago.setFecIntro(new Date());
                                                pago.setRealizaPago(3);
                                                pago.setTxtObservaciones("PAYMILL " + tx.getId());
                                                pago.setUser("GOSSAN");
                                                codIntro = collectionCOBusiness.vfnPagos(pago);
                                                pago = null;
                                            } else {
                                                codError = 1;
                                                desError = "No se puedo realizar el pago";
                                            }

                                        }
                                    }
                                } else {
                                    codError = 2;
                                    desError = "El cliente no tiene ninguna forma de pago con tarjeta";
                                }
                            }
                        } else {
                            codError = 1;
                            desError = "El cliente no existe en Paymill";
                        }

                    } catch (Exception ex) {
                        logger.error(ex.getMessage(), ex);
                        codError = 1;
                        desError = ex.getMessage();
                    }

                    // write status line:
                    sbuild = new StringBuilder();
                    // writer.write("Estado;Codigo Error;Desc. Error;Referencia;NFactura;Importe;Codigo Cliente;Nombre Cliente;");
                    sbuild.append(codError != null ? "Error" : "OK").append(";").append(codError != null ? String.valueOf(codError) : "").append(";")
                            .append(desError).append(";")

                            .append(codIntro != null ? codIntro : -1).append(";")

                            .append(cartera.getFactura().getNumFactura()).append(";")

                            .append(formatoFechaEnRemesa.format(cartera.getFecGeneracion())).append(";")

                            .append(StringUtils.replace(df.format(cartera.getImpDebe()), ",", ".")).append(";")
                            .append(StringUtils.replace(df.format(cartera.getImpDebe() * cargo), ",", ".")).append(";")

                            .append(cartera.getCodCliente()).append(";\"").append(cliente.getName()).append("\";")

                            .append(c != null ? c.getId() : "-").append(";").append(card != null ? card.getId() : "-").append(";")

                            .append(tx != null ? tx.getId() : "").append(";").append(tx != null ? tx.getStatus().name() : "").append(";");
                    c = null;
                    card = null;
                    codError = null;
                    desError = "";
                    cartera = null;
                    cliente = null;
                    codIntro = null;
                    tx = null;
                    writer.write(sbuild.toString());
                    writer.newLine();
                }

            }

        } catch (Exception ex) {
            logger.info("GENDEBITO-GB Se han producido errores");
            logger.error(ex.getMessage(), ex);

            if (remesasFiles != null && !remesasFiles.isEmpty()) {
                for (Path p : remesasFiles) {
                    try {
                        if (Files.exists(p, LinkOption.NOFOLLOW_LINKS)) {
                            logger.error("Se borra fichero por errore en remesa: [" + p.toString() + "]");
                            Files.delete(p);
                        }
                    } catch (IOException e) {
                        logger.error(e.getMessage(), e);
                    }
                }
            }
            remesasFiles = null;
            throw new BusinessException(ex.getMessage(), ex);
        } finally {
            if (writer != null) {
                try {
                    writer.close();
                } catch (IOException e) {
                    logger.error(e.getMessage(), e);
                }
            }
        }
        logger.info("GENDEBITO-GB Finalizado");
        logger.info("GENDEBITO-GB TIEMPO TOTAL (s): " + String.valueOf((double) (System.currentTimeMillis() - time) / 1000));

        if (!StringUtils.isBlank(dto.getCorreoNotificacion())) {
            Map<String, String> mapMail = new HashMap<String, String>();
            List<String> mails = new ArrayList<>();
            for (String em : StringUtils.split(StringUtils.replace(dto.getCorreoNotificacion(), ",", ";"), ";")) {
                mails.add(em);
            }
            mapMail.put("resumen",
                    utilsMessages.getMessage("es.gossan.gosbilling.proceso.impresion.email.resumen.success") + "<br/> Fichero: " + fileName);
            mapMail.put("proceso", "GOSBILLING COBROS PAYMILL");
            try {
                mailBusiness.sendMail("es/gossan/gosbilling/mail/notificacion_cliente.vm", "Proceso Paymill Finalizado", mails, mapMail,
                        (AttachementDTO[]) null);
            } catch (MailGosException e) {
                logger.error(e.getMessage(), e);
            }
        }

    }
}
