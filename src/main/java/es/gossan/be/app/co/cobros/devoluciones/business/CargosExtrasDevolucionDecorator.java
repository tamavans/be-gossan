package es.gossan.be.app.co.cobros.devoluciones.business;

import java.util.Date;

import javax.annotation.PostConstruct;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import es.gossan.be.app.bi.facturacion.business.ICargosBIBusiness;
import es.gossan.be.app.bi.facturacion.business.IFacturaBIBusiness;
import es.gossan.be.app.bi.facturacion.business.IPeriodosBIBusiness;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.system.param.business.IParamGSBusiness;
import es.gossan.common.dto.app.bi.facturacion.CargosBIDTO;
import es.gossan.common.dto.app.bi.facturacion.ConceptosBIDTO;
import es.gossan.common.dto.app.bi.facturacion.ErroresRecepcionCSBDTO;
import es.gossan.common.dto.app.bi.facturacion.FacturaBIDTO;
import es.gossan.common.dto.app.bi.facturacion.PeriodosBIDTO;
import es.gossan.common.dto.app.co.cobros.DevolucionDTO;
import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.app.gs.param.ParamGSDTO;
import es.gossan.common.lang.FinalKeyPropertiesEnum;
import es.gossan.common.utils.IUtilsMessages;

@Component("cargosExtrasDevolucionDecorator")
@Scope("prototype")
public class CargosExtrasDevolucionDecorator extends DevolucionAbstractDecorator {

    private static final Logger logger = Logger.getLogger(CargosExtrasDevolucionDecorator.class);

    @Autowired
    private IParamGSBusiness paramGSBusiness;
    @Autowired
    private IPeriodosBIBusiness periodosBIBusiness;
    @Autowired
    private IFacturaBIBusiness facturaBIBusiness;
    @Autowired
    private ICargosBIBusiness cargosBIBusiness;
    @Autowired
    private IUtilsMessages utilsMessages;

    private Long codConcepto = null;
    private Double importe = null;
    private boolean recuperarPeridoFactura = false;

    @PostConstruct
    public void init() {
        try {
            ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.IMPPORTE_CARGO_GESTION_DEV_N19);
            if (param != null && !StringUtils.isBlank(param.getValor()))
                importe = Double.parseDouble(StringUtils.replace(param.getValor(), ",", "."));

            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.COD_CONCEPTO_DEV_N19);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                codConcepto = Long.parseLong(StringUtils.trim(param.getValor()));
            }
            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.GESTION_DEV_PERIODO_FACTURA);
            recuperarPeridoFactura = param != null && !StringUtils.isBlank(param.getValor());

        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        }
    }

    @Override
    protected ErroresRecepcionCSBDTO aplicarDevolucionDecorador(DevolucionDTO dto) throws BusinessException, RuleException, ApiException {

        if (importe == null) {
            ErroresRecepcionCSBDTO error = new ErroresRecepcionCSBDTO();
            error.setNombre(dto.getNombre());
            error.setCodigo(dto.getRefInterna());
            error.setDetalleError(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_DATA_RECEPCION_CSB_SEPA_CARGO_EXTRA_ERR_IMPORTE));
            logger.error(new StringBuilder("Error al aplicar el cargo Extra: no existe el importe").append(dto.getRefInterna()));
            return error;
        }
        if (codConcepto == null) {
            ErroresRecepcionCSBDTO error = new ErroresRecepcionCSBDTO();
            error.setNombre(dto.getNombre());
            error.setCodigo(dto.getRefInterna());
            error.setDetalleError(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_DATA_RECEPCION_CSB_SEPA_CARGO_EXTRA_ERR_CONCEPTO));
            logger.error(new StringBuilder("Error al aplicar el cargo Extra: no existe concepto").append(dto.getRefInterna()));
            return error;
        }

        if (dto.getCartera() != null && dto.getCartera().getId() != null) {
            PeriodosBIDTO periodo = null;
            if (recuperarPeridoFactura && dto.getCartera().getFactura() != null && dto.getCartera().getFactura().getId() != null) {
                FacturaBIDTO f = facturaBIBusiness.findHeader(dto.getCartera().getFactura());
                if (f != null && f.getCodPeriodo() != null) {
                    periodo = periodosBIBusiness.findById(new PeriodosBIDTO(f.getCodPeriodo()));
                }
            }

            if (periodo == null) {
                periodo = new PeriodosBIDTO();
                periodo.setCodCliente(dto.getCartera().getCodCliente());
                periodo = periodosBIBusiness.obtenerSiguientePeriodoAFacturarCliente(periodo);
            }

            if (periodo == null) {
                ErroresRecepcionCSBDTO error = new ErroresRecepcionCSBDTO();
                error.setNombre(dto.getNombre());
                error.setCodigo(dto.getRefInterna());
                error.setDetalleError(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_DATA_RECEPCION_CSB_SEPA_CARGO_EXTRA_ERR_PERIODO));
                logger.error(new StringBuilder("Error al aplicar el cargo Extra: no existe periodo").append(dto.getRefInterna()));
                return error;
                // throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),"El periodo no puede ser nulo ! para aplciar un cargo extra
                // en la
                // devolucion. CodCliente: "+ String.valueOf(dto.getCartera().getCodCliente()));
            }

            CargosBIDTO cargos = new CargosBIDTO();
            cargos.setPeriodo(periodo);
            cargos.setCodCliente(dto.getCartera().getCodCliente());
            cargos.setNumCargo(1l);
            cargos.setCodAbonado(-1l);
            cargos.setImpCargo(importe);
            cargos.setIndDebe(1);
            cargos.setCodModulo(1l);
            cargos.setFecCargos(new Date());
            cargos.setConcepto(new ConceptosBIDTO());
            cargos.getConcepto().setId(codConcepto);
            cargos.setNumUnidades(1d);
            cargos.setNumFactinterno(0l); // Si facturado numero interno de la factura, sino pues un 0
            cargos.setIndFacturable(1);
            cargosBIBusiness.create(cargos);
        }
        return null;
    }

}
