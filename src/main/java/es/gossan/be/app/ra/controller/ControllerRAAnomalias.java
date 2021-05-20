package es.gossan.be.app.ra.controller;

import java.util.List;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.app.ra.llamadas.business.IAnomaliaRABusiness;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.ra.llamadas.AnomaliaRADTO;

@RestController
@Scope("prototype")
@RequestMapping("/app/ra/anomalias")
public class ControllerRAAnomalias {

    private Logger logger = Logger.getLogger(ControllerRAAnomalias.class);

    @Autowired
    private IAnomaliaRABusiness anomaliaRABusiness;

    @RequestMapping(path = "/prepararRetasa", method = RequestMethod.POST)
    public void prepararRetasa(@RequestBody AnomaliaRADTO dto) {
        try {
            anomaliaRABusiness.prepararRetasa(dto);
        } catch (BusinessException be) {
            logger.error(be.getMessage(), be);
            throw new InternalErrorException();
        }
    }

    @RequestMapping(path = "/consultaTotalAnomalias/{codAnomalia}", method = RequestMethod.GET)
    public Long consultaTotalAnomalias(@PathVariable Long codAnomalia) {
        try {
            return anomaliaRABusiness.consultaTotalAnomalias(new AnomaliaRADTO(codAnomalia, null));
        } catch (BusinessException be) {
            logger.error(be.getMessage(), be);
            throw new InternalErrorException();
        }
    }

    @RequestMapping(path = "/consultaTotalAnomalias/{codAnomalia}/{codCarrier}", method = RequestMethod.GET)
    public Long consultaTotalAnomalias(@PathVariable Long codAnomalia, @PathVariable Long codCarrier) {
        try {
            return anomaliaRABusiness.consultaTotalAnomalias(new AnomaliaRADTO(codAnomalia, codCarrier));
        } catch (BusinessException be) {
            logger.error(be.getMessage(), be);
            throw new InternalErrorException();
        }
    }

    @RequestMapping(path = "/consultaAgrupadaAnomalias", method = RequestMethod.GET)
    public List<AnomaliaRADTO> consultaAgrupadaAnomalias() throws BusinessException {
        try {
            return anomaliaRABusiness.consultaAgrupadaAnomalias();
        } catch (BusinessException be) {
            logger.error(be.getMessage(), be);
            throw new InternalErrorException();
        }
    }

}
