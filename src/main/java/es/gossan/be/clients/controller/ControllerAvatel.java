package es.gossan.be.clients.controller;

import java.util.List;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.clients.avatel.IAvatelBusiness;
import es.gossan.be.clients.avatel.IAvatelDatosClientesAbonadosPorComercialBusiness;
import es.gossan.be.clients.avatel.dto.AvatelDatosClientesAbonadosPorComercialDTO;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.utils.BEURI;
import springfox.documentation.annotations.ApiIgnore;

@ApiIgnore
@RestController
@Scope("prototype")
@RequestMapping(BEURI.GOSCLI.CONTROLLER_AVATEL)
public class ControllerAvatel {

    private static final Logger logger = Logger.getLogger(ControllerAvatel.class);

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
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @GetMapping(path = "/datos-clientes-abonados-por-comercial/{codComercial}")
    public List<ClienteCCDTO> avatelDatosClientesAbonadosPorComercialDTO(@PathVariable Long codComercial) {
        try {
            AvatelDatosClientesAbonadosPorComercialDTO avatelDatosClientesAbonadosPorComercial = new AvatelDatosClientesAbonadosPorComercialDTO();
            avatelDatosClientesAbonadosPorComercial.setCodComercial(codComercial);
            return avatelDatosClientesAbonadosPorComercialBusiness.findPorComercial(avatelDatosClientesAbonadosPorComercial);
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }
}