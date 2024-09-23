package es.gossan.be.app.co.cobros.controllers;

import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.core.BasicController;
import es.gossan.kernel.app.co.cajas.business.ICabecerasCajaCOBusiness;
import es.gossan.kernel.app.co.cajas.mapper.CabecerasCajaCOMapper;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.co.cajas.CabecerasCajaCODTO;
import es.gossan.common.utils.BEURI;
import springfox.documentation.annotations.ApiIgnore;

@ApiIgnore
@RestController
@Scope("prototype")
@RequestMapping(BEURI.CO.CONTROLLER_CO_CABECERASCAJA)
public class ControllerCOCabecerasCaja extends BasicController<CabecerasCajaCODTO, CabecerasCajaCOMapper, ICabecerasCajaCOBusiness> {

    private static final Logger logger = LoggerFactory.getLogger(ControllerCOCabecerasCaja.class);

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

    @PostMapping(path = "/cerrarCaja")
    public void cerrarCaja(@RequestBody CabecerasCajaCODTO dto) {
        try {
            getBusiness().cerrarCaja(dto);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception e) {
            throw new InternalErrorException();
        }
    }
}
