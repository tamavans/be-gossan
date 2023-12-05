package es.gossan.be.app.co.cobros.controllers;

import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.app.co.cobros.business.ICarteraCOBusiness;
import es.gossan.be.app.co.cobros.mapper.CarteraCOMapper;
import es.gossan.be.core.BasicController;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessErrorCode;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.bi.facturacion.FacturaBIDTO;
import es.gossan.common.dto.app.co.cobros.CambiarSistemaPagoDTO;
import es.gossan.common.dto.app.co.cobros.CarteraCODTO;
import es.gossan.common.utils.BEURI;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.CO.CONTROLLER_CO_CARTERA)
public class ControllerCOCartera extends BasicController<CarteraCODTO, CarteraCOMapper, ICarteraCOBusiness> {

    private static Logger logger = Logger.getLogger(ControllerCOCartera.class);

    @Override
    @Autowired
    public void setBusiness(ICarteraCOBusiness carteraCOBusiness) {
        super.setBusiness(carteraCOBusiness);
    }

    @Override
    protected CarteraCODTO getObjectFor(Long id) {
        return new CarteraCODTO(id);
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

    @PutMapping(path = "/updateCSBExtra")
    public void updateCSBExtra(@RequestBody List<CarteraCODTO> dtos) {
        try {
            getBusiness().updateCSBExtra(dtos);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @GetMapping(path = "/deudaTotalCliente/{codCliente}")
    public Double deudaTotalCliente(@PathVariable long codCliente) {
        try {
            return getBusiness().deudaTotalCliente(new CarteraCODTO().setCodClienteObject(codCliente));
        } catch (Exception e) {
            getLogger().error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }

    @GetMapping(path = "/obtenerImporteClienteCartera/{codCliente}")
    public Double obtenerImporteClienteCartera(@PathVariable long codCliente) {
        try {
            return getBusiness().obtenerImporteClienteCartera(new CarteraCODTO().setCodClienteObject(codCliente));
        } catch (Exception e) {
            getLogger().error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }

    @GetMapping(path = "/existeEnCarteraPorNumFactInterno/{numFactInterno}")
    public Long existeEnCarteraPorNumFactInterno(@PathVariable long numFactInterno) {
        try {
            return getBusiness().existeEnCarteraPorNumFactInterno(new CarteraCODTO(new FacturaBIDTO(numFactInterno)));
        } catch (Exception e) {
            getLogger().error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }

    @PostMapping(path = "/findCSBExtraordinario")
    public List<CarteraCODTO> findCSBExtraordinario(@RequestBody CarteraCODTO dto) {
        try {
            return getBusiness().findCSBExtraordinario(dto);
        } catch (Exception e) {
            getLogger().error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }

    @GetMapping(path = "/obtenerDatosPago/{numfactura}")
    public List<CarteraCODTO> obtenerDatosPago(@PathVariable long numfactura) {
        try {
            return getBusiness().obtenerDatosPago(new CarteraCODTO(new FacturaBIDTO(numfactura)));
        } catch (Exception e) {
            getLogger().error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }

    @PutMapping(path = "/cambiarSistemaPago")
    public void cambiarSistemaPago(@RequestBody CambiarSistemaPagoDTO dto) {
        try {
            if (dto == null || dto.getIndFormaPago() == null || dto.getCodCliente() == null || StringUtils.isBlank(dto.getTitular())) {
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), "Faltan datos obligatorios");
            }

            if (dto.getCartera() != null && !dto.getCartera().isEmpty()) {
                for (CarteraCODTO item : dto.getCartera()) {
                    item.setIndFormapago(dto.getIndFormaPago());
                    item.setTxtNumformatopago(dto.getTxtNumFormatoPago());
                    item.setCodCliente(dto.getCodCliente());
                    item.setTxtTitular(dto.getTitular());

                    getBusiness().cambiarSistemaPago(item);
                }
            }
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception e) {
            getLogger().error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }

}
