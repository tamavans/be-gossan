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
import es.gossan.common.dto.app.cc.abonados.AbonadoArticuloCCDTO;
import es.gossan.common.dto.app.cc.abonados.AbonadosCCDTO;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.cc.abonados.business.IAbonadoArticuloCCBusiness;
import es.gossan.kernel.app.cc.abonados.mapper.AbonadoArticuloCCMapper;
import springfox.documentation.annotations.ApiIgnore;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.CC.CONTROLLER_CC_ABONADOARTICULO)
public class ControllerCCAbonadoArticulo extends BasicController<AbonadoArticuloCCDTO, AbonadoArticuloCCMapper, IAbonadoArticuloCCBusiness> {

    private Logger logger = LoggerFactory.getLogger(ControllerCCAbonadoArticulo.class);

    @Override
    @Autowired
    public void setBusiness(IAbonadoArticuloCCBusiness abonadoArticuloCCBusiness) {
        super.setBusiness(abonadoArticuloCCBusiness);
    }

    @Override
    protected AbonadoArticuloCCDTO getObjectFor(Long id) {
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
    public AbonadoArticuloCCDTO obtenerPorID(Long id) {
        throw new ServiceUnavailableException();
    }

    // search

    /**
     * @deprecated 2025-07-10 - La APP de técnicos requiere la barra final, mientras se modifica la APP permitimos el acceso.
     */
    @Deprecated(since = "3.0")
    @ApiIgnore
    @PostMapping(path = "/search/")
    public List<AbonadoArticuloCCDTO> searchDeprecated(@RequestBody AbonadoArticuloCCDTO dto) {
        try {
            return getBusiness().find(dto);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    // create

    // update

    @ApiIgnore
    @Override
    public void delete(Long id) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public AbonadoArticuloCCDTO updatePatch(Long id, JsonMergePatch jsonMerge) {
        throw new ServiceUnavailableException();
    }

    // === Ignores ===

    @GetMapping(path = "/{codAbonado}/{codArticulo}/{codSec}")
    public AbonadoArticuloCCDTO obtenerPorCodAbonadoCodArticuloCodSec(@PathVariable Long codAbonado, @PathVariable Long codArticulo,
            @PathVariable Long codSec) {
        try {
            return getBusiness().findById(new AbonadoArticuloCCDTO(codAbonado, codArticulo, codSec));
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @DeleteMapping(path = "/{codAbonado}/{codArticulo}/{codSec}")
    public void deleteCodAbonadoCodArticuloCodSec(@PathVariable long codAbonado, @PathVariable long codArticulo, @PathVariable long codSec) {
        try {
            getBusiness().delete(new AbonadoArticuloCCDTO(codAbonado, codArticulo, codSec));
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @GetMapping(path = "/obtenerMacClientes/{codCliente}")
    public List<AbonadoArticuloCCDTO> obtenerMacClientes(@PathVariable long codCliente) {
        try {
            AbonadoArticuloCCDTO dto = new AbonadoArticuloCCDTO();
            dto.setAbonado(new AbonadosCCDTO());
            dto.getAbonado().setCliente(new ClienteCCDTO(codCliente));
            return getBusiness().obtenerMacClientes(dto);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @PostMapping(path = "/obtenerArticulosInstalados")
    public List<AbonadoArticuloCCDTO> obtenerArticulosInstalados(@RequestBody AbonadoArticuloCCDTO dto) {
        try {
            return getBusiness().obtenerArticulosInstalados(dto);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

}
