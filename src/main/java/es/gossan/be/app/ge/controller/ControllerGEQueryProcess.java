package es.gossan.be.app.ge.controller;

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
import es.gossan.common.dto.app.ge.query.QueryProcessGEDTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.ge.query.business.IQueryProcessGEBusiness;
import es.gossan.kernel.app.ge.query.mapper.QueryProcessGEMapper;
import springfox.documentation.annotations.ApiIgnore;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.GE.CONTROLLER_GE_QUERYPROCESS)
public class ControllerGEQueryProcess extends BasicController<QueryProcessGEDTO, QueryProcessGEMapper, IQueryProcessGEBusiness> {

    private static Logger logger = LoggerFactory.getLogger(ControllerGEQueryProcess.class);

    @Override
    @Autowired
    public void setBusiness(IQueryProcessGEBusiness queryProcessGEBusiness) {
        super.setBusiness(queryProcessGEBusiness);
    }

    @Override
    protected QueryProcessGEDTO getObjectFor(Long id) {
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
    public QueryProcessGEDTO obtenerPorID(Long id) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public List<QueryProcessGEDTO> search(QueryProcessGEDTO dto) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public QueryProcessGEDTO create(QueryProcessGEDTO newParam) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public QueryProcessGEDTO update(QueryProcessGEDTO modifyParam) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public void delete(Long id) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public QueryProcessGEDTO updatePatch(Long id, JsonMergePatch jsonMerge) {
        throw new ServiceUnavailableException();
    }

}
