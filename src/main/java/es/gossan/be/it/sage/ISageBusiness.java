package es.gossan.be.it.sage;

import java.util.List;
import java.util.Set;

import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.sage.dto.ConsultaNIFDTO;
import es.gossan.sage.dto.ImpagoDTO;
import es.gossan.sage.dto.SClienteDTO;
import es.gossan.sage.dto.SFacturaDTO;

public interface ISageBusiness {

    void crearCliente(SClienteDTO sclientedto) throws BusinessException;

    void actualizarCliente(SClienteDTO sclientedto) throws BusinessException;

    void eliminarCliente(SClienteDTO sclientedto) throws BusinessException;

    SClienteDTO obtenerCliente(SClienteDTO sclientedto) throws BusinessException;

    void deshabilitarCliente(SClienteDTO sclientedto) throws BusinessException;

    void habilitarCliente(SClienteDTO sclientedto) throws BusinessException;

    List<SFacturaDTO> obtenerFacturas(SClienteDTO sclientedto) throws BusinessException;

    ConsultaNIFDTO consultarClienteNIF(ConsultaNIFDTO dto) throws BusinessException;

    List<ImpagoDTO> obtenerImpagos() throws BusinessException;

    Set<String> obtenerImpagosNew() throws BusinessException;

    void actualizarImpagos(ImpagoDTO dto) throws BusinessException;

    int getStatusFactures(String factura) throws BusinessException;

    int pagarFactura(String factura) throws BusinessException;

}
