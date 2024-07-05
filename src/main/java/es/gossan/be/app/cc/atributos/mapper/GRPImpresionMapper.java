package es.gossan.be.app.cc.atributos.mapper;

import java.sql.SQLException;

import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.common.dto.app.cc.clientes.GRPImpresionDTO;

/**
 * Contiene las operaciones básicas de la capa de persistencia para el dominio GRPImpresion.
 * 
 * @author jmsanchezmartagon
 * 
 */
public interface GRPImpresionMapper extends BaseMapperInterface<GRPImpresionDTO> {

    /**
     * Busca si existe el grupo de impresión en el sistema.
     * 
     * @param criteria
     *            criterios, informar el nombre.
     * @return 1 si exsite, 0 no existe.
     * @throws GossanMapperException
     * @throws SQLException
     */
    Integer exists(GRPImpresionDTO criteria) throws GossanMapperException, SQLException;

}
