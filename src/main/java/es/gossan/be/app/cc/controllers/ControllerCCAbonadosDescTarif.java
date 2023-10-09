package es.gossan.be.app.cc.controllers;

import java.util.List;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.app.cc.abonados.business.IAbonadosDescTarifCCBusiness;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.cc.abonados.AbonadosCCDTO;
import es.gossan.common.dto.app.cc.abonados.AbonadosDescTarifCCDTO;
import es.gossan.common.dto.app.ra.tarificacion.PatDescuLlamMKRADTO;
import es.gossan.common.utils.BEURI;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.CC.CONTROLLER_CC_ABONADOSDESCTARIF)
public class ControllerCCAbonadosDescTarif {

    private static Logger logger = Logger.getLogger(ControllerCCAbonadosDescTarif.class);

    @Autowired
    private IAbonadosDescTarifCCBusiness abonadosDescTarifCCBusiness;

    @RequestMapping(path = "/search", method = RequestMethod.POST)
    public List<AbonadosDescTarifCCDTO> search(@RequestBody AbonadosDescTarifCCDTO dto) {
        try {
            return abonadosDescTarifCCBusiness.find(dto);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @RequestMapping(path = "/", method = RequestMethod.POST)
    public AbonadosDescTarifCCDTO create(@RequestBody AbonadosDescTarifCCDTO newParam) {
        try {
            return abonadosDescTarifCCBusiness.create(newParam);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @RequestMapping(path = "/{codAbonado}/{codSec}/{codDescuento}", method = RequestMethod.DELETE)
    public void delete(@PathVariable Long codAbonado, @PathVariable Long codSec, @PathVariable Long codDescuento) {
        try {
            AbonadosDescTarifCCDTO dto = new AbonadosDescTarifCCDTO();
            dto.setAbonado(new AbonadosCCDTO(codAbonado));
            dto.getAbonado().setCodSec(codSec);
            dto.setDescuento(new PatDescuLlamMKRADTO(codDescuento, null));
            abonadosDescTarifCCBusiness.delete(dto);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @RequestMapping(path = "/descuentosPorFechas", method = RequestMethod.POST)
    public List<Long> descuentosPorFechas(@RequestBody AbonadosDescTarifCCDTO dto) {
        try {
            return abonadosDescTarifCCBusiness.descuentosPorFechas(dto);
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }
}
