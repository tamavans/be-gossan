package es.gossan.be.app.re.informes.controller;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.core.BasicController;
import es.gossan.common.dto.app.re.informes.InformesREDTO;
import es.gossan.common.dto.app.re.informes.ReportingDTO;
import es.gossan.common.dto.core.StreamDTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.re.informes.business.IInformesREBusiness;
import es.gossan.kernel.app.re.informes.business.IReportingBusiness;
import es.gossan.kernel.app.re.informes.business.ReportingBusiness;
import es.gossan.kernel.core.utils.IUtilsMessages;
import springfox.documentation.annotations.ApiIgnore;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.RE.CONTROLLER_RE_REPORTING)
public class ControllerREReporting {

    private static final Logger logger = LoggerFactory.getLogger(ControllerREReporting.class);

    @Autowired
    private IReportingBusiness reportingBusiness;
    @Autowired
    private IInformesREBusiness informesREBusiness;
    @Autowired
    private IUtilsMessages utilsMessages;

    @GetMapping(path = "/obtenerParametros/{informe}/")
    public ReportingDTO obtenerParametros(@PathVariable String informe) {
        try {
            InformesREDTO infoDTO = informesREBusiness.findById(new InformesREDTO(informe, null));

            ReportingDTO dto = new ReportingDTO();
            dto.setName(informe);
            dto.setIstream(new ByteArrayInputStream(infoDTO.getInforme().getBytes(StandardCharsets.UTF_8)));

            dto = reportingBusiness.obtenerParametros(dto);

            // El parámetro DOMINIO se devuelve
            int index = 0;
            while (index < dto.getFieldItem().size()) {
                if (StringUtils.equalsIgnoreCase(ReportingBusiness.PARAMETRO_DOMINIO, dto.getFieldItem().get(index).getName())) {
                    dto.getFieldItem().remove(index);
                    index = dto.getFieldItem().size();
                } else {
                    index++;
                }
            }

            return dto;
        } catch (Exception e) {
            BasicController.managerException(e, logger, utilsMessages);

            throw new IllegalStateException();
        }
    }

    @PostMapping(path = "/generarInforme")
    public StreamDTO generarInforme(@RequestBody ReportingDTO dto) {
        try {
            return reportingBusiness.generarInforme(dto);
        } catch (Exception e) {
            BasicController.managerException(e, logger, utilsMessages);

            throw new IllegalStateException();
        }
    }

    /**
     * @deprecated 2025-07-10 - La APP de técnicos requiere la barra final, mientras se modifica la APP permitimos el acceso.
     */
    @Deprecated(since = "3.0")
    @ApiIgnore
    @PostMapping(path = "/generarInforme/")
    public StreamDTO generarInformeDeprecated(@RequestBody ReportingDTO dto) {
        try {
            return reportingBusiness.generarInforme(dto);
        } catch (Exception e) {
            BasicController.managerException(e, logger, utilsMessages);

            throw new IllegalStateException();
        }
    }

    @GetMapping(path = "/generarRecibo/{numFactInterno}")
    public StreamDTO generarRecibo(@PathVariable Long numFactInterno) {
        try {
            return reportingBusiness.generarRecibo(numFactInterno, "");
        } catch (Exception e) {
            BasicController.managerException(e, logger, utilsMessages);

            throw new IllegalStateException();
        }
    }

    @GetMapping(path = "/generarRecibo/{numFactInterno}/{numFactura}")
    public StreamDTO generarRecibo(@PathVariable Long numFactInterno, @PathVariable String numFactura) {
        try {
            return reportingBusiness.generarRecibo(numFactInterno, numFactura);
        } catch (Exception e) {
            BasicController.managerException(e, logger, utilsMessages);

            throw new IllegalStateException();
        }
    }
}
