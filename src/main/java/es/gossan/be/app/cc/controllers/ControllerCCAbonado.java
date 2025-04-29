package es.gossan.be.app.cc.controllers;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.core.BasicController;
import es.gossan.common.dto.app.cc.abonados.AbonadoArticuloCCDTO;
import es.gossan.common.dto.app.cc.abonados.AbonadoPaqueteRelacionados;
import es.gossan.common.dto.app.cc.abonados.AbonadoServicioCCDTO;
import es.gossan.common.dto.app.cc.abonados.AbonadosCCDTO;
import es.gossan.common.dto.app.cc.abonados.CosteTotalPaqueteContratadoConsultaEnum;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.app.ra.tarificacion.PlanTarifRADTO;
import es.gossan.common.dto.security.DomainDTO;
import es.gossan.common.utils.BEURI;
import es.gossan.common.utils.Constantes;
import es.gossan.kernel.app.cc.abonados.business.IAbonadoArticuloCCBusiness;
import es.gossan.kernel.app.cc.abonados.business.IAbonadoServicioCCBusiness;
import es.gossan.kernel.app.cc.abonados.business.IAbonadosCCBusiness;
import es.gossan.kernel.app.cc.abonados.business.ICambiarAbonadosCCBusiness;
import es.gossan.kernel.app.cc.abonados.mapper.AbonadosCCMapper;
import es.gossan.kernel.app.cc.clientes.business.IClienteCCBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.error.management.ClassIdEnum;
import es.gossan.kernel.error.management.GenericErrorEnum;
import io.swagger.annotations.ApiOperation;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.CC.CONTROLLER_CC_ABONADO)
public class ControllerCCAbonado extends BasicController<AbonadosCCDTO, AbonadosCCMapper, IAbonadosCCBusiness> {

    private Logger logger = LoggerFactory.getLogger(ControllerCCAbonado.class);

    @Autowired
    private IAbonadoServicioCCBusiness abonadoServicioCCBusiness;
    @Autowired
    private ICambiarAbonadosCCBusiness cambiarAbonadosCCBusiness;
    @Autowired
    private IAbonadoArticuloCCBusiness abonadoArticuloCCBusiness;
    @Autowired
    private IClienteCCBusiness clienteCCBusiness;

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

    @GetMapping(path = "/{id}/{codSec}")
    public AbonadosCCDTO obtenerPorID(@PathVariable Long id, @PathVariable Long codSec) {
        try {
            return getBusiness().findById(new AbonadosCCDTO(id).addCodSec(codSec));
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @PostMapping(path = "/desinstalar")
    public void desinstalar(@RequestBody AbonadosCCDTO dto) {
        try {
            getBusiness().desinstalar(dto);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @PostMapping(path = "/instalar")
    public void instalar(@RequestBody AbonadosCCDTO dto) {
        try {
            getBusiness().instalar(dto);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @PostMapping(path = "/bajaAbonado")
    public void bajaAbonado(@RequestBody AbonadosCCDTO dto) {
        try {
            getBusiness().bajaAbonado(dto);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    /**
     * @deprecated Utilizar los end-point de creación y edición de abonados.
     */
    @PostMapping(path = "/modificarArticulosAbonados")
    @Deprecated(forRemoval = true, since = "22/04/2024")
    @ApiOperation(value = "Este end-point está marcado como obsoleto, utilizar los end-point de creación y edición de abonados.")
    public void modificarArticulosAbonados(@RequestBody AbonadosCCDTO dto) {
        try {
            if (dto == null)
                throw new ApiException(ClassIdEnum.CLASS_0011, GenericErrorEnum.ERROR_0001);

            if (dto.getArticulos() != null && !dto.getArticulos().isEmpty()) {

                if (dto.getId() == null)
                    throw new ApiException(ClassIdEnum.CLASS_0011, GenericErrorEnum.ERROR_0002, "id");

                AbonadosCCDTO abonado = getBusiness().findById(new AbonadosCCDTO(dto.getId()));

                abonado.setArticulos(dto.getArticulos());

                for (AbonadoArticuloCCDTO abonadoArticuloLoop : abonado.getArticulos()) {

                    abonadoArticuloLoop.setAbonado(abonado);

                    if (abonadoArticuloLoop.isBaja()) {
                        abonadoArticuloCCBusiness.delete(abonadoArticuloLoop);
                    } else if (abonadoArticuloLoop.getId() == null)
                        abonadoArticuloCCBusiness.create(abonadoArticuloLoop);
                    else
                        abonadoArticuloCCBusiness.modify(abonadoArticuloLoop);
                }
            }
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @PostMapping(path = "/actualizarAboandoIPTV")
    public void actualizarAboandoIPTV(@RequestBody AbonadosCCDTO dto) {
        try {
            getBusiness().actualizarAboandoIPTV(dto);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    /**
     * @deprecated Utilizar los end-point de creación y edición de abonados.
     */
    @PostMapping(path = "/asignarArticulosAbonado")
    @Deprecated(forRemoval = true, since = "22/04/2024")
    @ApiOperation(value = "Este end-point está marcado como obsoleto, utilizar los end-point de creación y edición de abonados.")
    public void asignarArticulosAbonado(@RequestBody AbonadosCCDTO dto) {
        try {
            if (dto == null)
                throw new ApiException(ClassIdEnum.CLASS_0011, GenericErrorEnum.ERROR_0001);

            if (dto.getArticulos() != null && !dto.getArticulos().isEmpty()) {

                if (dto.getId() == null)
                    throw new ApiException(ClassIdEnum.CLASS_0011, GenericErrorEnum.ERROR_0002, "id");

                AbonadosCCDTO abonado = getBusiness().findById(new AbonadosCCDTO(dto.getId()));

                abonado.setArticulos(dto.getArticulos());

                for (AbonadoArticuloCCDTO abonadoArticuloLoop : abonado.getArticulos()) {

                    abonadoArticuloLoop.setAbonado(abonado);

                    abonadoArticuloCCBusiness.create(abonadoArticuloLoop);
                }
            }
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @PostMapping(path = "/anularBajaAbonado")
    public void anularBajaAbonado(@RequestBody AbonadosCCDTO dto) {
        try {
            getBusiness().anularBajaAbonado(dto);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @PostMapping(path = "/rehabilitarAbonado")
    public void rehabilitarAbonado(@RequestBody AbonadosCCDTO dto) {
        try {
            getBusiness().rehabilitarAbonado(dto);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @PostMapping(path = "/cambiarAbonadoCliente")
    public void cambiarAbonadoCliente(@RequestBody AbonadosCCDTO dto) {
        try {
            cambiarAbonadosCCBusiness.cambiarAbonadoCliente(dto);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @PostMapping(path = "/cambiarAbonadoClienteMultiple")
    public void cambiarAbonadoCliente(@RequestBody List<AbonadosCCDTO> listaCambios) {
        try {
            if (listaCambios != null && !listaCambios.isEmpty()) {
                cambiarAbonadosCCBusiness.cambiarAbonadoCliente(listaCambios);
            }
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @PostMapping(path = "/costeTotalPaqueteContratado")
    public Double costeTotalPaqueteContratado(@RequestBody AbonadosCCDTO dto) {
        try {
            return getBusiness().costeTotalPaqueteContratado(dto);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @PostMapping(path = "/costeTotalPaqueteContratado/{consulta}")
    public Double costeTotalPaqueteContratado(@RequestBody AbonadosCCDTO dto, @PathVariable int consulta) {
        try {
            return getBusiness().costeTotalPaqueteContratado(dto, CosteTotalPaqueteContratadoConsultaEnum.fromValue(consulta));
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @GetMapping(path = "/existeTxtTerminal/{txtTerminal}/{codCliente}")
    public Boolean existeTxtTerminal(@PathVariable String txtTerminal, @PathVariable Long codCliente) {
        return existeTxtTerminal(txtTerminal, codCliente, null);
    }

    @GetMapping(path = "/existeTxtTerminal/{txtTerminal}/{codCliente}/excluded/{codAbonado}")
    public Boolean existeTxtTerminal(@PathVariable String txtTerminal, @PathVariable Long codCliente, @PathVariable Long codAbonado) {
        try {
            AbonadosCCDTO dto = new AbonadosCCDTO();
            dto.setTxtTerminal(txtTerminal);
            dto.setCliente(new ClienteCCDTO(codCliente));
            if (codAbonado != null)
                dto.setId(codAbonado);
            return getBusiness().existeTxtTerminal(dto);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @GetMapping(path = "/consultaSecEnBIAbonado/{codAbonado}")
    public Long consultaSecEnBIAbonado(@PathVariable long codAbonado) {
        try {
            return getBusiness().consultaSecEnBIAbonado(new AbonadosCCDTO(codAbonado));
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @GetMapping(path = "/obtenerFecDesdeInicial/{codAbonado}")
    public Date obtenerFecDesdeInicial(@PathVariable long codAbonado) {
        try {
            return getBusiness().obtenerFecDesdeInicial(new AbonadosCCDTO(codAbonado));
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @GetMapping(path = "/consultaAbonadoVigenteFecBaja/{codAbonado}/{fecbaja}")
    public Long consultaAbonadoVigenteFecBaja(@PathVariable long codAbonado, @PathVariable String fecbaja) {
        try {
            AbonadosCCDTO dto = new AbonadosCCDTO(codAbonado);
            dto.setFecBaja(new SimpleDateFormat(Constantes.DateFormat.EU_DATE_COMPACT).parse(fecbaja));
            return getBusiness().consultaAbonadoVigenteFecBaja(dto);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @GetMapping(path = "/consultaVersionesAbonadoPostFecBaja/{codAbonado}/{fecbaja}")
    public Long consultaVersionesAbonadoPostFecBaja(@PathVariable long codAbonado, @PathVariable String fecbaja) {
        try {
            AbonadosCCDTO dto = new AbonadosCCDTO(codAbonado);
            dto.setFecBaja(new SimpleDateFormat(Constantes.DateFormat.EU_DATE_COMPACT).parse(fecbaja));
            return getBusiness().consultaVersionesAbonadoPostFecBaja(dto);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @GetMapping(path = "/getMinimalById/{codAbonado}")
    public AbonadosCCDTO getMinimalById(@PathVariable long codAbonado) {
        try {
            return getMinimalById(codAbonado, null);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @GetMapping(path = "/getMinimalById/{codAbonado}/{codSec}")
    public AbonadosCCDTO getMinimalById(@PathVariable long codAbonado, @PathVariable Long codSec) {
        try {
            AbonadosCCDTO dto = new AbonadosCCDTO(codAbonado);
            dto.setCodSec(codSec);
            return getBusiness().getMinimalById(dto);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @GetMapping(path = "/minimalByFather/{fatherId}")
    public List<AbonadosCCDTO> getMinimalByFatherId(@PathVariable long fatherId) {
        try {
            return getBusiness().getMinimalByFatherId(new AbonadosCCDTO(fatherId));
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @GetMapping(path = "/obtenerCodSec/{codAbonado}")
    public Long obtenerCodSec(@PathVariable long codAbonado) {
        try {
            return getBusiness().obtenerCodSec(new AbonadosCCDTO(codAbonado));
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @PostMapping(path = "/avanced-search")
    public List<AbonadosCCDTO> findFineGranular(@RequestBody AbonadosCCDTO criteria) {
        return this.findFineGranular(criteria, false);
    }

    @PostMapping(path = "/avanced-search/{showDescTarif}")
    public List<AbonadosCCDTO> findFineGranular(@RequestBody AbonadosCCDTO criteria, @PathVariable boolean showDescTarif) {
        try {
            return getBusiness().findFineGranular(criteria, showDescTarif);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @PostMapping(path = "/find-basic")
    public List<AbonadosCCDTO> findBasic(@RequestBody AbonadosCCDTO criteria) {
        try {
            return getBusiness().findBasic(criteria);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @GetMapping(path = "/obtenerHistoricoAbonado/{codAbonado}")
    public List<AbonadosCCDTO> obtenerHistoricoAbonado(@PathVariable long codAbonado) {
        try {
            return getBusiness().obtenerHistoricoAbonado(new AbonadosCCDTO(codAbonado));
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @GetMapping(path = "/obtenerAbonadosCombo/{codCliente}")
    public List<AbonadosCCDTO> obtenerAbonadosCombo(@PathVariable long codCliente) {
        try {
            return obtenerAbonadosCombo(codCliente, null);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @GetMapping(path = "/obtenerAbonadosCombo/{codCliente}/{txtTerminal}")
    public List<AbonadosCCDTO> obtenerAbonadosCombo(@PathVariable long codCliente, @PathVariable String txtTerminal) {
        try {
            return getBusiness()
                    .obtenerAbonadosCombo(new AbonadosCCDTO().setClienteObject(new ClienteCCDTO(codCliente)).setTxtTerminalObject(txtTerminal));
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @GetMapping(path = "/obtenerAbonadosPlantarifario/{codCliente}")
    public List<AbonadosCCDTO> obtenerAbonadosPlantarifario(@PathVariable long codCliente) throws BusinessException {
        try {
            return getBusiness().obtenerAbonadosPlantarifario(new AbonadosCCDTO().setClienteObject(new ClienteCCDTO(codCliente)));
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @GetMapping(path = "/obtenerTodoServiciosOpcionales/{codAbonado}")
    public List<Long> obtenerTodoServiciosOpcionales(@PathVariable long codAbonado) throws BusinessException {
        try {
            return getBusiness().obtenerTodoServiciosOpcionales(new AbonadosCCDTO(codAbonado));
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @GetMapping(path = "/descuentosAbonado/{codAbonado}/{codPlanTarif}")
    public List<String> descuentosAbonado(@PathVariable long codAbonado, @PathVariable String codPlanTarif) throws BusinessException {
        try {
            AbonadosCCDTO dto = new AbonadosCCDTO(codAbonado);
            dto.setPlanTarifario(new PlanTarifRADTO(codPlanTarif));
            return getBusiness().descuentosAbonado(dto);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @GetMapping(path = "/servicios/vigentes/{codAbonado}")
    public List<AbonadoServicioCCDTO> serviciosVigentesObligatoriosYOpcionales(@PathVariable long codAbonado) throws BusinessException {
        try {
            List<AbonadoServicioCCDTO> list = new ArrayList<>();

            List<AbonadoServicioCCDTO> servicioObligatorios = abonadoServicioCCBusiness
                    .findRequiredServices(new AbonadoServicioCCDTO(new AbonadosCCDTO(codAbonado)));
            if (servicioObligatorios != null && !servicioObligatorios.isEmpty()) {
                list.addAll(servicioObligatorios);
            }

            List<AbonadoServicioCCDTO> servicioOpcionales = abonadoServicioCCBusiness
                    .obtenerServiciosVigentesAbonados(new AbonadoServicioCCDTO(new AbonadosCCDTO(codAbonado)));
            if (servicioOpcionales != null && !servicioOpcionales.isEmpty()) {
                list.addAll(servicioOpcionales);
            }

            return list;
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @GetMapping(path = "/getChilds/{codAbonado}")
    public List<AbonadosCCDTO> getChilds(@PathVariable long codAbonado) throws BusinessException {
        try {
            return getBusiness().getChilds(new AbonadosCCDTO(codAbonado));
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @PutMapping(path = "/lock-status")
    public void lockStatus(@RequestBody AbonadosCCDTO dto) throws BusinessException, RuleException {
        try {
            getBusiness().lockStatus(dto);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @PutMapping(path = "/unLock-status")
    public void unLockStatus(@RequestBody AbonadosCCDTO dto) throws BusinessException, RuleException {
        try {
            getBusiness().unLockStatus(dto);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @PostMapping(path = "/abonados-con-paquetes-relacinados")
    public List<AbonadoPaqueteRelacionados> abonadosConPaquetesRelacinados(@RequestBody AbonadosCCDTO dto) throws BusinessException {
        try {
            return getBusiness().abonadosConPaquetesRelacinados(dto);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @GetMapping(path = "/{codAbonado}/with-dependencies")
    public AbonadosCCDTO findByIdWithServices(@PathVariable Long codAbonado) throws BusinessException, RuleException {
        try {
            return getBusiness().findByIdWithServices(new AbonadosCCDTO(codAbonado));
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @GetMapping(path = "/obtenerDominio/{codAbonado}")
    public DomainDTO obtenerDominio(@PathVariable Long codAbonado) throws BusinessException {
        try {
            Optional<DomainDTO> domainSubscriber = getBusiness().obtenerDominio(new AbonadosCCDTO(codAbonado));

            return domainSubscriber.get();
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @PostMapping(path = "/search-servicios-clientes")
    public List<AbonadosCCDTO> searchServiciosClientes(@RequestBody AbonadosCCDTO criteria) {
        try {
            return getBusiness().findServiciosClientes(criteria);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @PostMapping(path = "/search-by-ids-omv")
    public List<AbonadosCCDTO> findByListId4OMV(@RequestBody List<Long> subscriberIds) {
        try {
            return getBusiness().findByListId4OMV(subscriberIds);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @Override
    protected void beforeCreateBusiness(AbonadosCCDTO dto) throws BusinessException, RuleException, ApiException {
        ClienteCCDTO cliente = clienteCCBusiness.findById(dto.getCliente());

        // Chema indica que los abonados tienen que tener el mismo ciclo que el cliente.
        dto.setCiclo(cliente.getCiclo());
    }

}
