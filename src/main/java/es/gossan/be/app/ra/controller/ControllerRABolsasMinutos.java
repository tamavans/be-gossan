package es.gossan.be.app.ra.controller;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.github.fge.jsonpatch.mergepatch.JsonMergePatch;

import es.gossan.be.core.BasicController;
import es.gossan.be.core.exceptions.http.ServiceUnavailableException;
import es.gossan.common.dto.app.ra.llamadas.BolsasMinutosRADTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.ra.llamadas.business.IBolsasMinutosRABusiness;
import es.gossan.kernel.app.ra.llamadas.mapper.BolsasMinutosRAMapper;
import springfox.documentation.annotations.ApiIgnore;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.RA.CONTROLLER_RA_BOLSASMINUTOS)
public class ControllerRABolsasMinutos extends BasicController<BolsasMinutosRADTO, BolsasMinutosRAMapper, IBolsasMinutosRABusiness> {

    private static Logger logger = LoggerFactory.getLogger(ControllerRABolsasMinutos.class);

    @Override
    @Autowired
    public void setBusiness(IBolsasMinutosRABusiness bolsasMinutosRABusiness) {
        super.setBusiness(bolsasMinutosRABusiness);
    }

    @Override
    protected BolsasMinutosRADTO getObjectFor(Long id) {
        throw new IllegalStateException();
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

    // === Ignores ===

    @ApiIgnore
    @Override
    public List<BolsasMinutosRADTO> obtenerTodos() {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public BolsasMinutosRADTO obtenerPorID(Long id) {
        throw new ServiceUnavailableException();
    }

    // search

    @ApiIgnore
    @Override
    public BolsasMinutosRADTO create(BolsasMinutosRADTO newParam) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public BolsasMinutosRADTO update(BolsasMinutosRADTO modifyParam) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public void delete(Long id) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public BolsasMinutosRADTO updatePatch(Long id, JsonMergePatch jsonMerge) {
        throw new ServiceUnavailableException();
    }

    // === Propios ===

    @DeleteMapping(path = "/cliente/{id}")
    public void deleteCliente(@PathVariable Long id) {
        try {
            BolsasMinutosRADTO dto = new BolsasMinutosRADTO();
            dto.setCodCliente(id);
            getBusiness().delete(dto);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

}
