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
import es.gossan.common.dto.app.ge.query.QueryActionsGEDTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.ge.query.business.IQueryActionsGEBusiness;
import es.gossan.kernel.app.ge.query.mapper.QueryActionsGEMapper;
import springfox.documentation.annotations.ApiIgnore;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.GE.CONTROLLER_GE_QUERY_ACTIONS)
public class ControllerGEQueryActions extends BasicController<QueryActionsGEDTO, QueryActionsGEMapper, IQueryActionsGEBusiness> {

    private static Logger logger = LoggerFactory.getLogger(ControllerGEQueryActions.class);

    @Override
    @Autowired
    public void setBusiness(IQueryActionsGEBusiness queryActionsGEBusiness) {
        super.setBusiness(queryActionsGEBusiness);
    }

    @Override
    protected QueryActionsGEDTO getObjectFor(Long id) {
        return new QueryActionsGEDTO();
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

    @ApiIgnore
    @Override
    public QueryActionsGEDTO create(QueryActionsGEDTO newParam) {
        throw new NotImplementedException();
    }

    @ApiIgnore
    @Override
    public void delete(Long id) {
        throw new NotImplementedException();
    }

    @ApiIgnore
    @Override
    public QueryActionsGEDTO obtenerPorID(Long id) {
        throw new NotImplementedException();
    }

    @ApiIgnore
    @Override
    public List<QueryActionsGEDTO> obtenerTodos() {
        throw new NotImplementedException();
    }

    @ApiIgnore
    @Override
    public QueryActionsGEDTO update(QueryActionsGEDTO modifyParam) {
        throw new NotImplementedException();
    }

    @ApiIgnore
    @Override
    public QueryActionsGEDTO updatePatch(Long id, JsonMergePatch jsonMerge) {
        throw new NotImplementedException();
    }

}
