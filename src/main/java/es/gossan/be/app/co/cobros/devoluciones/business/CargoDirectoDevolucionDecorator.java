package es.gossan.be.app.co.cobros.devoluciones.business;

import jakarta.annotation.PostConstruct;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import es.gossan.kernel.app.co.cobros.business.ICarteraCOBusiness;
import es.gossan.kernel.app.co.cobros.business.IIntroCarteraCOBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.core.utils.IUtilsMessages;
import es.gossan.kernel.system.param.business.IParamGSBusiness.Filters;
import es.gossan.common.dto.app.bi.facturacion.ErroresRecepcionCSBDTO;
import es.gossan.common.dto.app.co.cobros.CarteraCODTO;
import es.gossan.common.dto.app.co.cobros.DevolucionDTO;
import es.gossan.common.dto.app.co.cobros.IntroCarteraCODTO;
import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.app.gs.param.ParamGSDTO;
import es.gossan.common.lang.FinalKeyPropertiesEnum;

@Component("cargoDirectoDevolucionDecorator")
@Scope("prototype")
public class CargoDirectoDevolucionDecorator extends DevolucionAbstractDecorator {

    private static final Logger logger = LoggerFactory.getLogger(CargoDirectoDevolucionDecorator.class);

    @Autowired
    private ICarteraCOBusiness carteraCOBusiness;
    @Autowired
    private IIntroCarteraCOBusiness introCarteraCOBusiness;
    @Autowired
    private IUtilsMessages utilsMessages;

    private Double cargoPorDevolucion = null;

    @PostConstruct
    public void init() {
        try {
            cargarSeriesFacturacionListaNegra(FinalParamGSEnum.GESTIONDEUDA_CARGO_DIRECTO_SERIES_FACTURACION_LISTA_NEGRA);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        }
    }

    @Override
    protected ErroresRecepcionCSBDTO aplicarDevolucionDecorador(DevolucionDTO dto) throws BusinessException, RuleException, ApiException {
        ErroresRecepcionCSBDTO error = null;
        if (dto.getCartera() != null && dto.getCartera().getId() != null) {
            if (cargoPorDevolucion == null) {
                error = new ErroresRecepcionCSBDTO();
                error.setNombre(dto.getNombre());
                error.setCodigo(dto.getRefInterna());
                error.setDetalleError(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_DATA_RECEPCION_CSB_SEPA_CARGO_DIRECTO_ERR_CONFIG));

            } else {
                if (dto.getCartera() != null && dto.getCartera().getId() != null) {
                    CarteraCODTO c = new CarteraCODTO().setIdObject(dto.getCartera().getId());
                    c.setImpDebe(cargoPorDevolucion);
                    carteraCOBusiness.addCargo(c);
                    IntroCarteraCODTO ic = new IntroCarteraCODTO().setCodIntroCarteraObject(dto.getCartera().getId());
                    ic.setImpImporte(cargoPorDevolucion);
                    introCarteraCOBusiness.addCargo(ic);
                }
            }
        }
        return error;
    }

    @Override
    protected void cargarParametros(Filters paramFilters) {
        try {
            ParamGSDTO pdto = paramGSBusiness.obtenerParametro(FinalParamGSEnum.CARGO_DIRECTO_DEVOLUCION, paramFilters);
            if (pdto != null && !StringUtils.isBlank(pdto.getValor()))
                cargoPorDevolucion = Double.parseDouble(pdto.getValor());
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        }
    }
}
