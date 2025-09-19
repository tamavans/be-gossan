package es.gossan.be.app.cc.controllers;

import java.util.List;
import java.util.Locale;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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

import es.gossan.be.core.BasicController;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.security.DomainDTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.cc.clientes.business.IClienteCCBusiness;
import es.gossan.kernel.app.cc.clientes.mapper.ClienteCCMapper;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.mail.business.IRecoverPassMailBusiness;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.CC.CONTROLLER_CC_CLIENTE)
public class ControllerCCCliente extends BasicController<ClienteCCDTO, ClienteCCMapper, IClienteCCBusiness> {

    private static Logger logger = LoggerFactory.getLogger(ControllerCCCliente.class);

    private final IRecoverPassMailBusiness recoverPassMailBusiness;

    @Autowired
    public ControllerCCCliente(//
            IClienteCCBusiness clienteCCBusiness, //
            IRecoverPassMailBusiness recoverPassMailBusiness //
    ) {
        super();

        super.setBusiness(clienteCCBusiness);

        this.recoverPassMailBusiness = recoverPassMailBusiness;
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
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    /**
     * Historico del cliente, si el id o el dto es null devuelve excepcion businessEx.
     */
    @GetMapping(path = "/obtenerHistoricoCliente/{codCliente}")
    public List<ClienteCCDTO> obtenerHistoricoCliente(@PathVariable Long codCliente) {
        try {
            return getBusiness().obtenerHistoricoCliente(new ClienteCCDTO(codCliente));
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    /**
     * Devuelve el listado jerarquico completo del nodo seleccionado
     */
    @GetMapping(path = "/obtenerJerarquiaTotal/{codCliente}")
    public List<ClienteCCDTO> obtenerJerarquiaTotal(@PathVariable Long codCliente) {
        try {
            return getBusiness().obtenerJerarquiaTotal(new ClienteCCDTO(codCliente));
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    /**
     * Devuelve los nodos inferiores al nodo seleccionado.
     */
    @GetMapping(path = "/obtenerHijos/{codCliente}")
    public List<ClienteCCDTO> obtenerHijos(@PathVariable Long codCliente) {
        try {
            return getBusiness().obtenerHijos(new ClienteCCDTO(codCliente));
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    /**
     * Aplica la baja logica sobre un cliente.
     */
    @PutMapping(path = "/bajaLogicaCliente/{codCliente}")
    public void bajaLogicaCliente(@PathVariable Long codCliente) {
        try {
            getBusiness().bajaLogicaCliente(new ClienteCCDTO(codCliente));
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    /**
     * Rehabilita al cliente.
     */
    @PutMapping(path = "/rehabilitarClienteEnBaja/{codCliente}")
    public void rehabilitarClienteEnBaja(@PathVariable Long codCliente) {
        try {
            ClienteCCDTO cliente = getBusiness().clienteBasicoPorID(new ClienteCCDTO(codCliente));
            getBusiness().rehabilitarClienteEnBaja(cliente);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @GetMapping(path = "/validarCodigo/{codCliente}")
    public Boolean validarCodigo(@PathVariable Long codCliente) {
        try {
            return getBusiness().validarCodigo(new ClienteCCDTO(codCliente));
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @GetMapping(path = "/siguienteCliente/{codCliente}")
    public Long siguienteCliente(@PathVariable Long codCliente) throws BusinessException {
        try {
            return getBusiness().siguienteCliente(new ClienteCCDTO(codCliente));
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @GetMapping(path = "/anteriorCliente/{codCliente}")
    public Long anteriorCliente(@PathVariable Long codCliente) throws BusinessException {
        try {
            return getBusiness().anteriorCliente(new ClienteCCDTO(codCliente));
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    /**
     * Valida el cliente.
     */
    @PostMapping(path = "/buscarNombreUnico")
    public List<Long> buscarNombreUnico(@RequestBody ClienteCCDTO dto) throws BusinessException {
        try {
            return getBusiness().buscarNombreUnico(dto);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @PostMapping(path = "/buscarTelefono1Unico")
    public List<Long> buscarTelefono1Unico(@RequestBody ClienteCCDTO dto) throws BusinessException {
        try {
            return getBusiness().buscarTelefono1Unico(dto);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @PostMapping(path = "/buscarTelefono2Unico")
    public List<Long> buscarTelefono2Unico(@RequestBody ClienteCCDTO dto) throws BusinessException {
        try {
            return getBusiness().buscarTelefono2Unico(dto);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @PostMapping(path = "/buscarDNIUnico")
    public List<Long> buscarDNIUnico(@RequestBody ClienteCCDTO dto) throws BusinessException {
        try {
            return getBusiness().buscarDNIUnico(dto);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @PostMapping(path = "/buscarCCCUnico")
    public List<Long> buscarCCCUnico(@RequestBody ClienteCCDTO dto) throws BusinessException {
        try {
            return getBusiness().buscarCCCUnico(dto);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @PostMapping(path = "/buscarMAILUnico")
    public List<Long> buscarMAILUnico(@RequestBody ClienteCCDTO dto) throws BusinessException {
        try {
            return getBusiness().buscarMAILUnico(dto);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @PutMapping(path = "/eliminarReferenciasSEPA/{codCliente}")
    public void eliminarReferenciasSEPA(@PathVariable Long codCliente) {
        try {
            getBusiness().eliminarReferenciasSEPA(new ClienteCCDTO(codCliente));
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @GetMapping(path = "/obtenerClientesHijos/{codCliente}")
    public List<ClienteCCDTO> obtenerClientesHijos(@PathVariable Long codCliente) {
        try {
            ClienteCCDTO cliente = new ClienteCCDTO();
            cliente.setCodClienteP(codCliente);
            return getBusiness().obtenerClientesHijos(cliente);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @GetMapping(path = "/comprobarDominio/{codCliente}")
    public Boolean comprobarDominio(@PathVariable Long codCliente) {
        try {
            getBusiness().comprobarDominio(new ClienteCCDTO(codCliente));
            return Boolean.TRUE;
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @GetMapping(path = "/perteneceAUnaJerarquia/{codCliente}")
    public Boolean perteneceAUnaJerarquia(@PathVariable Long codCliente) {
        try {
            return getBusiness().perteneceAUnaJerarquia(new ClienteCCDTO(codCliente));
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @PutMapping(path = "/deshacerJerarquia/{codCliente}")
    public void deshacerJerarquia(@PathVariable Long codCliente) {
        try {
            getBusiness().deshacerJerarquia(new ClienteCCDTO(codCliente));
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @PostMapping(path = "/existeClientePotencial")
    public List<ClienteCCDTO> existeClientePotencial(@RequestBody ClienteCCDTO cliente) {
        try {
            return getBusiness().existeClientePotencial(cliente);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @PostMapping(path = "/existeDireccionClientePotencial")
    public List<ClienteCCDTO> existeDireccionClientePotencial(@RequestBody ClienteCCDTO cliente) {
        try {
            return getBusiness().existeDireccionClientePotencial(cliente);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @PostMapping(path = "/altaClientePotencial")
    public void altaClientePotencial(@RequestBody ClienteCCDTO cliente) {
        try {
            getBusiness().altaClientePotencial(cliente);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @GetMapping(path = "/clienteBasicoPorID/{codCliente}")
    public ClienteCCDTO clienteBasicoPorID(@PathVariable Long codCliente) {
        try {
            return getBusiness().clienteBasicoPorID(new ClienteCCDTO(codCliente));
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @GetMapping(path = "/clienteConPaqueteSeleccionado/{codCliente}")
    public Boolean clienteConPaqueteSeleccionado(@PathVariable Long codCliente) {
        try {
            return getBusiness().clienteConPaqueteSeleccionado(new ClienteCCDTO(codCliente));
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @GetMapping(path = "/esClientePotencial/{codCliente}")
    public Boolean esClientePotencial(@PathVariable Long codCliente) {
        try {
            return getBusiness().esClientePotencial(new ClienteCCDTO(codCliente));
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @GetMapping(path = "/obtenerLocale/{codCliente}")
    public String obtenerLocale(@PathVariable Long codCliente) {
        try {
            Locale locale = getBusiness().findLocale(new ClienteCCDTO(codCliente));

            return locale == null ? "" : locale.toString();
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    /**
     * Se necesita conocer la información del cliente para poder tomar deciones, por ejemplo borrar el usuario web en la intranet.
     */
    @Override
    @DeleteMapping(path = "/{id}")
    public void delete(@PathVariable Long id) {
        try {
            getBusiness().delete(getBusiness().findById(getObjectFor(id)));
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @PostMapping(path = "/search-basic")
    public List<ClienteCCDTO> searchBasic(@RequestBody ClienteCCDTO dto) throws BusinessException {
        try {
            return getBusiness().findBasic(dto);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @GetMapping(path = "/minCliente")
    public Long minCliente() throws BusinessException {
        try {
            return getBusiness().minCliente();
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @GetMapping(path = "/maxCliente")
    public Long maxCliente() throws BusinessException {
        try {
            return getBusiness().maxCliente();
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @GetMapping(path = "/obtenerDominio/{codCliente}")
    public DomainDTO obtenerDominio(@PathVariable long codCliente) throws BusinessException {
        try {
            return getBusiness().obtenerDominio(new ClienteCCDTO(codCliente)).orElse(null);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @PutMapping(path = "/reset-password/{id}")
    public void recoverPassword(@PathVariable Long id) {
        try {
            recoverPassMailBusiness.sendMail(id);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @PostMapping(path = "/check-credentials")
    public boolean checkCredentials(@RequestBody ClienteCCDTO dto) {
        try {
            return getBusiness().checkCredentials(dto);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }
}