package es.gossan.be.app.cc.controllers;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.app.cc.almacen.business.IIVCTOTipoInstalacionCCBusiness;
import es.gossan.be.app.cc.almacen.mapper.IVCTOTipoInstalacionCCMapper;
import es.gossan.be.core.BasicController;
import es.gossan.be.core.exceptions.http.ServiceUnavailableException;
import es.gossan.common.dto.app.cc.almacen.IVCTOTipoInstalacionCCDTO;

@RestController
@Scope("prototype")
@RequestMapping("/app/cc/iv-cto-tipo-instalacion")
public class ControllerCCIVCTOTipoInstalacion
        extends BasicController<IVCTOTipoInstalacionCCDTO, IVCTOTipoInstalacionCCMapper, IIVCTOTipoInstalacionCCBusiness> {

    private static Logger logger = Logger.getLogger(ControllerCCIVCTOTipoInstalacion.class);

    @Override
    @Autowired
    protected void setBusiness(IIVCTOTipoInstalacionCCBusiness ivCTOTipoInstalacionCCBusiness) {
        super.setBusiness(ivCTOTipoInstalacionCCBusiness);
    }

    @Override
    protected IVCTOTipoInstalacionCCDTO getObjectFor(Long id) {
        return new IVCTOTipoInstalacionCCDTO(id);
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

    @RequestMapping(path = "/", method = RequestMethod.POST)
    public IVCTOTipoInstalacionCCDTO create(@RequestBody IVCTOTipoInstalacionCCDTO newParam) {
        throw new ServiceUnavailableException();
    }

    @RequestMapping(path = "/", method = RequestMethod.PUT)
    public IVCTOTipoInstalacionCCDTO update(@RequestBody IVCTOTipoInstalacionCCDTO modifyParam) {
        throw new ServiceUnavailableException();
    }

    @RequestMapping(path = "/{id}", method = RequestMethod.DELETE)
    public void delete(@PathVariable Long id) {
        throw new ServiceUnavailableException();
    }

}
