package es.gossan.be.app.co.cobros.controllers;

import java.util.List;

import org.apache.log4j.Logger;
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
import es.gossan.be.core.exceptions.http.BadRequestException;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.co.cajas.ArqueosCODTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.co.cajas.business.IArqueosCOBusiness;
import es.gossan.kernel.app.co.cajas.mapper.ArqueosCOMapper;
import springfox.documentation.annotations.ApiIgnore;

@ApiIgnore
@RestController
@Scope("prototype")
@RequestMapping(BEURI.CO.CONTROLLER_CO_ARQUEOS)
public class ControllerCOArqueos extends BasicController<ArqueosCODTO, ArqueosCOMapper, IArqueosCOBusiness> {

    private static final Logger logger = Logger.getLogger(ControllerCOArqueos.class);

    @Autowired
    @Override
    protected void setBusiness(IArqueosCOBusiness arqueosCOBusiness) {
        super.setBusiness(arqueosCOBusiness);
    }

    @Override
    protected ArqueosCODTO getObjectFor(Long id) {
        return null;
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

    // TO-DO: NO EXTENDER CONTROLADOR E IMPLEMENTAR SOLO LOS MÉTODOS NECESARIOS EN VEZ DE DEVOLVER ESCEPCIONES
    @Override
    @GetMapping(path = "/")
    public List<ArqueosCODTO> obtenerTodos() {
        throw new BadRequestException();
    }

    @Override
    @GetMapping(path = "/{id}")
    public ArqueosCODTO obtenerPorID(@PathVariable Long id) {
        throw new BadRequestException();
    }

    @Override
    @PostMapping(path = "/search")
    public List<ArqueosCODTO> search(@RequestBody ArqueosCODTO dto) {
        throw new BadRequestException();
    }

    @Override
    @PutMapping(path = "/")
    public ArqueosCODTO update(@RequestBody ArqueosCODTO modifyParam) {
        throw new BadRequestException();
    }

    @Override
    @DeleteMapping(path = "/{id}")
    public void delete(@PathVariable Long id) {
        throw new BadRequestException();
    }

    @GetMapping(path = "/obtenerMonedasArqueo")
    public List<ArqueosCODTO> obtenerMonedasArqueo() {
        try {
            return getBusiness().obtenerMonedasArqueo();
        } catch (Exception e) {
            getLogger().error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }
}
