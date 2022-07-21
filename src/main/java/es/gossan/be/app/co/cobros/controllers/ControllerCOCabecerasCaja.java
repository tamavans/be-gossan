package es.gossan.be.app.co.cobros.controllers;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.app.co.cajas.business.ICabecerasCajaCOBusiness;
import es.gossan.be.app.co.cajas.mapper.CabecerasCajaCOMapper;
import es.gossan.be.core.BasicController;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.co.cajas.CabecerasCajaCODTO;
import springfox.documentation.annotations.ApiIgnore;

@ApiIgnore
@RestController
@Scope("prototype")
@RequestMapping("/app/co/cabeceras-caja")
public class ControllerCOCabecerasCaja extends BasicController<CabecerasCajaCODTO, CabecerasCajaCOMapper, ICabecerasCajaCOBusiness> {

    private static final Logger logger = Logger.getLogger(ControllerCOCabecerasCaja.class);

    @Override
    @Autowired
    public void setBusiness(ICabecerasCajaCOBusiness cabecerasCajaCOBusiness) {
        super.setBusiness(cabecerasCajaCOBusiness);
    }

    @Override
    protected CabecerasCajaCODTO getObjectFor(Long id) {
        return new CabecerasCajaCODTO(id);
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

    @RequestMapping(path = "/cerrarCaja", method = RequestMethod.POST)
    public void cerrarCaja(@RequestBody CabecerasCajaCODTO dto) {
        try {
            getBusiness().cerrarCaja(dto);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException e) {
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }
}
