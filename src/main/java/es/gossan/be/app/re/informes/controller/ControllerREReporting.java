package es.gossan.be.app.re.informes.controller;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.app.re.informes.business.IReportingBusiness;
import es.gossan.be.app.re.informes.business.ReportingBusiness;
import es.gossan.kernel.app.re.informes.business.IInformesREBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.be.core.exceptions.http.NotFoundRequestException;
import es.gossan.common.dto.app.re.informes.InformesREDTO;
import es.gossan.common.dto.app.re.informes.ReportingDTO;
import es.gossan.common.dto.core.StreamDTO;
import es.gossan.common.utils.BEURI;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.RE.CONTROLLER_RE_REPORTING)
public class ControllerREReporting {

    private static final Logger logger = LoggerFactory.getLogger(ControllerREReporting.class);

    @Autowired
    private IReportingBusiness reportingBusiness;
    @Autowired
    private IInformesREBusiness informesREBusiness;

    @GetMapping(path = "/obtenerParametros/{informe}/")
    public ReportingDTO obtenerParametros(@PathVariable String informe) {
        ReportingDTO dto = new ReportingDTO();
        dto.setName(informe);
        InformesREDTO infoDTO = null;
        try {
            infoDTO = informesREBusiness.findById(new InformesREDTO(informe, null));
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
        if (infoDTO != null) {
            dto.setIstream(new ByteArrayInputStream(infoDTO.getInforme().getBytes(StandardCharsets.UTF_8)));
            try {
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
            } catch (ApiException ae) {
                throw new UnprocessableEntity(ae.getMessage(), ae);
            } catch (Exception e) {
                logger.error(e.getMessage(), e);
                throw new InternalErrorException();
            }
        } else {
            throw new NotFoundRequestException();
        }
    }

    @PostMapping(path = "/generarInforme")
    public StreamDTO generarInforme(@RequestBody ReportingDTO dto) {
        try {
            return reportingBusiness.generarInforme(dto);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        }

    }

    @GetMapping(path = "/generarRecibo/{numFactInterno}")
    public StreamDTO generarRecibo(@PathVariable Long numFactInterno) {
        try {
            return reportingBusiness.generarRecibo(numFactInterno, "");
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @GetMapping(path = "/generarRecibo/{numFactInterno}/{numFactura}")
    public StreamDTO generarRecibo(@PathVariable Long numFactInterno, @PathVariable String numFactura) {
        try {
            return reportingBusiness.generarRecibo(numFactInterno, numFactura);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }
}
