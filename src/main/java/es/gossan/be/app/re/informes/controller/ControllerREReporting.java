package es.gossan.be.app.re.informes.controller;

import java.io.ByteArrayInputStream;
import java.nio.charset.Charset;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.app.re.informes.business.IInformesREBusiness;
import es.gossan.be.app.re.informes.business.IReportingBusiness;
import es.gossan.be.app.re.informes.business.ReportingBusiness;
import es.gossan.be.app.re.informes.business.ReportingException;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.be.core.exceptions.http.NotFoundRequestException;
import es.gossan.common.dto.app.re.informes.InformesREDTO;
import es.gossan.common.dto.app.re.informes.ReportingDTO;
import es.gossan.common.dto.core.StreamDTO;

@RestController
@Scope("prototype")
@RequestMapping("/app/re/reporting")
public class ControllerREReporting {

    private static final Logger logger = Logger.getLogger(ControllerREReporting.class);

    @Autowired
    private IReportingBusiness reportingBusiness;
    @Autowired
    private IInformesREBusiness informesREBusiness;

    @RequestMapping(path = "/obtenerParametros/{informe}/", method = RequestMethod.GET)
    public ReportingDTO obtenerParametros(@PathVariable String informe) {
        ReportingDTO dto = new ReportingDTO();
        dto.setName(informe);
        InformesREDTO infoDTO = null;
        try {
            infoDTO = informesREBusiness.findById(new InformesREDTO(informe, null));
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
        if (infoDTO != null) {
            dto.setIstream(new ByteArrayInputStream(infoDTO.getInforme().getBytes(Charset.forName("UTF-8"))));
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
            } catch (BusinessException e) {
                logger.error(e.getMessage(), e);
                throw new InternalErrorException();
            } catch (ApiException ae) {
                throw new UnprocessableEntity(ae.getMessage(), ae);
            }
        } else {
            throw new NotFoundRequestException();
        }
    }

    @RequestMapping(path = "/generarInforme", method = RequestMethod.POST)
    public StreamDTO generarInforme(@RequestBody ReportingDTO dto) {
        try {
            return reportingBusiness.generarInforme(dto);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }

    }

    @RequestMapping(path = "/generarRecibo/{numFactInterno}", method = RequestMethod.GET)
    public StreamDTO generarRecibo(@PathVariable Long numFactInterno) {
        try {
            return reportingBusiness.generarRecibo(numFactInterno, "");
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException | ReportingException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @RequestMapping(path = "/generarRecibo/{numFactInterno}/{numFactura}", method = RequestMethod.GET)
    public StreamDTO generarRecibo(@PathVariable Long numFactInterno, @PathVariable String numFactura) {
        try {
            return reportingBusiness.generarRecibo(numFactInterno, numFactura);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException | ReportingException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }
}
