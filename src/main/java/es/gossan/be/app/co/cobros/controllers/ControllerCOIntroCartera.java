package es.gossan.be.app.co.cobros.controllers;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.github.fge.jsonpatch.mergepatch.JsonMergePatch;

import es.gossan.be.core.BasicController;
import es.gossan.be.core.exceptions.http.ServiceUnavailableException;
import es.gossan.common.dto.app.bi.facturacion.FacturaBIDTO;
import es.gossan.common.dto.app.co.cobros.IntroCarteraCODTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.co.cobros.business.IIntroCarteraCOBusiness;
import es.gossan.kernel.app.co.cobros.mapper.IntroCarteraCOMapper;
import springfox.documentation.annotations.ApiIgnore;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.CO.CONTROLLER_CO_INTROCARTERA)
public class ControllerCOIntroCartera extends BasicController<IntroCarteraCODTO, IntroCarteraCOMapper, IIntroCarteraCOBusiness> {

    private static Logger logger = LoggerFactory.getLogger(ControllerCOIntroCartera.class);

    @Override
    @Autowired
    public void setBusiness(IIntroCarteraCOBusiness introCarteraCOBusiness) {
        super.setBusiness(introCarteraCOBusiness);
    }

    @Override
    protected IntroCarteraCODTO getObjectFor(Long id) {
        return IntroCarteraCODTO.builder().codIntroCartera(id).build();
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
    public IntroCarteraCODTO create(IntroCarteraCODTO newParam) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public IntroCarteraCODTO update(IntroCarteraCODTO modifyParam) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public void delete(Long id) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public IntroCarteraCODTO updatePatch(Long id, JsonMergePatch jsonMerge) {
        throw new ServiceUnavailableException();
    }

    // === Propios ===

    @GetMapping(path = "/obtenerDatosDesaplicarPago/{idFactura}")
    public List<IntroCarteraCODTO> obtenerDatosDesaplicarPago(@PathVariable Long idFactura) {
        try {
            return getBusiness().obtenerDatosDesaplicarPago(IntroCarteraCODTO.builder().factura(new FacturaBIDTO(idFactura)).build());
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @GetMapping(path = "/obtenerImporteIncidencia/{idIncidencia}")
    public List<Double> obtenerImporteIncidencia(@PathVariable Long idIncidencia) {
        try {
            IntroCarteraCODTO introCartera = new IntroCarteraCODTO();
            introCartera.setCodIncidencia(idIncidencia);
            return getBusiness().obtenerImporteIncidencia(introCartera);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }
}
