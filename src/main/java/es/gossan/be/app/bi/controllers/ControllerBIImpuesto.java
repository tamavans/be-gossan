package es.gossan.be.app.bi.controllers;

import java.util.List;

import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.github.fge.jsonpatch.mergepatch.JsonMergePatch;

import es.gossan.be.core.BasicController;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.be.core.exceptions.http.ServiceUnavailableException;
import es.gossan.common.dto.app.bi.facturacion.ImpuestoBIDTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.bi.facturacion.business.IImpuestoBIBusiness;
import es.gossan.kernel.app.bi.facturacion.mapper.ImpuestoBIMapper;
import springfox.documentation.annotations.ApiIgnore;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.BI.CONTROLLER_BI_IMPUESTO)
public class ControllerBIImpuesto extends BasicController<ImpuestoBIDTO, ImpuestoBIMapper, IImpuestoBIBusiness> {

    private static Logger logger = LoggerFactory.getLogger(ControllerBIImpuesto.class);

    @Autowired
    @Override
    protected void setBusiness(IImpuestoBIBusiness impuestoBIBusiness) {
        super.setBusiness(impuestoBIBusiness);
    }

    @Override
    protected ImpuestoBIDTO getObjectFor(Long id) {
        return new ImpuestoBIDTO(id);
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

    @ApiIgnore
    @Override
    @GetMapping(path = "/")
    public List<ImpuestoBIDTO> obtenerTodos() {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    @GetMapping(path = "/{id}")
    public ImpuestoBIDTO obtenerPorID(@PathVariable Long id) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    @PostMapping(path = "/search")
    public List<ImpuestoBIDTO> search(@RequestBody ImpuestoBIDTO dto) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    @PostMapping(path = "/")
    public ImpuestoBIDTO create(@RequestBody ImpuestoBIDTO newParam) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    @PutMapping(path = "/")
    public ImpuestoBIDTO update(@RequestBody ImpuestoBIDTO modifyParam) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    @PatchMapping(path = "/{id}", consumes = "application/merge-patch+json")
    public ImpuestoBIDTO updatePatch(Long id, JsonMergePatch jsonMerge) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    @DeleteMapping(path = "/{id}")
    public void delete(@PathVariable Long id) {
        throw new ServiceUnavailableException();
    }

    @GetMapping(path = "/obtenerImpuestoServicio/{codServicio}/{catImpositiva}")
    public Double obtenerImpuestoServicio(@PathVariable Long codServicio, @PathVariable Long catImpositiva) {
        try {
            ImpuestoBIDTO dto = new ImpuestoBIDTO();
            dto.setCodCatImpositiva(catImpositiva);
            dto.setCodServicio(codServicio);
            return getBusiness().obtenerImpuestoServicio(dto);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }
}
