package es.gossan.be.clients.avatel.mapper;

import java.sql.SQLException;
import java.util.List;

import es.gossan.be.clients.avatel.dto.AvatelDatosClientesAbonadosPorComercialDTO;
import es.gossan.be.core.BaseMapperInterface;
import es.gossan.be.core.exceptions.GossanMapperException;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.app.cc.clientes.ClienteCCLiteDTO;

public interface AvatelDatosClientesAbonadosPorComercialMapper extends BaseMapperInterface<AvatelDatosClientesAbonadosPorComercialDTO> {

    List<ClienteCCDTO> findPorComercial(AvatelDatosClientesAbonadosPorComercialDTO criteria) throws GossanMapperException, SQLException;

    List<ClienteCCLiteDTO> findPorComercialLite(AvatelDatosClientesAbonadosPorComercialDTO criteria) throws GossanMapperException, SQLException;

}