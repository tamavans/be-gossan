package es.gossan.be.app.cl.controllers;

import java.util.List;

import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.core.BasicController;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.cc.callcenter.BlackListCLDTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.cl.business.IBlackListCLBusiness;
import es.gossan.kernel.app.cl.mapper.BlackListCLMapper;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.CL.CONTROLLER_CL_BLACKLIST)
public class ControllerCLBlackList extends BasicController<BlackListCLDTO, BlackListCLMapper, IBlackListCLBusiness> {

    private static final Logger logger = LoggerFactory.getLogger(ControllerCLBlackList.class);

    @Override
    @Autowired
    public void setBusiness(IBlackListCLBusiness blackListCLBusiness) {
        super.setBusiness(blackListCLBusiness);
    }

    @Override
    protected BlackListCLDTO getObjectFor(Long id) {
        return new BlackListCLDTO(id);
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

    @PostMapping(path = "/findOR")
    public List<BlackListCLDTO> findOR(@RequestBody BlackListCLDTO dto) {
        try {
            return getBusiness().findOR(dto);
        } catch (Exception e) {
            getLogger().error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }

}
