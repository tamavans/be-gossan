package es.gossan.be.clients.avatel;

import java.util.List;

import es.gossan.be.clients.avatel.dto.AvatelDatosClientesAbonadosPorComercialDTO;
import es.gossan.be.clients.avatel.dto.clientes.ClienteCCLiteDTO;
import es.gossan.be.clients.avatel.mapper.AvatelDatosClientesAbonadosPorComercialMapper;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessException;

public interface IAvatelDatosClientesAbonadosPorComercialBusiness
        extends IBasicBusiness<AvatelDatosClientesAbonadosPorComercialDTO, AvatelDatosClientesAbonadosPorComercialMapper> {

    List<ClienteCCLiteDTO> findPorComercial(AvatelDatosClientesAbonadosPorComercialDTO dto) throws BusinessException;

}