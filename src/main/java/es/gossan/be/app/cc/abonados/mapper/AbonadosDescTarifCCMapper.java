package es.gossan.be.app.cc.abonados.mapper;

import java.sql.SQLException;
import java.util.List;

import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.common.dto.app.cc.abonados.AbonadosDescTarifCCDTO;

/**
 * * Contiene las operaciones básicas de la capa de persistencia para el dominio AbonadosDescTarifCC. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface AbonadosDescTarifCCMapper extends BaseMapperInterface<AbonadosDescTarifCCDTO> {

    List<Long> descuentosPorFechas(AbonadosDescTarifCCDTO dto) throws SQLException, GossanMapperException;

    List<AbonadosDescTarifCCDTO> obtenerDescuentosAbonado(AbonadosDescTarifCCDTO dto) throws SQLException, GossanMapperException;
}