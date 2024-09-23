package es.gossan.be.app.ge.controller;

import java.util.List;

import org.apache.commons.lang3.NotImplementedException;
import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.github.fge.jsonpatch.mergepatch.JsonMergePatch;

import es.gossan.be.core.BasicController;
import es.gossan.common.dto.app.ge.query.ActionGEDTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.ge.query.business.IActionsGEBusiness;
import es.gossan.kernel.app.ge.query.mapper.ActionsGEMapper;
import springfox.documentation.annotations.ApiIgnore;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.GE.CONTROLLER_GE_ACTIONS)
public class ControllerGEActions extends BasicController<ActionGEDTO, ActionsGEMapper, IActionsGEBusiness> {

    private static Logger logger = LoggerFactory.getLogger(ControllerGEActions.class);

    @Override
    @Autowired
    public void setBusiness(IActionsGEBusiness queryActionsGEBusiness) {
        super.setBusiness(queryActionsGEBusiness);
    }

    @Override
    protected ActionGEDTO getObjectFor(Long id) {
        return new ActionGEDTO(id);
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

    @ApiIgnore
    @Override
    public void delete(Long id) {
        throw new NotImplementedException();
    }

    @ApiIgnore
    @Override
    public List<ActionGEDTO> obtenerTodos() {
        throw new NotImplementedException();
    }

    @ApiIgnore
    @Override
    public List<ActionGEDTO> search(ActionGEDTO dto) {
        throw new NotImplementedException();
    }

    @ApiIgnore
    @Override
    public ActionGEDTO update(ActionGEDTO modifyParam) {
        throw new NotImplementedException();
    }

    @ApiIgnore
    @Override
    public ActionGEDTO updatePatch(Long id, JsonMergePatch jsonMerge) {
        throw new NotImplementedException();
    }

    @ApiIgnore
    public ActionGEDTO create(ActionGEDTO newParam) {
        throw new NotImplementedException();
    }

}
