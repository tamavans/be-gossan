package es.gossan.be.app.cl.controllers;

import java.util.List;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.app.cl.business.IBlackListCLBusiness;
import es.gossan.be.app.cl.mapper.BlackListCLMapper;
import es.gossan.be.core.BasicController;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.cc.callcenter.BlackListCLDTO;

@RestController
@Scope("prototype")
@RequestMapping("/app/cl/blacklist")
public class ControllerCLBlackList extends BasicController<BlackListCLDTO, BlackListCLMapper, IBlackListCLBusiness> {

    private static final Logger logger = Logger.getLogger(ControllerCLBlackList.class);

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

    @RequestMapping(path = "/findOR", method = RequestMethod.POST)
    public List<BlackListCLDTO> findOR(@RequestBody BlackListCLDTO dto) {
        try {
            return getBusiness().findOR(dto);
        } catch (BusinessException e) {
            getLogger().error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }

}
