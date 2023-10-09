package es.gossan.be.app.co.cobros.controllers;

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

import es.gossan.be.app.co.cobros.business.IIntroCarteraCOBusiness;
import es.gossan.be.app.co.cobros.mapper.IntroCarteraCOMapper;
import es.gossan.be.core.BasicController;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.co.cobros.IntroCarteraCODTO;
import es.gossan.common.utils.BEURI;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.CO.CONTROLLER_CO_INTROCARTERA)
public class ControllerCOIntroCartera extends BasicController<IntroCarteraCODTO, IntroCarteraCOMapper, IIntroCarteraCOBusiness> {

    private static Logger logger = Logger.getLogger(ControllerCOIntroCartera.class);

    @Override
    @Autowired
    public void setBusiness(IIntroCarteraCOBusiness introCarteraCOBusiness) {
        super.setBusiness(introCarteraCOBusiness);
    }

    @Override
    protected IntroCarteraCODTO getObjectFor(Long id) {
        return new IntroCarteraCODTO(id);
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

    @Override
    @RequestMapping(path = "/{id}", method = RequestMethod.GET)
    public IntroCarteraCODTO obtenerPorID(@PathVariable Long id) {
        try {
            return getBusiness().findById(new IntroCarteraCODTO().setCodIntroCarteraObject(id));
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException e) {
            getLogger().error(e.getMessage(), e);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @Override
    @RequestMapping(path = "/search", method = RequestMethod.POST)
    public List<IntroCarteraCODTO> search(@RequestBody IntroCarteraCODTO dto) {
        try {
            return getBusiness().find(dto);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException e) {
            getLogger().error(e.getMessage(), e);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @RequestMapping(path = "/obtenerDatosDesaplicarPago/{idFactura}", method = RequestMethod.GET)
    public List<IntroCarteraCODTO> obtenerDatosDesaplicarPago(@PathVariable Long idFactura) {
        try {
            return getBusiness().obtenerDatosDesaplicarPago(new IntroCarteraCODTO(idFactura));
        } catch (BusinessException e) {
            getLogger().error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }

    @GetMapping(path = "/obtenerImporteIncidencia/{idIncidencia}")
    public List<Double> obtenerImporteIncidencia(@PathVariable Long idIncidencia) {
        try {
            IntroCarteraCODTO introCartera = new IntroCarteraCODTO();
            introCartera.setCodIncidencia(idIncidencia);
            return getBusiness().obtenerImporteIncidencia(introCartera);
        } catch (BusinessException e) {
            getLogger().error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }
}
