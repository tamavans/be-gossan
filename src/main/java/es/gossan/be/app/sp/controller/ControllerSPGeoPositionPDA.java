package es.gossan.be.app.sp.controller;

import java.util.Date;
import java.util.List;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.app.sp.data.business.IAsignacionesUsuariosSPBusiness;
import es.gossan.be.app.sp.pda.business.IGeoPositionPDASPBusiness;
import es.gossan.be.app.sp.pda.mapper.GeoPositionPDASPMapper;
import es.gossan.be.config.ContextApp;
import es.gossan.be.core.BasicController;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.sp.incidencias.AsignacionesUsuariosSPDTO;
import es.gossan.common.dto.app.sp.pda.GeoPositionPDASPDTO;
import es.gossan.common.dto.security.UserDTO;
import es.gossan.common.lang.FinalKeyPropertiesEnum;
import springfox.documentation.annotations.ApiIgnore;

@ApiIgnore
@RestController
@Scope("prototype")
@RequestMapping("/app/sp/geo-position-pda")
public class ControllerSPGeoPositionPDA extends BasicController<GeoPositionPDASPDTO, GeoPositionPDASPMapper, IGeoPositionPDASPBusiness> {

    private static Logger logger = Logger.getLogger(ControllerSPGeoPositionPDA.class);

    @Autowired
    private IAsignacionesUsuariosSPBusiness asignacionesUsuariosSPBusiness;

    @Autowired
    private ContextApp contextApp;

    @Override
    @Autowired
    public void setBusiness(IGeoPositionPDASPBusiness geoPositionPDASPBusiness) {
        super.setBusiness(geoPositionPDASPBusiness);
    }

    @Override
    protected GeoPositionPDASPDTO getObjectFor(Long id) {
        return new GeoPositionPDASPDTO(id);
    }

    @RequestMapping(path = "/tech", method = RequestMethod.POST)
    public GeoPositionPDASPDTO create(@RequestBody GeoPositionPDASPDTO dto) {
        try {
            UserDTO user = contextApp.getUser();
            List<AsignacionesUsuariosSPDTO> asigusu = asignacionesUsuariosSPBusiness.find(new AsignacionesUsuariosSPDTO(null, user.getUsername()));
            if (asigusu != null && !asigusu.isEmpty()) {
                dto.setCodTecnico(asigusu.get(0).getAsignacion().getId());
                return getBusiness().create(dto);
            } else {
                throw new RuleException(FinalKeyPropertiesEnum.MESSAGE_GENERIC_RECURSO_NO_ENCONTRADO);
            }
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException e) {
            getLogger().error(e.getMessage(), e);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @RequestMapping(path = "/obtenerPosicionTecnicos", method = RequestMethod.GET)
    public List<GeoPositionPDASPDTO> obtenerPosicionTecnicos() {
        try {
            return getBusiness().obtenerPosicionTecnicos();
        } catch (BusinessException e) {
            getLogger().error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }

    @RequestMapping(path = "/comboFecha/{codTecnico}", method = RequestMethod.GET)
    public List<Date> comboFecha(@PathVariable Long codTecnico) {
        try {
            return getBusiness().comboFecha(new GeoPositionPDASPDTO(codTecnico));
        } catch (BusinessException e) {
            getLogger().error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }
}
