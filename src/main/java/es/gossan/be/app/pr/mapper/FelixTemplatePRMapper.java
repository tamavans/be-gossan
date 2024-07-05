package es.gossan.be.app.pr.mapper;

import java.sql.SQLException;

import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.common.dto.app.pr.FelixTemplatePRDTO;

/**
 * * Contiene las operaciones básicas de la capa de persistencia para el dominio FelixTemplatePRMapper. *
 * 
 * * @author jmsanchezmartagon *
 */
public interface FelixTemplatePRMapper extends BaseMapperInterface<FelixTemplatePRDTO> {
    void deleteAll(FelixTemplatePRDTO dto) throws GossanMapperException, SQLException;
}