package es.gossan.be.app.bi.controllers;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.core.BasicController;
import es.gossan.common.dto.app.pr.aeat.AEATSIIRequest;
import es.gossan.common.dto.app.pr.aeat.AEATSIIResponse;
import es.gossan.common.dto.app.pr.aeat.SIIGenerarXMLSIIPRDTO;
import es.gossan.common.dto.app.pr.aeat.SIILogManualPRDTO;
import es.gossan.common.dto.core.StreamDTO;
import es.gossan.common.dto.core.WrapperDTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.bi.facturacion.exportar.business.IAEATSIIBusiness;
import es.gossan.kernel.core.utils.IUtilsMessages;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.BI.CONTROLLER_BI_AEATSII)
public class ControllerBIAEATSII {

    private static Logger logger = LoggerFactory.getLogger(ControllerBIAEATSII.class);

    @Autowired
    private IAEATSIIBusiness aeatSIIBusiness;
    @Autowired
    private IUtilsMessages utilsMessages;

    @GetMapping(path = "/obtener-periodos")
    public List<WrapperDTO<String, String>> obtenerPeriodos() {
        try {
            return aeatSIIBusiness.obtenerPeriodos();
        } catch (Exception e) {
            BasicController.managerException(e, logger, utilsMessages);

            throw new IllegalStateException();
        }
    }

    @GetMapping(path = "/obtener-tipos-comunicacion")
    public List<WrapperDTO<String, String>> obtenerTiposComunicacion() {
        try {
            return aeatSIIBusiness.obtenerTiposComunicacion();
        } catch (Exception e) {
            BasicController.managerException(e, logger, utilsMessages);

            throw new IllegalStateException();
        }
    }

    @PostMapping(path = "/send-aeat")
    public AEATSIIResponse sendToAEAT(@RequestBody AEATSIIRequest request) {
        try {
            return aeatSIIBusiness.send(request.getFile(), request.getPasswdCert());
        } catch (Exception e) {
            BasicController.managerException(e, logger, utilsMessages);

            throw new IllegalStateException();
        }
    }

    @PostMapping(path = "/generar-xml-sii")
    public List<SIILogManualPRDTO> generarXMLSii(@RequestBody SIIGenerarXMLSIIPRDTO dto) {
        try {
            return aeatSIIBusiness.generarXMLSii(dto.getEjercicio(), dto.getPeriodo(), dto.getNumFactura(), dto.getNumSerie(), dto.getFileName());
        } catch (Exception e) {
            BasicController.managerException(e, logger, utilsMessages);

            throw new IllegalStateException();
        }
    }

    @PostMapping(path = "/procesar-respuesta-xml-sii")
    List<String> procesarRespuestaXMLSii(@RequestBody StreamDTO dto) {
        try {
            return aeatSIIBusiness.procesarRespuestaXMLSii(dto.getName(), dto.getStream());
        } catch (Exception e) {
            BasicController.managerException(e, logger, utilsMessages);

            throw new IllegalStateException();
        }
    }
}
