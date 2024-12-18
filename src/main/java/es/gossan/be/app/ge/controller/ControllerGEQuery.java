package es.gossan.be.app.ge.controller;

import java.util.Base64;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.kernel.app.ge.query.business.IQueryGEBusiness;
import es.gossan.kernel.app.ge.query.mapper.QueryGEMapper;
import es.gossan.be.core.BasicController;
import es.gossan.be.excel.request.RequestInformesConsultas;
import es.gossan.common.dto.app.ge.query.QueryGEDTO;
import es.gossan.common.dto.app.ge.query.ResultadosQuery;
import es.gossan.common.dto.app.re.informes.FieldItemDTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.re.informes.business.ReportingBusiness;
import es.gossan.kernel.excel.IExcelFacade;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.GE.CONTROLLER_GE_QUERY)
public class ControllerGEQuery extends BasicController<QueryGEDTO, QueryGEMapper, IQueryGEBusiness> {

    private static Logger logger = LoggerFactory.getLogger(ControllerGEQuery.class);

    @Autowired
    private IExcelFacade excelFacadeXLS;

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
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @PostMapping(path = "/execute/{id}/{periodo}")
    public ResultadosQuery executeQuery(@PathVariable Long id, @PathVariable Long periodo) {
        try {
            return getBusiness().executeQuery(id, periodo);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @PostMapping(path = "/execute-with-params/{id}")
    public ResultadosQuery executeQuery(@RequestBody List<FieldItemDTO> filtros, @PathVariable Long id) {
        try {
            return getBusiness().executeQuery(filtros, id);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @PostMapping(path = "/excel-execute-with-params/{id}")
    public byte[] getExcelExecuteQuery(@RequestBody List<FieldItemDTO> filtros, @PathVariable Long id) {
        try {
            ResultadosQuery results = getBusiness().executeQuery(filtros, id);
            RequestInformesConsultas request = new RequestInformesConsultas();
            request.setResults(results);
            return Base64.getEncoder().encode(excelFacadeXLS.exportarExcel(request));
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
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
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @GetMapping(path = "/permisos-querys")
    public List<String> permisosQuerys() {
        try {
            return getBusiness().permisosQuerys();
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }
}
