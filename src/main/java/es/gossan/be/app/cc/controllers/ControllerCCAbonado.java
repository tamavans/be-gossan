package es.gossan.be.app.cc.controllers;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.app.cc.abonados.business.CambiaAbonadosCCBusiness;
import es.gossan.be.app.cc.abonados.business.IAbonadoServicioCCBusiness;
import es.gossan.be.app.cc.abonados.business.IAbonadosCCBusiness;
import es.gossan.be.app.cc.abonados.mapper.AbonadosCCMapper;
import es.gossan.be.core.BasicController;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.cc.abonados.AbonadoPaqueteRelacionados;
import es.gossan.common.dto.app.cc.abonados.AbonadoServicioCCDTO;
import es.gossan.common.dto.app.cc.abonados.AbonadosCCDTO;
import es.gossan.common.dto.app.cc.abonados.CosteTotalPaqueteContratadoConsultaEnum;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.app.ra.tarificacion.PlanTarifRADTO;
import es.gossan.common.dto.security.DomainDTO;
import es.gossan.common.utils.BEURI;
import es.gossan.common.utils.formatters.GosFormatter;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.CC.CONTROLLER_CC_ABONADO)
public class ControllerCCAbonado extends BasicController<AbonadosCCDTO, AbonadosCCMapper, IAbonadosCCBusiness> {

    private Logger logger = Logger.getLogger(ControllerCCAbonado.class);

    @Autowired
    private IAbonadoServicioCCBusiness abonadoServicioCCBusiness;
    @Autowired
    private CambiaAbonadosCCBusiness cambiaAbonadosCCBusiness;

    @Override
    @Autowired
    public void setBusiness(IAbonadosCCBusiness abonadosCCBusiness) {
        super.setBusiness(abonadosCCBusiness);
    }

    @Override
    protected AbonadosCCDTO getObjectFor(Long id) {
        return new AbonadosCCDTO(id);
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

    @RequestMapping(path = "/{id}/{codSec}", method = RequestMethod.GET)
    public AbonadosCCDTO obtenerPorID(@PathVariable Long id, @PathVariable Long codSec) {
        try {
            return getBusiness().findById(new AbonadosCCDTO(id).addCodSec(codSec));
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @RequestMapping(path = "/desinstalar", method = RequestMethod.POST)
    public void desinstalar(@RequestBody AbonadosCCDTO dto) {
        try {
            getBusiness().desinstalar(dto);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @RequestMapping(path = "/instalar", method = RequestMethod.POST)
    public void instalar(@RequestBody AbonadosCCDTO dto) {
        try {
            getBusiness().instalar(dto);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @RequestMapping(path = "/bajaAbonado", method = RequestMethod.POST)
    public void bajaAbonado(@RequestBody AbonadosCCDTO dto) {
        try {
            getBusiness().bajaAbonado(dto);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @RequestMapping(path = "/modificarArticulosAbonados", method = RequestMethod.POST)
    public void modificarArticulosAbonados(@RequestBody AbonadosCCDTO dto) {
        try {
            getBusiness().modificarArticulosAbonados(dto);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @RequestMapping(path = "/actualizarAboandoIPTV", method = RequestMethod.POST)
    public void actualizarAboandoIPTV(@RequestBody AbonadosCCDTO dto) {
        try {
            getBusiness().actualizarAboandoIPTV(dto);
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @RequestMapping(path = "/asignarArticulosAbonado", method = RequestMethod.POST)
    public void asignarArticulosAbonado(@RequestBody AbonadosCCDTO dto) {
        try {
            getBusiness().asignarArticulosAbonado(dto);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @RequestMapping(path = "/anularBajaAbonado", method = RequestMethod.POST)
    public void anularBajaAbonado(@RequestBody AbonadosCCDTO dto) {
        try {
            getBusiness().anularBajaAbonado(dto);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @RequestMapping(path = "/rehabilitarAbonado", method = RequestMethod.POST)
    public void rehabilitarAbonado(@RequestBody AbonadosCCDTO dto) {
        try {
            getBusiness().rehabilitarAbonado(dto);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @RequestMapping(path = "/cambiarAbonadoCliente", method = RequestMethod.POST)
    public void cambiarAbonadoCliente(@RequestBody AbonadosCCDTO dto) {
        try {
            cambiaAbonadosCCBusiness.cambiarAbonadoCliente(dto);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @RequestMapping(path = "/cambiarAbonadoClienteMultiple", method = RequestMethod.POST)
    public void cambiarAbonadoCliente(@RequestBody List<AbonadosCCDTO> listaCambios) {

        if (listaCambios != null && !listaCambios.isEmpty()) {

            try {
                cambiaAbonadosCCBusiness.cambiarAbonadoCliente(listaCambios);
            } catch (RuleException re) {
                throw new UnprocessableEntity(re.getMessage());
            } catch (BusinessException ex) {
                logger.error(ex.getMessage(), ex);
                throw new InternalErrorException();
            } catch (ApiException ae) {
                throw new UnprocessableEntity(ae.getMessage(), ae);
            }

        }

    }

    @RequestMapping(path = "/costeTotalPaqueteContratado", method = RequestMethod.POST)
    public Double costeTotalPaqueteContratado(@RequestBody AbonadosCCDTO dto) {
        try {
            return getBusiness().costeTotalPaqueteContratado(dto);
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @RequestMapping(path = "/costeTotalPaqueteContratado/{consulta}", method = RequestMethod.POST)
    public Double costeTotalPaqueteContratado(@RequestBody AbonadosCCDTO dto, @PathVariable int consulta) {
        try {
            return getBusiness().costeTotalPaqueteContratado(dto, CosteTotalPaqueteContratadoConsultaEnum.fromValue(consulta));
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @RequestMapping(path = "/existeTxtTerminal/{txtTerminal}/{codCliente}", method = RequestMethod.GET)
    public Boolean existeTxtTerminal(@PathVariable String txtTerminal, @PathVariable Long codCliente) {
        return existeTxtTerminal(txtTerminal, codCliente, null);
    }

    @RequestMapping(path = "/existeTxtTerminal/{txtTerminal}/{codCliente}/excluded/{codAbonado}", method = RequestMethod.GET)
    public Boolean existeTxtTerminal(@PathVariable String txtTerminal, @PathVariable Long codCliente, @PathVariable Long codAbonado) {
        try {
            AbonadosCCDTO dto = new AbonadosCCDTO();
            dto.setTxtTerminal(txtTerminal);
            dto.setCliente(new ClienteCCDTO(codCliente));
            if (codAbonado != null)
                dto.setId(codAbonado);
            return getBusiness().existeTxtTerminal(dto);
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @RequestMapping(path = "/consultaSecEnBIAbonado/{codAbonado}", method = RequestMethod.GET)
    public Long consultaSecEnBIAbonado(@PathVariable long codAbonado) {
        try {
            return getBusiness().consultaSecEnBIAbonado(new AbonadosCCDTO(codAbonado));
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @RequestMapping(path = "/obtenerFecDesdeInicial/{codAbonado}", method = RequestMethod.GET)
    public Date obtenerFecDesdeInicial(@PathVariable long codAbonado) {
        try {
            return getBusiness().obtenerFecDesdeInicial(new AbonadosCCDTO(codAbonado));
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @RequestMapping(path = "/obtenerCodPassToken/{codAbonado}", method = RequestMethod.GET)
    public Long obtenerCodPassToken(@PathVariable long codAbonado) {
        try {
            return getBusiness().obtenerCodPassToken(new AbonadosCCDTO(codAbonado));
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @RequestMapping(path = "/consultaAbonadoVigenteFecBaja/{codAbonado}/{fecbaja}", method = RequestMethod.GET)
    public Long consultaAbonadoVigenteFecBaja(@PathVariable long codAbonado, @PathVariable String fecbaja) {
        try {
            AbonadosCCDTO dto = new AbonadosCCDTO(codAbonado);
            dto.setFecBaja(new SimpleDateFormat(GosFormatter.Date.URL_FORMAT).parse(fecbaja));
            return getBusiness().consultaAbonadoVigenteFecBaja(dto);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @RequestMapping(path = "/consultaVersionesAbonadoPostFecBaja/{codAbonado}/{fecbaja}", method = RequestMethod.GET)
    public Long consultaVersionesAbonadoPostFecBaja(@PathVariable long codAbonado, @PathVariable String fecbaja) {
        try {
            AbonadosCCDTO dto = new AbonadosCCDTO(codAbonado);
            dto.setFecBaja(new SimpleDateFormat(GosFormatter.Date.URL_FORMAT).parse(fecbaja));
            return getBusiness().consultaVersionesAbonadoPostFecBaja(dto);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @RequestMapping(path = "/getMinimalById/{codAbonado}", method = RequestMethod.GET)
    public AbonadosCCDTO getMinimalById(@PathVariable long codAbonado) {
        return getMinimalById(codAbonado, null);
    }

    @RequestMapping(path = "/getMinimalById/{codAbonado}/{codSec}", method = RequestMethod.GET)
    public AbonadosCCDTO getMinimalById(@PathVariable long codAbonado, @PathVariable Long codSec) {
        try {
            AbonadosCCDTO dto = new AbonadosCCDTO(codAbonado);
            dto.setCodSec(codSec);
            return getBusiness().getMinimalById(dto);
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @RequestMapping(path = "/minimalByFather/{fatherId}", method = RequestMethod.GET)
    public List<AbonadosCCDTO> getMinimalByFatherId(@PathVariable long fatherId) {
        try {
            return getBusiness().getMinimalByFatherId(new AbonadosCCDTO(fatherId));
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @RequestMapping(path = "/obtenerCodSec/{codAbonado}", method = RequestMethod.GET)
    public Long obtenerCodSec(@PathVariable long codAbonado) {
        try {
            return getBusiness().obtenerCodSec(new AbonadosCCDTO(codAbonado));
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @RequestMapping(path = "/avanced-search", method = RequestMethod.POST)
    public List<AbonadosCCDTO> findFineGranular(@RequestBody AbonadosCCDTO criteria) {
        return this.findFineGranular(criteria, false);
    }

    @RequestMapping(path = "/avanced-search/{showDescTarif}", method = RequestMethod.POST)
    public List<AbonadosCCDTO> findFineGranular(@RequestBody AbonadosCCDTO criteria, @PathVariable boolean showDescTarif) {
        try {
            return getBusiness().findFineGranular(criteria, showDescTarif);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @RequestMapping(path = "/find-basic", method = RequestMethod.POST)
    public List<AbonadosCCDTO> findBasic(@RequestBody AbonadosCCDTO criteria) {
        try {
            return getBusiness().findBasic(criteria);
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @RequestMapping(path = "/obtenerHistoricoAbonado/{codAbonado}", method = RequestMethod.GET)
    public List<AbonadosCCDTO> obtenerHistoricoAbonado(@PathVariable long codAbonado) {
        try {
            return getBusiness().obtenerHistoricoAbonado(new AbonadosCCDTO(codAbonado));
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @RequestMapping(path = "/obtenerAbonadosCombo/{codCliente}", method = RequestMethod.GET)
    public List<AbonadosCCDTO> obtenerAbonadosCombo(@PathVariable long codCliente) {
        return obtenerAbonadosCombo(codCliente, null);
    }

    @RequestMapping(path = "/obtenerAbonadosCombo/{codCliente}/{txtTerminal}", method = RequestMethod.GET)
    public List<AbonadosCCDTO> obtenerAbonadosCombo(@PathVariable long codCliente, @PathVariable String txtTerminal) {
        try {
            return getBusiness()
                    .obtenerAbonadosCombo(new AbonadosCCDTO().setClienteObject(new ClienteCCDTO(codCliente)).setTxtTerminalObject(txtTerminal));
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @RequestMapping(path = "/obtenerAbonadosPlantarifario/{codCliente}", method = RequestMethod.GET)
    public List<AbonadosCCDTO> obtenerAbonadosPlantarifario(@PathVariable long codCliente) throws BusinessException {
        try {
            return getBusiness().obtenerAbonadosPlantarifario(new AbonadosCCDTO().setClienteObject(new ClienteCCDTO(codCliente)));
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @RequestMapping(path = "/obtenerTodoServiciosOpcionales/{codAbonado}", method = RequestMethod.GET)
    public List<Long> obtenerTodoServiciosOpcionales(@PathVariable long codAbonado) throws BusinessException {
        try {
            return getBusiness().obtenerTodoServiciosOpcionales(new AbonadosCCDTO(codAbonado));
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @RequestMapping(path = "/descuentosAbonado/{codAbonado}/{codPlanTarif}", method = RequestMethod.GET)
    public List<String> descuentosAbonado(@PathVariable long codAbonado, @PathVariable String codPlanTarif) throws BusinessException {
        try {
            AbonadosCCDTO dto = new AbonadosCCDTO(codAbonado);
            dto.setPlanTarifario(new PlanTarifRADTO(codPlanTarif));
            return getBusiness().descuentosAbonado(dto);
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @RequestMapping(path = "/servicios/vigentes/{codAbonado}", method = RequestMethod.GET)
    public List<AbonadoServicioCCDTO> serviciosVigentesObligatoriosYOpcionales(@PathVariable long codAbonado) throws BusinessException {
        try {
            List<AbonadoServicioCCDTO> list = new ArrayList<>();

            List<AbonadoServicioCCDTO> servicioObligatorios = abonadoServicioCCBusiness
                    .findRequiredServices(new AbonadoServicioCCDTO(new AbonadosCCDTO(codAbonado)));
            if (servicioObligatorios != null && !servicioObligatorios.isEmpty()) {
                list.addAll(servicioObligatorios);
            }
            servicioObligatorios = null;

            List<AbonadoServicioCCDTO> servicioOpcionales = abonadoServicioCCBusiness
                    .obtenerServiciosVigentesAbonados(new AbonadoServicioCCDTO(new AbonadosCCDTO(codAbonado)));
            if (servicioOpcionales != null && !servicioOpcionales.isEmpty()) {
                list.addAll(servicioOpcionales);
            }
            servicioOpcionales = null;

            return list;
        } catch (RuleException | BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @RequestMapping(path = "/getChilds/{codAbonado}", method = RequestMethod.GET)
    public List<AbonadosCCDTO> getChilds(@PathVariable long codAbonado) throws BusinessException {
        try {
            return getBusiness().getChilds(new AbonadosCCDTO(codAbonado));
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @RequestMapping(path = "/lock-status", method = RequestMethod.PUT)
    public void lockStatus(@RequestBody AbonadosCCDTO dto) throws BusinessException, RuleException {
        try {
            getBusiness().lockStatus(dto);
        } catch (RuleException | BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @RequestMapping(path = "/unLock-status", method = RequestMethod.PUT)
    public void unLockStatus(@RequestBody AbonadosCCDTO dto) throws BusinessException, RuleException {
        try {
            getBusiness().unLockStatus(dto);
        } catch (RuleException | BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @RequestMapping(path = "/abonados-con-paquetes-relacinados", method = RequestMethod.POST)
    public List<AbonadoPaqueteRelacionados> abonadosConPaquetesRelacinados(@RequestBody AbonadosCCDTO dto) throws BusinessException {
        try {
            return getBusiness().abonadosConPaquetesRelacinados(dto);
        } catch (RuleException | BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @RequestMapping(path = "/{codAbonado}/with-dependencies", method = RequestMethod.GET)
    public AbonadosCCDTO findByIdWithServices(@PathVariable Long codAbonado) throws BusinessException, RuleException {
        try {
            return getBusiness().findByIdWithServices(new AbonadosCCDTO(codAbonado));
        } catch (RuleException | BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @RequestMapping(path = "/obtenerDominio/{codAbonado}", method = RequestMethod.GET)
    public DomainDTO obtenerDominio(@PathVariable Long codAbonado) throws BusinessException {
        try {
            Optional<DomainDTO> domainSubscriber = getBusiness().obtenerDominio(new AbonadosCCDTO(codAbonado));
            if (domainSubscriber.isPresent())
                return domainSubscriber.get();
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
        return null;
    }

    @RequestMapping(path = "/search-servicios-clientes", method = RequestMethod.POST)
    public List<AbonadosCCDTO> searchServiciosClientes(@RequestBody AbonadosCCDTO criteria) {
        try {
            return getBusiness().findServiciosClientes(criteria);
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @RequestMapping(path = "/search-by-ids-omv", method = RequestMethod.POST)
    public List<AbonadosCCDTO> findByListId4OMV(@RequestBody List<Long> subscriberIds) {
        try {
            return getBusiness().findByListId4OMV(subscriberIds);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

}
