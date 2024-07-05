package es.gossan.be.app.bi.facturacion.mapper;

import java.sql.SQLException;
import java.util.List;

import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.common.dto.app.bi.facturacion.ViewFacturaBIDTO;

/**
 * * Contiene las operaciones básicas de la capa de persistencia para el dominio ViewFacturaBI. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface ViewFacturaBIMapper extends BaseMapperInterface<ViewFacturaBIDTO> {

    List<ViewFacturaBIDTO> findFacturasByCliente(ViewFacturaBIDTO dto) throws SQLException, GossanMapperException;
}