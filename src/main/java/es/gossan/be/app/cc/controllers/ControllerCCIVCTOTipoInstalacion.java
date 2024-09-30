package es.gossan.be.app.cc.controllers;

import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.kernel.app.cc.almacen.business.IIVCTOTipoInstalacionCCBusiness;
import es.gossan.kernel.app.cc.almacen.mapper.IVCTOTipoInstalacionCCMapper;
import es.gossan.be.core.BasicController;
import es.gossan.be.core.exceptions.http.ServiceUnavailableException;
import es.gossan.common.dto.app.cc.almacen.IVCTOTipoInstalacionCCDTO;
import es.gossan.common.utils.BEURI;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.CC.CONTROLLER_CC_IVCTOTIPOINSTALACION)
public class ControllerCCIVCTOTipoInstalacion
        extends BasicController<IVCTOTipoInstalacionCCDTO, IVCTOTipoInstalacionCCMapper, IIVCTOTipoInstalacionCCBusiness> {

    private static Logger logger = LoggerFactory.getLogger(ControllerCCIVCTOTipoInstalacion.class);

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

    @Override
    @PostMapping(path = "/")
    public IVCTOTipoInstalacionCCDTO create(@RequestBody IVCTOTipoInstalacionCCDTO newParam) {
        throw new ServiceUnavailableException();
    }

    @Override
    @PutMapping(path = "/")
    public IVCTOTipoInstalacionCCDTO update(@RequestBody IVCTOTipoInstalacionCCDTO modifyParam) {
        throw new ServiceUnavailableException();
    }

    @Override
    @DeleteMapping(path = "/{id}")
    public void delete(@PathVariable Long id) {
        throw new ServiceUnavailableException();
    }

}
