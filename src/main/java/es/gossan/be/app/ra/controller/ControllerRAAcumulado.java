package es.gossan.be.app.ra.controller;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.github.fge.jsonpatch.mergepatch.JsonMergePatch;

import es.gossan.be.core.BasicController;
import es.gossan.be.core.exceptions.http.ServiceUnavailableException;
import es.gossan.common.dto.app.ra.llamadas.AcumuladoRADTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.ra.llamadas.business.IAcumuladoRABusiness;
import es.gossan.kernel.app.ra.llamadas.mapper.AcumuladoRAMapper;
import springfox.documentation.annotations.ApiIgnore;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.RA.CONTROLLER_RA_ACUMULADO)
public class ControllerRAAcumulado extends BasicController<AcumuladoRADTO, AcumuladoRAMapper, IAcumuladoRABusiness> {

    private static Logger logger = LoggerFactory.getLogger(ControllerRAAcumulado.class);

    @Override
    @Autowired
    public void setBusiness(IAcumuladoRABusiness acumuladoRABusiness) {
        super.setBusiness(acumuladoRABusiness);
    }

    @Override
    protected AcumuladoRADTO getObjectFor(Long id) {
        throw new IllegalStateException();
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

    // === Ignores ===

    @ApiIgnore
    @Override
    public List<AcumuladoRADTO> obtenerTodos() {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public AcumuladoRADTO obtenerPorID(Long id) {
        throw new ServiceUnavailableException();
    }

    // search

    @ApiIgnore
    @Override
    public AcumuladoRADTO create(AcumuladoRADTO newParam) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public AcumuladoRADTO update(AcumuladoRADTO modifyParam) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public void delete(Long id) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public AcumuladoRADTO updatePatch(Long id, JsonMergePatch jsonMerge) {
        throw new ServiceUnavailableException();
    }
}
