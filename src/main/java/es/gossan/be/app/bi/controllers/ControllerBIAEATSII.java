package es.gossan.be.app.bi.controllers;

import java.util.List;

import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.app.bi.facturacion.exportar.business.IAEATSIIBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.pr.aeat.AEATSIIRequest;
import es.gossan.common.dto.app.pr.aeat.AEATSIIResponse;
import es.gossan.common.dto.app.pr.aeat.SIIGenerarXMLSIIPRDTO;
import es.gossan.common.dto.app.pr.aeat.SIILogManualPRDTO;
import es.gossan.common.dto.core.StreamDTO;
import es.gossan.common.dto.core.WrapperDTO;
import es.gossan.common.utils.BEURI;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.BI.CONTROLLER_BI_AEATSII)
public class ControllerBIAEATSII {

    private static Logger logger = LoggerFactory.getLogger(ControllerBIAEATSII.class);

    @Autowired
    private IAEATSIIBusiness aeatSIIBusiness;

    public ControllerBIAEATSII() {
        // No hacemos nada
    }

    @GetMapping(path = "/obtener-periodos")
    public List<WrapperDTO<String, String>> obtenerPeriodos() {
        return aeatSIIBusiness.obtenerPeriodos();
    }

    @GetMapping(path = "/obtener-tipos-comunicacion")
    public List<WrapperDTO<String, String>> obtenerTiposComunicacion() {
        return aeatSIIBusiness.obtenerTiposComunicacion();
    }

    @PostMapping(path = "/send-aeat")
    public AEATSIIResponse sendToAEAT(@RequestBody AEATSIIRequest request) {
        try {
            return aeatSIIBusiness.send(request.getFile(), request.getPasswdCert());
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @PostMapping(path = "/generar-xml-sii")
    public List<SIILogManualPRDTO> generarXMLSii(@RequestBody SIIGenerarXMLSIIPRDTO dto) {
        List<SIILogManualPRDTO> list = null;
        try {
            list = aeatSIIBusiness.generarXMLSii(dto.getEjercicio(), dto.getPeriodo(), dto.getNumFactura(), dto.getNumSerie(), dto.getFileName());
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
        return list;
    }

    @PostMapping(path = "/procesar-respuesta-xml-sii")
    List<String> procesarRespuestaXMLSii(@RequestBody StreamDTO dto) {
        List<String> list = null;
        try {
            list = aeatSIIBusiness.procesarRespuestaXMLSii(dto.getName(), dto.getStream());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
        return list;
    }
}
