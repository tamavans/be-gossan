package es.gossan.be.app.mk.controllers;

import java.util.List;
import java.util.Map;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.app.mk.business.IAgrupacionesMKBusiness;
import es.gossan.be.app.mk.mapper.AgrupacionesMKMapper;
import es.gossan.be.core.BasicController;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.mk.comercial.AgrupacionesMKDTO;
import es.gossan.common.dto.app.mk.comercial.CuadrantesDescuentoMKDTO;
import es.gossan.common.dto.app.mk.comercial.PaqueteAgrupacionesMKDTO;
import es.gossan.common.dto.app.mk.comercial.PaquetesMKDTO;
import es.gossan.common.utils.BEURI;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.MK.CONTROLLER_MK_AGRUPACIONES)
public class ControllerMKAgrupaciones extends BasicController<AgrupacionesMKDTO, AgrupacionesMKMapper, IAgrupacionesMKBusiness> {

    private static Logger logger = Logger.getLogger(ControllerMKAgrupaciones.class);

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
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    /**
     * Obtener las ofertas de las diferentes agruaciones de descuento.
     * 
     * @param dto
     * @return
     * @throws RuleException
     * @throws BusinessException
     */
    @PostMapping(path = "/obtenerOfertas")
    public List<AgrupacionesMKDTO> obtenerOfertas(@RequestBody AgrupacionesMKDTO dto) {
        try {
            return getBusiness().obtenerOfertas(dto);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    /**
     * 
     * throw new BadRequestException();
     * 
     * @param dto
     * @param eliminar
     * @throws BusinessException
     * @throws RuleException
     */
    @PutMapping(path = "/aplicarModificaciones")
    public void aplicarModificaciones(@RequestBody AgrupacionesMKDTO dto) {
        try {
            getBusiness().aplicarModificaciones(dto, dto.getEliminar());
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @PostMapping(path = "/obtenerOfertasPorServicio")
    public Map<Long, List<CuadrantesDescuentoMKDTO>> obtenerOfertasPorServicio(@RequestBody AgrupacionesMKDTO dto) {
        try {
            return getBusiness().obtenerOfertasPorServicio(dto);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }
}
