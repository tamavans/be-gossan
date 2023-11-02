package es.gossan.be.app.cc.almacen.business;

import java.text.DecimalFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.cc.almacen.mapper.IVOrdenesCCMapper;
import es.gossan.be.app.cc.clientes.business.IClienteCCBusiness;
import es.gossan.be.core.AdapterBasicBusiness;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.BusinessInternalException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.error.management.ClassIdEnum;
import es.gossan.be.error.management.ErrorManagement;
import es.gossan.be.error.management.GenericErrorEnum;
import es.gossan.be.security.GosSecurity;
import es.gossan.common.dto.app.cc.almacen.EstadosSPEnum;
import es.gossan.common.dto.app.cc.almacen.IVAlmacenCCDTO;
import es.gossan.common.dto.app.cc.almacen.IVArticulosCCDTO;
import es.gossan.common.dto.app.cc.almacen.IVOrdenListaCCDTO;
import es.gossan.common.dto.app.cc.almacen.IVOrdenesCCDTO;
import es.gossan.common.dto.app.cc.almacen.IVProveedorCCDTO;
import es.gossan.common.dto.app.cc.almacen.IVStocksCCDTO;
import es.gossan.common.dto.app.cc.almacen.TipoOrdenesEnum;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.app.sp.incidencias.EstadosSPDTO;
import es.gossan.common.lang.FinalKeyPropertiesEnum;
import es.gossan.common.utils.formatters.GosFormatter;
import es.gossan.common.utils.security.GosPermisosEnum;

@Component("ivOrdenesCCBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class IVOrdenesCCBusiness extends AdapterBasicBusiness<IVOrdenesCCDTO, IVOrdenesCCMapper> implements IIVOrdenesCCBusiness {
    /**
     * 
     */
    private static final long serialVersionUID = -3395353042601164445L;

    private ClassIdEnum classId = ClassIdEnum.CLASS_0002;

    public enum ClassErrorEnum {

        ERROR_0001("0001", "No se puede crear la orden sin informar la Fecha Fin en todos los art\u00EDculos"), //
        ERROR_0002("0002", "La orden est\u00E1 cerrada y no puede modificarse."), //
        ERROR_0003("0003", "No se puede crear una orden vac\u00EDa. Debe agregar Art\u00EDculos al listado de Art\u00EDculos la orden"); //

        private final String code;
        private final String description;

        private ClassErrorEnum(String code, String description) {
            this.code = code;
            this.description = description;
        }

        public String getDescription() {
            return description;
        }

        public String getCode() {
            return code;
        }

        @Override
        public String toString() {
            return code + ": " + description;
        }
    }

    private static final String NAME = "name";
    private static final String IND_ORDEN = "indOrden";
    private static final String ARTICULOS = "articulos";
    private static final String COD_ORIGEN = "codOrigen";
    private static final String COD_DESTINO = "codDestino";
    private static final String PROVEEDOR = "proveedor";
    private static final String ALMACEN = "almacen";
    private static final String CLIENTE = "cliente";

    @Autowired
    private GosSecurity gosSecurity;
    @Autowired
    private IIVAlmacenCCBusiness ivAlmacenCCBusiness;
    @Autowired
    private IIVProveedorCCBusiness ivProveedorCCBusiness;
    @Autowired
    private IIVOrdenListaCCBusiness ivOrdenListaCCBusiness;
    @Autowired
    private IClienteCCBusiness clienteCCBusiness;
    @Autowired
    private IIVStocksCCBusiness ivStocksCCBusiness;
    @Autowired
    private IIVArticulosCCBusiness ivArticulosCCBusiness;

    @Override
    @Autowired(required = true)
    public void setDao(IVOrdenesCCMapper ivOrdenesCCDAO) {
        super.setDao(ivOrdenesCCDAO);
    }

    @Override
    public void init() {
    }

    @Override
    protected void afterFindById(IVOrdenesCCDTO dto) throws RuleException, BusinessException, ApiException {
        IVOrdenListaCCDTO filtro = null;
        super.afterFindById(dto);

        if (dto != null) {
            filtro = new IVOrdenListaCCDTO();
            filtro.setCodOrden(dto.getId());
            dto.setArticulos(ivOrdenListaCCBusiness.find(filtro));

            if (dto.getIndOrden() != null && dto.getCodOrigen() != null) {
                switch (TipoOrdenesEnum.inverse(dto.getIndOrden())) {
                    case PROVEEDOR_ALMACEN:
                        dto.setProveedorOrig(ivProveedorCCBusiness.findById(new IVProveedorCCDTO(dto.getCodOrigen(), null)));
                        break;
                    case ALMACEN_CLIENTE:
                    case ALMACEN_ALMACEN:
                        dto.setAlmacenOrig(ivAlmacenCCBusiness.findById(new IVAlmacenCCDTO(dto.getCodOrigen(), null, null)));
                        break;
                    case CLIENTE_ALMACEN:
                        dto.setClienteOrigen(clienteCCBusiness.findById(new ClienteCCDTO(dto.getCodOrigen())));
                        break;
                }

            }

            if (dto.getIndOrden() != null && dto.getCodDestino() != null) {
                switch (TipoOrdenesEnum.inverse(dto.getIndOrden())) {
                    case PROVEEDOR_ALMACEN:
                    case ALMACEN_ALMACEN:
                        dto.setAlmacenDest(ivAlmacenCCBusiness.findById(new IVAlmacenCCDTO(dto.getCodDestino(), null, null)));
                        break;
                    case ALMACEN_CLIENTE:
                        dto.setClienteDestino(clienteCCBusiness.findById(new ClienteCCDTO(dto.getCodDestino())));
                        break;
                    case CLIENTE_ALMACEN:
                        dto.setAlmacenDest(ivAlmacenCCBusiness.findById(new IVAlmacenCCDTO(dto.getCodDestino(), null, null)));
                        break;
                }
            }
        }
    }

    @Override
    protected void securityCreate(IVOrdenesCCDTO dto) throws RuleException, BusinessException {
        super.securityCreate(dto);
        switch (TipoOrdenesEnum.inverse(dto.getIndOrden())) {
            case PROVEEDOR_ALMACEN:
                if (!gosSecurity.tienePermiso(GosPermisosEnum.ALTA_ORDEN_PROVEEDOR)) {
                    throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.FALTAN_PERMISOS));
                }
                break;
            case ALMACEN_ALMACEN:
                if (!gosSecurity.tienePermiso(GosPermisosEnum.ALTA_ORDEN_ALMACEN)) {
                    throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.FALTAN_PERMISOS));
                }
                break;
        }

    }

    @Override
    protected void securityModify(IVOrdenesCCDTO dto) throws RuleException, BusinessException {
        super.securityModify(dto);

        if (!gosSecurity.tienePermiso(GosPermisosEnum.EDITAR_ORDEN))
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.FALTAN_PERMISOS));
    }

    @Override
    protected void beforeCreate(IVOrdenesCCDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);

        if (StringUtils.isBlank(dto.getName()))
            throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), NAME),
                    String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0002.getCode()));

        if (dto.getIndOrden() == null)
            throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), IND_ORDEN),
                    String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0002.getCode()));

        if (dto.getCodOrigen() == null)
            throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), COD_ORIGEN),
                    String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0002.getCode()));

        if (dto.getCodDestino() == null)
            throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), COD_DESTINO),
                    String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0002.getCode()));

        if (dto.getArticulos() == null)
            throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), ARTICULOS),
                    String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0002.getCode()));

        if (dto.getArticulos().isEmpty())
            throw new ApiException(ErrorManagement.exceptionMessage(ClassErrorEnum.ERROR_0003.getDescription()),
                    String.format("%s%s", classId.getCode(), ClassErrorEnum.ERROR_0003.getCode()));

        if (dto.getIndOrden().intValue() == TipoOrdenesEnum.PROVEEDOR_ALMACEN.getValue()) {

            IVProveedorCCDTO origen = ivProveedorCCBusiness.findById(new IVProveedorCCDTO(dto.getCodOrigen()));

            if (origen == null)
                throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0004.getDescription(), PROVEEDOR),
                        String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0004.getCode()));

            IVAlmacenCCDTO destino = ivAlmacenCCBusiness.findById(new IVAlmacenCCDTO(dto.getCodDestino()));

            if (destino == null)
                throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0004.getDescription(), ALMACEN),
                        String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0004.getCode()));
        }

        if (dto.getIndOrden().intValue() == TipoOrdenesEnum.ALMACEN_ALMACEN.getValue()) {

            IVAlmacenCCDTO origen = ivAlmacenCCBusiness.findById(new IVAlmacenCCDTO(dto.getCodOrigen()));

            if (origen == null)
                throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0004.getDescription(), ALMACEN),
                        String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0004.getCode()));

            IVAlmacenCCDTO destino = ivAlmacenCCBusiness.findById(new IVAlmacenCCDTO(dto.getCodDestino()));

            if (destino == null)
                throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0004.getDescription(), ALMACEN),
                        String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0004.getCode()));

            for (IVOrdenListaCCDTO item : dto.getArticulos()) {

                if (item.getFecFin() == null)
                    throw new ApiException(ErrorManagement.exceptionMessage(ClassErrorEnum.ERROR_0001.getDescription()),
                            String.format("%s%s", classId.getCode(), ClassErrorEnum.ERROR_0001.getCode()));

            }

            // comprobar: No se pueden mover más articulos de los disponibles en el almacen origen.
            // MAP articulo - cantidad
            Map<Long, Double> map = new HashMap<Long, Double>();
            Double total = null;

            for (IVOrdenListaCCDTO item : dto.getArticulos()) {

                if (map.containsKey(item.getArticulo().getId())) {
                    total = map.get(item.getArticulo().getId());
                    total += item.getNumUnidades();
                } else {
                    total = item.getNumUnidades();
                }

                map.put(item.getArticulo().getId(), total);
            }

            // calcularTotal
            IVStocksCCDTO stock = new IVStocksCCDTO();
            stock.setAlmacen(new IVAlmacenCCDTO(dto.getCodOrigen(), null, null));
            stock.setArticulo(new IVArticulosCCDTO());
            Double iTotal = null;

            for (Entry<Long, Double> entry : map.entrySet()) {

                stock.getArticulo().setId(entry.getKey());
                iTotal = ivStocksCCBusiness.calcularTotal(stock);

                if (iTotal == null || entry.getValue().doubleValue() > iTotal.doubleValue())
                    // comprobar: No se pueden mover más articulos de los disponibles en el almacen origen.
                    throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGES_IV_ORDEN_VAL_TOTAL_MOV));

            }
        }

        if (dto.getIndOrden().intValue() == TipoOrdenesEnum.ALMACEN_CLIENTE.getValue()) {

            IVAlmacenCCDTO origen = ivAlmacenCCBusiness.findById(new IVAlmacenCCDTO(dto.getCodOrigen()));

            if (origen == null)
                throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0004.getDescription(), ALMACEN),
                        String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0004.getCode()));

            ClienteCCDTO destino = clienteCCBusiness.findById(new ClienteCCDTO(dto.getCodDestino()));

            if (destino == null)
                throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0004.getDescription(), CLIENTE),
                        String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0004.getCode()));

            Map<Long, Double> cantidades = new HashMap<Long, Double>(); // articulo, cantidad.

            for (IVOrdenListaCCDTO fila : dto.getArticulos()) {

                if (fila.getArticulo() != null
                        && (fila.getArticulo().getNumAtributos() == null || fila.getArticulo().getNumAtributos().intValue() == 0)) {

                    if (cantidades.containsKey(fila.getArticulo().getId())) {
                        cantidades.put(fila.getArticulo().getId(),
                                cantidades.get(fila.getArticulo().getId()) + (fila.getNumUnidades() != null ? fila.getNumUnidades() : 0d));
                    } else {
                        cantidades.put(fila.getArticulo().getId(), (fila.getNumUnidades() != null ? fila.getNumUnidades() : 0d));
                    }
                }
            }

            for (Entry<Long, Double> item : cantidades.entrySet()) {

                Double total = ivStocksCCBusiness
                        .calcularTotal(new IVStocksCCDTO(new IVAlmacenCCDTO(dto.getCodOrigen()), new IVArticulosCCDTO(item.getKey(), null)));

                if (total == null || total < item.getValue()) {

                    // El almacen ({0}) no dispone de sufcientes existencias ({1}) para el artículo ({2})
                    DecimalFormat df = new DecimalFormat(GosFormatter.Numerics.DEF_DECIMAL_FORMATO);
                    IVAlmacenCCDTO almacen = new IVAlmacenCCDTO(dto.getCodOrigen());
                    almacen = ivAlmacenCCBusiness.findById(almacen);
                    IVArticulosCCDTO articulo = new IVArticulosCCDTO(item.getKey(), null);
                    articulo = ivArticulosCCBusiness.findById(articulo);

                    throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGES_IV_ORDEN_VAL_SUPERA_STOCK, almacen.getName(),
                            df.format(total), articulo.getName()));
                }
            }
        }

        if (dto.getIndOrden().intValue() == TipoOrdenesEnum.CLIENTE_ALMACEN.getValue()) {

            ClienteCCDTO origen = clienteCCBusiness.findById(new ClienteCCDTO(dto.getCodOrigen()));

            if (origen == null)
                throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0004.getDescription(), CLIENTE),
                        String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0004.getCode()));

            IVAlmacenCCDTO destino = ivAlmacenCCBusiness.findById(new IVAlmacenCCDTO(dto.getCodDestino()));

            if (destino == null)
                throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0004.getDescription(), ALMACEN),
                        String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0004.getCode()));
        }

        if (dto.getIndOrden().intValue() == TipoOrdenesEnum.ALMACEN_BASURA.getValue()) {

            IVAlmacenCCDTO origen = ivAlmacenCCBusiness.findById(new IVAlmacenCCDTO(dto.getCodOrigen()));

            if (origen == null)
                throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0004.getDescription(), ALMACEN),
                        String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0004.getCode()));
        }

        cerrarOrden(dto);
    }

    private void cerrarOrden(IVOrdenesCCDTO dto) {

        boolean procesados = false;

        if (dto.getArticulos() != null && !dto.getArticulos().isEmpty()) {
            boolean cerrado = true;
            for (IVOrdenListaCCDTO item : dto.getArticulos()) {
                if (item.getArticulo() != null && item.getArticulo().getId() != null && item.getArticulo().getId().longValue() > 0l) {
                    procesados = true;
                    if (item.getFecFin() == null) {
                        cerrado = false;
                        break;
                    }
                }
            }
            if (procesados && cerrado) {
                dto.setEstado(new EstadosSPDTO(EstadosSPEnum.FINAL.getValue()));
                dto.setFecFin(new Date());
            }
        }
    }

    @Override
    protected void afterCreate(IVOrdenesCCDTO dto, IVOrdenesCCDTO created) throws RuleException, BusinessException, ApiException {
        super.afterCreate(dto, created);

        if (dto.getArticulos() == null)
            throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), ARTICULOS),
                    String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0002.getCode()));

        if (dto.getArticulos().isEmpty())
            throw new ApiException(ErrorManagement.exceptionMessage(ClassErrorEnum.ERROR_0003.getDescription()),
                    String.format("%s%s", classId.getCode(), ClassErrorEnum.ERROR_0003.getCode()));

        for (IVOrdenListaCCDTO item : dto.getArticulos()) {
            if (item.getArticulo() != null && item.getArticulo().getId() != null && item.getArticulo().getId().longValue() > 0l) {
                item.setCodOrden(dto.getId());
                item.setOrden(dto);
                ivOrdenListaCCBusiness.create(item);
            }
        }

        dto.setFecOrden(new Date());
    }

    @Override
    protected void beforeModify(IVOrdenesCCDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeModify(dto);

        if (StringUtils.isBlank(dto.getName())) {
            throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), NAME),
                    String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
        }

        if (dto.getIndOrden() == null) {
            throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), IND_ORDEN),
                    String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
        }

        if (dto.getFecFin() != null) {
            throw new ApiException(ErrorManagement.exceptionMessage(ClassErrorEnum.ERROR_0002.getDescription()),
                    String.format("%s%s", classId.getCode(), ClassErrorEnum.ERROR_0002.getCode()));
        } else {
            eliminarArticulosNoRef(dto);
            this.cerrarOrden(dto);
        }
    }

    private void eliminarArticulosNoRef(IVOrdenesCCDTO dto) throws BusinessException, RuleException, ApiException {
        IVOrdenesCCDTO old = findById(dto);
        HashMap<Long, IVOrdenListaCCDTO> mapaItem = new HashMap<Long, IVOrdenListaCCDTO>();

        if (old.getArticulos() != null && !old.getArticulos().isEmpty()) {

            for (IVOrdenListaCCDTO item : dto.getArticulos()) {
                mapaItem.put(item.getCodSeq(), item);
            }

            for (IVOrdenListaCCDTO item : old.getArticulos()) {
                if (!mapaItem.containsKey(item.getCodSeq())) {
                    ivOrdenListaCCBusiness.delete(item);
                }
            }
        }
    }

    @Override
    protected void afterModify(IVOrdenesCCDTO dto) throws RuleException, BusinessException, ApiException {
        super.afterModify(dto);

        if (dto.getArticulos() != null) {

            for (IVOrdenListaCCDTO item : dto.getArticulos()) {

                if (item.getArticulo() != null && item.getArticulo().getId() != null && item.getArticulo().getId().longValue() > 0l) {

                    item.setOrden(dto);

                    if (item.getCodOrden() != null && item.getCodOrden().longValue() > 0l) {
                        ivOrdenListaCCBusiness.modify(item);
                    } else {
                        item.setCodOrden(dto.getId());
                        ivOrdenListaCCBusiness.create(item);
                    }
                }
            }
        }
    }

}
