package es.gossan.be.app.co.cobros.controllers;

import java.util.List;

import org.apache.commons.lang3.StringUtils;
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

import com.github.fge.jsonpatch.mergepatch.JsonMergePatch;

import es.gossan.be.core.BasicController;
import es.gossan.be.core.exceptions.http.ServiceUnavailableException;
import es.gossan.common.dto.app.bi.facturacion.FacturaBIDTO;
import es.gossan.common.dto.app.co.cobros.CambiarSistemaPagoDTO;
import es.gossan.common.dto.app.co.cobros.CarteraCODTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.co.cobros.business.ICarteraCOBusiness;
import es.gossan.kernel.app.co.cobros.mapper.CarteraCOMapper;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.error.management.ClassIdEnum;
import es.gossan.kernel.error.management.GenericErrorEnum;
import springfox.documentation.annotations.ApiIgnore;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.CO.CONTROLLER_CO_CARTERA)
public class ControllerCOCartera extends BasicController<CarteraCODTO, CarteraCOMapper, ICarteraCOBusiness> {

    private static Logger logger = LoggerFactory.getLogger(ControllerCOCartera.class);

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

    // === Ignores ===

    // obtenerTodos

    // obtenerPorID

    // search

    @ApiIgnore
    @Override
    public CarteraCODTO create(CarteraCODTO newParam) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public CarteraCODTO update(CarteraCODTO modifyParam) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public void delete(Long id) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public CarteraCODTO updatePatch(Long id, JsonMergePatch jsonMerge) {
        throw new ServiceUnavailableException();
    }

    // === Propios ===

    @GetMapping(path = "/deudaTotalCliente/{codCliente}")
    public Double deudaTotalCliente(@PathVariable long codCliente) {
        try {
            return getBusiness().deudaTotalCliente(new CarteraCODTO().setCodClienteObject(codCliente));
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @GetMapping(path = "/obtenerImporteClienteCartera/{codCliente}")
    public Double obtenerImporteClienteCartera(@PathVariable long codCliente) {
        try {
            return getBusiness().obtenerImporteClienteCartera(new CarteraCODTO().setCodClienteObject(codCliente));
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @GetMapping(path = "/existeEnCarteraPorNumFactInterno/{numFactInterno}")
    public Long existeEnCarteraPorNumFactInterno(@PathVariable long numFactInterno) {
        try {
            return getBusiness().existeEnCarteraPorNumFactInterno(new CarteraCODTO(new FacturaBIDTO(numFactInterno)));
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @PostMapping(path = "/findCSBExtraordinario")
    public List<CarteraCODTO> findCSBExtraordinario(@RequestBody CarteraCODTO dto) {
        try {
            return getBusiness().findCSBExtraordinario(dto);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @GetMapping(path = "/obtenerDatosPago/{numfactura}")
    public List<CarteraCODTO> obtenerDatosPago(@PathVariable long numfactura) {
        try {
            return getBusiness().obtenerDatosPago(new CarteraCODTO(new FacturaBIDTO(numfactura)));
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @PutMapping(path = "/updateCSBExtra")
    public void updateCSBExtra(@RequestBody List<CarteraCODTO> dtos) {
        try {
            getBusiness().updateCSBExtra(dtos);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @PutMapping(path = "/cambiarSistemaPago")
    public void cambiarSistemaPago(@RequestBody CambiarSistemaPagoDTO dto) {
        try {
            validate(dto);

            if (dto.getCartera() != null && !dto.getCartera().isEmpty()) {
                for (CarteraCODTO item : dto.getCartera()) {
                    item.setIndFormapago(dto.getIndFormaPago());
                    item.setTxtNumformatopago(dto.getTxtNumFormatoPago());
                    item.setCodCliente(dto.getCodCliente());
                    item.setTxtTitular(dto.getTitular());

                    getBusiness().cambiarSistemaPago(item);
                }
            }
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    private void validate(CambiarSistemaPagoDTO dto) throws ApiException {
        if (dto == null) {
            throw new ApiException(ClassIdEnum.CLASS_0016, GenericErrorEnum.ERROR_0001);
        }
        if (dto.getIndFormaPago() == null) {
            throw new ApiException(ClassIdEnum.CLASS_0016, GenericErrorEnum.ERROR_0002, "indFormaPago");
        }
        if (dto.getCodCliente() == null) {
            throw new ApiException(ClassIdEnum.CLASS_0016, GenericErrorEnum.ERROR_0002, "codCliente");
        }
        if (StringUtils.isBlank(dto.getTitular())) {
            throw new ApiException(ClassIdEnum.CLASS_0016, GenericErrorEnum.ERROR_0002, "titular");
        }
    }
}
