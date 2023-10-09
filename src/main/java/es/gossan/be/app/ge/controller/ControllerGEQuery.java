package es.gossan.be.app.ge.controller;

import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.util.Base64Utils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.app.ge.query.business.IQueryGEBusiness;
import es.gossan.be.app.ge.query.mapper.QueryGEMapper;
import es.gossan.be.app.re.informes.business.ReportingBusiness;
import es.gossan.be.core.BasicController;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.ge.query.QueryGEDTO;
import es.gossan.common.dto.app.ge.query.ResultadosQuery;
import es.gossan.common.dto.app.re.informes.FieldItemDTO;
import es.gossan.common.utils.BEURI;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.GE.CONTROLLER_GE_QUERY)
public class ControllerGEQuery extends BasicController<QueryGEDTO, QueryGEMapper, IQueryGEBusiness> {

    private static Logger logger = Logger.getLogger(ControllerGEQuery.class);

    @Override
    @Autowired
    public void setBusiness(IQueryGEBusiness queryGEBusiness) {
        super.setBusiness(queryGEBusiness);
    }

    @Override
    protected QueryGEDTO getObjectFor(Long id) {
        return new QueryGEDTO(id);
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

    @PostMapping(path = "/execute/{id}")
    public ResultadosQuery executeQuery(@PathVariable Long id) {
        try {
            return getBusiness().executeQuery(id);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @PostMapping(path = "/execute/{id}/{periodo}")
    public ResultadosQuery executeQuery(@PathVariable Long id, @PathVariable Long periodo) {
        try {
            return getBusiness().executeQuery(id, periodo);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @PostMapping(path = "/execute-with-params/{id}")
    public ResultadosQuery executeQuery(@RequestBody List<FieldItemDTO> filtros, @PathVariable Long id) {
        try {
            return getBusiness().executeQuery(filtros, id);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @PostMapping(path = "/excel-execute-with-params/{id}")
    public byte[] getExcelExecuteQuery(@RequestBody List<FieldItemDTO> filtros, @PathVariable Long id) {
        try {
            return Base64Utils.encode(getBusiness().getExcelExecuteQuery(filtros, id));
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @GetMapping(path = "/params/{id}")
    public List<FieldItemDTO> params(@PathVariable Long id) {
        try {
            List<FieldItemDTO> parametros = getBusiness().params(id);
            int index;

            // El parámetro DOMINIO no se devuelve
            index = 0;
            while (index < parametros.size()) {
                if (StringUtils.equalsIgnoreCase(ReportingBusiness.PARAMETRO_DOMINIO, parametros.get(index).getName())) {
                    parametros.remove(index);
                    index = parametros.size();
                } else {
                    index++;
                }
            }

            return parametros;
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @GetMapping(path = "/permisos-querys")
    public List<String> permisosQuerys() {
        try {
            return getBusiness().permisosQuerys();
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }
}
