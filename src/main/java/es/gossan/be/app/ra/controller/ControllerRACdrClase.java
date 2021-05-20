package es.gossan.be.app.ra.controller;

import java.util.List;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.app.ra.llamadas.business.ICDRClaseRABusiness;
import es.gossan.be.app.ra.llamadas.mapper.CDRClaseRAMapper;
import es.gossan.be.core.BasicController;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.ra.llamadas.CDRClaseCargarRADTO;
import es.gossan.common.dto.app.ra.llamadas.CDRClaseRADTO;
import es.gossan.common.utils.BEURI;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.RA.CONTROLLER_RA_CDRCLASE)
public class ControllerRACdrClase extends BasicController<CDRClaseRADTO, CDRClaseRAMapper, ICDRClaseRABusiness> {

    private Logger logger = Logger.getLogger(ControllerRACdrClase.class);

    @Override
    @Autowired
    public void setBusiness(ICDRClaseRABusiness cdrClaseRABusiness) {
        super.setBusiness(cdrClaseRABusiness);
    }

    @Override
    protected CDRClaseRADTO getObjectFor(Long id) {
        return new CDRClaseRADTO(id);
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

    @PostMapping(path = "/cargar")
    public List<String> cargar(@RequestBody CDRClaseCargarRADTO dto) {
        try {
            return getBusiness().cargar(dto);
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }
}
