package es.gossan.be.app.ge.controller;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.github.fge.jsonpatch.mergepatch.JsonMergePatch;

import es.gossan.be.core.BasicController;
import es.gossan.be.core.exceptions.http.BadRequestException;
import es.gossan.be.core.exceptions.http.ServiceUnavailableException;
import es.gossan.common.dto.app.ge.direccion.CallCallesCCDTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.ge.direccion.business.ICallCallesCCBusiness;
import es.gossan.kernel.app.ge.direccion.mapper.CallCallesCCMapper;
import springfox.documentation.annotations.ApiIgnore;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.GE.CONTROLLER_GE_CALLCALLES)
public class ControllerGECallCalles extends BasicController<CallCallesCCDTO, CallCallesCCMapper, ICallCallesCCBusiness> {

    private static Logger logger = LoggerFactory.getLogger(ControllerGECallCalles.class);

    @Override
    @Autowired
    public void setBusiness(ICallCallesCCBusiness callCallesCCBusiness) {
        super.setBusiness(callCallesCCBusiness);
    }

    @Override
    protected CallCallesCCDTO getObjectFor(Long id) {
        throw new IllegalStateException();
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

    // === Ignores ===

    // obtenerTodos

    @ApiIgnore
    @Override
    public CallCallesCCDTO obtenerPorID(Long id) {
        throw new ServiceUnavailableException();
    }

    // search

    // create

    @ApiIgnore
    @Override
    public CallCallesCCDTO update(CallCallesCCDTO modifyParam) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public void delete(Long id) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public CallCallesCCDTO updatePatch(Long id, JsonMergePatch jsonMerge) {
        throw new ServiceUnavailableException();
    }

    // === Propios ===

    @DeleteMapping(path = "/")
    public void delete(@RequestBody CallCallesCCDTO street) {
        try {
            if (StringUtils.isBlank(street.getName()))
                throw new BadRequestException();
            getBusiness().delete(street);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }
}
