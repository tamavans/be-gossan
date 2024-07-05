package es.gossan.be.app.cl.mapper;

import java.sql.SQLException;
import java.util.List;

import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.common.dto.app.cc.callcenter.AsistenteCLDTO;

/** * Contiene las operaciones básicas de la capa de persistencia para el dominio AsistenteCL. * * @author jmsanchezmartagon * */
public interface AsistenteCLMapper extends BaseMapperInterface<AsistenteCLDTO> {
    /**
     * 
     * @param dto
     * @return
     * @throws SQLException
     * @throws GossanMapperException
     */
    List<AsistenteCLDTO> nombreUnico(AsistenteCLDTO dto) throws SQLException, GossanMapperException;

    void actualizarPantallaInicio(AsistenteCLDTO dto) throws SQLException, GossanMapperException;
}