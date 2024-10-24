package es.gossan.be.app.mk.controllers;

import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.core.BasicController;
import es.gossan.common.dto.app.mk.comercial.AgrupacionesMKDTO;
import es.gossan.common.dto.app.mk.comercial.CuadrantesDescuentoMKDTO;
import es.gossan.common.dto.app.mk.comercial.PaqueteAgrupacionesMKDTO;
import es.gossan.common.dto.app.mk.comercial.PaquetesMKDTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.mk.business.IAgrupacionesMKBusiness;
import es.gossan.kernel.app.mk.mapper.AgrupacionesMKMapper;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.MK.CONTROLLER_MK_AGRUPACIONES)
public class ControllerMKAgrupaciones extends BasicController<AgrupacionesMKDTO, AgrupacionesMKMapper, IAgrupacionesMKBusiness> {

    private static Logger logger = LoggerFactory.getLogger(ControllerMKAgrupaciones.class);

    @Override
    @Autowired
    public void setBusiness(IAgrupacionesMKBusiness agrupacionesMKBusiness) {
        super.setBusiness(agrupacionesMKBusiness);
    }

    @Override
    protected AgrupacionesMKDTO getObjectFor(Long id) {
        return new AgrupacionesMKDTO(id);
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

    @GetMapping(path = "/obtenerAgrupacionesPaquete/{codPaquete}")
    public List<AgrupacionesMKDTO> obtenerAgrupacionesPaquete(@PathVariable Long codPaquete) {
        try {
            PaqueteAgrupacionesMKDTO filtro = new PaqueteAgrupacionesMKDTO();
            filtro.setPaquete(new PaquetesMKDTO(codPaquete));
            return getBusiness().obtenerAgrupacionesPaquete(filtro);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @PostMapping(path = "/obtenerOfertas")
    public List<AgrupacionesMKDTO> obtenerOfertas(@RequestBody AgrupacionesMKDTO dto) {
        try {
            return getBusiness().obtenerOfertas(dto);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @PutMapping(path = "/aplicarModificaciones")
    public void aplicarModificaciones(@RequestBody AgrupacionesMKDTO dto) {
        try {
            getBusiness().aplicarModificaciones(dto, dto.getEliminar());
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @PostMapping(path = "/obtenerOfertasPorServicio")
    public Map<Long, List<CuadrantesDescuentoMKDTO>> obtenerOfertasPorServicio(@RequestBody AgrupacionesMKDTO dto) {
        try {
            return getBusiness().obtenerOfertasPorServicio(dto);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }
}
