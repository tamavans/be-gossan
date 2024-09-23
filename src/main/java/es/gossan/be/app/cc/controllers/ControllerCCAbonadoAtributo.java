package es.gossan.be.app.cc.controllers;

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

import es.gossan.kernel.app.cc.abonados.business.IAbonadoAtributoCCBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.cc.abonados.AbonadoAtributoCCDTO;
import es.gossan.common.dto.app.cc.abonados.AbonadosCCDTO;
import es.gossan.common.dto.app.cc.clientes.AtributosDTO;
import es.gossan.common.utils.BEURI;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.CC.CONTROLLER_CC_ABONADOATRIBUTO)
public class ControllerCCAbonadoAtributo {

    private Logger logger = LoggerFactory.getLogger(ControllerCCAbonadoAtributo.class);

    @Autowired
    private IAbonadoAtributoCCBusiness abonadoAtributoCCBusiness;

    @GetMapping(path = "/")
    public List<AbonadoAtributoCCDTO> obtenerTodos() {

        List<AbonadoAtributoCCDTO> list = null;
        try {
            list = abonadoAtributoCCBusiness.findAll(null);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
        return list;
    }

    @GetMapping(path = "/{codAbonado}/{codAtributo}")
    public AbonadoAtributoCCDTO obtenerPorID(@PathVariable Long codAbonado, @PathVariable Long codAtributo) {
        return obtenerPorID(codAbonado, codAtributo, null);
    }

    @GetMapping(path = "/{codAbonado}/{codAtributo}/{codSec}")
    public AbonadoAtributoCCDTO obtenerPorID(@PathVariable Long codAbonado, @PathVariable Long codAtributo, @PathVariable Long codSec) {
        try {
            return abonadoAtributoCCBusiness.findById(new AbonadoAtributoCCDTO(codAbonado, codAtributo, codSec, null, null));
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @PostMapping(path = "/search")
    public List<AbonadoAtributoCCDTO> search(@RequestBody AbonadoAtributoCCDTO dto) {
        try {
            return abonadoAtributoCCBusiness.find(dto);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @PostMapping(path = "/")
    public AbonadoAtributoCCDTO create(@RequestBody AbonadoAtributoCCDTO newParam) {
        try {
            return abonadoAtributoCCBusiness.create(newParam);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @PutMapping(path = "/")
    public AbonadoAtributoCCDTO update(@RequestBody AbonadoAtributoCCDTO modifyParam) {

        try {
            return abonadoAtributoCCBusiness.modify(modifyParam);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @DeleteMapping(path = "/{codAbonado}/{codAtributo}")
    public void delete(@PathVariable Long codAbonado, @PathVariable Long codAtributo) {
        try {
            abonadoAtributoCCBusiness.delete(new AbonadoAtributoCCDTO(new AbonadosCCDTO(codAbonado), new AtributosDTO(codAtributo)));
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @PostMapping(path = "/persistir")
    public AbonadoAtributoCCDTO persistir(@RequestBody AbonadoAtributoCCDTO dto) {
        try {
            return abonadoAtributoCCBusiness.persistir(dto);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @GetMapping(path = "/obtenerAtributosAbonado/{codAbonado}")
    public List<AbonadoAtributoCCDTO> obtenerAtributosAbonado(@PathVariable long codAbonado) {
        try {
            return abonadoAtributoCCBusiness.obtenerAtributosAbonado(new AbonadoAtributoCCDTO(new AbonadosCCDTO(codAbonado)));
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @GetMapping(path = "/obtenerHistoricoAtributosAbonado/{codAbonado}/{codAtributo}")
    public List<AbonadoAtributoCCDTO> obtenerHistoricoAtributosAbonado(@PathVariable long codAbonado, @PathVariable long codAtributo) {
        try {
            return abonadoAtributoCCBusiness
                    .obtenerHistoricoAtributosAbonado(new AbonadoAtributoCCDTO(new AbonadosCCDTO(codAbonado), new AtributosDTO(codAtributo)));
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }

}
