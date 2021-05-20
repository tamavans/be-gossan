package es.gossan.be.app.bi.process.business;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.Socket;
import java.net.UnknownHostException;

import javax.annotation.PostConstruct;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.bi.process.dto.DatoSocket;
import es.gossan.be.app.bi.process.dto.ProcessDTO;
import es.gossan.be.app.bi.process.dto.STRegCargos;
import es.gossan.be.core.exceptions.BusinessErrorCode;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.BusinessInternalException;
import es.gossan.be.system.param.business.IParamGSBusiness;
import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.app.gs.param.ParamGSDTO;

@Component("processBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class ProcessBusiness implements IProcessBusiness {

    public static final int PARAMETROS_ENVIAR_FACTURAS = 36;
    public static final String PARAMETRO_VACIO = "-1";

    @Autowired
    private IParamGSBusiness paramGSBusiness;

    private static final Logger logger = Logger.getLogger(ProcessBusiness.class);

    private String server = "";
    private int puerto = -1;

    @PostConstruct
    public void init() {
        ParamGSDTO param = null;

        try {
            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.PROCESS_SOCKET_FACT_PORT);
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
        }
        if (param != null && !StringUtils.isBlank(param.getValor())) {
            puerto = Integer.parseInt(param.getValor());
        } else {
            puerto = 9095;
        }
        try {
            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.PROCESS_SOCKET_FACT_SERVER);
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
        }
        if (param != null && !StringUtils.isBlank(param.getValor())) {
            server = param.getValor();
        } else {
            server = "127.0.0.1";
        }

    }

    /**
     * Los parametros se vuelcan en el mismo orden que están contenidos en data.
     * 
     * Paramtros q debe contener datos: sCodCliente, sCodCliente_P, sCodPeriodo, sCodCiclo, sFechaDesde, sFechaHasta, sIndAlta, sIndActuacion,
     * sIndFormaPago, sNumFormaPago, sIndFiscal, sNombre, sApellido, sLastApellido, sCalle, sCP, sCodProvincia, sCodLocalidad, sCodPais, sCatImp,
     * sIndImpresion, sIndFacturable, sDiasVenc, sCDescuento, sCodCatCliente, sCodGrpImpresion, sCodTipCliente, sTipoFactura, sNumEjecucion,
     * sFechaEmision, sFechaVencimiento, sNumFactInterno, sIndSimulacion, sNumFactura
     * 
     * @param processDTO
     * @return Devuelve -1 en caso de error.
     * @throws BusinessException
     * 
     */
    public long enviarFacturas(ProcessDTO processDTO) throws BusinessException {
        long value = -1l;

        if (validarEnvioDatosProcessDTO(processDTO)) {
            Socket socket = null;
            DataOutputStream bufferSalida = null;
            DataInputStream bufferEntrada = null;
            try {
                logger.info("Preparando conexion [" + server + "," + String.valueOf(puerto) + "]");

                socket = new Socket(server, puerto);
                /*
                 * Se hace que el cierre espere a la recogida de todos los datos desde el otro lado
                 */
                socket.setSoLinger(true, 10);
                logger.info("[conectado]");

                bufferSalida = new DataOutputStream(socket.getOutputStream());

                for (String item : processDTO.getDatos()) {
                    logger.info(item != null ? item : PARAMETRO_VACIO);
                    (new DatoSocket(item != null ? item : PARAMETRO_VACIO)).writeObject(bufferSalida);
                }

                String sCadenaRegCargos = PARAMETRO_VACIO;

                sCadenaRegCargos = PARAMETRO_VACIO;
                // logg
                if (processDTO.getCargos() != null && !processDTO.getCargos().isEmpty()) {

                    StringBuilder sbuild = new StringBuilder();

                    sbuild.append("" + processDTO.getCargos().size());

                    for (STRegCargos cargo : processDTO.getCargos()) {
                        sbuild.append(cargo.toString());
                    }

                    sCadenaRegCargos = sbuild.toString();
                }

                logger.info(sCadenaRegCargos);

                new DatoSocket(sCadenaRegCargos).writeObject(bufferSalida);

                // String sCadenaRegAbonados="";
                new DatoSocket(StringUtils.EMPTY).writeObject(bufferSalida);
                bufferSalida.flush();
                logger.info("Volcado de datos finalizado");

                InputStream is = socket.getInputStream();
                if (is != null) {
                    bufferEntrada = new DataInputStream(is);
                    DatoSocket dato = new DatoSocket("");
                    dato.readObject(bufferEntrada);
                    logger.info("Cliente Java: Recibido " + dato.getD());

                    if (dato.getD().compareTo("KOF") == 0) {
                        value = -1;
                    } else {
                        try {
                            value = Long.parseLong(dato.getD().trim());
                        } catch (NumberFormatException nfe) {
                            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), nfe);
                        }
                    }
                } else {
                    logger.error("PROC cachem - Input nulo!");
                    value = -1;
                }
            } catch (UnknownHostException e) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
            } catch (IOException e) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
            } finally {
                if (bufferEntrada != null) {
                    try {
                        bufferEntrada.close();
                    } catch (IOException e) {
                        logger.fatal(e.getMessage(), e);
                    }
                }
                if (bufferSalida != null) {
                    try {
                        bufferSalida.close();
                    } catch (IOException e) {
                        logger.fatal(e.getMessage(), e);
                    }
                }
                if (socket != null) {
                    try {
                        socket.close();
                    } catch (IOException e) {
                        logger.fatal(e.getMessage(), e);
                    }
                }
            }

        } else {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Error de validación de parametros de entrada en el sistema");
        }

        if (value <= 0) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Error en la ejecución del proceso");
        }
        return value;
    }

    /**
     * Valido que los paramtros obligatorios estenn informados.
     * 
     * @param processDTO
     * @return
     */
    private boolean validarEnvioDatosProcessDTO(ProcessDTO processDTO) {

        /*
         * Validación alternativa que comprueba los null en el listado de datos boolean valido = true; if (processDTO != null &&
         * !StringUtils.isBlank(processDTO.getPasswd()) && !StringUtils.isBlank(processDTO.getServer()) && !StringUtils.isBlank(processDTO.getUser())
         * && processDTO.getPort() > 0 && processDTO.getPort() <= 65535 && processDTO.getDatos() != null && processDTO.getDatos().size() ==
         * PARAMETROS_ENVIAR_FACTURAS) { valido = true; for (int i = 0, max = processDTO.getDatos().size(); i < max && valido; i++) { valido =
         * !(StringUtils.isBlank(processDTO.getDatos().get(i))); } } else { valido = false; }
         */
        return (processDTO != null && puerto <= 65535 && puerto > 0 && processDTO.getDatos() != null
                && processDTO.getDatos().size() == PARAMETROS_ENVIAR_FACTURAS);
    }
}
