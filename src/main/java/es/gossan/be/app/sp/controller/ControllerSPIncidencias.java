package es.gossan.be.app.sp.controller;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.github.fge.jsonpatch.mergepatch.JsonMergePatch;

import es.gossan.be.core.BasicController;
import es.gossan.be.core.exceptions.http.ServiceUnavailableException;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.app.sp.incidencias.IncidenciasSPDTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.sp.incidencias.business.IIncidenciasSPBusiness;
import es.gossan.kernel.app.sp.incidencias.mapper.IncidenciasSPMapper;
import springfox.documentation.annotations.ApiIgnore;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.SP.CONTROLLER_SP_INCIDENCIAS)
public class ControllerSPIncidencias extends BasicController<IncidenciasSPDTO, IncidenciasSPMapper, IIncidenciasSPBusiness> {

    private static Logger logger = LoggerFactory.getLogger(ControllerSPIncidencias.class);

    @Override
    @Autowired
    public void setBusiness(IIncidenciasSPBusiness incidenciasSPBusiness) {
        super.setBusiness(incidenciasSPBusiness);
    }

    @Override
    protected IncidenciasSPDTO getObjectFor(Long id) {
        throw new IllegalStateException();
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

    // === Ignores ===

    @ApiIgnore
    @Override
    public List<IncidenciasSPDTO> obtenerTodos() {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public IncidenciasSPDTO obtenerPorID(Long id) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public List<IncidenciasSPDTO> search(IncidenciasSPDTO dto) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public IncidenciasSPDTO create(IncidenciasSPDTO newParam) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public IncidenciasSPDTO update(IncidenciasSPDTO modifyParam) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public void delete(Long id) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public IncidenciasSPDTO updatePatch(Long id, JsonMergePatch jsonMerge) {
        throw new ServiceUnavailableException();
    }

    // === Propios ===

    @GetMapping(path = "/tieneIncidencias/{codCliente}")
    public Long tieneIncidencias(@PathVariable Long codCliente) {
        try {
            IncidenciasSPDTO incidencia = new IncidenciasSPDTO();
            incidencia.setCliente(new ClienteCCDTO(codCliente));
            return getBusiness().tieneIncidencias(incidencia);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @GetMapping(path = "/tieneIncidenciasPendientes/{codCliente}")
    public Long tieneIncidenciasPendientes(@PathVariable Long codCliente) {
        try {
            IncidenciasSPDTO incidencia = new IncidenciasSPDTO();
            incidencia.setCliente(new ClienteCCDTO(codCliente));
            return getBusiness().tieneIncidenciasPendientes(incidencia);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

}
