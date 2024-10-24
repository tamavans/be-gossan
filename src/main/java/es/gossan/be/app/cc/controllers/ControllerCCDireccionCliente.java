package es.gossan.be.app.cc.controllers;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.github.fge.jsonpatch.mergepatch.JsonMergePatch;

import es.gossan.be.core.BasicController;
import es.gossan.be.core.exceptions.http.ServiceUnavailableException;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.app.cc.clientes.DireccionClienteCCDTO;
import es.gossan.common.dto.app.ge.direccion.DireccionCCDTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.cc.clientes.business.IDireccionClienteCCBusiness;
import es.gossan.kernel.app.cc.clientes.mapper.DireccionClienteCCMapper;
import springfox.documentation.annotations.ApiIgnore;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.CC.CONTROLLER_CC_DIRECCIONCLIENTE)
public class ControllerCCDireccionCliente extends BasicController<DireccionClienteCCDTO, DireccionClienteCCMapper, IDireccionClienteCCBusiness> {

    private Logger logger = LoggerFactory.getLogger(ControllerCCDireccionCliente.class);

    @Override
    @Autowired
    public void setBusiness(IDireccionClienteCCBusiness direccionClienteCCBusiness) {
        super.setBusiness(direccionClienteCCBusiness);
    }

    @Override
    protected DireccionClienteCCDTO getObjectFor(Long id) {
        throw new IllegalStateException();
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

    // === Ignores ===

    @ApiIgnore
    @Override
    public List<DireccionClienteCCDTO> obtenerTodos() {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public DireccionClienteCCDTO obtenerPorID(Long id) {
        throw new ServiceUnavailableException();
    }

    // create

    @ApiIgnore
    @Override
    public DireccionClienteCCDTO update(DireccionClienteCCDTO modifyParam) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public void delete(Long id) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public DireccionClienteCCDTO updatePatch(Long id, JsonMergePatch jsonMerge) {
        throw new ServiceUnavailableException();
    }

    // === Propios ===

    @DeleteMapping(path = "/{codCliente}/{codDireccion}")
    public void deleteCodClienteCodDireccion(@PathVariable Long codCliente, @PathVariable Long codDireccion) {
        try {
            getBusiness().delete(new DireccionClienteCCDTO(new ClienteCCDTO(codCliente), new DireccionCCDTO(codDireccion)));
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @PostMapping(path = "/existeDireccion")
    public List<Long> existeDireccion(@RequestBody DireccionClienteCCDTO dto) {
        try {
            return getBusiness().existeDireccion(dto);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }
}
