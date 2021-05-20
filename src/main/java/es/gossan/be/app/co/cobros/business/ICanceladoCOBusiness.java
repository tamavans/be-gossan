package es.gossan.be.app.co.cobros.business;

import java.util.List;

import es.gossan.be.app.co.cobros.mapper.CanceladoCOMapper;
import es.gossan.be.core.IBasicBusiness;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.common.dto.app.co.cobros.CanceladoCODTO;

/**
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface ICanceladoCOBusiness extends IBasicBusiness<CanceladoCODTO, CanceladoCOMapper> {

    /**
     * Devuelve la suma total de la deuda cancelada.
     * 
     * @param dto
     * @return
     * @throws BusinessException
     */
    Double totalDeudaCancelada(CanceladoCODTO dto) throws BusinessException;

    List<CanceladoCODTO> obtenerDeudaCancelada(CanceladoCODTO dto) throws BusinessException;

    void updateCambioFactura(CanceladoCODTO dto) throws BusinessException;

    Long obtenerNumEjecucion() throws BusinessException;
}