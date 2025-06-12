package es.gossan.be.app.cc.controllers;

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
import es.gossan.common.dto.app.cc.abonados.AbonadoObsCCDTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.cc.abonados.business.IAbonadoObsCCBusiness;
import es.gossan.kernel.app.cc.abonados.mapper.AbonadoObsCCMapper;
import springfox.documentation.annotations.ApiIgnore;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.CC.CONTROLLER_CC_ABONADOOBS)
public class ControllerCCAbonadoObs extends BasicController<AbonadoObsCCDTO, AbonadoObsCCMapper, IAbonadoObsCCBusiness> {

    private static Logger logger = LoggerFactory.getLogger(ControllerCCAbonadoObs.class);

    @Override
    @Autowired
    public void setBusiness(IAbonadoObsCCBusiness abonadoObsCCBusiness) {
        super.setBusiness(abonadoObsCCBusiness);
    }

    @Override
    protected AbonadoObsCCDTO getObjectFor(Long id) {
        throw new IllegalStateException();
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

    // === Ignores ===

    @ApiIgnore
    @Override
    public List<AbonadoObsCCDTO> obtenerTodos() {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public AbonadoObsCCDTO obtenerPorID(Long id) {
        throw new ServiceUnavailableException();
    }

    // search

    @ApiIgnore
    @Override
    public AbonadoObsCCDTO create(AbonadoObsCCDTO newParam) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public AbonadoObsCCDTO update(AbonadoObsCCDTO modifyParam) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public void delete(Long id) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public AbonadoObsCCDTO updatePatch(Long id, JsonMergePatch jsonMerge) {
        throw new ServiceUnavailableException();
    }

}
