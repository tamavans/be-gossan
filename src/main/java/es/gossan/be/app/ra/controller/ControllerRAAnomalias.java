package es.gossan.be.app.ra.controller;

import java.util.List;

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

import com.github.fge.jsonpatch.mergepatch.JsonMergePatch;

import es.gossan.be.core.BasicController;
import es.gossan.be.core.exceptions.http.ServiceUnavailableException;
import es.gossan.common.dto.app.ra.llamadas.AnomaliaRADTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.ra.llamadas.mapper.AnomaliaRAMapper;
import es.gossan.kernel.app.ra.tarificacion.business.IAnomaliaRABusiness;
import es.gossan.kernel.core.exceptions.BusinessException;
import springfox.documentation.annotations.ApiIgnore;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.RA.CONTROLLER_RA_ANOMALIAS)
public class ControllerRAAnomalias extends BasicController<AnomaliaRADTO, AnomaliaRAMapper, IAnomaliaRABusiness> {

    private Logger logger = LoggerFactory.getLogger(ControllerRAAnomalias.class);

    @Override
    @Autowired
    public void setBusiness(IAnomaliaRABusiness anomaliaRABusiness) {
        super.setBusiness(anomaliaRABusiness);
    }

    @Override
    protected AnomaliaRADTO getObjectFor(Long id) {
        throw new IllegalStateException();
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

    // === Ignores ===

    @ApiIgnore
    @Override
    public List<AnomaliaRADTO> obtenerTodos() {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public AnomaliaRADTO obtenerPorID(Long id) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public List<AnomaliaRADTO> search(AnomaliaRADTO dto) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public AnomaliaRADTO create(AnomaliaRADTO newParam) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public AnomaliaRADTO update(AnomaliaRADTO modifyParam) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public void delete(Long id) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public AnomaliaRADTO updatePatch(Long id, JsonMergePatch jsonMerge) {
        throw new ServiceUnavailableException();
    }

    // === Propios ===

    @PostMapping(path = "/prepararRetasa")
    public void prepararRetasa(@RequestBody AnomaliaRADTO dto) {
        try {
            getBusiness().prepararRetasa(dto);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @GetMapping(path = "/consultaTotalAnomalias/{codAnomalia}")
    public Long consultaTotalAnomalias(@PathVariable Long codAnomalia) {
        try {
            return getBusiness().consultaTotalAnomalias(new AnomaliaRADTO(codAnomalia, null));
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @GetMapping(path = "/consultaTotalAnomalias/{codAnomalia}/{codCarrier}")
    public Long consultaTotalAnomalias(@PathVariable Long codAnomalia, @PathVariable Long codCarrier) {
        try {
            return getBusiness().consultaTotalAnomalias(new AnomaliaRADTO(codAnomalia, codCarrier));
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @GetMapping(path = "/consultaAgrupadaAnomalias")
    public List<AnomaliaRADTO> consultaAgrupadaAnomalias() throws BusinessException {
        try {
            return getBusiness().consultaAgrupadaAnomalias();
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

}
