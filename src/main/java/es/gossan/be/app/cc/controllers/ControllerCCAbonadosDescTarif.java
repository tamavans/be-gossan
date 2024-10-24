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
import es.gossan.common.dto.app.cc.abonados.AbonadosCCDTO;
import es.gossan.common.dto.app.cc.abonados.AbonadosDescTarifCCDTO;
import es.gossan.common.dto.app.ra.tarificacion.PatDescuLlamMKRADTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.cc.abonados.business.IAbonadosDescTarifCCBusiness;
import es.gossan.kernel.app.cc.abonados.mapper.AbonadosDescTarifCCMapper;
import springfox.documentation.annotations.ApiIgnore;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.CC.CONTROLLER_CC_ABONADOSDESCTARIF)
public class ControllerCCAbonadosDescTarif extends BasicController<AbonadosDescTarifCCDTO, AbonadosDescTarifCCMapper, IAbonadosDescTarifCCBusiness> {

    private static Logger logger = LoggerFactory.getLogger(ControllerCCAbonadosDescTarif.class);

    @Override
    @Autowired
    public void setBusiness(IAbonadosDescTarifCCBusiness abonadosDescTarifCCBusiness) {
        super.setBusiness(abonadosDescTarifCCBusiness);
    }

    @Override
    protected AbonadosDescTarifCCDTO getObjectFor(Long id) {
        throw new IllegalStateException();
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

    // === Ignores ===

    @ApiIgnore
    @Override
    public List<AbonadosDescTarifCCDTO> obtenerTodos() {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public AbonadosDescTarifCCDTO obtenerPorID(Long id) {
        throw new ServiceUnavailableException();
    }

    // search

    // create

    @ApiIgnore
    @Override
    public AbonadosDescTarifCCDTO update(AbonadosDescTarifCCDTO modifyParam) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public void delete(Long id) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public AbonadosDescTarifCCDTO updatePatch(Long id, JsonMergePatch jsonMerge) {
        throw new ServiceUnavailableException();
    }

    // === Propios ===

    @DeleteMapping(path = "/{codAbonado}/{codSec}/{codDescuento}")
    public void deleteCodAbonadoCodSecCodDescuento(@PathVariable Long codAbonado, @PathVariable Long codSec, @PathVariable Long codDescuento) {
        try {
            AbonadosDescTarifCCDTO dto = new AbonadosDescTarifCCDTO();
            dto.setAbonado(new AbonadosCCDTO(codAbonado));
            dto.getAbonado().setCodSec(codSec);
            dto.setDescuento(new PatDescuLlamMKRADTO(codDescuento, null));
            getBusiness().delete(dto);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @PostMapping(path = "/descuentosPorFechas")
    public List<Long> descuentosPorFechas(@RequestBody AbonadosDescTarifCCDTO dto) {
        try {
            return getBusiness().descuentosPorFechas(dto);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }
}
