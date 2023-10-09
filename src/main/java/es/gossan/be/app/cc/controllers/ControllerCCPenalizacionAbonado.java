package es.gossan.be.app.cc.controllers;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.app.cc.abonados.business.IPenalizacionAbonadoCCBusiness;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.BadRequestException;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.cc.abonados.AbonadosCCDTO;
import es.gossan.common.dto.app.cc.abonados.PenalizacionAbonadoCCDTO;
import es.gossan.common.dto.app.cc.abonados.PenalizacionCCDTO;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.lang.FinalKeyPropertiesEnum;
import es.gossan.common.utils.IUtilsMessages;
import es.gossan.common.utils.formatters.GosFormatter;

@RestController
@Scope("prototype")
@RequestMapping("/app/cc/penalizacion-abonado")
public class ControllerCCPenalizacionAbonado {

    private static Logger logger = Logger.getLogger(ControllerCCPenalizacionAbonado.class);

    @Autowired
    private IPenalizacionAbonadoCCBusiness penalizacionAbonadoCCBusiness;

    @Autowired(required = true)
    protected IUtilsMessages utilsMessages;

    public ControllerCCPenalizacionAbonado() {
    }

    @RequestMapping(path = "/", method = RequestMethod.GET)
    public List<PenalizacionAbonadoCCDTO> obtenerTodos() {

        List<PenalizacionAbonadoCCDTO> list = null;
        try {
            list = penalizacionAbonadoCCBusiness.findAll(null);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
        return list;
    }

    @RequestMapping(path = "/{codAbonado}/{id}", method = RequestMethod.GET)
    public PenalizacionAbonadoCCDTO obtenerPorID(@PathVariable Long id, @PathVariable Long codAbonado) {
        try {
            PenalizacionAbonadoCCDTO pen = new PenalizacionAbonadoCCDTO(codAbonado);
            pen.setPenalizacion(new PenalizacionCCDTO(id));
            return penalizacionAbonadoCCBusiness.findById(pen);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @RequestMapping(path = "/search", method = RequestMethod.POST)
    public List<PenalizacionAbonadoCCDTO> search(@RequestBody PenalizacionAbonadoCCDTO dto) {
        try {
            return penalizacionAbonadoCCBusiness.find(dto);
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
    public PenalizacionAbonadoCCDTO create(@RequestBody PenalizacionAbonadoCCDTO newParam) {
        try {
            return penalizacionAbonadoCCBusiness.create(newParam);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @RequestMapping(path = "/", method = RequestMethod.PUT)
    public PenalizacionAbonadoCCDTO update(@RequestBody PenalizacionAbonadoCCDTO modifyParam) {

        try {
            return penalizacionAbonadoCCBusiness.modify(modifyParam);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @RequestMapping(path = "/{codAbonado}/{id}", method = RequestMethod.DELETE)
    public void delete(@PathVariable Long id, @PathVariable Long codAbonado) {
        try {
            PenalizacionAbonadoCCDTO pen = new PenalizacionAbonadoCCDTO(codAbonado);
            pen.setPenalizacion(new PenalizacionCCDTO(id));
            penalizacionAbonadoCCBusiness.delete(pen);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @RequestMapping(path = "/tiene-permanencia/{codCliente}/{codAbonado}/{fecha}", method = RequestMethod.GET)
    public PenalizacionAbonadoCCDTO tienePermanencia(@PathVariable long codCliente, @PathVariable long codAbonado, @PathVariable String fecha) {
        try {
            AbonadosCCDTO abonado = new AbonadosCCDTO(codAbonado);
            abonado.setCliente(new ClienteCCDTO(codCliente));
            try {
                abonado.setFecBaja(new SimpleDateFormat(GosFormatter.Date.URL_FORMAT).parse(fecha));
            } catch (Exception ex) {
                throw new BadRequestException();
            }
            PenalizacionAbonadoCCDTO penalizacion = new PenalizacionAbonadoCCDTO(abonado.getId());
            List<PenalizacionAbonadoCCDTO> list = penalizacionAbonadoCCBusiness.find(penalizacion);
            if (list != null && !list.isEmpty()) {
                penalizacion = list.get(0);

                if (!abonado.getFecBaja().before(penalizacion.getFecDesde())) {

                    penalizacion.setCodCliente(abonado.getCliente().getId());
                    abonado.setPenalizacion(penalizacion);
                    Long dias = penalizacionAbonadoCCBusiness.diasRestantePenalizacion(penalizacion, abonado.getFecBaja());
                    if (dias != null && dias > 0) {
                        return penalizacion;
                    }
                }
            }
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
        return null;
    }

    @RequestMapping(path = "/calcular-importe-penalizacion/{fecha}", method = RequestMethod.POST)
    Double calcularImportePenalizacion(@RequestBody PenalizacionAbonadoCCDTO dto, @PathVariable String fecha) {
        try {
            return penalizacionAbonadoCCBusiness.calcularImportePenalizacion(dto, new SimpleDateFormat(GosFormatter.Date.URL_FORMAT).parse(fecha));
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (ParseException e) {
            throw new UnprocessableEntity(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_DATE));
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @RequestMapping(path = "/calcular-importe-penalizacion-sin-impuestos/{fecha}", method = RequestMethod.POST)
    Double calcularImportePenalizacionSinImpuestos(@RequestBody PenalizacionAbonadoCCDTO dto, @PathVariable String fecha) {
        try {
            return penalizacionAbonadoCCBusiness.calcularImportePenalizacionSinImpuestos(dto,
                    new SimpleDateFormat(GosFormatter.Date.URL_FORMAT).parse(fecha));
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (ParseException e) {
            throw new UnprocessableEntity(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_DATE));
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @RequestMapping(path = "/calcular-fecha-fin-penalizacion", method = RequestMethod.POST)
    Date calcularFechaFinPenalizacion(@RequestBody PenalizacionAbonadoCCDTO dto) {
        try {
            return penalizacionAbonadoCCBusiness.calcularFechaFinPenalizacion(dto);
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @RequestMapping(path = "/dias-restante-penalizacion/{fecha}", method = RequestMethod.POST)
    Long diasRestantePenalizacion(@RequestBody PenalizacionAbonadoCCDTO dto, @PathVariable String fecha) {
        try {
            return penalizacionAbonadoCCBusiness.diasRestantePenalizacion(dto, new SimpleDateFormat(GosFormatter.Date.URL_FORMAT).parse(fecha));
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (ParseException e) {
            throw new UnprocessableEntity(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_DATE));
        }
    }

}
