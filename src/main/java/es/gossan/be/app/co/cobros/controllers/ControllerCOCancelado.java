package es.gossan.be.app.co.cobros.controllers;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.app.co.cobros.business.ICanceladoCOBusiness;
import es.gossan.be.app.co.cobros.mapper.CanceladoCOMapper;
import es.gossan.be.core.BasicController;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.BadRequestException;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.be.core.exceptions.http.ServiceUnavailableException;
import es.gossan.common.dto.app.co.cobros.CanceladoCODTO;

@RestController
@Scope("prototype")
@RequestMapping("/app/co/cancelado")
public class ControllerCOCancelado extends BasicController<CanceladoCODTO, CanceladoCOMapper, ICanceladoCOBusiness> {

    private static final Logger logger = Logger.getLogger(ControllerCOCancelado.class);

    @Override
    @Autowired
    public void setBusiness(ICanceladoCOBusiness canceladoCOBusiness) {
        super.setBusiness(canceladoCOBusiness);
    }

    @Override
    protected CanceladoCODTO getObjectFor(Long id) {
        return new CanceladoCODTO().setIdObject(id);
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

    @Override
    @GetMapping(path = "/{id}")
    public CanceladoCODTO obtenerPorID(@PathVariable Long id) {
        throw new ServiceUnavailableException();
    }

    @GetMapping(path = "/totalDeudaCancelada/{codCliente}")
    public Double totalDeudaCancelada(@PathVariable Long codCliente) {
        try {
            CanceladoCODTO filtro = new CanceladoCODTO();
            filtro.setCodCliente(codCliente);
            return getBusiness().totalDeudaCancelada(filtro);
        } catch (Exception e) {
            throw new InternalErrorException();
        }
    }

    @DeleteMapping(path = "/")
    public void delete(@RequestBody CanceladoCODTO dto) {
        if (dto.getId() == null && dto.getNumFacInterno() == null) {
            throw new BadRequestException();
        }
        try {
            getBusiness().delete(dto);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception e) {
            getLogger().error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }
}
