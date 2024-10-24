package es.gossan.be.app.cc.controllers;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.github.fge.jsonpatch.mergepatch.JsonMergePatch;

import es.gossan.be.core.BasicController;
import es.gossan.be.core.exceptions.http.ServiceUnavailableException;
import es.gossan.common.dto.app.cc.log.LogCCDTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.cc.log.business.ILogCCBusiness;
import es.gossan.kernel.app.cc.log.mapper.LogCCMapper;
import springfox.documentation.annotations.ApiIgnore;

@ApiIgnore
@RestController
@Scope("prototype")
@RequestMapping(BEURI.CC.CONTROLLER_CC_LOG)
public class ControllerCCLog extends BasicController<LogCCDTO, LogCCMapper, ILogCCBusiness> {

    private static Logger logger = LoggerFactory.getLogger(ControllerCCLog.class);

    @Override
    @Autowired
    public void setBusiness(ILogCCBusiness logCCBusiness) {
        super.setBusiness(logCCBusiness);
    }

    @Override
    protected LogCCDTO getObjectFor(Long id) {
        throw new IllegalStateException();
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

    // === Ignores ===

    @ApiIgnore
    @Override
    public List<LogCCDTO> obtenerTodos() {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public LogCCDTO obtenerPorID(Long id) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public List<LogCCDTO> search(LogCCDTO dto) {
        throw new ServiceUnavailableException();
    }

    // create

    @ApiIgnore
    @Override
    public LogCCDTO update(LogCCDTO modifyParam) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public void delete(Long id) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public LogCCDTO updatePatch(Long id, JsonMergePatch jsonMerge) {
        throw new ServiceUnavailableException();
    }

}
