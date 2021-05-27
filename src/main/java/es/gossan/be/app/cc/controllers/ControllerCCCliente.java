package es.gossan.be.app.cc.controllers;

import java.sql.SQLException;
import java.util.List;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.app.cc.clientes.business.IClienteCCBusiness;
import es.gossan.be.app.cc.clientes.mapper.ClienteCCMapper;
import es.gossan.be.core.BasicController;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.GossanMapperException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.security.DomainDTO;
import es.gossan.common.utils.BEURI;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.CC.CONTROLLER_CC_CLIENTE)
public class ControllerCCCliente extends BasicController<ClienteCCDTO, ClienteCCMapper, IClienteCCBusiness> {

    private static Logger logger = Logger.getLogger(ControllerCCCliente.class);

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

    @RequestMapping(path = "/{id}/{codSec}", method = RequestMethod.GET)
    public ClienteCCDTO obtenerPorID(@PathVariable Long id, @PathVariable Long codSec) {
        try {
            ClienteCCDTO c = new ClienteCCDTO(id);
            c.setCodSec(codSec);
            return getBusiness().findById(c);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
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
    @RequestMapping(path = "/obtenerHistoricoCliente/{codCliente}", method = RequestMethod.GET)
    public List<ClienteCCDTO> obtenerHistoricoCliente(@PathVariable Long codCliente) {
        try {
            return getBusiness().obtenerHistoricoCliente(new ClienteCCDTO(codCliente));
        } catch (BusinessException ex) {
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
    @RequestMapping(path = "/obtenerJerarquiaTotal/{codCliente}", method = RequestMethod.GET)
    public List<ClienteCCDTO> obtenerJerarquiaTotal(@PathVariable Long codCliente) {
        try {
            return getBusiness().obtenerJerarquiaTotal(new ClienteCCDTO(codCliente));
        } catch (BusinessException ex) {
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
    @RequestMapping(path = "/obtenerHijos/{codCliente}", method = RequestMethod.GET)
    public List<ClienteCCDTO> obtenerHijos(@PathVariable Long codCliente) {
        try {
            return getBusiness().obtenerHijos(new ClienteCCDTO(codCliente));
        } catch (BusinessException ex) {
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
    @RequestMapping(path = "/bajaLogicaCliente/{codCliente}", method = RequestMethod.PUT)
    public void bajaLogicaCliente(@PathVariable Long codCliente) {
        try {
            getBusiness().bajaLogicaCliente(new ClienteCCDTO(codCliente));
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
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
    @RequestMapping(path = "/rehabilitarClienteEnBaja/{codCliente}", method = RequestMethod.PUT)
    public void rehabilitarClienteEnBaja(@PathVariable Long codCliente) {
        try {
            ClienteCCDTO cliente = getBusiness().clienteBasicoPorID(new ClienteCCDTO(codCliente));
            getBusiness().rehabilitarClienteEnBaja(cliente);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @RequestMapping(path = "/validarCodigo/{codCliente}", method = RequestMethod.GET)
    public Boolean validarCodigo(@PathVariable Long codCliente) {
        Boolean response = Boolean.FALSE;
        try {
            response = getBusiness().validarCodigo(new ClienteCCDTO(codCliente));
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
        return response;
    }

    @RequestMapping(path = "/siguienteCliente/{codCliente}", method = RequestMethod.GET)
    public Long siguienteCliente(@PathVariable Long codCliente) throws BusinessException {
        try {
            return getBusiness().siguienteCliente(new ClienteCCDTO(codCliente));
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @RequestMapping(path = "/anteriorCliente/{codCliente}", method = RequestMethod.GET)
    public Long anteriorCliente(@PathVariable Long codCliente) throws BusinessException {
        try {
            return getBusiness().anteriorCliente(new ClienteCCDTO(codCliente));
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    // metdoso para validar el clientes
    @RequestMapping(path = "/buscarNombreUnico", method = RequestMethod.POST)
    public List<Long> buscarNombreUnico(@RequestBody ClienteCCDTO dto) throws BusinessException {
        List<Long> response = null;
        try {
            response = getBusiness().buscarNombreUnico(dto);
        } catch (BusinessException be) {
            logger.error(be.getMessage(), be);
            throw new InternalErrorException();
        }
        return response;
    }

    @RequestMapping(path = "/buscarTelefono1Unico", method = RequestMethod.POST)
    public List<Long> buscarTelefono1Unico(@RequestBody ClienteCCDTO dto) throws BusinessException {
        List<Long> response = null;
        try {
            response = getBusiness().buscarTelefono1Unico(dto);
        } catch (BusinessException be) {
            logger.error(be.getMessage(), be);
            throw new InternalErrorException();
        }
        return response;
    }

    @RequestMapping(path = "/buscarTelefono2Unico", method = RequestMethod.POST)
    public List<Long> buscarTelefono2Unico(@RequestBody ClienteCCDTO dto) throws BusinessException {
        List<Long> response = null;
        try {
            response = getBusiness().buscarTelefono2Unico(dto);
        } catch (BusinessException be) {
            logger.error(be.getMessage(), be);
            throw new InternalErrorException();
        }
        return response;
    }

    @RequestMapping(path = "/buscarDNIUnico", method = RequestMethod.POST)
    public List<Long> buscarDNIUnico(@RequestBody ClienteCCDTO dto) throws BusinessException {
        List<Long> response = null;
        try {
            response = getBusiness().buscarDNIUnico(dto);
        } catch (BusinessException be) {
            logger.error(be.getMessage(), be);
            throw new InternalErrorException();
        }
        return response;
    }

    @RequestMapping(path = "/buscarCCCUnico", method = RequestMethod.POST)
    public List<Long> buscarCCCUnico(@RequestBody ClienteCCDTO dto) throws BusinessException {
        List<Long> response = null;
        try {
            response = getBusiness().buscarCCCUnico(dto);
        } catch (BusinessException be) {
            logger.error(be.getMessage(), be);
            throw new InternalErrorException();
        }
        return response;
    }

    @RequestMapping(path = "/buscarMAILUnico", method = RequestMethod.POST)
    public List<Long> buscarMAILUnico(@RequestBody ClienteCCDTO dto) throws BusinessException {
        List<Long> response = null;
        try {
            response = getBusiness().buscarMAILUnico(dto);
        } catch (BusinessException be) {
            logger.error(be.getMessage(), be);
            throw new InternalErrorException();
        }
        return response;
    }

    @RequestMapping(path = "/eliminarReferenciasSEPA/{codCliente}", method = RequestMethod.PUT)
    public void eliminarReferenciasSEPA(@PathVariable Long codCliente) {
        try {
            getBusiness().eliminarReferenciasSEPA(new ClienteCCDTO(codCliente));
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @RequestMapping(path = "/obtenerClientesHijos/{codCliente}", method = RequestMethod.GET)
    public List<ClienteCCDTO> obtenerClientesHijos(@PathVariable Long codCliente) {
        List<ClienteCCDTO> response = null;
        try {
            ClienteCCDTO cliente = new ClienteCCDTO();
            cliente.setCodClienteP(codCliente);
            response = getBusiness().obtenerClientesHijos(cliente);
        } catch (BusinessException be) {
            logger.error(be.getMessage(), be);
            throw new InternalErrorException();
        }
        return response;
    }

    @RequestMapping(path = "/comprobarDominio/{codCliente}", method = RequestMethod.GET)
    public Boolean comprobarDominio(@PathVariable Long codCliente) {
        try {
            getBusiness().comprobarDominio(new ClienteCCDTO(codCliente));
            return Boolean.TRUE;
        } catch (RuleException re) {
            // sin permiso
            return Boolean.FALSE;
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @RequestMapping(path = "/perteneceAUnaJerarquia/{codCliente}", method = RequestMethod.GET)
    public Boolean perteneceAUnaJerarquia(@PathVariable Long codCliente) {
        try {
            return getBusiness().perteneceAUnaJerarquia(new ClienteCCDTO(codCliente));
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @RequestMapping(path = "/deshacerJerarquia/{codCliente}", method = RequestMethod.PUT)
    public void deshacerJerarquia(@PathVariable Long codCliente) {
        try {
            getBusiness().deshacerJerarquia(new ClienteCCDTO(codCliente));
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @RequestMapping(path = "/existeClientePotencial", method = RequestMethod.POST)
    public List<ClienteCCDTO> existeClientePotencial(@RequestBody ClienteCCDTO cliente) {
        try {
            return getBusiness().existeClientePotencial(cliente);
        } catch (BusinessException be) {
            logger.error(be.getMessage(), be);
            throw new InternalErrorException();
        }
    }

    @RequestMapping(path = "/existeDireccionClientePotencial", method = RequestMethod.POST)
    public List<ClienteCCDTO> existeDireccionClientePotencial(@RequestBody ClienteCCDTO cliente) {
        try {
            return getBusiness().existeDireccionClientePotencial(cliente);
        } catch (BusinessException be) {
            logger.error(be.getMessage(), be);
            throw new InternalErrorException();
        }
    }

    @RequestMapping(path = "/altaClientePotencial", method = RequestMethod.POST)
    public void altaClientePotencial(@RequestBody ClienteCCDTO cliente) {
        try {
            getBusiness().altaClientePotencial(cliente);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @RequestMapping(path = "/clienteBasicoPorID/{codCliente}", method = RequestMethod.GET)
    public ClienteCCDTO clienteBasicoPorID(@PathVariable Long codCliente) {
        try {
            return getBusiness().clienteBasicoPorID(new ClienteCCDTO(codCliente));
        } catch (BusinessException be) {
            logger.error(be.getMessage(), be);
            throw new InternalErrorException();
        }
    }

    @RequestMapping(path = "/clienteConPaqueteSeleccionado/{codCliente}", method = RequestMethod.GET)
    public Boolean clienteConPaqueteSeleccionado(@PathVariable Long codCliente) {
        try {
            return getBusiness().clienteConPaqueteSeleccionado(new ClienteCCDTO(codCliente));
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @RequestMapping(path = "/esClientePotencial/{codCliente}", method = RequestMethod.GET)
    public Boolean esClientePotencial(@PathVariable Long codCliente) {
        try {
            return getBusiness().esClientePotencial(new ClienteCCDTO(codCliente));
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @RequestMapping(path = "/obtenerLocale/{codCliente}", method = RequestMethod.GET)
    public String obtenerLocale(@PathVariable Long codCliente) {
        return getBusiness().obtenerLocale(new ClienteCCDTO(codCliente));
    }

    // @RequestMapping(path = "/obtenerAbonadosPaquetesBuscador/{codCliente}", method = RequestMethod.GET)
    // public List<AbonadosCCDTO> obtenerAbonadosPaquetesBuscador(@PathVariable Long codCliente) {
    // try {
    // return getBusiness().obtenerAbonadosPaquetesBuscador(new ClienteCCDTO(codCliente));
    // } catch (BusinessException be) {
    // logger.error(be.getMessage(), be);
    // throw new InternalErrorException();
    // }
    // }

    // Se necesita conocer la información del cliente para poder tomar deciones, por ejemplo borrar el usuario web en la intranet
    @RequestMapping(path = "/{id}", method = RequestMethod.DELETE)
    public void delete(@PathVariable Long id) {
        try {
            getBusiness().delete(getBusiness().findById(getObjectFor(id)));
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException e) {
            getLogger().error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }

    @RequestMapping(path = "/hacer-visible/{codCliente}", method = RequestMethod.PUT)
    public void visible(@PathVariable Long codCliente) {
        try {
            ClienteCCDTO cliente = new ClienteCCDTO(codCliente);
            cliente.setVisible(true);
            getBusiness().updateVisible(cliente);
        } catch (BusinessException e) {
            getLogger().error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }

    @RequestMapping(path = "/ocultar/{codCliente}", method = RequestMethod.PUT)
    public void ocultar(@PathVariable Long codCliente) {
        try {
            ClienteCCDTO cliente = new ClienteCCDTO(codCliente);
            cliente.setVisible(false);
            getBusiness().updateVisible(cliente);
        } catch (BusinessException e) {
            getLogger().error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }

    @RequestMapping(path = "/search-basic", method = RequestMethod.POST)
    public List<ClienteCCDTO> searchBasic(@RequestBody ClienteCCDTO dto) throws BusinessException {
        try {
            return getBusiness().findBasic(dto);
        } catch (BusinessException be) {
            logger.error(be.getMessage(), be);
            throw new InternalErrorException();
        }
    }

    @GetMapping(path = "/minCliente")
    public Long minCliente() throws BusinessException {
        try {
            return getBusiness().minCliente();
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @GetMapping(path = "/maxCliente")
    public Long maxCliente() throws BusinessException {
        try {
            return getBusiness().maxCliente();
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }
    @GetMapping(path = "/obtenerDominio/{codCliente}")
    public DomainDTO obtenerDominio(@PathVariable long codCliente) throws BusinessException {
        try {
        	
            return getBusiness().obtenerDominio(new ClienteCCDTO(codCliente)).orElse(null);
        } catch (BusinessException e) {
            getLogger().error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }
}