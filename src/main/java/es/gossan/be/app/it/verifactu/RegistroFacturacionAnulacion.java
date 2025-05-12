package es.gossan.be.app.it.verifactu;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.lang.Nullable;

import es.gossan.common.dto.app.bi.facturacion.FacturaBIDTO;
import es.gossan.common.dto.app.it.verifactu.RegistroVFDTO;
import es.gossan.common.dto.app.it.verifactu.RegistroVFTipoEnum;
import es.gossan.common.dto.app.it.verifactu.VerifactuProcesoEnum;
import es.gossan.common.utils.Constantes;
import es.gossan.helpers.xml.XMLUtils;
import es.gossan.it.aeat.verifactu.GeneradorHuella;
import es.gossan.it.aeat.verifactu.format.DateTimeFormat;
import es.gossan.it.aeat.verifactu.suministroinformacion.EncadenamientoFacturaAnteriorType;
import es.gossan.it.aeat.verifactu.suministroinformacion.IDFacturaExpedidaBajaType;
import es.gossan.it.aeat.verifactu.suministroinformacion.PrimerRegistroCadenaType;
import es.gossan.it.aeat.verifactu.suministroinformacion.RechazoPrevioAnulacionType;
import es.gossan.it.aeat.verifactu.suministroinformacion.RegistroFacturacionAnulacionType.Encadenamiento;
import es.gossan.it.aeat.verifactu.suministroinformacion.SinRegistroPrevioType;
import es.gossan.it.aeat.verifactu.suministroinformacion.SistemaInformaticoType;
import es.gossan.it.aeat.verifactu.wrapper.RegistroFacturacionAltaTypeWrapper;
import es.gossan.it.aeat.verifactu.wrapper.RegistroFacturacionAnulacionTypeWrapper;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import io.jsonwebtoken.lang.Collections;
import jakarta.xml.bind.JAXBException;

public class RegistroFacturacionAnulacion {

    private RegistroFacturacionAnulacion() {
        // Constructor privado para evitar instanciación.
    }

    /**
     * Genera un registro de facturación de anulacion asociado a la factura.
     * 
     * @param factura
     *            Factura de la que queremos realizar el registro de facturación de anulación.
     * @param sistemaInformaticoType
     *            Información del sistema informático que ha generado la factura.
     * @param lastRegistro
     *            Último registro existente asociado al proceso, {@link VerifactuProcesoEnum}
     * @param listRegistroFactura
     *            Lista de registros generados previamente asociados a la factura para el proceso.
     * @param facturaRetificada
     *            Factura rectificada si factura es un abono.
     * @return Registro de facturación de anulación asociado a la factura.
     * @throws BusinessException
     */
    public static RegistroFacturacionAnulacionTypeWrapper generar(//
            FacturaBIDTO factura, //
            SistemaInformaticoType sistemaInformaticoType, //
            @Nullable RegistroVFDTO lastRegistro, //
            @Nullable List<RegistroVFDTO> listRegistroFactura) throws BusinessException {
        try {
            validarFactura(factura);

            if (listRegistroFactura == null)
                listRegistroFactura = Collections.emptyList();

            // TODO En el caso de remisión y requerimiento, la factura anulada deberá tener un registro válido o no tener registros para
            // generar el registro de anulación.
            // No tiene sentido informar de una anulación antes de la factura que es anulada.

            RegistroFacturacionAnulacionTypeWrapper registroFacturacionAnulacionTypeWrapper = new RegistroFacturacionAnulacionTypeWrapper();

            registroFacturacionAnulacionTypeWrapper.setIDVersion("1.0");
            registroFacturacionAnulacionTypeWrapper.setIDFactura(generarIDFactura(factura));
            registroFacturacionAnulacionTypeWrapper.setRefExterna(factura.getId().toString());
            registroFacturacionAnulacionTypeWrapper.setSinRegistroPrevio(generarSinRegistroPrevio(listRegistroFactura));
            registroFacturacionAnulacionTypeWrapper.setRechazoPrevio(generarRechazoPrevio(listRegistroFactura));
            registroFacturacionAnulacionTypeWrapper.setEncadenamiento(generarEncadenamiento(lastRegistro));
            registroFacturacionAnulacionTypeWrapper.setSistemaInformatico(sistemaInformaticoType);
            registroFacturacionAnulacionTypeWrapper.setFechaHoraHusoGenRegistro(DateTimeFormat.format(new Date()));
            registroFacturacionAnulacionTypeWrapper.setTipoHuella("01");
            registroFacturacionAnulacionTypeWrapper.setHuella(GeneradorHuella.calcularHuellaAnulacion(registroFacturacionAnulacionTypeWrapper));

            return registroFacturacionAnulacionTypeWrapper;
        } catch (BusinessException | JAXBException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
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

    private static SinRegistroPrevioType generarSinRegistroPrevio(List<RegistroVFDTO> listRegistroFactura) {
        // La factura NO tiene registro previo en el SIF
        if (listRegistroFactura.isEmpty()) {
            return SinRegistroPrevioType.S;
        } else {
            return SinRegistroPrevioType.N;
        }
    }

    private static RechazoPrevioAnulacionType generarRechazoPrevio(List<RegistroVFDTO> listRegistroFactura) {
        RegistroVFDTO lastRegistroAnulacionEnSIF = null;

        // Buscamos el último registro asociado a la factura que esté en el SIF
        for (RegistroVFDTO registroLoop : listRegistroFactura) {
            if (registroLoop.getTipo() == RegistroVFTipoEnum.ANULACION //
                    && (lastRegistroAnulacionEnSIF == null //
                            || registroLoop.getId() > lastRegistroAnulacionEnSIF.getId())) {

                lastRegistroAnulacionEnSIF = registroLoop;
            }
        }

        // La factura tiene registro previo en el SIF y NO en la AET
        if (lastRegistroAnulacionEnSIF == null) {
            return RechazoPrevioAnulacionType.N;
        } else {
            return RechazoPrevioAnulacionType.S;
        }
    }

    private static IDFacturaExpedidaBajaType generarIDFactura(FacturaBIDTO factura) {
        IDFacturaExpedidaBajaType iDFacturaExpedidaBajaType = new IDFacturaExpedidaBajaType();

        iDFacturaExpedidaBajaType.setIDEmisorFacturaAnulada(generarIDEmisorFactura(factura));
        iDFacturaExpedidaBajaType.setNumSerieFacturaAnulada(factura.getNumFactura());
        iDFacturaExpedidaBajaType.setFechaExpedicionFacturaAnulada(generarFechaExpedicionFactura(factura));

        return iDFacturaExpedidaBajaType;
    }
}
