package es.gossan.be.app.cc.controllers;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.github.fge.jsonpatch.mergepatch.JsonMergePatch;

import es.gossan.be.core.BasicController;
import es.gossan.be.core.exceptions.http.ServiceUnavailableException;
import es.gossan.common.dto.app.cc.abonados.AbonadoConsumoMinimoCCDTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.cc.abonados.business.IAbonadoConsumoMinimoCCBusiness;
import es.gossan.kernel.app.cc.abonados.mapper.AbonadoConsumoMinimoCCMapper;
import springfox.documentation.annotations.ApiIgnore;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.CC.CONTROLLER_CC_ABONADOCONSUMOMINIMO)
public class ControllerCCAbonadoConsumoMinimo
        extends BasicController<AbonadoConsumoMinimoCCDTO, AbonadoConsumoMinimoCCMapper, IAbonadoConsumoMinimoCCBusiness> {

    private static Logger logger = LoggerFactory.getLogger(ControllerCCAbonadoConsumoMinimo.class);

    @Override
    @Autowired
    public void setBusiness(IAbonadoConsumoMinimoCCBusiness abonadoConsumoMinimoCCBusiness) {
        super.setBusiness(abonadoConsumoMinimoCCBusiness);
    }

    @Override
    protected AbonadoConsumoMinimoCCDTO getObjectFor(Long id) {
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
    public AbonadoConsumoMinimoCCDTO obtenerPorID(Long id) {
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
    public AbonadoConsumoMinimoCCDTO updatePatch(Long id, JsonMergePatch jsonMerge) {
        throw new ServiceUnavailableException();
    }

    // === Propios ===

    @GetMapping(path = "/{codCliente}/{codAbonado}/{codSec}")
    public AbonadoConsumoMinimoCCDTO obtenerPorCodClienteCodAbonadoCodSec(@PathVariable Long codCliente, @PathVariable Long codAbonado,
            @PathVariable Long codSec) {
        try {
            AbonadoConsumoMinimoCCDTO dto = new AbonadoConsumoMinimoCCDTO();
            dto.setCodAbonado(codAbonado);
            dto.setCodCliente(codCliente);
            dto.setCodSec(codSec);
            return getBusiness().findById(dto);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @DeleteMapping(path = "/{codCliente}/{codAbonado}/{codSec}")
    public void deleteCodClienteCodAbonadoCodSec(@PathVariable Long codCliente, @PathVariable Long codAbonado, @PathVariable Long codSec) {
        try {
            AbonadoConsumoMinimoCCDTO dto = new AbonadoConsumoMinimoCCDTO();
            dto.setCodAbonado(codAbonado);
            dto.setCodCliente(codCliente);
            dto.setCodSec(codSec);
            getBusiness().delete(dto);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @GetMapping(path = "/obtenerVigente/{codCliente}/{codAbonado}")
    public List<AbonadoConsumoMinimoCCDTO> obtenerVigente(@PathVariable Long codCliente, @PathVariable Long codAbonado) {
        try {
            AbonadoConsumoMinimoCCDTO dto = new AbonadoConsumoMinimoCCDTO();
            dto.setCodAbonado(codAbonado);
            dto.setCodCliente(codCliente);
            return getBusiness().obtenerVigente(dto);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

}
