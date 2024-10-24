package es.gossan.be.app.pr.controller;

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
import es.gossan.common.dto.app.pr.IPTVPRDTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.pr.business.IIPTVPRBusiness;
import es.gossan.kernel.app.pr.mapper.IPTVPRMapper;
import springfox.documentation.annotations.ApiIgnore;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.PR.CONTROLLER_PR_IPTV)
public class ControllerPRIPTV extends BasicController<IPTVPRDTO, IPTVPRMapper, IIPTVPRBusiness> {

    private static Logger logger = LoggerFactory.getLogger(ControllerPRIPTV.class);

    @Override
    @Autowired
    public void setBusiness(IIPTVPRBusiness iptvPRBusiness) {
        super.setBusiness(iptvPRBusiness);
    }

    @Override
    protected IPTVPRDTO getObjectFor(Long id) {
        throw new IllegalStateException();
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

    // === Ignores ===

    @ApiIgnore
    @Override
    public List<IPTVPRDTO> obtenerTodos() {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public IPTVPRDTO obtenerPorID(Long id) {
        throw new ServiceUnavailableException();
    }

    // search

    @ApiIgnore
    @Override
    public IPTVPRDTO create(IPTVPRDTO newParam) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public IPTVPRDTO update(IPTVPRDTO modifyParam) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public void delete(Long id) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public IPTVPRDTO updatePatch(Long id, JsonMergePatch jsonMerge) {
        throw new ServiceUnavailableException();
    }

    // === Propios ===

}
