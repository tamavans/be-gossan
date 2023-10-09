package es.gossan.be.app.ra.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.app.ra.alarmas.legacy.LlamadasLegRABusiness;
import es.gossan.be.app.ra.llamadas.business.ILlamadaRABusiness;
import es.gossan.be.app.ra.llamadas.business.ITipLlamadaRABusiness;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.ra.llamadas.LlamadaRADTO;
import es.gossan.common.dto.app.ra.llamadas.TipLlamadaRADTO;

@RestController
@Scope("prototype")
@RequestMapping("/app/ra/llamadas")
public class ControllerRALlamadas {

    private Logger logger = Logger.getLogger(ControllerRALlamadas.class);

    @Autowired
    private ITipLlamadaRABusiness tipLlamadaRABusiness;

    @Autowired
    private LlamadasLegRABusiness llamadasLegRABusiness;
    @Autowired
    private ILlamadaRABusiness llamadaRABusiness;

    @RequestMapping(path = "/search", method = RequestMethod.POST)
    public List<LlamadaRADTO> search(@RequestBody LlamadaRADTO dto) {
        try {
            return llamadaRABusiness.find(dto);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @RequestMapping(path = "/search-omv", method = RequestMethod.POST)
    public List<LlamadaRADTO> searchOMV(@RequestBody LlamadaRADTO dto) {
        try {
            return llamadaRABusiness.findOMV(dto);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }

    @RequestMapping(path = "/{codCliente}/{codAbonado}/{codPeriodo}", method = RequestMethod.GET)
    public List<LlamadaRADTO> searchClientAbonadoPeriodo(@PathVariable Long codCliente, @PathVariable Long codAbonado,
            @PathVariable Long codPeriodo) {
        try {
            LlamadaRADTO dto = new LlamadaRADTO();
            dto.setCodAbonado(codAbonado);
            dto.setCodCliente(codCliente);
            dto.setCodPeriodo(codPeriodo);
            return llamadaRABusiness.find(dto);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @RequestMapping(path = "/legacy/{codCliente}/{codAbonado}/{codPeriodo}", method = RequestMethod.GET)
    public List<LlamadaRADTO> legacyClienteAbonado(@PathVariable Long codCliente, @PathVariable Long codAbonado, @PathVariable Long codPeriodo) {
        List<LlamadaRADTO> list = null;
        try {

            LlamadaRADTO filtro = new LlamadaRADTO();
            filtro.setCodPeriodo(codPeriodo);
            filtro.setCodCliente(codCliente);
            filtro.setCodAbonado(codAbonado);
            list = llamadasLegRABusiness.obtenerLlamadas(filtro);
            if (list != null && !list.isEmpty()) {
                Map<Long, String> mtipo = new HashMap<>();
                try {
                    List<TipLlamadaRADTO> tipo = tipLlamadaRABusiness.findAll(null);
                    if (tipo != null && !tipo.isEmpty()) {
                        for (TipLlamadaRADTO e : tipo) {
                            mtipo.put(e.getId(), e.getName());
                        }
                    }
                    tipo = null;
                } catch (RuleException e1) {
                    logger.error(e1.getMessage(), e1);
                }
                if (!mtipo.isEmpty())
                    for (LlamadaRADTO e : list) {
                        if (e.getTipoLlamada() != null && e.getTipoLlamada().getId() != null) {
                            e.getTipoLlamada().setName(mtipo.get(e.getTipoLlamada().getId()));
                        }
                    }
            }
            return list;
        } catch (BusinessException be) {
            logger.error(be.getMessage(), be);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @RequestMapping(path = "/legacy/{codCliente}/{codPeriodo}", method = RequestMethod.GET)
    public List<LlamadaRADTO> legacyCliente(@PathVariable Long codCliente, @PathVariable Long codPeriodo) {
        try {
            LlamadaRADTO filtro = new LlamadaRADTO();
            filtro.setCodPeriodo(codPeriodo);
            filtro.setCodCliente(codCliente);
            return llamadasLegRABusiness.obtenerLlamadas(filtro);
        } catch (BusinessException be) {
            logger.error(be.getMessage(), be);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @RequestMapping(path = "/num-llamadas-por-carrier-mes-curso", method = RequestMethod.GET)
    public List<LlamadaRADTO> numLlamadasPorCarrierMesCurso() throws BusinessException {
        try {
            return llamadaRABusiness.numLlamadasPorCarrierMesCurso();
        } catch (BusinessException be) {
            logger.error(be.getMessage(), be);
            throw new InternalErrorException();
        }
    }

    @RequestMapping(path = "/num-llamadas-por-carrier-mes-anterior", method = RequestMethod.GET)
    public List<LlamadaRADTO> minNumLlamadasPorCarrierMesAnterior() throws BusinessException {
        try {
            return llamadaRABusiness.minNumLlamadasPorCarrierMesAnterior();
        } catch (BusinessException be) {
            logger.error(be.getMessage(), be);
            throw new InternalErrorException();
        }
    }
}
