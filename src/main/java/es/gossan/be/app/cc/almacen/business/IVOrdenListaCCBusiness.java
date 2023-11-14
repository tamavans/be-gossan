package es.gossan.be.app.cc.almacen.business;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.cc.almacen.mapper.IVOrdenListaCCMapper;
import es.gossan.be.core.AdapterBasicBusiness;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.BusinessInternalException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.error.management.ClassIdEnum;
import es.gossan.be.error.management.ErrorManagement;
import es.gossan.be.error.management.GenericErrorEnum;
import es.gossan.common.dto.app.cc.almacen.EstadosSPEnum;
import es.gossan.common.dto.app.cc.almacen.IVAlmacenCCDTO;
import es.gossan.common.dto.app.cc.almacen.IVOrdenListaCCDTO;
import es.gossan.common.dto.app.cc.almacen.IVStocksAtributosCCDTO;
import es.gossan.common.dto.app.cc.almacen.IVStocksCCDTO;
import es.gossan.common.dto.app.cc.almacen.TipoOrdenesEnum;
import es.gossan.common.dto.app.sp.incidencias.EstadosSPDTO;

@Component("ivOrdenListaCCBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class IVOrdenListaCCBusiness extends AdapterBasicBusiness<IVOrdenListaCCDTO, IVOrdenListaCCMapper> implements IIVOrdenListaCCBusiness {

    private static final long serialVersionUID = 3955340266769502083L;

    private static final String ARTICULO = "articulo";
    private static final String ARTICULO_ID = "articulo.id";
    private static final String COD_SEQ = "codSeq";
    private static final String COD_ORDEN = "codOrden";
    private static final String NUM_UNIDADES = "numUnidades";

    private ClassIdEnum classId = ClassIdEnum.CLASS_0004;

    public enum ClassErrorEnum {

        ERROR_0001("0001",
                "Este artículo controla su stock en base a un atributo asociado, por lo que el número de unidades no puede ser un valor decimal"); //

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

    @Autowired
    private IIVStocksCCBusiness ivStocksCCBusiness;

    @Override
    @Autowired(required = true)
    public void setDao(IVOrdenListaCCMapper ivOrdenListaCCMapper) {
        super.setDao(ivOrdenListaCCMapper);
    }

    @Override
    public void init() {
    }

    @Override
    protected void beforeCreate(IVOrdenListaCCDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);

        dto.setCodSeq(checkIfOrderExistAndAssignCodSeq(dto.getCodOrden()));

        if (dto.getArticulo() == null) {
            throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), ARTICULO),
                    String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
        }

        if (dto.getArticulo().getId() == null) {
            throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), ARTICULO_ID),
                    String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
        }

        if (dto.getNumUnidades() == null) {
            throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), NUM_UNIDADES),
                    String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
        }

        if (dto.getNumUnidades().doubleValue() <= 0) {
            throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0005.getDescription(), NUM_UNIDADES),
                    String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0005.getCode()));
        }

        if (dto.getArticulo().getNumAtributos() != null && dto.getArticulo().getNumAtributos() > 0
                && (dto.getNumUnidades().doubleValue() % 1d != 0)) {
            throw new ApiException(ErrorManagement.exceptionMessage(ClassErrorEnum.ERROR_0001.getDescription()),
                    String.format("%s%s", classId.getCode(), ClassErrorEnum.ERROR_0001.getCode()));
        }

        if (dto.getCodOrden() == null) {
            throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), COD_ORDEN),
                    String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
        }

        if (dto.getCodOrden().intValue() <= 0) {
            throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0005.getDescription(), COD_ORDEN),
                    String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0005.getCode()));
        }

        if (dto.getEstado() == null || dto.getEstado().getId() == null) {
            dto.setEstado(new EstadosSPDTO(1l));
        }

        if (dto.getFecFin() != null) {
            dto.setEstado(new EstadosSPDTO(EstadosSPEnum.FINAL.getValue()));
            insertarStock(dto);
            // if (dto.getOrden().getIndOrden() != null && TipoOrdenesEnum.ALMACEN_ALMACEN.getValue() == dto.getOrden().getIndOrden().intValue()) {
            //
            // }
            // if tipo de orden Almacen -> almacne hay que hacer un update si tiene atritutos el articulos si no inser en stock
            // en otro caso insert
        }
    }

    private Long checkIfOrderExistAndAssignCodSeq(Long codOrden) throws BusinessException, RuleException, ApiException {
        Long codSeq = 1L;
        IVOrdenListaCCDTO filter = new IVOrdenListaCCDTO();
        filter.setCodOrden(codOrden);
        List<IVOrdenListaCCDTO> result = this.find(filter);
        if (!result.isEmpty()) {
            for (IVOrdenListaCCDTO item : result) {
                if (item.getCodSeq() > codSeq)
                    codSeq = item.getCodSeq();
            }
            codSeq++;
        }
        return codSeq;
    }

    @Override
    protected void beforeModify(IVOrdenListaCCDTO dto) throws RuleException, BusinessException, ApiException {
        IVOrdenListaCCDTO old = null;
        if (dto == null) {
            throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0001.getDescription()),
                    String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0001.getCode()));
        }

        if (dto.getCodSeq() == null) {
            throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), COD_SEQ),
                    String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
        }

        if (dto.getCodSeq().intValue() <= 0) {
            throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0005.getDescription(), COD_SEQ),
                    String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0005.getCode()));
        }

        if (dto.getEstado() == null || dto.getEstado().getId() == null) {
            dto.setEstado(new EstadosSPDTO(1l));
        }

        if (dto.getFecFin() != null) {
            dto.setEstado(new EstadosSPDTO(EstadosSPEnum.FINAL.getValue()));
            old = findById(dto);
            if (old.getFecFin() == null) {
                insertarStock(dto);
            }
        }
    }

    @Override
    protected void beforeFindById(IVOrdenListaCCDTO dto) throws RuleException, BusinessException {
    }

    /**
     * @param dto
     * @throws ApiException
     */
    private void insertarStock(IVOrdenListaCCDTO dto) throws BusinessException, RuleException, ApiException {
        if (dto.getOrden().getIndOrden() != null && dto.getOrden().getIndOrden().intValue() == TipoOrdenesEnum.PROVEEDOR_ALMACEN.getValue()) {
            IVStocksCCDTO stock = new IVStocksCCDTO();
            stock.setArticulo(dto.getArticulo());
            stock.setAlmacen(new IVAlmacenCCDTO(dto.getOrden().getCodDestino(), null, null));
            stock.setUnidades(dto.getNumUnidades().doubleValue());
            stock.setCodOrden(dto.getCodOrden());
            ivStocksCCBusiness.create(stock);
        }

        if (dto.getOrden().getIndOrden() != null && dto.getOrden().getIndOrden().intValue() == TipoOrdenesEnum.ALMACEN_ALMACEN.getValue()) {
            IVStocksCCDTO stock = new IVStocksCCDTO();
            stock.setArticulo(dto.getArticulo());
            stock.setAlmacen(new IVAlmacenCCDTO(dto.getOrden().getCodDestino(), null, null));
            stock.setUnidades(dto.getNumUnidades().doubleValue());

            // solo para movimiento con atributos.
            if (dto.getArticulo().getNumAtributos() != null && dto.getArticulo().getNumAtributos() >= 1 && dto.getAtributosSeleccionados() != null
                    && !dto.getAtributosSeleccionados().isEmpty()) {
                stock.setAtributos(new ArrayList<IVStocksAtributosCCDTO>());
                for (IVStocksAtributosCCDTO item : dto.getAtributosSeleccionados()) {
                    item.setNewCodAlmacen(stock.getAlmacen().getId());
                    stock.getAtributos().add(item);
                }
            }
            stock.setCodOrden(dto.getCodOrden());
            ivStocksCCBusiness.create(stock);
        }

    }

}
