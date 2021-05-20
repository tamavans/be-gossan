package es.gossan.be.clients.avatel;

import java.util.List;

import es.gossan.be.clients.avatel.dto.AvatelDatosClientesAbonadosPorComercialDTO;
import es.gossan.be.clients.avatel.mapper.AvatelDatosClientesAbonadosPorComercialMapper;
import es.gossan.be.core.IBasicBusiness;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;

public interface IAvatelDatosClientesAbonadosPorComercialBusiness
        extends IBasicBusiness<AvatelDatosClientesAbonadosPorComercialDTO, AvatelDatosClientesAbonadosPorComercialMapper> {

    List<ClienteCCDTO> findPorComercial(AvatelDatosClientesAbonadosPorComercialDTO dto) throws BusinessException;

}