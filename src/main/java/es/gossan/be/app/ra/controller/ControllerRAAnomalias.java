package es.gossan.be.app.ra.controller;

import java.util.List;

import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.kernel.app.ra.tarificacion.business.IAnomaliaRABusiness;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.ra.llamadas.AnomaliaRADTO;
import es.gossan.common.utils.BEURI;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.RA.CONTROLLER_RA_ANOMALIAS)
public class ControllerRAAnomalias {

    private Logger logger = LoggerFactory.getLogger(ControllerRAAnomalias.class);

    @Autowired
    private IAnomaliaRABusiness anomaliaRABusiness;

    @PostMapping(path = "/prepararRetasa")
    public void prepararRetasa(@RequestBody AnomaliaRADTO dto) {
        try {
            anomaliaRABusiness.prepararRetasa(dto);
        } catch (Exception be) {
            logger.error(be.getMessage(), be);
            throw new InternalErrorException();
        }
    }

    @GetMapping(path = "/consultaTotalAnomalias/{codAnomalia}")
    public Long consultaTotalAnomalias(@PathVariable Long codAnomalia) {
        try {
            return anomaliaRABusiness.consultaTotalAnomalias(new AnomaliaRADTO(codAnomalia, null));
        } catch (Exception be) {
            logger.error(be.getMessage(), be);
            throw new InternalErrorException();
        }
    }

    @GetMapping(path = "/consultaTotalAnomalias/{codAnomalia}/{codCarrier}")
    public Long consultaTotalAnomalias(@PathVariable Long codAnomalia, @PathVariable Long codCarrier) {
        try {
            return anomaliaRABusiness.consultaTotalAnomalias(new AnomaliaRADTO(codAnomalia, codCarrier));
        } catch (Exception be) {
            logger.error(be.getMessage(), be);
            throw new InternalErrorException();
        }
    }

    @GetMapping(path = "/consultaAgrupadaAnomalias")
    public List<AnomaliaRADTO> consultaAgrupadaAnomalias() throws BusinessException {
        try {
            return anomaliaRABusiness.consultaAgrupadaAnomalias();
        } catch (Exception be) {
            logger.error(be.getMessage(), be);
            throw new InternalErrorException();
        }
    }

}
