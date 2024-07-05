package es.gossan.be.app.co.cobros.devoluciones.business;

import java.util.Date;

import jakarta.annotation.PostConstruct;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import es.gossan.be.app.bi.facturacion.business.ICargosBIBusiness;
import es.gossan.be.app.bi.facturacion.business.IPeriodosBIBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.system.param.business.IParamGSBusiness.Filters;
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
    private static final String NUM_FACTURA = "#NUM_FACTURA#";

    @Autowired
    private IPeriodosBIBusiness periodosBIBusiness;
    @Autowired
    private ICargosBIBusiness cargosBIBusiness;
    @Autowired
    private IUtilsMessages utilsMessages;

    private Long codConcepto = null;
    private Double importe = null;
    private boolean recuperarPeridoFactura = false;
    private String descConcepto = null;

    @PostConstruct
    public void init() {
        try {
            cargarSeriesFacturacionListaNegra(FinalParamGSEnum.GESTIONDEUDA_CARGO_EXTRA_SERIES_FACTURACION_LISTA_NEGRA);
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

            if (StringUtils.isNotBlank(descConcepto)) {
                cargos.setTxtConcepto(StringUtils.replaceOnce(descConcepto, NUM_FACTURA, dto.getCartera().getFactura().getNumFactura()));
            }

            cargosBIBusiness.create(cargos);
        }
        return null;
    }

    @Override
    protected void cargarParametros(Filters paramFilters) {
        try {
            ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.DEVOLUCION_CARGO_EXTRA_IMPORTE, paramFilters);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                importe = Double.parseDouble(StringUtils.replace(param.getValor(), ",", "."));
            }

            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.DEVOLUCION_CARGO_EXTRA_COD_CONCEPTO, paramFilters);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                codConcepto = Long.parseLong(StringUtils.trim(param.getValor()));
            }

            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.DEVOLUCION_CARGO_EXTRA_RECUPERAR_PERIODO_FACTURA, paramFilters);
            recuperarPeridoFactura = param != null && !StringUtils.isBlank(param.getValor());

            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.DEVOLUCION_CARGO_EXTRA_DESC_CONCEPTO, paramFilters);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                descConcepto = StringUtils.trim(param.getValor());
            }
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        }
    }
}
