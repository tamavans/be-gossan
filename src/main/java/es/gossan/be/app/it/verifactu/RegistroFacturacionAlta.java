package es.gossan.be.app.it.verifactu;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Objects;

import org.apache.commons.lang3.StringUtils;
import org.springframework.lang.Nullable;

import es.gossan.common.dto.app.bi.facturacion.FacturaBIDTO;
import es.gossan.common.dto.app.bi.facturacion.FacturaConceptoBIDTO;
import es.gossan.common.dto.app.bi.facturacion.TipoAbonoEnum;
import es.gossan.common.dto.app.bi.facturacion.TipoDocumentoEnum;
import es.gossan.common.dto.app.cc.clientes.TipoIdentificacionEnum;
import es.gossan.common.dto.app.it.verifactu.RegistroVFDTO;
import es.gossan.common.dto.app.it.verifactu.RegistroVFEstadoEnum;
import es.gossan.common.dto.app.it.verifactu.RegistroVFTipoEnum;
import es.gossan.common.dto.app.it.verifactu.VerifactuProcesoEnum;
import es.gossan.common.utils.Constantes;
import es.gossan.common.utils.dto.enums.TipoConceptoEnum;
import es.gossan.helpers.validations.ValidationUtils;
import es.gossan.helpers.xml.XMLUtils;
import es.gossan.it.aeat.verifactu.GeneradorHuella;
import es.gossan.it.aeat.verifactu.format.DateTimeFormat;
import es.gossan.it.aeat.verifactu.listas.L1;
import es.gossan.it.aeat.verifactu.listas.L7;
import es.gossan.it.aeat.verifactu.listas.L8A;
import es.gossan.it.aeat.verifactu.suministroinformacion.CalificacionOperacionType;
import es.gossan.it.aeat.verifactu.suministroinformacion.ClaveTipoFacturaType;
import es.gossan.it.aeat.verifactu.suministroinformacion.ClaveTipoRectificativaType;
import es.gossan.it.aeat.verifactu.suministroinformacion.CountryType2;
import es.gossan.it.aeat.verifactu.suministroinformacion.DesgloseRectificacionType;
import es.gossan.it.aeat.verifactu.suministroinformacion.DesgloseType;
import es.gossan.it.aeat.verifactu.suministroinformacion.DetalleType;
import es.gossan.it.aeat.verifactu.suministroinformacion.EncadenamientoFacturaAnteriorType;
import es.gossan.it.aeat.verifactu.suministroinformacion.IDFacturaARType;
import es.gossan.it.aeat.verifactu.suministroinformacion.IDFacturaExpedidaType;
import es.gossan.it.aeat.verifactu.suministroinformacion.IDOtroType;
import es.gossan.it.aeat.verifactu.suministroinformacion.OperacionExentaType;
import es.gossan.it.aeat.verifactu.suministroinformacion.PersonaFisicaJuridicaType;
import es.gossan.it.aeat.verifactu.suministroinformacion.PrimerRegistroCadenaType;
import es.gossan.it.aeat.verifactu.suministroinformacion.RechazoPrevioType;
import es.gossan.it.aeat.verifactu.suministroinformacion.RegistroFacturacionAltaType.Destinatarios;
import es.gossan.it.aeat.verifactu.suministroinformacion.RegistroFacturacionAltaType.Encadenamiento;
import es.gossan.it.aeat.verifactu.suministroinformacion.RegistroFacturacionAltaType.FacturasRectificadas;
import es.gossan.it.aeat.verifactu.suministroinformacion.SistemaInformaticoType;
import es.gossan.it.aeat.verifactu.suministroinformacion.SubsanacionType;
import es.gossan.it.aeat.verifactu.wrapper.RegistroFacturacionAltaTypeWrapper;
import es.gossan.it.aeat.verifactu.wrapper.RegistroFacturacionAnulacionTypeWrapper;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import io.jsonwebtoken.lang.Collections;
import jakarta.xml.bind.JAXBException;

public class RegistroFacturacionAlta {

    private static final String FACTURA_CLIENTE_DTO_NACIONALIDAD_COD_ISO = "factura.clienteDTO.nacionalidad.codIso";
    private static final String FACTURA_CLIENTE_DTO_NACIONALIDAD = "factura.clienteDTO.nacionalidad";
    private static final String FACTURA_RECTIFICADA_TIP_DOCUM = "facturaRectificada.tipDocum";
    private static final String FACTURA_RECTIFICADA = "facturaRectificada";
    private static final String FACTURA_TIP_DOCUM = "factura.tipDocum";
    private static final String FACTURA = "factura";
    private static final String KEY_VALUE = "%s=%s";

    private RegistroFacturacionAlta() {
        // Constructor privado para evitar instanciación.
    }

    /**
     * Genera un registro de facturación de alta asociado a la factura.
     * 
     * @param factura
     *            Factura de la que queremos realizar el registro de facturación de alta.
     * @param sistemaInformaticoType
     *            Información del sistema informático que ha generado la factura.
     * @param refExterna
     *            Cadena de texto que permite asociar el registro con un objeto del sistema de facturación.
     * @param lastRegistro
     *            Último registro existente asociado al proceso, {@link VerifactuProcesoEnum}
     * @param listRegistroFactura
     *            Lista de registros generados previamente asociados a la factura para el proceso.
     * @param facturaRectificada
     *            Factura rectificada si factura es un abono.
     * @return Registro de facturación de alta asociado a la factura.
     */
    public static RegistroFacturacionAltaTypeWrapper generar(//
            FacturaBIDTO factura, //
            SistemaInformaticoType sistemaInformaticoType, //
            String refExterna, //
            @Nullable List<RegistroVFDTO> listRegistroFactura, //
            @Nullable RegistroVFDTO lastRegistro, //
            @Nullable FacturaBIDTO facturaRectificada) throws BusinessException {
        try {
            Objects.requireNonNull(factura, FACTURA);
            Objects.requireNonNull(factura.getTipDocum(), FACTURA_TIP_DOCUM);

            // Solo registramos en VeriFactu facturas inmediatas, cíclicas y abonos
            if (TipoDocumentoEnum.inverse(factura.getTipDocum()) != TipoDocumentoEnum.INSTANTANEA
                    && TipoDocumentoEnum.inverse(factura.getTipDocum()) != TipoDocumentoEnum.CICLICA
                    && TipoDocumentoEnum.inverse(factura.getTipDocum()) != TipoDocumentoEnum.ABONO)
                throw new IllegalArgumentException(String.format(KEY_VALUE, FACTURA_TIP_DOCUM, factura.getTipDocum()));

            if (TipoDocumentoEnum.inverse(factura.getTipDocum()) == TipoDocumentoEnum.ABONO) {
                Objects.requireNonNull(facturaRectificada, FACTURA_RECTIFICADA);
                Objects.requireNonNull(facturaRectificada.getTipDocum(), FACTURA_RECTIFICADA_TIP_DOCUM);

                // Una factura rectificativa (abono) solo puede rectificar una factura inmediata o cíclica
                if (TipoDocumentoEnum.inverse(facturaRectificada.getTipDocum()) != TipoDocumentoEnum.INSTANTANEA
                        && TipoDocumentoEnum.inverse(facturaRectificada.getTipDocum()) != TipoDocumentoEnum.CICLICA)
                    throw new IllegalArgumentException(String.format(KEY_VALUE, FACTURA_RECTIFICADA_TIP_DOCUM, facturaRectificada.getTipDocum()));
            }

            Objects.requireNonNull(sistemaInformaticoType, "sistemaInformaticoType");
            ValidationUtils.requireNonBlank(refExterna, "refExterna");

            if (listRegistroFactura == null)
                listRegistroFactura = Collections.emptyList();

            RegistroFacturacionAltaTypeWrapper registroFacturacionAltaTypeWrapper = new RegistroFacturacionAltaTypeWrapper();

            registroFacturacionAltaTypeWrapper.setIDVersion("1.0");
            registroFacturacionAltaTypeWrapper.setIDFactura(generarIDFactura(factura));
            registroFacturacionAltaTypeWrapper.setRefExterna(refExterna);
            registroFacturacionAltaTypeWrapper.setNombreRazonEmisor(factura.getNumSerieBIDTO().getEmpresa().getName());
            registroFacturacionAltaTypeWrapper.setSubsanacion(generarSubsanacion(listRegistroFactura));
            registroFacturacionAltaTypeWrapper.setRechazoPrevio(generarRechazoPrevio(listRegistroFactura));
            registroFacturacionAltaTypeWrapper.setTipoFactura(generarTipoFactura(factura));
            registroFacturacionAltaTypeWrapper.setTipoRectificativa(generarTipoRectificativa(factura));
            registroFacturacionAltaTypeWrapper.setFacturasRectificadas(generarFacturasRectificadas(facturaRectificada));
            registroFacturacionAltaTypeWrapper.setImporteRectificacion(
                    generarImporteRectificacion(facturaRectificada, registroFacturacionAltaTypeWrapper.getTipoRectificativa()));
            registroFacturacionAltaTypeWrapper.setDescripcionOperacion("Alta factura " + factura.getNumFactura());
            registroFacturacionAltaTypeWrapper.setDesglose(generarDesglose(factura));
            registroFacturacionAltaTypeWrapper
                    .setCuotaTotal(generarCuotaTotal(registroFacturacionAltaTypeWrapper.getDesglose().getDetalleDesglose()));
            registroFacturacionAltaTypeWrapper
                    .setImporteTotal(generarImporteTotal(registroFacturacionAltaTypeWrapper.getDesglose().getDetalleDesglose()));
            registroFacturacionAltaTypeWrapper.setEncadenamiento(generarEncadenamiento(lastRegistro));
            registroFacturacionAltaTypeWrapper.setSistemaInformatico(sistemaInformaticoType);
            registroFacturacionAltaTypeWrapper.setFechaHoraHusoGenRegistro(DateTimeFormat.format(new Date()));
            registroFacturacionAltaTypeWrapper.setTipoHuella("01");
            registroFacturacionAltaTypeWrapper.setDestinatarios(generarDestinatarios(factura));
            registroFacturacionAltaTypeWrapper.setHuella(GeneradorHuella.calcularHuellaAlta(registroFacturacionAltaTypeWrapper));

            return registroFacturacionAltaTypeWrapper;
        } catch (JAXBException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    private static String generarFechaExpedicionFactura(FacturaBIDTO factura) {
        Objects.requireNonNull(factura, FACTURA);
        Objects.requireNonNull(factura.getFecEmision(), "factura.fecEmision");

        return new SimpleDateFormat("dd-MM-yyyy").format(factura.getFecEmision());
    }

    private static String generarIDEmisorFactura(FacturaBIDTO factura) {
        Objects.requireNonNull(factura, FACTURA);
        Objects.requireNonNull(factura.getNumSerieBIDTO(), "factura.numSerieBIDTO");
        Objects.requireNonNull(factura.getNumSerieBIDTO().getEmpresa(), "factura.numSerieBIDTO.empresa");
        Objects.requireNonNull(factura.getNumSerieBIDTO().getEmpresa().getCif(), "factura.numSerieBIDTO.empresa.cif");

        if (StringUtils.startsWithIgnoreCase(factura.getNumSerieBIDTO().getEmpresa().getCif(), "ES"))
            return StringUtils.substring(factura.getNumSerieBIDTO().getEmpresa().getCif(), 2);
        else
            return factura.getNumSerieBIDTO().getEmpresa().getCif();
    }

    private static DesgloseRectificacionType generarImporteRectificacion(@Nullable FacturaBIDTO facturaRectificada,
            @Nullable ClaveTipoRectificativaType claveTipoRectificativaType) {

        if (facturaRectificada != null) {
            Objects.requireNonNull(claveTipoRectificativaType, "claveTipoRectificativaType");

            if (claveTipoRectificativaType == ClaveTipoRectificativaType.S) {

                Objects.requireNonNull(facturaRectificada.getTotNeto(), "facturaRectificada.totNeto");
                Objects.requireNonNull(facturaRectificada.getAcumIva(), "facturaRectificada.acumIva");

                DesgloseRectificacionType desgloseRectificacionType = new DesgloseRectificacionType();

                desgloseRectificacionType
                        .setBaseRectificada(BigDecimal.valueOf(facturaRectificada.getTotNeto()).setScale(2, RoundingMode.HALF_UP).toPlainString());
                desgloseRectificacionType
                        .setCuotaRectificada(BigDecimal.valueOf(facturaRectificada.getAcumIva()).setScale(2, RoundingMode.HALF_UP).toPlainString());

                return desgloseRectificacionType;
            }
        }

        return null;
    }

    private static FacturasRectificadas generarFacturasRectificadas(@Nullable FacturaBIDTO facturaRectificada) {
        if (facturaRectificada != null) {
            ValidationUtils.requireNonBlank(facturaRectificada.getNumFactura(), "facturaRectificada.numFactura");

            FacturasRectificadas facturasRectificadas = new FacturasRectificadas();

            IDFacturaARType idFacturaARType = new IDFacturaARType();

            idFacturaARType.setIDEmisorFactura(generarIDEmisorFactura(facturaRectificada));
            idFacturaARType.setNumSerieFactura(facturaRectificada.getNumFactura());
            idFacturaARType.setFechaExpedicionFactura(generarFechaExpedicionFactura(facturaRectificada));

            facturasRectificadas.getIDFacturaRectificada().add(idFacturaARType);

            return facturasRectificadas;
        } else {
            return null;
        }
    }

    private static ClaveTipoFacturaType generarTipoFactura(FacturaBIDTO factura) {
        Objects.requireNonNull(factura, FACTURA);
        Objects.requireNonNull(factura.getTipDocum(), FACTURA_TIP_DOCUM);

        switch (TipoDocumentoEnum.inverse(factura.getTipDocum())) {
            case INSTANTANEA, CICLICA:
                return ClaveTipoFacturaType.F_1;
            case ABONO:
                return setClaveTipoFacturaType(factura);
            default:
                throw new IllegalArgumentException(
                        String.format(KEY_VALUE, TipoDocumentoEnum.class, TipoDocumentoEnum.inverse(factura.getTipDocum())));
        }
    }

    private static ClaveTipoFacturaType setClaveTipoFacturaType(FacturaBIDTO factura) {

        // Existe 4 posibles valores R1 | R2 | R3 | R4,
        // en https://dfb.microsoftcrmportals.com/es-ES/ARTICULO/?CODE=KA-01695 se ofrece más información.

        switch (TipoAbonoEnum.valueOf(factura.getTipoAbono().toString())) {
            case ART_80_1_80_2_ERROR_FUNDADO_EN_DERECHO:
                return ClaveTipoFacturaType.R_1;
            case ART_80_3:
                return ClaveTipoFacturaType.R_2;
            case ART_80_4:
                return ClaveTipoFacturaType.R_3;
            case RESTO:
                return ClaveTipoFacturaType.R_4;
            default:
                throw new IllegalArgumentException(
                        String.format(KEY_VALUE, TipoAbonoEnum.class, TipoAbonoEnum.valueOf(factura.getTipoAbono().toString())));
        }
    }

    private static ClaveTipoRectificativaType generarTipoRectificativa(FacturaBIDTO factura) {
        Objects.requireNonNull(factura, FACTURA);
        Objects.requireNonNull(factura.getTipDocum(), FACTURA_TIP_DOCUM);

        if (TipoDocumentoEnum.inverse(factura.getTipDocum()) == TipoDocumentoEnum.ABONO) {
            // Los posible valores son I=Diferencia o S=Sustitución, en
            // https://support.fiskaly.com/hc/es/articles/15384213305500-SIGN-ES-Factura-rectificativa-Cu%C3%A1l-es-la-diferencia-entre-los-m%C3%A9todos-por-SUSTITUCI%C3%93N-y-por-DIFERENCIAS
            // Chema indica que los abonos que realizamos es por Diferencia.
            return ClaveTipoRectificativaType.I;
        } else {
            return null;
        }
    }

    private static Destinatarios generarDestinatarios(FacturaBIDTO factura) {
        Objects.requireNonNull(factura, FACTURA);
        ValidationUtils.requireNonBlank(factura.getTxtNombre(), "factura.txtNombre");
        ValidationUtils.requireNonBlank(factura.getTxtIndfiscal(), "factura.txtIndfiscal");
        Objects.requireNonNull(factura.getClienteDTO(), "factura.clienteDTO");
        Objects.requireNonNull(factura.getClienteDTO().getTipoIdentificador(), "factura.clienteDTO.tipoIdentificador");
        Objects.requireNonNull(factura.getClienteDTO().getTipoIdentificador().getId(), "factura.clienteDTO.tipoIdentificador.id");
        Objects.requireNonNull(factura.getClienteDTO().getCensado(), "factura.clienteDTO.censado");

        Destinatarios destinatarios = new Destinatarios();

        PersonaFisicaJuridicaType personaFisicaJuridicaType = new PersonaFisicaJuridicaType();

        personaFisicaJuridicaType
                .setNombreRazon(StringUtils.joinWith(" ", factura.getTxtNombre(), factura.getTxtApellido(), factura.getTxtLastApellido()).trim());

        switch (TipoIdentificacionEnum.fromValue(factura.getClienteDTO().getTipoIdentificador().getId().intValue())) {
            case CIF, DNI, NIF:
                if (factura.getClienteDTO().getCensado()) {
                    personaFisicaJuridicaType.setNIF(factura.getTxtIndfiscal());
                } else {
                    personaFisicaJuridicaType.setIDOtro(new IDOtroType());
                    personaFisicaJuridicaType.getIDOtro().setCodigoPais(CountryType2.ES);
                    personaFisicaJuridicaType.getIDOtro().setIDType(L7.V07.getCodigo());
                    personaFisicaJuridicaType.getIDOtro().setID(factura.getTxtIndfiscal());
                }

                break;

            case NIE:
                if (factura.getClienteDTO().getCensado()) {
                    personaFisicaJuridicaType.setNIF(factura.getTxtIndfiscal());
                } else {
                    // El campo CodigoPais es obligatorio cuando IDType es distinto de NIF-IVA (02).
                    Objects.requireNonNull(factura.getClienteDTO().getNacionalidad(), FACTURA_CLIENTE_DTO_NACIONALIDAD);
                    ValidationUtils.requireNonBlank(factura.getClienteDTO().getNacionalidad().getCodIso(), FACTURA_CLIENTE_DTO_NACIONALIDAD_COD_ISO);

                    personaFisicaJuridicaType.setIDOtro(new IDOtroType());
                    personaFisicaJuridicaType.getIDOtro()
                            .setCodigoPais(CountryType2.fromValue(factura.getClienteDTO().getNacionalidad().getCodIso()));
                    personaFisicaJuridicaType.getIDOtro().setIDType(L7.V06.getCodigo());
                    personaFisicaJuridicaType.getIDOtro().setID(factura.getTxtIndfiscal());
                }

                break;

            case PASAPORTE:
                // El campo CodigoPais es obligatorio cuando IDType es distinto de NIF-IVA (02).
                Objects.requireNonNull(factura.getClienteDTO().getNacionalidad(), FACTURA_CLIENTE_DTO_NACIONALIDAD);
                ValidationUtils.requireNonBlank(factura.getClienteDTO().getNacionalidad().getCodIso(), FACTURA_CLIENTE_DTO_NACIONALIDAD_COD_ISO);

                personaFisicaJuridicaType.setIDOtro(new IDOtroType());
                personaFisicaJuridicaType.getIDOtro().setCodigoPais(CountryType2.fromValue(factura.getClienteDTO().getNacionalidad().getCodIso()));
                personaFisicaJuridicaType.getIDOtro().setIDType(L7.V03.getCodigo());
                personaFisicaJuridicaType.getIDOtro().setID(factura.getTxtIndfiscal());

                break;

            default:
                // El campo CodigoPais es obligatorio cuando IDType es distinto de NIF-IVA (02).
                Objects.requireNonNull(factura.getClienteDTO().getNacionalidad(), FACTURA_CLIENTE_DTO_NACIONALIDAD);
                ValidationUtils.requireNonBlank(factura.getClienteDTO().getNacionalidad().getCodIso(), FACTURA_CLIENTE_DTO_NACIONALIDAD_COD_ISO);

                personaFisicaJuridicaType.setIDOtro(new IDOtroType());
                personaFisicaJuridicaType.getIDOtro().setCodigoPais(CountryType2.fromValue(factura.getClienteDTO().getNacionalidad().getCodIso()));
                personaFisicaJuridicaType.getIDOtro().setIDType(L7.V06.getCodigo());
                personaFisicaJuridicaType.getIDOtro().setID(factura.getTxtIndfiscal());

                break;
        }

        destinatarios.getIDDestinatario().add(personaFisicaJuridicaType);

        return destinatarios;
    }

    /**
     * Genera el desglose de la factura para cada tipo impositivo aplicado y para los importes exceptos.
     * 
     * @param factura
     *            Factura de la que se obtendrá el desglose.
     * @return Desglose de la factura con cada tipo impositivo aplicado y los importes exceptos.
     */
    private static DesgloseType generarDesglose(FacturaBIDTO factura) {
        Objects.requireNonNull(factura, FACTURA);
        ValidationUtils.requireNotEmpty(factura.getConceptos(), "factura.conceptos");
        Objects.requireNonNull(factura.getTipDocum(), FACTURA_TIP_DOCUM);
        Objects.requireNonNull(factura.getTotNeto(), "factura.totNeto");

        DesgloseType desgloseType = new DesgloseType();
        DetalleType detalleType;
        BigDecimal baseTipoImpositivo;
        BigDecimal sumatorioBaseTipoImpositivo = new BigDecimal(0);

        for (FacturaConceptoBIDTO conceptoLoop : factura.getConceptos()) {
            if (TipoConceptoEnum.fromValue(conceptoLoop.getTipConcepto().intValue()) == TipoConceptoEnum.IMPUESTO) {
                baseTipoImpositivo = calcularBaseTipoImpositivo(conceptoLoop, factura);
                sumatorioBaseTipoImpositivo = sumatorioBaseTipoImpositivo.add(baseTipoImpositivo);

                detalleType = new DetalleType();

                detalleType.setImpuesto(L1.V01.getCodigo());
                detalleType.setClaveRegimen(L8A.V01.getCodigo());
                detalleType.setCalificacionOperacion(CalificacionOperacionType.S_1); // Valor indicado por Chema.
                detalleType.setTipoImpositivo(BigDecimal.valueOf(conceptoLoop.getPrcImpuesto()).setScale(2, RoundingMode.HALF_UP).toPlainString());
                detalleType.setBaseImponibleOimporteNoSujeto(
                        aplicarFacturaTipDocumAImporte(baseTipoImpositivo, TipoDocumentoEnum.inverse(factura.getTipDocum()))
                                .setScale(2, RoundingMode.HALF_UP).toPlainString());
                detalleType.setCuotaRepercutida(aplicarFacturaTipDocumAImporte(
                        aplicarConceptoIndDebeAImporte(BigDecimal.valueOf(conceptoLoop.getImpFacturable()), conceptoLoop.getIndDebe()),
                        TipoDocumentoEnum.inverse(factura.getTipDocum())).setScale(2, RoundingMode.HALF_UP).toPlainString());

                desgloseType.getDetalleDesglose().add(detalleType);
            }
        }

        // En este punto ya tenemos calculadas las bases asociadas a los conceptos de tipo IMPUESTO, por tanto, la diferencia entre el total neto de
        // la factura y el sumatorio de las bases tiene que ser el importe excepto de impuesto.
        BigDecimal baseSinTipoImpositivo = BigDecimal.valueOf(factura.getTotNeto())
                .add(sumatorioBaseTipoImpositivo.setScale(2, RoundingMode.HALF_UP).negate());

        if (baseSinTipoImpositivo.compareTo(BigDecimal.ZERO) > 0) {
            detalleType = new DetalleType();

            detalleType.setImpuesto(L1.V05.getCodigo());
            detalleType.setOperacionExenta(OperacionExentaType.E_6); // // Valor indicado por Chema.
            detalleType.setBaseImponibleOimporteNoSujeto(
                    aplicarFacturaTipDocumAImporte(baseSinTipoImpositivo, TipoDocumentoEnum.inverse(factura.getTipDocum()))
                            .setScale(2, RoundingMode.HALF_UP).toPlainString());

            desgloseType.getDetalleDesglose().add(detalleType);
        }

        return desgloseType;
    }

    /**
     * Dado un concepto de tipo impositivo calcula la base asociada.
     * 
     * @param conceptoTipoImpositivo
     *            Concepto de tipo impositivo del cual queremos obtener la base impositiva.
     * @param factura
     *            Factura con el listados de conceptos asociados.
     * @return Base impositiva asociada al concepto de tipo impositivo.
     */
    private static BigDecimal calcularBaseTipoImpositivo(FacturaConceptoBIDTO conceptoTipoImpositivo, FacturaBIDTO factura) {
        Objects.requireNonNull(conceptoTipoImpositivo, "conceptoTipoImpositivo");
        Objects.requireNonNull(conceptoTipoImpositivo.getTipConcepto(), "conceptoTipoImpositivo.tipConcepto");

        if (TipoConceptoEnum.fromValue(conceptoTipoImpositivo.getTipConcepto().intValue()) != TipoConceptoEnum.IMPUESTO)
            throw new IllegalArgumentException(String.format("conceptoTipoImpositivo.tipConcepto=%s", conceptoTipoImpositivo.getTipConcepto()));

        ValidationUtils.requireNonBlank(conceptoTipoImpositivo.getTxtRelacion(), "conceptoTipoImpositivo.txtRelacion");

        Objects.requireNonNull(factura, FACTURA);
        ValidationUtils.requireNotEmpty(factura.getConceptos(), "factura.conceptos");

        BigDecimal sumatorio = BigDecimal.ZERO;

        String[] arrayIndOrden = conceptoTipoImpositivo.getTxtRelacion().substring(9).split(Constantes.App.FACTURA_TOKEN_IMP);

        /*
         * Esta forma de obtener el importe asociado el impuesto no es correcta, pero dado que la BD solo permite almacenar unos 668 valores en
         * txtRelacion y txtRelacion2, aplicamos este "apaño" que ya se realiza en el SII (AEATGenerarSII)
         */
        if (arrayIndOrden.length <= 660) {
            for (String indOrden : arrayIndOrden) {
                boolean indOrdenEncontrado = false;

                for (FacturaConceptoBIDTO conceptoLoop : factura.getConceptos()) {
                    if (conceptoLoop.getIndOrden().longValue() == Long.parseLong(indOrden)) {
                        indOrdenEncontrado = true;
                        sumatorio = sumatorio
                                .add(aplicarConceptoIndDebeAImporte(BigDecimal.valueOf(conceptoLoop.getImpFacturable()), conceptoLoop.getIndDebe()));
                        break;
                    }
                }

                if (!indOrdenEncontrado)
                    throw new IllegalStateException(String.format("indOrden %s no encontrado", indOrden));
            }
        } else {
            sumatorio = sumatorio.add(BigDecimal.valueOf(conceptoTipoImpositivo.getImpFacturable()))
                    .multiply(BigDecimal.valueOf(100 / conceptoTipoImpositivo.getPrcImpuesto()));
        }

        return sumatorio;
    }

    /**
     * Ʃ (CuotaRepercutida + CuotaRecargoEquivalencia)
     */
    private static String generarCuotaTotal(List<DetalleType> listDetalleDesglose) {
        ValidationUtils.requireNotEmpty(listDetalleDesglose, "listDetalleDesglose");

        BigDecimal sumatorio = new BigDecimal(0);

        for (DetalleType detalleType : listDetalleDesglose)
            sumatorio = sumatorio.add(new BigDecimal(detalleType.getCuotaRepercutida() != null ? detalleType.getCuotaRepercutida() : "0"))
                    .add(new BigDecimal(detalleType.getCuotaRecargoEquivalencia() != null ? detalleType.getCuotaRecargoEquivalencia() : "0"));

        return sumatorio.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }

    /**
     * Ʃ (BaseImponibleOimporteNoSujeto + CuotaRepercutida + CuotaRecargoEquivalencia)
     */
    private static String generarImporteTotal(List<DetalleType> listDetalleDesglose) {
        ValidationUtils.requireNotEmpty(listDetalleDesglose, "listDetalleDesglose");

        BigDecimal sumatorio = new BigDecimal(0);

        for (DetalleType detalleType : listDetalleDesglose)
            sumatorio = sumatorio.add(new BigDecimal(detalleType.getBaseImponibleOimporteNoSujeto()))
                    .add(new BigDecimal(detalleType.getCuotaRepercutida() != null ? detalleType.getCuotaRepercutida() : "0"))
                    .add(new BigDecimal(detalleType.getCuotaRecargoEquivalencia() != null ? detalleType.getCuotaRecargoEquivalencia() : "0"));

        return sumatorio.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }

    private static Encadenamiento generarEncadenamiento(@Nullable RegistroVFDTO lastRegistro) throws JAXBException {
        Encadenamiento encadenamiento = new Encadenamiento();

        if (lastRegistro == null) {
            encadenamiento.setPrimerRegistro(PrimerRegistroCadenaType.S);
            encadenamiento.setRegistroAnterior(null);
        } else {
            Objects.requireNonNull(lastRegistro.getTipo(), "lastRegistro.tipo");
            ValidationUtils.requireNonBlank(lastRegistro.getXml(), "lastRegistro.xml");

            encadenamiento.setPrimerRegistro(null);
            encadenamiento.setRegistroAnterior(new EncadenamientoFacturaAnteriorType());

            switch (lastRegistro.getTipo()) {
                case ALTA:
                    RegistroFacturacionAltaTypeWrapper registroFacturacionAltaType = XMLUtils.convertStringToObject(lastRegistro.getXml(),
                            RegistroFacturacionAltaTypeWrapper.class);

                    encadenamiento.getRegistroAnterior().setIDEmisorFactura(registroFacturacionAltaType.getIDFactura().getIDEmisorFactura());
                    encadenamiento.getRegistroAnterior().setNumSerieFactura(registroFacturacionAltaType.getIDFactura().getNumSerieFactura());
                    encadenamiento.getRegistroAnterior()
                            .setFechaExpedicionFactura(registroFacturacionAltaType.getIDFactura().getFechaExpedicionFactura());
                    encadenamiento.getRegistroAnterior().setHuella(registroFacturacionAltaType.getHuella());
                    break;
                case ANULACION:
                    RegistroFacturacionAnulacionTypeWrapper registroFacturacionAnulacionType = XMLUtils.convertStringToObject(lastRegistro.getXml(),
                            RegistroFacturacionAnulacionTypeWrapper.class);

                    encadenamiento.getRegistroAnterior()
                            .setIDEmisorFactura(registroFacturacionAnulacionType.getIDFactura().getIDEmisorFacturaAnulada());
                    encadenamiento.getRegistroAnterior()
                            .setNumSerieFactura(registroFacturacionAnulacionType.getIDFactura().getNumSerieFacturaAnulada());
                    encadenamiento.getRegistroAnterior()
                            .setFechaExpedicionFactura(registroFacturacionAnulacionType.getIDFactura().getFechaExpedicionFacturaAnulada());
                    encadenamiento.getRegistroAnterior().setHuella(registroFacturacionAnulacionType.getHuella());
                    break;
                default:
                    throw new IllegalArgumentException(String.format(KEY_VALUE, RegistroVFTipoEnum.class, lastRegistro.getTipo()));
            }
        }

        return encadenamiento;
    }

    /**
     * Dado el valor de conceptoIndDebe devuelve importe como positivo o negativo.
     * 
     * @param importe
     * @param conceptoIndDebe
     *            Para valor 0 el importe devuelto será negativo y en otro caso será positivo.
     * @return Valor del importe como positivo o negativo.
     */
    private static BigDecimal aplicarConceptoIndDebeAImporte(BigDecimal importe, Integer conceptoIndDebe) {
        Objects.requireNonNull(importe, "importe");
        Objects.requireNonNull(conceptoIndDebe, "conceptoIndDebe");

        return conceptoIndDebe == 0 ? importe.negate() : importe;
    }

    /**
     * Dado el valor de facturaTipDocum devuelve importe como positivo o negativo.
     * 
     * @param importe
     * @param facturaTipDocum
     *            Para valor {@link TipoDocumentoEnum.ABONO} el importe devuelto será negativo y en otro caso será positivo.
     * @return Valor del importe como positivo o negativo.
     */
    private static BigDecimal aplicarFacturaTipDocumAImporte(BigDecimal importe, TipoDocumentoEnum facturaTipDocum) {
        Objects.requireNonNull(importe, "importe");
        Objects.requireNonNull(facturaTipDocum, "facturaTipDocum");

        return facturaTipDocum == TipoDocumentoEnum.ABONO ? importe.negate() : importe;
    }

    private static SubsanacionType generarSubsanacion(List<RegistroVFDTO> listRegistroFactura) {
        Objects.requireNonNull(listRegistroFactura, "listRegistroFactura");

        // La factura NO tiene registro previo en el SIF
        if (listRegistroFactura.isEmpty()) {
            return SubsanacionType.N;
        } else {
            return SubsanacionType.S;
        }
    }

    private static RechazoPrevioType generarRechazoPrevio(List<RegistroVFDTO> listRegistroFactura) throws JAXBException {
        Objects.requireNonNull(listRegistroFactura, "listRegistroFactura");

        // La factura NO tiene registro previo en el SIF
        if (listRegistroFactura.isEmpty()) {
            return RechazoPrevioType.N;
        } else {
            RegistroVFDTO lastRegistroAltaEnAET = null;

            // Buscamos el último registro asociado a la factura que esté en la AET
            for (RegistroVFDTO registroLoop : listRegistroFactura) {
                if (registroLoop.getEstado() != null //
                        && registroLoop.getTipo() == RegistroVFTipoEnum.ALTA //
                        && registroLoop.getEstado() != RegistroVFEstadoEnum.INCORRECTO //
                        && (lastRegistroAltaEnAET == null //
                                || registroLoop.getId() > lastRegistroAltaEnAET.getId())) {

                    lastRegistroAltaEnAET = registroLoop;
                }
            }

            // La factura tiene registro previo en el SIF y NO en la AET
            if (lastRegistroAltaEnAET == null) {
                return RechazoPrevioType.X;
            } else {
                if (lastRegistroAltaEnAET.getEstado() == RegistroVFEstadoEnum.CORRECTO)
                    throw new IllegalStateException(String.format("Existe un registro correcto en AET: %s", lastRegistroAltaEnAET));

                if (lastRegistroAltaEnAET.getTipo() == RegistroVFTipoEnum.ALTA) {
                    RegistroFacturacionAltaTypeWrapper registroFacturacionAltaType = XMLUtils.convertStringToObject(lastRegistroAltaEnAET.getXml(),
                            RegistroFacturacionAltaTypeWrapper.class);

                    if (registroFacturacionAltaType.getRechazoPrevio() == RechazoPrevioType.N
                            && registroFacturacionAltaType.getSubsanacion() == SubsanacionType.S) {
                        return RechazoPrevioType.S;
                    } else {
                        return RechazoPrevioType.N;
                    }
                } else {
                    throw new IllegalStateException(String.format("Se esperada un registro de tipo %s y se ha encontrado: %s",
                            RegistroVFTipoEnum.ALTA, lastRegistroAltaEnAET));
                }
            }
        }
    }

    private static IDFacturaExpedidaType generarIDFactura(FacturaBIDTO factura) {
        Objects.requireNonNull(factura, FACTURA);
        ValidationUtils.requireNonBlank(factura.getNumFactura(), "factura.numFactura");

        IDFacturaExpedidaType iDFacturaExpedidaType = new IDFacturaExpedidaType();

        iDFacturaExpedidaType.setIDEmisorFactura(generarIDEmisorFactura(factura));
        iDFacturaExpedidaType.setNumSerieFactura(factura.getNumFactura());
        iDFacturaExpedidaType.setFechaExpedicionFactura(generarFechaExpedicionFactura(factura));

        return iDFacturaExpedidaType;
    }
}
