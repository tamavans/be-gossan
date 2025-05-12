package es.gossan.be.app.it.verifactu;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.lang.Nullable;

import es.gossan.common.dto.app.bi.facturacion.FacturaBIDTO;
import es.gossan.common.dto.app.bi.facturacion.FacturaConceptoBIDTO;
import es.gossan.common.dto.app.bi.facturacion.TipoDocumentoEnum;
import es.gossan.common.dto.app.it.verifactu.RegistroVFDTO;
import es.gossan.common.dto.app.it.verifactu.RegistroVFEstadoEnum;
import es.gossan.common.dto.app.it.verifactu.RegistroVFTipoEnum;
import es.gossan.common.dto.app.it.verifactu.VerifactuProcesoEnum;
import es.gossan.common.utils.Constantes;
import es.gossan.common.utils.dto.enums.TipoConceptoEnum;
import es.gossan.helpers.xml.XMLUtils;
import es.gossan.it.aeat.verifactu.GeneradorHuella;
import es.gossan.it.aeat.verifactu.format.DateTimeFormat;
import es.gossan.it.aeat.verifactu.suministroinformacion.CalificacionOperacionType;
import es.gossan.it.aeat.verifactu.suministroinformacion.ClaveTipoFacturaType;
import es.gossan.it.aeat.verifactu.suministroinformacion.ClaveTipoRectificativaType;
import es.gossan.it.aeat.verifactu.suministroinformacion.DesgloseRectificacionType;
import es.gossan.it.aeat.verifactu.suministroinformacion.DesgloseType;
import es.gossan.it.aeat.verifactu.suministroinformacion.DetalleType;
import es.gossan.it.aeat.verifactu.suministroinformacion.EncadenamientoFacturaAnteriorType;
import es.gossan.it.aeat.verifactu.suministroinformacion.IDFacturaARType;
import es.gossan.it.aeat.verifactu.suministroinformacion.IDFacturaExpedidaType;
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
     * @param facturaRetificada
     *            Factura rectificada si factura es un abono.
     * @return Registro de facturación de alta asociado a la factura.
     */
    public static RegistroFacturacionAltaTypeWrapper generar(//
            FacturaBIDTO factura, //
            SistemaInformaticoType sistemaInformaticoType, //
            String refExterna, //
            @Nullable List<RegistroVFDTO> listRegistroFactura, //
            @Nullable RegistroVFDTO lastRegistro, //
            @Nullable FacturaBIDTO facturaRetificada) throws BusinessException {
        try {
            validarFactura(factura);

            if (listRegistroFactura == null)
                listRegistroFactura = Collections.emptyList();

            if (TipoDocumentoEnum.inverse(factura.getTipDocum()) == TipoDocumentoEnum.ABONO)
                validarFacturaRectificada(facturaRetificada);

            // TODO En el caso de remisión y requerimiento, la factura rectificada deberá tener un registro válido o no tener registro
            // para generar el registro del abono.
            // No tiene sentido informar de un abono antes de la factura que rectifica.

            RegistroFacturacionAltaTypeWrapper registroFacturacionAltaTypeWrapper = new RegistroFacturacionAltaTypeWrapper();

            registroFacturacionAltaTypeWrapper.setIDVersion("1.0");
            registroFacturacionAltaTypeWrapper.setIDFactura(generarIDFactura(factura));
            registroFacturacionAltaTypeWrapper.setRefExterna(refExterna);
            registroFacturacionAltaTypeWrapper.setNombreRazonEmisor(factura.getNumSerieBIDTO().getEmpresa().getName());
            registroFacturacionAltaTypeWrapper.setSubsanacion(generarSubsanacion(listRegistroFactura));
            registroFacturacionAltaTypeWrapper.setRechazoPrevio(generarRechazoPrevio(listRegistroFactura));
            registroFacturacionAltaTypeWrapper.setTipoFactura(generarTipoFactura(factura));
            registroFacturacionAltaTypeWrapper.setTipoRectificativa(generarTipoRectificativa(factura));
            registroFacturacionAltaTypeWrapper.setFacturasRectificadas(generarFacturasRectificadas(facturaRetificada));
            registroFacturacionAltaTypeWrapper.setImporteRectificacion(generarImporteRectificacion(facturaRetificada));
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
        return new SimpleDateFormat("dd-MM-yyyy").format(factura.getFecEmision());
    }

    private static String generarIDEmisorFactura(FacturaBIDTO factura) {
        if (StringUtils.startsWithIgnoreCase(factura.getNumSerieBIDTO().getEmpresa().getCif(), "ES"))
            return StringUtils.substring(factura.getNumSerieBIDTO().getEmpresa().getCif(), 2);
        else
            return factura.getNumSerieBIDTO().getEmpresa().getCif();
    }

    private static DesgloseRectificacionType generarImporteRectificacion(@Nullable FacturaBIDTO facturaRetificada) {
        if (facturaRetificada != null) {
            DesgloseRectificacionType desgloseRectificacionType = new DesgloseRectificacionType();

            desgloseRectificacionType
                    .setBaseRectificada(BigDecimal.valueOf(facturaRetificada.getTotNeto()).setScale(2, RoundingMode.HALF_UP).toPlainString());
            desgloseRectificacionType
                    .setCuotaRecargoRectificado(BigDecimal.valueOf(facturaRetificada.getAcumIva()).setScale(2, RoundingMode.HALF_UP).toPlainString());

            return desgloseRectificacionType;
        } else {
            return null;
        }
    }

    private static FacturasRectificadas generarFacturasRectificadas(@Nullable FacturaBIDTO facturaRetificada) {
        if (facturaRetificada != null) {
            FacturasRectificadas facturasRectificadas = new FacturasRectificadas();

            IDFacturaARType idFacturaARType = new IDFacturaARType();

            idFacturaARType.setIDEmisorFactura(facturaRetificada.getNumSerieBIDTO().getEmpresa().getCif());
            idFacturaARType.setNumSerieFactura(facturaRetificada.getNumFactura());
            idFacturaARType.setFechaExpedicionFactura(generarFechaExpedicionFactura(facturaRetificada));

            facturasRectificadas.getIDFacturaRectificada().add(idFacturaARType);

            return facturasRectificadas;
        } else {
            return null;
        }
    }

    /**
     * Realizada todas las validaciones requeridadas por los diferentes métodos sobre el objeto factura.
     */
    private static void validarFactura(FacturaBIDTO factura) throws BusinessException {
        if (factura == null)
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT,
                    String.format(Constantes.BusinessExceptionCause.FALTA_PARAMETRO_X, "factura"));

        if (factura.getId() == null)
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT,
                    String.format(Constantes.BusinessExceptionCause.FALTA_PARAMETRO_X, "factura.id"));

        if (factura.getNumSerieBIDTO() == null //
                || factura.getNumSerieBIDTO().getEmpresa() == null //
                || StringUtils.isBlank(factura.getNumSerieBIDTO().getEmpresa().getCif()))
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT,
                    String.format(Constantes.BusinessExceptionCause.FALTA_PARAMETRO_X, "factura.numSerieBIDTO.empresa.cif"));

        if (factura.getNumSerieBIDTO() == null //
                || factura.getNumSerieBIDTO().getEmpresa() == null //
                || StringUtils.isBlank(factura.getNumSerieBIDTO().getEmpresa().getName()))
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT,
                    String.format(Constantes.BusinessExceptionCause.FALTA_PARAMETRO_X, "factura.numSerieBIDTO.empresa.name"));

        if (StringUtils.isBlank(factura.getNumFactura()))
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT,
                    String.format(Constantes.BusinessExceptionCause.FALTA_PARAMETRO_X, "factura.numFactura"));

        if (factura.getFecEmision() == null)
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT,
                    String.format(Constantes.BusinessExceptionCause.FALTA_PARAMETRO_X, "factura.fecEmision"));

        if (factura.getConceptos() == null || factura.getConceptos().isEmpty())
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT,
                    String.format(Constantes.BusinessExceptionCause.FALTA_PARAMETRO_X, "factura.conceptos"));

        if (factura.getTipDocum() == null)
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT,
                    String.format(Constantes.BusinessExceptionCause.FALTA_PARAMETRO_X, "factura.tipDocum"));

        if (TipoDocumentoEnum.inverse(factura.getTipDocum()) != TipoDocumentoEnum.INSTANTANEA
                && TipoDocumentoEnum.inverse(factura.getTipDocum()) != TipoDocumentoEnum.CICLICA
                && TipoDocumentoEnum.inverse(factura.getTipDocum()) != TipoDocumentoEnum.ABONO)
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT,
                    String.format(Constantes.BusinessExceptionCause.PARAMETRO_X_CON_VALOR_X_NO_VALIDO, "factura.tipDocum", factura.getTipDocum()));

        if (StringUtils.isBlank(factura.getTxtNombre()))
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT,
                    String.format(Constantes.BusinessExceptionCause.FALTA_PARAMETRO_X, "factura.txtNombre"));

        if (StringUtils.isBlank(factura.getTxtIndfiscal()))
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT,
                    String.format(Constantes.BusinessExceptionCause.FALTA_PARAMETRO_X, "factura.txtIndfiscal"));

        if (factura.getTotNeto() == null)
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT,
                    String.format(Constantes.BusinessExceptionCause.FALTA_PARAMETRO_X, "factura.totNeto"));
    }

    /**
     * Realizada todas las validaciones requeridadas por los diferentes métodos sobre el objeto facturaRectificativa.
     */
    private static void validarFacturaRectificada(FacturaBIDTO facturaRectificada) throws BusinessException {
        if (facturaRectificada == null)
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT,
                    String.format(Constantes.BusinessExceptionCause.FALTA_PARAMETRO_X, "facturaRectificada"));

        if (facturaRectificada.getNumSerieBIDTO() == null //
                || facturaRectificada.getNumSerieBIDTO().getEmpresa() == null //
                || StringUtils.isBlank(facturaRectificada.getNumSerieBIDTO().getEmpresa().getCif()))
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT,
                    String.format(Constantes.BusinessExceptionCause.FALTA_PARAMETRO_X, "facturaRectificada.numSerieBIDTO.empresa.cif"));

        if (facturaRectificada.getNumSerieBIDTO() == null //
                || facturaRectificada.getNumSerieBIDTO().getEmpresa() == null //
                || StringUtils.isBlank(facturaRectificada.getNumSerieBIDTO().getEmpresa().getName()))
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT,
                    String.format(Constantes.BusinessExceptionCause.FALTA_PARAMETRO_X, "facturaRectificada.numSerieBIDTO.empresa.name"));

        if (StringUtils.isBlank(facturaRectificada.getNumFactura()))
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT,
                    String.format(Constantes.BusinessExceptionCause.FALTA_PARAMETRO_X, "facturaRectificada.numFactura"));

        if (facturaRectificada.getFecEmision() == null)
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT,
                    String.format(Constantes.BusinessExceptionCause.FALTA_PARAMETRO_X, "facturaRectificada.fecEmision"));

        if (facturaRectificada.getTotNeto() == null)
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT,
                    String.format(Constantes.BusinessExceptionCause.FALTA_PARAMETRO_X, "facturaRectificada.totNeto"));

        if (facturaRectificada.getAcumIva() == null)
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT,
                    String.format(Constantes.BusinessExceptionCause.FALTA_PARAMETRO_X, "facturaRectificada.acumIva"));

        if (TipoDocumentoEnum.inverse(facturaRectificada.getTipDocum()) != TipoDocumentoEnum.INSTANTANEA
                && TipoDocumentoEnum.inverse(facturaRectificada.getTipDocum()) != TipoDocumentoEnum.CICLICA)
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT,
                    String.format(Constantes.BusinessExceptionCause.PARAMETRO_X_CON_VALOR_X_NO_VALIDO, "facturaRectificada.tipDocum",
                            facturaRectificada.getTipDocum()));
    }

    private static ClaveTipoFacturaType generarTipoFactura(FacturaBIDTO factura) throws BusinessException {
        switch (TipoDocumentoEnum.inverse(factura.getTipDocum())) {
            case INSTANTANEA, CICLICA:
                return ClaveTipoFacturaType.F_1;
            case ABONO:
                // TODO Existe 4 posibles valores R1 | R2 | R3 | R4, en https://dfb.microsoftcrmportals.com/es-ES/ARTICULO/?CODE=KA-01695 se ofrece
                // más información.
                // Se debería de preparar el sistema para que el usuario elija una de las opciones desde la pantalla de creación de abonos.
                return ClaveTipoFacturaType.R_1;
            default:
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT, "TipoDocumentoEnum no válido");
        }
    }

    private static ClaveTipoRectificativaType generarTipoRectificativa(FacturaBIDTO factura) {
        if (TipoDocumentoEnum.inverse(factura.getTipDocum()) == TipoDocumentoEnum.ABONO) {
            // TODO Los posible valores son I=Diferencia o S=Sustitución, en
            // https://support.fiskaly.com/hc/es/articles/15384213305500-SIGN-ES-Factura-rectificativa-Cu%C3%A1l-es-la-diferencia-entre-los-m%C3%A9todos-por-SUSTITUCI%C3%93N-y-por-DIFERENCIAS
            // se ofrece más información sobre los tipos.
            // Según he podido dedudir todas las facturas que realizamos el por diferencia.
            return ClaveTipoRectificativaType.I;
        } else {
            return null;
        }
    }

    private static Destinatarios generarDestinatarios(FacturaBIDTO factura) {
        Destinatarios destinatarios = new Destinatarios();

        PersonaFisicaJuridicaType personaFisicaJuridicaType = new PersonaFisicaJuridicaType();

        personaFisicaJuridicaType
                .setNombreRazon(StringUtils.joinWith(" ", factura.getTxtNombre(), factura.getTxtApellido(), factura.getTxtLastApellido()).trim());
        personaFisicaJuridicaType.setNIF(factura.getTxtIndfiscal());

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
    private static DesgloseType generarDesglose(FacturaBIDTO factura) throws BusinessException {
        DesgloseType desgloseType = new DesgloseType();
        DetalleType detalleType;
        BigDecimal baseTipoImpositivo;
        BigDecimal sumatorioBaseTipoImpositivo = new BigDecimal(0);

        for (FacturaConceptoBIDTO conceptoLoop : factura.getConceptos()) {
            if (TipoConceptoEnum.fromValue(conceptoLoop.getTipConcepto().intValue()) == TipoConceptoEnum.IMPUESTO) {
                baseTipoImpositivo = calcularBaseTipoImpositivo(conceptoLoop, factura);
                sumatorioBaseTipoImpositivo = sumatorioBaseTipoImpositivo.add(baseTipoImpositivo);

                detalleType = new DetalleType();

                detalleType.setImpuesto("01"); // Impuesto sobre el Valor Añadido (IVA)
                detalleType.setClaveRegimen("01"); // Operación de régimen general.
                detalleType.setCalificacionOperacion(CalificacionOperacionType.S_1); // TODO Será necesario que alguien confirme este valor.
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

            detalleType.setCalificacionOperacion(CalificacionOperacionType.N_1); // TODO Será necesario que alguien confirme este valor.
            detalleType.setOperacionExenta(OperacionExentaType.E_6); // TODO Será necesario que alguien confirme este valor.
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
    private static BigDecimal calcularBaseTipoImpositivo(FacturaConceptoBIDTO conceptoTipoImpositivo, FacturaBIDTO factura) throws BusinessException {
        if (conceptoTipoImpositivo == null)
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT,
                    String.format(Constantes.BusinessExceptionCause.FALTA_PARAMETRO_X, "conceptoTipoImpositivo"));

        if (TipoConceptoEnum.fromValue(conceptoTipoImpositivo.getTipConcepto().intValue()) != TipoConceptoEnum.IMPUESTO)
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT,
                    String.format(Constantes.BusinessExceptionCause.PARAMETRO_X_CON_VALOR_X_NO_VALIDO, "conceptoTipoImpositivo.tipConcepto",
                            conceptoTipoImpositivo.getTipConcepto()));

        if (StringUtils.isBlank(conceptoTipoImpositivo.getTxtRelacion()))
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT,
                    String.format(Constantes.BusinessExceptionCause.FALTA_PARAMETRO_X, "conceptoTipoImpositivo.txtRelacion"));

        BigDecimal sumatorio = new BigDecimal(0);

        String[] arrayIndOrden = StringUtils.join(conceptoTipoImpositivo.getTxtRelacion(), conceptoTipoImpositivo.getTxtRelacion2()).substring(9)
                .split("///IMP///");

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
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, String.format("indOrden %s no encontrado", indOrden));
        }

        return sumatorio;
    }

    /**
     * Ʃ (CuotaRepercutida + CuotaRecargoEquivalencia)
     */
    private static String generarCuotaTotal(List<DetalleType> listDetalleDesglose) throws BusinessException {
        if (listDetalleDesglose == null //
                || listDetalleDesglose.isEmpty())
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT,
                    String.format(Constantes.BusinessExceptionCause.FALTA_PARAMETRO_X, "listDetalleDesglose"));

        BigDecimal sumatorio = new BigDecimal(0);

        for (DetalleType detalleType : listDetalleDesglose)
            sumatorio = sumatorio.add(new BigDecimal(detalleType.getCuotaRepercutida() != null ? detalleType.getCuotaRepercutida() : "0"))
                    .add(new BigDecimal(detalleType.getCuotaRecargoEquivalencia() != null ? detalleType.getCuotaRecargoEquivalencia() : "0"));

        return sumatorio.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }

    /**
     * Ʃ (BaseImponibleOimporteNoSujeto + CuotaRepercutida + CuotaRecargoEquivalencia)
     */
    private static String generarImporteTotal(List<DetalleType> listDetalleDesglose) throws BusinessException {
        if (listDetalleDesglose == null //
                || listDetalleDesglose.isEmpty())
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT,
                    String.format(Constantes.BusinessExceptionCause.FALTA_PARAMETRO_X, "listDetalleDesglose"));

        BigDecimal sumatorio = new BigDecimal(0);

        for (DetalleType detalleType : listDetalleDesglose)
            sumatorio = sumatorio.add(new BigDecimal(detalleType.getBaseImponibleOimporteNoSujeto()))
                    .add(new BigDecimal(detalleType.getCuotaRepercutida()))
                    .add(new BigDecimal(detalleType.getCuotaRecargoEquivalencia() != null ? detalleType.getCuotaRecargoEquivalencia() : "0"));

        return sumatorio.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }

    private static Encadenamiento generarEncadenamiento(@Nullable RegistroVFDTO lastRegistro) throws JAXBException, BusinessException {
        Encadenamiento encadenamiento = new Encadenamiento();

        if (lastRegistro == null) {
            encadenamiento.setPrimerRegistro(PrimerRegistroCadenaType.S);
            encadenamiento.setRegistroAnterior(null);
        } else {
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
                    throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT, "RegistroVFTipoEnum no válido");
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
    private static BigDecimal aplicarConceptoIndDebeAImporte(BigDecimal importe, Integer conceptoIndDebe) throws BusinessException {
        if (importe == null)
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT,
                    String.format(Constantes.BusinessExceptionCause.FALTA_PARAMETRO_X, "importe"));

        if (conceptoIndDebe == null)
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT,
                    String.format(Constantes.BusinessExceptionCause.FALTA_PARAMETRO_X, "conceptoIndDebe"));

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
    private static BigDecimal aplicarFacturaTipDocumAImporte(BigDecimal importe, TipoDocumentoEnum facturaTipDocum) throws BusinessException {
        if (importe == null)
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT,
                    String.format(Constantes.BusinessExceptionCause.FALTA_PARAMETRO_X, "importe"));

        if (facturaTipDocum == null)
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT,
                    String.format(Constantes.BusinessExceptionCause.FALTA_PARAMETRO_X, "facturaTipDocum"));

        return facturaTipDocum == TipoDocumentoEnum.ABONO ? importe.negate() : importe;
    }

    private static SubsanacionType generarSubsanacion(List<RegistroVFDTO> listRegistroFactura) {
        // La factura NO tiene registro previo en el SIF
        if (listRegistroFactura.isEmpty()) {
            return SubsanacionType.N;
        } else {
            return SubsanacionType.S;
        }
    }

    private static RechazoPrevioType generarRechazoPrevio(List<RegistroVFDTO> listRegistroFactura) throws BusinessException, JAXBException {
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
                    throw new BusinessException(BusinessErrorCode.ERROR_INTERNO,
                            String.format("Existe un registro correcto en AET: %s", lastRegistroAltaEnAET));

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
                    throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT, String.format(
                            Constantes.BusinessExceptionCause.VALOR_X_NO_VALIDO_PARA_X, lastRegistroAltaEnAET.getTipo(), RegistroVFTipoEnum.class));
                }
            }
        }
    }

    private static IDFacturaExpedidaType generarIDFactura(FacturaBIDTO factura) {
        IDFacturaExpedidaType iDFacturaExpedidaType = new IDFacturaExpedidaType();

        iDFacturaExpedidaType.setIDEmisorFactura(generarIDEmisorFactura(factura));
        iDFacturaExpedidaType.setNumSerieFactura(factura.getNumFactura());
        iDFacturaExpedidaType.setFechaExpedicionFactura(generarFechaExpedicionFactura(factura));

        return iDFacturaExpedidaType;
    }
}
