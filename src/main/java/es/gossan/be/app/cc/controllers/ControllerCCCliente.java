package es.gossan.be.app.cc.controllers;

import java.sql.SQLException;
import java.util.List;

import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.app.cc.clientes.business.IClienteCCBusiness;
import es.gossan.be.app.cc.clientes.mapper.ClienteCCMapper;
import es.gossan.be.core.BasicController;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.security.DomainDTO;
import es.gossan.common.utils.BEURI;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.CC.CONTROLLER_CC_CLIENTE)
public class ControllerCCCliente extends BasicController<ClienteCCDTO, ClienteCCMapper, IClienteCCBusiness> {

    private static Logger logger = LoggerFactory.getLogger(ControllerCCCliente.class);

    @Override
    @Autowired
    public void setBusiness(IClienteCCBusiness clienteCCBusiness) {
        super.setBusiness(clienteCCBusiness);
    }

    @Override
    protected ClienteCCDTO getObjectFor(Long id) {
        return new ClienteCCDTO(id);
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

    @GetMapping(path = "/{id}/{codSec}")
    public ClienteCCDTO obtenerPorID(@PathVariable Long id, @PathVariable Long codSec) {
        try {
            ClienteCCDTO c = new ClienteCCDTO(id);
            c.setCodSec(codSec);
            return getBusiness().findById(c);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    /**
     * Historico del cliente, si el id o el dto es null devuelve excepcion businessEx.
     * 
     * @param dto
     * @return
     * @throws BusinessException
     */
    @GetMapping(path = "/obtenerHistoricoCliente/{codCliente}")
    public List<ClienteCCDTO> obtenerHistoricoCliente(@PathVariable Long codCliente) {
        try {
            return getBusiness().obtenerHistoricoCliente(new ClienteCCDTO(codCliente));
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    /**
     * Devuelve el listado jerarquico completo del nodo seleccionado
     * 
     * @param dto
     * @return
     * @throws SQLException
     * @throws GossanMapperException
     */
    @GetMapping(path = "/obtenerJerarquiaTotal/{codCliente}")
    public List<ClienteCCDTO> obtenerJerarquiaTotal(@PathVariable Long codCliente) {
        try {
            return getBusiness().obtenerJerarquiaTotal(new ClienteCCDTO(codCliente));
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    /**
     * Devuelve los nodos inferiores al nodo seleccionado.
     * 
     * @param dto
     * @return
     * @throws SQLException
     * @throws GossanMapperException
     */
    @GetMapping(path = "/obtenerHijos/{codCliente}")
    public List<ClienteCCDTO> obtenerHijos(@PathVariable Long codCliente) {
        try {
            return getBusiness().obtenerHijos(new ClienteCCDTO(codCliente));
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    /**
     * Aplica la baja logica sobre un cliente.
     * 
     * @param dto
     * @throws BusinessException
     */
    @PutMapping(path = "/bajaLogicaCliente/{codCliente}")
    public void bajaLogicaCliente(@PathVariable Long codCliente) {
        try {
            getBusiness().bajaLogicaCliente(new ClienteCCDTO(codCliente));
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    /**
     * Rehabilita al cliente.
     * 
     * @param dto
     * @throws BusinessException
     */
    @PutMapping(path = "/rehabilitarClienteEnBaja/{codCliente}")
    public void rehabilitarClienteEnBaja(@PathVariable Long codCliente) {
        try {
            ClienteCCDTO cliente = getBusiness().clienteBasicoPorID(new ClienteCCDTO(codCliente));
            getBusiness().rehabilitarClienteEnBaja(cliente);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @GetMapping(path = "/validarCodigo/{codCliente}")
    public Boolean validarCodigo(@PathVariable Long codCliente) {
        Boolean response = Boolean.FALSE;
        try {
            response = getBusiness().validarCodigo(new ClienteCCDTO(codCliente));
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
        return response;
    }

    @GetMapping(path = "/siguienteCliente/{codCliente}")
    public Long siguienteCliente(@PathVariable Long codCliente) throws BusinessException {
        try {
            return getBusiness().siguienteCliente(new ClienteCCDTO(codCliente));
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @GetMapping(path = "/anteriorCliente/{codCliente}")
    public Long anteriorCliente(@PathVariable Long codCliente) throws BusinessException {
        try {
            return getBusiness().anteriorCliente(new ClienteCCDTO(codCliente));
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    /**
     * Valida el cliente.
     * 
     * @param dto
     * @throws BusinessException
     */
    @PostMapping(path = "/buscarNombreUnico")
    public List<Long> buscarNombreUnico(@RequestBody ClienteCCDTO dto) throws BusinessException {
        List<Long> response = null;
        try {
            response = getBusiness().buscarNombreUnico(dto);
        } catch (Exception be) {
            logger.error(be.getMessage(), be);
            throw new InternalErrorException();
        }
        return response;
    }

    @PostMapping(path = "/buscarTelefono1Unico")
    public List<Long> buscarTelefono1Unico(@RequestBody ClienteCCDTO dto) throws BusinessException {
        List<Long> response = null;
        try {
            response = getBusiness().buscarTelefono1Unico(dto);
        } catch (Exception be) {
            logger.error(be.getMessage(), be);
            throw new InternalErrorException();
        }
        return response;
    }

    @PostMapping(path = "/buscarTelefono2Unico")
    public List<Long> buscarTelefono2Unico(@RequestBody ClienteCCDTO dto) throws BusinessException {
        List<Long> response = null;
        try {
            response = getBusiness().buscarTelefono2Unico(dto);
        } catch (Exception be) {
            logger.error(be.getMessage(), be);
            throw new InternalErrorException();
        }
        return response;
    }

    @PostMapping(path = "/buscarDNIUnico")
    public List<Long> buscarDNIUnico(@RequestBody ClienteCCDTO dto) throws BusinessException {
        List<Long> response = null;
        try {
            response = getBusiness().buscarDNIUnico(dto);
        } catch (Exception be) {
            logger.error(be.getMessage(), be);
            throw new InternalErrorException();
        }
        return response;
    }

    @PostMapping(path = "/buscarCCCUnico")
    public List<Long> buscarCCCUnico(@RequestBody ClienteCCDTO dto) throws BusinessException {
        List<Long> response = null;
        try {
            response = getBusiness().buscarCCCUnico(dto);
        } catch (Exception be) {
            logger.error(be.getMessage(), be);
            throw new InternalErrorException();
        }
        return response;
    }

    @PostMapping(path = "/buscarMAILUnico")
    public List<Long> buscarMAILUnico(@RequestBody ClienteCCDTO dto) throws BusinessException {
        List<Long> response = null;
        try {
            response = getBusiness().buscarMAILUnico(dto);
        } catch (Exception be) {
            logger.error(be.getMessage(), be);
            throw new InternalErrorException();
        }
        return response;
    }

    @PutMapping(path = "/eliminarReferenciasSEPA/{codCliente}")
    public void eliminarReferenciasSEPA(@PathVariable Long codCliente) {
        try {
            getBusiness().eliminarReferenciasSEPA(new ClienteCCDTO(codCliente));
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @GetMapping(path = "/obtenerClientesHijos/{codCliente}")
    public List<ClienteCCDTO> obtenerClientesHijos(@PathVariable Long codCliente) {
        List<ClienteCCDTO> response = null;
        try {
            ClienteCCDTO cliente = new ClienteCCDTO();
            cliente.setCodClienteP(codCliente);
            response = getBusiness().obtenerClientesHijos(cliente);
        } catch (Exception be) {
            logger.error(be.getMessage(), be);
            throw new InternalErrorException();
        }
        return response;
    }

    @GetMapping(path = "/comprobarDominio/{codCliente}")
    public Boolean comprobarDominio(@PathVariable Long codCliente) {
        try {
            getBusiness().comprobarDominio(new ClienteCCDTO(codCliente));
            return Boolean.TRUE;
        } catch (RuleException re) {
            // sin permiso
            return Boolean.FALSE;
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @GetMapping(path = "/perteneceAUnaJerarquia/{codCliente}")
    public Boolean perteneceAUnaJerarquia(@PathVariable Long codCliente) {
        try {
            return getBusiness().perteneceAUnaJerarquia(new ClienteCCDTO(codCliente));
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @PutMapping(path = "/deshacerJerarquia/{codCliente}")
    public void deshacerJerarquia(@PathVariable Long codCliente) {
        try {
            getBusiness().deshacerJerarquia(new ClienteCCDTO(codCliente));
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @PostMapping(path = "/existeClientePotencial")
    public List<ClienteCCDTO> existeClientePotencial(@RequestBody ClienteCCDTO cliente) {
        try {
            return getBusiness().existeClientePotencial(cliente);
        } catch (Exception be) {
            logger.error(be.getMessage(), be);
            throw new InternalErrorException();
        }
    }

    @PostMapping(path = "/existeDireccionClientePotencial")
    public List<ClienteCCDTO> existeDireccionClientePotencial(@RequestBody ClienteCCDTO cliente) {
        try {
            return getBusiness().existeDireccionClientePotencial(cliente);
        } catch (Exception be) {
            logger.error(be.getMessage(), be);
            throw new InternalErrorException();
        }
    }

    @PostMapping(path = "/altaClientePotencial")
    public void altaClientePotencial(@RequestBody ClienteCCDTO cliente) {
        try {
            getBusiness().altaClientePotencial(cliente);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @GetMapping(path = "/clienteBasicoPorID/{codCliente}")
    public ClienteCCDTO clienteBasicoPorID(@PathVariable Long codCliente) {
        try {
            return getBusiness().clienteBasicoPorID(new ClienteCCDTO(codCliente));
        } catch (Exception be) {
            logger.error(be.getMessage(), be);
            throw new InternalErrorException();
        }
    }

    @GetMapping(path = "/clienteConPaqueteSeleccionado/{codCliente}")
    public Boolean clienteConPaqueteSeleccionado(@PathVariable Long codCliente) {
        try {
            return getBusiness().clienteConPaqueteSeleccionado(new ClienteCCDTO(codCliente));
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @GetMapping(path = "/esClientePotencial/{codCliente}")
    public Boolean esClientePotencial(@PathVariable Long codCliente) {
        try {
            return getBusiness().esClientePotencial(new ClienteCCDTO(codCliente));
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @GetMapping(path = "/obtenerLocale/{codCliente}")
    public String obtenerLocale(@PathVariable Long codCliente) {
        return getBusiness().obtenerLocale(new ClienteCCDTO(codCliente));
    }

    /**
     * Se necesita conocer la información del cliente para poder tomar deciones, por ejemplo borrar el usuario web en la intranet.
     * 
     * @param dto
     * @throws BusinessException
     * @throws ApiException
     * @throws Exception
     */
    @Override
    @DeleteMapping(path = "/{id}")
    public void delete(@PathVariable Long id) {
        try {
            getBusiness().delete(getBusiness().findById(getObjectFor(id)));
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception e) {
            getLogger().error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }

    @PostMapping(path = "/search-basic")
    public List<ClienteCCDTO> searchBasic(@RequestBody ClienteCCDTO dto) throws BusinessException {
        try {
            return getBusiness().findBasic(dto);
        } catch (Exception be) {
            logger.error(be.getMessage(), be);
            throw new InternalErrorException();
        }
    }

    @GetMapping(path = "/minCliente")
    public Long minCliente() throws BusinessException {
        try {
            return getBusiness().minCliente();
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @GetMapping(path = "/maxCliente")
    public Long maxCliente() throws BusinessException {
        try {
            return getBusiness().maxCliente();
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @GetMapping(path = "/obtenerDominio/{codCliente}")
    public DomainDTO obtenerDominio(@PathVariable long codCliente) throws BusinessException {
        try {

            return getBusiness().obtenerDominio(new ClienteCCDTO(codCliente)).orElse(null);
        } catch (Exception e) {
            getLogger().error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }
}