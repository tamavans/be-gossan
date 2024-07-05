package es.gossan.be.app.ra.tarificacion.mapper;

import java.sql.SQLException;
import java.util.Date;

import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.common.dto.app.ra.tarificacion.VigenciaImportesRADTO;

/**
 * * Contiene las operaciones básicas de la capa de persistencia para el dominio VigenciaImportesRA. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface VigenciaImportesRAMapper extends BaseMapperInterface<VigenciaImportesRADTO> {

    Date findExportar(VigenciaImportesRADTO dto) throws GossanMapperException, SQLException;
}