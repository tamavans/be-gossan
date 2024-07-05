package es.gossan.be.clients.avatel.mapper;

import java.sql.SQLException;
import java.util.List;

import es.gossan.be.clients.avatel.dto.AvatelDatosClientesAbonadosPorComercialDTO;
import es.gossan.be.clients.avatel.dto.clientes.ClienteCCLiteDTO;
import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;

public interface AvatelDatosClientesAbonadosPorComercialMapper extends BaseMapperInterface<AvatelDatosClientesAbonadosPorComercialDTO> {

    List<ClienteCCLiteDTO> findPorComercial(AvatelDatosClientesAbonadosPorComercialDTO criteria) throws GossanMapperException, SQLException;

}