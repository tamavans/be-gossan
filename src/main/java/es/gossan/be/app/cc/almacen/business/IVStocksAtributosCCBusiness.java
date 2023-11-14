package es.gossan.be.app.cc.almacen.business;

import java.sql.SQLException;
import java.util.Date;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.cc.almacen.mapper.IVOrdenListaCCMapper;
import es.gossan.be.app.cc.almacen.mapper.IVOrdenesCCMapper;
import es.gossan.be.app.cc.almacen.mapper.IVStocksAtributosCCMapper;
import es.gossan.be.core.AdapterBasicBusiness;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessErrorCode;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.BusinessInternalException;
import es.gossan.be.core.exceptions.GossanMapperException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.error.management.ClassIdEnum;
import es.gossan.be.error.management.ErrorManagement;
import es.gossan.be.error.management.GenericErrorEnum;
import es.gossan.common.dto.app.cc.almacen.EstadosSPEnum;
import es.gossan.common.dto.app.cc.almacen.IVArticulosCCDTO;
import es.gossan.common.dto.app.cc.almacen.IVOrdenListaCCDTO;
import es.gossan.common.dto.app.cc.almacen.IVOrdenesCCDTO;
import es.gossan.common.dto.app.cc.almacen.IVStocksAtributosCCDTO;
import es.gossan.common.dto.app.cc.almacen.IVStocksCCDTO;
import es.gossan.common.dto.app.cc.almacen.TipoOrdenesEnum;
import es.gossan.common.dto.app.sp.incidencias.EstadosSPDTO;

@Component("ivStocksAtributosCCBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class IVStocksAtributosCCBusiness extends AdapterBasicBusiness<IVStocksAtributosCCDTO, IVStocksAtributosCCMapper>
        implements IIVStocksAtributosCCBusiness {

    private static final long serialVersionUID = 8131969425316323442L;

    private static final String STOCK = "stock";
    private static final String STOCK_ARTICULO = "stock.articulo";
    private static final String STOCK_ARTICULO_ID = "stock.articulo.id";
    private static final String STOCK_ALMACEN = "stock.almacen";
    private static final String STOCK_ALMACEN_ID = "stock.almacen.id";
    private static final String NEW_COD_ALMACEN = "newCodAlmacen";
    private static final String NEW_COD_SEQ = "newCodSeq";
    private static final String COD_SEQ = "CodSeq";
    private static final String COD_ABONADO = "codAbonado";
    private static final String COD_ATRIBUTO = "codAtributo";
    private static final String TXT_ATRIBUTO = "txtAtributo";

    public enum ClassErrorEnum {

        ERROR_0001("0001", "Ya existe un campo %s con valor '%s' en un registro de la tabla"); //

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

    /*
     * Usamos un dao externo para evitar un ciclo de inyecciones. No es codigo ejemplar: Evitar estas situaciones.
     */
    @Autowired
    private IVOrdenesCCMapper ivOrdenesCCDAO;
    @Autowired
    private IVOrdenListaCCMapper ivOrdenListaCCDAO;

    @Override
    @Autowired(required = true)
    public void setDao(IVStocksAtributosCCMapper ivStocksAtributosCCDAO) {
        super.setDao(ivStocksAtributosCCDAO);
    }

    @Override
    public void init() {
    }

    @Override
    protected void beforeFindById(IVStocksAtributosCCDTO dto) throws RuleException, BusinessException, ApiException {
        if (dto == null) {
            throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0001.getDescription()),
                    String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0001.getCode()));
        }
    }

    @Override
    protected void beforeCreate(IVStocksAtributosCCDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);

        if (dto.getStock() == null)
            throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), STOCK),
                    String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0002.getCode()));

        if (dto.getStock().getArticulo() == null)
            throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), STOCK_ARTICULO),
                    String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0002.getCode()));

        if (dto.getStock().getArticulo().getId() == null)
            throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), STOCK_ARTICULO_ID),
                    String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0002.getCode()));

        if (dto.getStock().getAlmacen() == null)
            throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), STOCK_ALMACEN),
                    String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0002.getCode()));

        if (dto.getStock().getAlmacen().getId() == null)
            throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), STOCK_ALMACEN_ID),
                    String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0002.getCode()));

        if (dto.getCodSeq() == null)
            throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), COD_SEQ),
                    String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0002.getCode()));

        if (dto.getCodSeq().intValue() <= 0)
            throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0005.getDescription(), COD_SEQ),
                    String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0005.getCode()));

        if (dto.getCodAtributo() == null)
            throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), COD_ATRIBUTO),
                    String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0002.getCode()));

        if (dto.getTxtAtributo() != null) {
            IVStocksAtributosCCDTO filtro = new IVStocksAtributosCCDTO();
            filtro.setTxtAtributo(dto.getTxtAtributo());
            List<IVStocksAtributosCCDTO> result = this.find(filtro);
            if (!result.isEmpty()) {
                throw new ApiException(
                        ErrorManagement.exceptionMessage(ClassErrorEnum.ERROR_0001.getDescription(), TXT_ATRIBUTO, dto.getTxtAtributo()),
                        String.format("%s%s", ClassIdEnum.CLASS_0003.getCode(), ClassErrorEnum.ERROR_0001.getCode()));
            }
        }
    }

    @Override
    protected void beforeModify(IVStocksAtributosCCDTO dto) throws RuleException, BusinessException, ApiException {

        if (dto == null)
            throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0001.getDescription()),
                    String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0001.getCode()));

        if (dto.getStock() == null)
            throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), STOCK),
                    String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0002.getCode()));

        if (dto.getStock().getArticulo() == null)
            throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), STOCK_ARTICULO),
                    String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0002.getCode()));

        if (dto.getStock().getArticulo().getId() == null)
            throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), STOCK_ARTICULO_ID),
                    String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0002.getCode()));

        if (dto.getStock().getAlmacen() == null)
            throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), STOCK_ALMACEN),
                    String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0002.getCode()));

        if (dto.getStock().getAlmacen().getId() == null)
            throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), STOCK_ALMACEN_ID),
                    String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0002.getCode()));

        if (dto.getCodSeq() == null)
            throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), COD_SEQ),
                    String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0002.getCode()));

        if (dto.getCodSeq().intValue() <= 0)
            throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0005.getDescription(), COD_SEQ),
                    String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0005.getCode()));

        if (dto.getCodAtributo() == null)
            throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), COD_ATRIBUTO),
                    String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Override
    protected void beforeDelete(IVStocksAtributosCCDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeDelete(dto);

        if (dto.getStock() == null)
            throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), STOCK),
                    String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0002.getCode()));

        if (dto.getStock().getArticulo() == null)
            throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), STOCK_ARTICULO),
                    String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0002.getCode()));

        if (dto.getStock().getArticulo().getId() == null)
            throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), STOCK_ARTICULO_ID),
                    String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0002.getCode()));

        if (dto.getStock().getAlmacen() == null)
            throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), STOCK_ALMACEN),
                    String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0002.getCode()));

        if (dto.getStock().getAlmacen().getId() == null)
            throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), STOCK_ALMACEN_ID),
                    String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0002.getCode()));

        if (dto.getCodSeq() == null)
            throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), COD_SEQ),
                    String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0002.getCode()));

        if (dto.getCodSeq().intValue() <= 0)
            throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0005.getDescription(), COD_SEQ),
                    String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0005.getCode()));

    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void modifyAll(List<IVStocksAtributosCCDTO> entities) throws BusinessException, RuleException {
        try {
            if (entities != null && !entities.isEmpty()) {
                for (IVStocksAtributosCCDTO dto : entities) {
                    if (!dto.isFlagDel()) {
                        dto.setTxtAtributo(StringUtils.trim(dto.getTxtAtributo()));
                        modify(dto);
                    } else {
                        if (dto.getCodAtributo().longValue() == 1l) {
                            delete(dto);
                        }
                    }
                }
            }
        } catch (BusinessInternalException e) {
            throw new BusinessException(e.getMessage(), e);
        }
    }

    @Override
    protected void afterDelete(IVStocksAtributosCCDTO dto) throws RuleException, BusinessException, ApiException {
        super.afterDelete(dto);

        if (dto.getStock() == null)
            throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), STOCK),
                    String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0002.getCode()));

        if (dto.getStock().getArticulo() == null)
            throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), STOCK_ARTICULO),
                    String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0002.getCode()));

        if (dto.getStock().getArticulo().getId() == null)
            throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), STOCK_ARTICULO_ID),
                    String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0002.getCode()));

        if (dto.getStock().getAlmacen() == null)
            throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), STOCK_ALMACEN),
                    String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0002.getCode()));

        if (dto.getStock().getAlmacen().getId() == null)
            throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), STOCK_ALMACEN_ID),
                    String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
        try {
            updateOrCreateTrashOrder(dto.getStock().getArticulo().getId(), dto.getStock().getAlmacen().getId());
        } catch (GossanMapperException | SQLException e) {
            throw new BusinessException(e.getMessage(), e);
        }
    }

    private void updateOrCreateTrashOrder(Long codArticulo, Long codAlmacen) throws GossanMapperException, SQLException {
        IVOrdenesCCDTO criteria = new IVOrdenesCCDTO();
        IVOrdenesCCDTO element = null;
        List<IVOrdenesCCDTO> referencias = null;
        List<IVOrdenListaCCDTO> oList = null;
        IVOrdenListaCCDTO articulo = null;
        long pos = 0;

        criteria.setCodOrigen(codAlmacen);
        criteria.setIndOrden(TipoOrdenesEnum.ALMACEN_BASURA.getValue());

        referencias = ivOrdenesCCDAO.find(criteria);
        if (referencias != null && !referencias.isEmpty()) {

            element = referencias.get(0);
            IVOrdenListaCCDTO filtro = new IVOrdenListaCCDTO();

            filtro.setCodOrden(element.getId());
            filtro.setOrden(element);
            oList = ivOrdenListaCCDAO.find(filtro);

            if (oList != null && !oList.isEmpty()) {
                pos = oList.size();
                for (IVOrdenListaCCDTO ele : oList) {
                    if (ele.getArticulo().getId().equals(codArticulo)) {
                        articulo = ele;
                        break;
                    }
                }

                if (articulo != null) {
                    articulo.setCodSeq(articulo.getCodSeq());
                    articulo.setNumUnidades(articulo.getNumUnidades() + 1L);
                    ivOrdenListaCCDAO.update(articulo);
                } else {
                    articulo = crearArticuloOrden(codArticulo, element, pos + 1);
                    ivOrdenListaCCDAO.save(articulo);
                }
            }

        } else {
            // no existe la orden basura donde anotamos los elementos eliminados.
            element = new IVOrdenesCCDTO();
            element.setCodOrigen(codAlmacen);
            element.setDescription("Orden vacía sólo para elementos eliminados");
            element.setEstado(new EstadosSPDTO(EstadosSPEnum.FINAL.getValue()));
            element.setFecOrden(new Date());
            element.setFecFin(new Date());
            element.setIndOrden(TipoOrdenesEnum.ALMACEN_BASURA.getValue());
            element.setName("Orden vacía sólo para elementos eliminados");
            ivOrdenesCCDAO.save(element);

            articulo = crearArticuloOrden(codArticulo, element, 1l);
            ivOrdenListaCCDAO.save(articulo);
        }
    }

    private IVOrdenListaCCDTO crearArticuloOrden(Long codArticulo, IVOrdenesCCDTO element, long pos) {
        IVOrdenListaCCDTO articulo;
        articulo = new IVOrdenListaCCDTO();
        articulo.setArticulo(new IVArticulosCCDTO());
        articulo.getArticulo().setId(codArticulo);
        articulo.setCodOrden(element.getId());
        articulo.setCodSeq(pos);
        articulo.setEstado(new EstadosSPDTO(EstadosSPEnum.FINAL.getValue()));
        articulo.setFacturado(false);
        articulo.setNumUnidades((double) 1);
        articulo.setFecFin(new Date());
        articulo.setOrden(element);
        return articulo;
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public List<IVStocksAtributosCCDTO> findByArticulo(IVStocksAtributosCCDTO dto) throws BusinessException, RuleException, ApiException {

        if (dto == null)
            throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0001.getDescription()),
                    String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0001.getCode()));

        if (dto.getStock() == null)
            throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), STOCK),
                    String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0002.getCode()));

        if (dto.getStock().getArticulo() == null)
            throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), STOCK_ARTICULO),
                    String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0002.getCode()));

        if (dto.getStock().getArticulo().getId() == null)
            throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), STOCK_ARTICULO_ID),
                    String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0002.getCode()));

        List<IVStocksAtributosCCDTO> listado = null;

        try {
            listado = getDao().findByArticulo(dto);
        } catch (GossanMapperException e) {
            throw new BusinessException(e.getMessage(), e);
        } catch (SQLException e) {
            throw new BusinessException(e.getMessage(), e);
        }

        return listado;
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void actualizarAlmacen2Almacen(IVStocksAtributosCCDTO dto) throws BusinessException, RuleException, ApiException {

        if (dto == null)
            throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0001.getDescription()),
                    String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0001.getCode()));

        if (dto.getNewCodAlmacen() == null)
            throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), NEW_COD_ALMACEN),
                    String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0002.getCode()));

        if (dto.getNewCodSeq() == null)
            throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), NEW_COD_SEQ),
                    String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0002.getCode()));

        if (dto.getCodSeq() == null)
            throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), COD_SEQ),
                    String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0002.getCode()));

        if (dto.getCodSeq().intValue() <= 0)
            throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0005.getDescription(), COD_SEQ),
                    String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0005.getCode()));

        if (dto.getStock() == null)
            throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), STOCK),
                    String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0002.getCode()));

        if (dto.getStock().getAlmacen() == null)
            throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), STOCK_ALMACEN),
                    String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0002.getCode()));

        if (dto.getStock().getAlmacen().getId() == null)
            throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), STOCK_ALMACEN_ID),
                    String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0002.getCode()));

        if (dto.getStock().getArticulo() == null)
            throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), STOCK_ARTICULO),
                    String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0002.getCode()));

        if (dto.getStock().getArticulo().getId() == null)
            throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), STOCK_ARTICULO_ID),
                    String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0002.getCode()));

        try {
            getDao().updateAlmacenAlmacen(dto);
        } catch (GossanMapperException | SQLException e) {
            throw new BusinessException(e.getMessage(), e);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public List<IVStocksAtributosCCDTO> findWithAbonado(IVStocksAtributosCCDTO dto) throws BusinessException, RuleException, ApiException {

        if (dto == null)
            throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0001.getDescription()),
                    String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0001.getCode()));

        if (dto.getStock() == null)
            throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), STOCK),
                    String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0002.getCode()));

        if (dto.getStock().getAlmacen() == null)
            throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), STOCK_ALMACEN),
                    String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0002.getCode()));

        if (dto.getStock().getAlmacen().getId() == null)
            throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), STOCK_ALMACEN_ID),
                    String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0002.getCode()));

        if (dto.getStock().getArticulo() == null)
            throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), STOCK_ARTICULO),
                    String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0002.getCode()));

        if (dto.getStock().getArticulo().getId() == null)
            throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), STOCK_ARTICULO_ID),
                    String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0002.getCode()));

        try {
            return getDao().findWithAbonado(dto);
        } catch (GossanMapperException | SQLException e) {
            throw new BusinessException(e.getMessage(), e);
        }
    }

    @Override
    public List<IVStocksAtributosCCDTO> obtenerTelefonos(IVStocksAtributosCCDTO dto) throws BusinessException, ApiException {

        if (dto == null)
            throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0001.getDescription()),
                    String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0001.getCode()));

        if (dto.getStock() == null)
            throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), STOCK),
                    String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0002.getCode()));

        if (dto.getStock().getArticulo() == null)
            throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), STOCK_ARTICULO),
                    String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0002.getCode()));

        if (dto.getStock().getArticulo().getId() == null)
            throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), STOCK_ARTICULO_ID),
                    String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0002.getCode()));

        try {
            dto.setStock(new IVStocksCCDTO(null, dto.getStock().getArticulo().getId()));
            return getDao().obtenerTelefonos(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    @Override
    public List<IVStocksAtributosCCDTO> findReferencia(IVStocksAtributosCCDTO dto) throws BusinessException, ApiException {

        if (dto == null)
            throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0001.getDescription()),
                    String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0001.getCode()));

        try {
            return getDao().findReferencia(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    @Override
    public List<IVStocksAtributosCCDTO> updateCodAbonado(IVStocksAtributosCCDTO filtro, Long codAbonado) throws BusinessException, ApiException {

        if (codAbonado == null)
            throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), COD_ABONADO),
                    String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0002.getCode()));

        try {
            List<IVStocksAtributosCCDTO> result = this.find(filtro);

            if (!result.isEmpty()) {
                for (IVStocksAtributosCCDTO atributo : result) {
                    atributo.setCodAbonado(codAbonado);
                    this.modify(atributo);
                }

            }

            return this.find(filtro);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    @Override
    public IVStocksAtributosCCDTO updateTxtAtributo(IVStocksAtributosCCDTO filtro, String txtAtributo)
            throws BusinessException, ApiException, RuleException {

        if (txtAtributo == null)
            throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), TXT_ATRIBUTO),
                    String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0002.getCode()));

        try {
            List<IVStocksAtributosCCDTO> result = this.find(filtro);

            if (result.isEmpty()) {
                throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0004.getDescription(), ""),
                        String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0004.getCode()));
            }

            if (result.size() > 1) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                        "Se ha encontrado más de un registro para el siguiente filtro" + filtro.toString());
            }

            IVStocksAtributosCCDTO dto = result.get(0);
            dto.setTxtAtributo(txtAtributo);

            List<IVStocksAtributosCCDTO> search = this.find(filtro);
            if (!result.isEmpty()) {
                throw new ApiException(
                        ErrorManagement.exceptionMessage(ClassErrorEnum.ERROR_0001.getDescription(), TXT_ATRIBUTO, dto.getTxtAtributo()),
                        String.format("%s%s", ClassIdEnum.CLASS_0003.getCode(), ClassErrorEnum.ERROR_0001.getCode()));
            }

            return this.modify(dto);

        } catch (BusinessException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

}
