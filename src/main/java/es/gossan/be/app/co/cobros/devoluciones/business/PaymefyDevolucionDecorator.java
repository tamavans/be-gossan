package es.gossan.be.app.co.cobros.devoluciones.business;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import es.gossan.be.app.co.cobros.business.IIntroCarteraCOBusiness;
import es.gossan.be.app.it.paymefy.business.IPaymefyBusiness;
import es.gossan.kernel.system.param.business.IParamGSBusiness.Filters;
import es.gossan.common.dto.app.bi.facturacion.ErroresRecepcionCSBDTO;
import es.gossan.common.dto.app.bi.facturacion.FacturaBIDTO;
import es.gossan.common.dto.app.bi.facturacion.FacturaConceptoBIDTO;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.app.co.cobros.CodigoProcesoPagoEnum;
import es.gossan.common.dto.app.co.cobros.DevolucionDTO;
import es.gossan.common.dto.app.co.cobros.IntroCarteraCODTO;
import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.app.it.ErrorDTO;
import es.gossan.common.dto.app.it.paymefy.InvoiceConceptDTO;
import es.gossan.common.dto.app.it.paymefy.InvoiceDTO;
import es.gossan.common.dto.app.it.paymefy.InvoiceRequestDTO;
import es.gossan.common.dto.app.it.paymefy.PayerDTO;
import es.gossan.common.dto.app.it.paymefy.PaymefyConstantes;
import es.gossan.common.utils.dto.enums.TipoConceptoEnum;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;

/**
 * @deprecated Cuando Parlem deje de usar la versión legacy de Paymefy se puede eliminar
 */
@Deprecated
@Component("paymefyDevolucionDecorator")
@Scope("prototype")
public class PaymefyDevolucionDecorator extends DevolucionAbstractDecorator {

    private static final Logger logger = Logger.getLogger(PaymefyDevolucionDecorator.class);

    @Autowired
    private IPaymefyBusiness paymefyBusiness;
    @Autowired
    private IIntroCarteraCOBusiness introCarteraCOBusiness;

    public void init() {
        try {
            cargarSeriesFacturacionListaNegra(FinalParamGSEnum.GESTIONDEUDA_PAYMEFY_SERIES_FACTURACION_LISTA_NEGRA);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        }
    }

    private List<InvoiceConceptDTO> conceptos(FacturaBIDTO factura) {
        List<InvoiceConceptDTO> listInvoiceConcept = null;
        InvoiceConceptDTO invoiceConcept = null;

        listInvoiceConcept = new ArrayList<>();

        for (FacturaConceptoBIDTO concepto : factura.getConceptos()) {
            if (concepto.getTipConcepto() != TipoConceptoEnum.DESCUENTO.getValue().longValue()) {
                invoiceConcept = new InvoiceConceptDTO();

                invoiceConcept.setName(concepto.getDesConcepto().trim());

                if (concepto.getIndDebe() == 1) {
                    invoiceConcept.setAmount(concepto.getImpFacturable());
                } else {
                    invoiceConcept.setAmount(concepto.getImpFacturable() * -1);
                }

                listInvoiceConcept.add(invoiceConcept);
            }
        }

        return listInvoiceConcept;
    }

    // El formato para los números de refinanciación es "Refinanciación 10004. Pago 3 de 3. "
    private Long obtenerIdRefinanciacion(String numFactura) throws BusinessException {
        Pattern pattern = null;
        Matcher matcher = null;

        pattern = Pattern.compile("^([\\D]+)(\\d+)(.+)$");
        matcher = pattern.matcher(numFactura);

        if (matcher.matches()) {
            return Long.parseLong(matcher.group(2));
        } else {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                    "El número de factura " + numFactura + " no es una refinanciación.");
        }
    }

    /**
     * El formato para el número de una refinanciación sera "Refinanciación 10004. Pago 3 de 3. "
     * 
     * @throws ApiException
     */
    private void conceptosRefinanciacion(String numRefinanciacionOrigen, String numRefinanciacion, List<InvoiceConceptDTO> listInvoiceConcept)
            throws BusinessException, RuleException, ApiException {
        InvoiceConceptDTO invoiceConcept = null;
        IntroCarteraCODTO introCartera = null;
        List<IntroCarteraCODTO> listIntroCarteraDTO = null;

        introCartera = new IntroCarteraCODTO();
        introCartera.setIndRefinanciacion(this.obtenerIdRefinanciacion(numRefinanciacion));

        listIntroCarteraDTO = introCarteraCOBusiness.find(introCartera);
        for (IntroCarteraCODTO introCarteraLoop : listIntroCarteraDTO) {
            if (introCarteraLoop.getFactura().getId() == null) {
                this.conceptosRefinanciacion(numRefinanciacionOrigen, introCarteraLoop.getFactura().getNumFactura(), listInvoiceConcept);
            } else {
                invoiceConcept = new InvoiceConceptDTO();

                if (numRefinanciacion.contentEquals(numRefinanciacionOrigen)) {
                    invoiceConcept.setName(introCarteraLoop.getFactura().getNumFactura());
                } else {
                    invoiceConcept.setName(numRefinanciacion + "(" + introCarteraLoop.getFactura().getNumFactura() + ")");
                }

                invoiceConcept.setAmount(0d);

                listInvoiceConcept.add(invoiceConcept);
            }
        }
    }

    private Long buscarCodIntroCarteraOriginalDeuda(Long codCliente, String numFactura, Long numFactInterno)
            throws BusinessException, RuleException, ApiException {
        IntroCarteraCODTO introCartera = new IntroCarteraCODTO();
        List<IntroCarteraCODTO> listIntroCartera = null;

        introCartera.setCodCliente(codCliente);

        if (numFactInterno != null) {
            introCartera.addFactura(numFactInterno);
            introCartera.setCodOrigenIntro((long) CodigoProcesoPagoEnum.PASO_COBROS.getValue());
        } else {
            introCartera.addNumFactura(numFactura); // Uso numFactura ya que podría ser una refinanciación
            introCartera.setCodOrigenIntro((long) CodigoProcesoPagoEnum.REFINANCIACION.getValue());
        }

        listIntroCartera = introCarteraCOBusiness.find(introCartera);

        if (listIntroCartera != null && listIntroCartera.size() == 1) {
            return listIntroCartera.get(0).getId();
        } else {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                    "No encontrado codIntroCartera original de la deuda para codCliente " + codCliente + " y numFactura " + numFactura);
        }
    }

    @Override
    protected ErroresRecepcionCSBDTO aplicarDevolucionDecorador(DevolucionDTO dto) throws BusinessException, RuleException, ApiException {
        ErroresRecepcionCSBDTO error = null;
        InvoiceRequestDTO invoiceRequest = new InvoiceRequestDTO();
        InvoiceDTO invoice = new InvoiceDTO();
        PayerDTO payer = new PayerDTO();
        FacturaBIDTO factura = null;
        ErrorDTO err = null;
        ClienteCCDTO cliente = null;
        StringBuilder strBuilder = null;
        List<InvoiceConceptDTO> listInvoiceConcept = new ArrayList<>();
        InvoiceConceptDTO invoiceConcept = null;
        IntroCarteraCODTO introCartera = null;

        introCartera = new IntroCarteraCODTO();
        introCartera.setCodIntroCartera(Long.parseLong(dto.getRefInterna()));

        introCartera = introCarteraCOBusiness.findById(introCartera);

        if (introCartera.getFactura().getId() != null) {
            factura = facturaBIBusiness.findById(introCartera.getFactura());
        }

        cliente = clienteCCBusiness.findById(new ClienteCCDTO(introCartera.getCodCliente()));

        invoice.setId(dto.getCartera() == null ? this.buscarCodIntroCarteraOriginalDeuda(introCartera.getCodCliente(),
                introCartera.getFactura().getNumFactura(), introCartera.getFactura().getId()) : dto.getCartera().getId());
        invoice.setNumber(introCartera.getFactura().getNumFactura());
        invoice.setAmount(introCartera.getImpHaber());
        invoice.setCurrency("EUR");
        invoice.setDueDate(factura == null ? introCartera.getFecIntro() : factura.getFecVencimiento());
        invoice.setSepaCode(dto.getMotivo());
        invoice.setIssueId(introCartera.getCodIncidencia());
        invoice.setReturnDate(dto.getFecha());

        // Información extra
        if (factura == null) {
            invoiceConcept = new InvoiceConceptDTO();
            invoiceConcept.setName("Listado de facturas refinanciadas");
            invoiceConcept.setAmount(introCartera.getImpHaber());

            listInvoiceConcept.add(invoiceConcept);

            this.conceptosRefinanciacion(introCartera.getFactura().getNumFactura(), introCartera.getFactura().getNumFactura(), listInvoiceConcept);

            invoice.setConcepts(listInvoiceConcept);
        } else {
            invoice.setConcepts(conceptos(factura));
        }
        // Información extra

        payer.setId(cliente.getId());
        payer.setNIF(cliente.getTxtIndfiscal());
        payer.setName(cliente.getTxtNombre());

        strBuilder = new StringBuilder();

        if (!StringUtils.isBlank(cliente.getTxtApellido())) {
            strBuilder.append(cliente.getTxtApellido());
        }

        if (!StringUtils.isBlank(cliente.getTxtLastApellido())) {
            if (!StringUtils.isBlank(strBuilder.toString())) {
                strBuilder.append(" ");
            }

            strBuilder.append(cliente.getTxtLastApellido());
        }

        payer.setLastName(strBuilder.toString());

        payer.setEmail(cliente.getTxtEmail());

        if (!StringUtils.isBlank(cliente.getTxtNumtelf1())) {
            try {
                payer.setPhone(Long.parseLong(cliente.getTxtNumtelf1()));
            } catch (NumberFormatException e) {

            }
        }

        if (!StringUtils.isBlank(cliente.getTxtNumtelf2())) {
            try {
                payer.setPhone(Long.parseLong(cliente.getTxtNumtelf2()));
            } catch (NumberFormatException e) {

            }
        }

        // Información extra
        payer.setZipCode(cliente.getDirecciones().get(0).getDireccion().getCodPostal());
        payer.setBirthDate(cliente.getFecNacimiento());
        // Información extra

        invoiceRequest.setCustomerId(Long.parseLong(paramGSBusiness.obtenerParametro(FinalParamGSEnum.PAYMEFY).getValor()));
        invoiceRequest.setInvoice(invoice);
        invoiceRequest.setPayer(payer);

        /*
         * Si no tenemos en el dto la información de cartera, es que no se ha podido aplicar la devolución porque ya estaba devuelte, en este caso
         * paymefy quierese que se le notifique también, pero estableciendo como estas STOP_CLAIM
         */
        if (dto.getCartera() == null) {
            invoiceRequest.setStatus(PaymefyConstantes.InvoiceStatus.STOP_CLAIM.name());
        }

        err = paymefyBusiness.invoice(invoiceRequest);

        if (err.getError()) {
            throw new RuleException(err.sumary());
        } else {
            if (!StringUtils.isBlank(err.sumary())) {
                error = new ErroresRecepcionCSBDTO();
                error.setNombre(dto.getNombre());
                error.setCodigo(dto.getRefInterna());
                error.setDetalleError(err.sumary());
            }
        }

        return error;
    }

    @Override
    protected void cargarParametros(Filters paramFilters) {
        // No hacemos nada
    }
}
