package es.gossan.be.app.cc.controllers;

import java.util.List;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.app.cc.clientes.business.IGestionDocumentalCCBusiness;
import es.gossan.be.app.cc.clientes.business.IMigraGestionDocumental;
import es.gossan.be.app.cc.clientes.mapper.GestionDocumentalCCMapper;
import es.gossan.be.core.BasicController;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.cc.clientes.GestionDocumentalCCDTO;
import es.gossan.common.dto.app.cc.clientes.GestionDocumentalMailDTO;
import es.gossan.common.dto.app.cc.clientes.MigraGestionDocumentalCCDTO;
import es.gossan.common.dto.core.StreamDTO;
import es.gossan.common.utils.BEURI;
import es.gossan.common.utils.IUtilsMessages;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.CC.CONTROLLER_CC_GESTIONDOCUMENTAL)
public class ControllerCCGestionDocumental extends BasicController<GestionDocumentalCCDTO, GestionDocumentalCCMapper, IGestionDocumentalCCBusiness> {

    private static final Logger logger = Logger.getLogger(ControllerCCGestionDocumental.class);

    @Autowired(required = true)
    protected IUtilsMessages utilsMessages;

    @Autowired
    private IMigraGestionDocumental migraGestionDocumental;

    @Override
    @Autowired
    public void setBusiness(IGestionDocumentalCCBusiness gestionDocumentalCCBusiness) {
        super.setBusiness(gestionDocumentalCCBusiness);
    }

    @Override
    protected GestionDocumentalCCDTO getObjectFor(Long id) {
        return new GestionDocumentalCCDTO(id);
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

    @GetMapping(path = "/obtenerComboTipos")
    public List<String> obtenerComboTipos() {
        try {
            return getBusiness().obtenerComboTipos(new GestionDocumentalCCDTO());
        } catch (Exception re) {
            logger.error(re.getMessage(), re);
            throw new InternalErrorException();
        }
    }

    @PostMapping(path = "/cambioCliente/{id}/{codCliente}")
    public void cambioCliente(@PathVariable Long id, @PathVariable Long codCliente) {
        try {
            getBusiness().cambioCliente(new GestionDocumentalCCDTO(id).setCodClienteObject(codCliente));
        } catch (Exception re) {
            logger.error(re.getMessage(), re);
            throw new InternalErrorException();
        }
    }

    @PutMapping(path = "/modificarEstado/{id}/{indEstado}")
    public void modificarEstado(@PathVariable Long id, @PathVariable Integer indEstado) {
        try {
            GestionDocumentalCCDTO dto = new GestionDocumentalCCDTO(id);
            dto.setIndEstado(indEstado);
            getBusiness().modificarEstado(dto);
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception re) {
            logger.error(re.getMessage(), re);
            throw new InternalErrorException();
        }
    }

    @GetMapping(path = "/file/{id}")
    public StreamDTO getFile(@PathVariable Long id) {
        return getBusiness().getFile(new GestionDocumentalCCDTO(id));
    }

    @GetMapping(path = "/file/{id}/{name:.+}")
    public StreamDTO getFile(@PathVariable Long id, @PathVariable String name) {
        return getBusiness().getFile(new GestionDocumentalCCDTO(id).setNameDoc(name));
    }

    @PostMapping(path = "/sendfile")
    public void sendFile(@RequestBody GestionDocumentalMailDTO dto) throws RuleException {
        try {
            getBusiness().sendFile(dto);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception e) {
            getLogger().error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }

    @PostMapping(path = "/migraGDrive/{idMin}")
    public void migraDocumentosAGoogleDrive(@PathVariable Long idMin) {
        try {
            MigraGestionDocumentalCCDTO filtroMigracion = new MigraGestionDocumentalCCDTO();
            filtroMigracion.setIdMin(idMin);
            migraGestionDocumental.migra(filtroMigracion);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception e) {
            getLogger().error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }

    @PostMapping(path = "/migraGDrive/{idMin}/{idMax}")
    public void migraDocumentosAGoogleDrive(@PathVariable Long idMin, @PathVariable Long idMax) {
        try {
            MigraGestionDocumentalCCDTO filtroMigracion = new MigraGestionDocumentalCCDTO();
            filtroMigracion.setIdMin(idMin);
            filtroMigracion.setIdMax(idMax);
            migraGestionDocumental.migra(filtroMigracion);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception e) {
            getLogger().error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }

    @PostMapping(path = "/migraGDrive")
    public void migraDocumentosAGoogleDrive() throws RuleException {
        try {
            migraGestionDocumental.migra(new MigraGestionDocumentalCCDTO());
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException e) {
            getLogger().error(e.getMessage(), e);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }
}
