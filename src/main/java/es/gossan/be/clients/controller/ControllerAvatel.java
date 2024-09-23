package es.gossan.be.clients.controller;

import java.util.List;

import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.clients.avatel.IAvatelBusiness;
import es.gossan.be.clients.avatel.IAvatelDatosClientesAbonadosPorComercialBusiness;
import es.gossan.be.clients.avatel.dto.AvatelDatosClientesAbonadosPorComercialDTO;
import es.gossan.be.clients.avatel.dto.clientes.ClienteCCLiteDTO;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.utils.BEURI;
import springfox.documentation.annotations.ApiIgnore;

@ApiIgnore
@RestController
@Scope("prototype")
@RequestMapping(BEURI.GOSCLI.CONTROLLER_AVATEL)
public class ControllerAvatel {

    private static final Logger logger = LoggerFactory.getLogger(ControllerAvatel.class);

    @Autowired
    private IAvatelBusiness avatelBusiness;
    @Autowired
    private IAvatelDatosClientesAbonadosPorComercialBusiness avatelDatosClientesAbonadosPorComercialBusiness;

    @PostMapping(path = "/control-impagos-efectivo/{diasAntiguedad}/{fechaLimite}")
    public void controlImpagosEfectivo(@PathVariable int diasAntiguedad, @PathVariable String fechaLimite) {
        try {
            avatelBusiness.controlImpagosEfectivo(diasAntiguedad, fechaLimite);
        } catch (RuleException re) {
            logger.warn(re.getMessage(), re);
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @PostMapping(path = "/datos-clientes-abonados-comerciales")
    public List<ClienteCCLiteDTO> avatelDatosClientesAbonadosPorComerciales(@RequestBody AvatelDatosClientesAbonadosPorComercialDTO abonadoDTO)
            throws BusinessException {
        try {
            validarDatosEntrada(abonadoDTO);
            return avatelDatosClientesAbonadosPorComercialBusiness.findPorComercial(abonadoDTO);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    private void validarDatosEntrada(AvatelDatosClientesAbonadosPorComercialDTO abonadoDTO) throws BusinessException {

        // fechas desde y hasta
        if (abonadoDTO.getFecha() != null) {
            if (abonadoDTO.getFecha().getHasta() != null && abonadoDTO.getFecha().getHasta().before(abonadoDTO.getFecha().getDesde())) {
                throw new BusinessException("Error fecha Hasta < fechas Desde", "La fecha Hasta es anterior a la fecha Desde");
            } else if (abonadoDTO.getFecha().getDesde() != null && abonadoDTO.getFecha().getDesde().after(abonadoDTO.getFecha().getHasta())) {
                throw new BusinessException("Error fecha Desde < fechas Hasta", "La fecha Desde es anterior a la fecha Hasta");
            }

        }

        // página y numRegistros
        if (abonadoDTO.getPaginacion() != null) {
            if (abonadoDTO.getPaginacion().getPagina() != null && abonadoDTO.getPaginacion().getPagina().intValue() <= 0) {
                abonadoDTO.getPaginacion().setPagina(1);
            }

            if (abonadoDTO.getPaginacion().getNumResultados() != null && abonadoDTO.getPaginacion().getNumResultados().intValue() <= 0) {
                abonadoDTO.getPaginacion().setNumResultados(1);
            }
        }

    }
}