package es.gossan.be.app.mk.business;

import java.util.List;
import java.util.Map;

import es.gossan.be.app.mk.mapper.AgrupacionesMKMapper;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.common.dto.app.mk.comercial.AgrupacionesDescuentosMKDTO;
import es.gossan.common.dto.app.mk.comercial.AgrupacionesMKDTO;
import es.gossan.common.dto.app.mk.comercial.CuadrantesDescuentoMKDTO;
import es.gossan.common.dto.app.mk.comercial.PaqueteAgrupacionesMKDTO;

/**
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME.
 * 
 * @author jmsanchezmartagon *
 */
public interface IAgrupacionesMKBusiness extends IBasicBusiness<AgrupacionesMKDTO, AgrupacionesMKMapper> {

    /**
     * Devuelve el listado de agrupaciones/descuentos dado un paquete de servicios.
     * 
     * @param dto
     * @return
     * @throws RuleException
     * @throws BusinessException
     */
    List<AgrupacionesMKDTO> obtenerAgrupacionesPaquete(PaqueteAgrupacionesMKDTO dto) throws RuleException, BusinessException;

    /**
     * Obtener las ofertas de las diferentes agruaciones de descuento.
     * 
     * @param dto
     * @return
     * @throws RuleException
     * @throws BusinessException
     */
    List<AgrupacionesMKDTO> obtenerOfertas(AgrupacionesMKDTO dto) throws RuleException, BusinessException;

    /**
     * 
     * @param dto
     * @param eliminar
     * @throws BusinessException
     * @throws RuleException
     * @throws ApiException
     */
    void aplicarModificaciones(AgrupacionesMKDTO dto, List<AgrupacionesDescuentosMKDTO> eliminar)
            throws BusinessException, RuleException, ApiException;

    Map<Long, List<CuadrantesDescuentoMKDTO>> obtenerOfertasPorServicio(AgrupacionesMKDTO dto) throws RuleException, BusinessException;
}