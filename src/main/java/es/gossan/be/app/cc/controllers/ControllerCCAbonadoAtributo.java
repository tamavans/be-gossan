package es.gossan.be.app.cc.controllers;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.github.fge.jsonpatch.mergepatch.JsonMergePatch;

import es.gossan.be.core.BasicController;
import es.gossan.be.core.exceptions.http.ServiceUnavailableException;
import es.gossan.common.dto.app.cc.abonados.AbonadoAtributoCCDTO;
import es.gossan.common.dto.app.cc.abonados.AbonadosCCDTO;
import es.gossan.common.dto.app.cc.clientes.AtributosDTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.cc.abonados.business.IAbonadoAtributoCCBusiness;
import es.gossan.kernel.app.cc.abonados.mapper.AbonadoAtributoCCMapper;
import springfox.documentation.annotations.ApiIgnore;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.CC.CONTROLLER_CC_ABONADOATRIBUTO)
public class ControllerCCAbonadoAtributo extends BasicController<AbonadoAtributoCCDTO, AbonadoAtributoCCMapper, IAbonadoAtributoCCBusiness> {

    private Logger logger = LoggerFactory.getLogger(ControllerCCAbonadoAtributo.class);

    @Override
    @Autowired
    public void setBusiness(IAbonadoAtributoCCBusiness abonadoAtributoCCBusiness) {
        super.setBusiness(abonadoAtributoCCBusiness);
    }

    @Override
    protected AbonadoAtributoCCDTO getObjectFor(Long id) {
        throw new IllegalStateException();
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

    // === Ignores ===

    // obtenerTodos

    @ApiIgnore
    @Override
    public AbonadoAtributoCCDTO obtenerPorID(Long id) {
        throw new ServiceUnavailableException();
    }

    // search

    // create

    // update

    @ApiIgnore
    @Override
    public void delete(Long id) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public AbonadoAtributoCCDTO updatePatch(Long id, JsonMergePatch jsonMerge) {
        throw new ServiceUnavailableException();
    }

    // === Propios ===

    @GetMapping(path = "/{codAbonado}/{codAtributo}")
    public AbonadoAtributoCCDTO obtenerPorCodAbonadoCodAtributo(@PathVariable Long codAbonado, @PathVariable Long codAtributo) {
        try {
            return obtenerPorCodAbonadoCodAtributoCodSec(codAbonado, codAtributo, null);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @GetMapping(path = "/{codAbonado}/{codAtributo}/{codSec}")
    public AbonadoAtributoCCDTO obtenerPorCodAbonadoCodAtributoCodSec(@PathVariable Long codAbonado, @PathVariable Long codAtributo,
            @PathVariable Long codSec) {
        try {
            return getBusiness().findById(new AbonadoAtributoCCDTO(codAbonado, codAtributo, codSec, null, null));
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @DeleteMapping(path = "/{codAbonado}/{codAtributo}")
    public void deleteCodAbonadoCodAtributo(@PathVariable Long codAbonado, @PathVariable Long codAtributo) {
        try {
            getBusiness().delete(new AbonadoAtributoCCDTO(new AbonadosCCDTO(codAbonado), new AtributosDTO(codAtributo)));
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @PostMapping(path = "/persistir")
    public AbonadoAtributoCCDTO persistir(@RequestBody AbonadoAtributoCCDTO dto) {
        try {
            return getBusiness().persistir(dto);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @GetMapping(path = "/obtenerAtributosAbonado/{codAbonado}")
    public List<AbonadoAtributoCCDTO> obtenerAtributosAbonado(@PathVariable long codAbonado) {
        try {
            return getBusiness().obtenerAtributosAbonado(new AbonadoAtributoCCDTO(new AbonadosCCDTO(codAbonado)));
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @GetMapping(path = "/obtenerHistoricoAtributosAbonado/{codAbonado}/{codAtributo}")
    public List<AbonadoAtributoCCDTO> obtenerHistoricoAtributosAbonado(@PathVariable long codAbonado, @PathVariable long codAtributo) {
        try {
            return getBusiness()
                    .obtenerHistoricoAtributosAbonado(new AbonadoAtributoCCDTO(new AbonadosCCDTO(codAbonado), new AtributosDTO(codAtributo)));
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

}
