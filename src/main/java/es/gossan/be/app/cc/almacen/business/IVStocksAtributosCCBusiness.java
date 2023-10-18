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

    /**
     * 
     */
    private static final long serialVersionUID = 8131969425316323442L;

    private static final String STOCK = "stock";
    private static final String STOCK_ARTICULO = "stock.articulo";
    private static final String STOCK_ARTICULO_ID = "stock.articulo.id";
    private static final String STOCK_ALMACEN = "stock.almacen";
    private static final String STOCK_ALMACEN_ID = "stock.almacen.id";
    private static final String NEW_COD_ALMACEN = "newCodAlmacen";
    private static final String NEW_COD_SEQ = "newCodSeq";
    private static final String COD_SEQ = "CodSeq";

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
    protected void beforeModify(IVStocksAtributosCCDTO dto) throws RuleException, BusinessException, ApiException {
        if (dto == null) {
            throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0001.getDescription()),
                    String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0001.getCode()));
        }
    }

    @Override
    protected void beforeFindById(IVStocksAtributosCCDTO dto) throws RuleException, BusinessException, ApiException {
        if (dto == null) {
            throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0001.getDescription()),
                    String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0001.getCode()));
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void modifyAll(List<IVStocksAtributosCCDTO> entities) throws BusinessException, RuleException {
        long numUnid = 0; // numero de unidades borradas
        IVStocksAtributosCCDTO delItem = null;
        try {
            if (entities != null && !entities.isEmpty()) {
                for (IVStocksAtributosCCDTO dto : entities) {
                    if (validarStockAtrib(dto)) {
                        if (!dto.isFlagDel()) {
                            dto.setTxtAtributo(StringUtils.trim(dto.getTxtAtributo()));
                            doModify(dto);
                        } else {
                            // Solo contamos la de referencia
                            if (dto.getCodAtributo().longValue() == 1l) {
                                numUnid++;
                            }
                            doDelete(dto);
                            delItem = dto; // me da igual quedarme con el último por que todos tienen la misma referencia al almacen y articulo.
                        }
                    } else {
                        throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(),
                                new Exception("No cumple la validación de Stock Atributos"));
                    }
                }

                // comprobamos si se han borrado lineas
                if (numUnid != 0) {
                    borrarEquipos(numUnid, delItem);
                }
            }
        } catch (BusinessInternalException | GossanMapperException | SQLException e) {
            throw new BusinessException(e.getMessage(), e);
        }
    }

    /**
     * @param numUnid
     * @param delItem
     * @throws GossanMapperException
     * @throws SQLException
     */
    private void borrarEquipos(long numUnid, IVStocksAtributosCCDTO delItem) throws GossanMapperException, SQLException {
        IVOrdenesCCDTO criteria = new IVOrdenesCCDTO();
        IVOrdenesCCDTO element = null;
        List<IVOrdenesCCDTO> referencias = null;
        List<IVOrdenListaCCDTO> oList = null;
        IVOrdenListaCCDTO articulo = null;
        long pos = 0;

        criteria.setCodOrigen(delItem.getStock().getAlmacen().getId());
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
                    if (ele.getArticulo().getId().equals(delItem.getStock().getArticulo().getId())) {
                        articulo = ele;
                        break;
                    }
                }

                if (articulo != null) {
                    articulo.setCodSeq(articulo.getCodSeq());
                    articulo.setNumUnidades(articulo.getNumUnidades() + numUnid);
                    ivOrdenListaCCDAO.update(articulo);
                } else {
                    articulo = crearArticuloOrden(numUnid, delItem, element, pos + 1);
                    ivOrdenListaCCDAO.save(articulo);
                }
            }

        } else {
            // no existe la orden basura donde anotamos los elementos eliminados.
            element = new IVOrdenesCCDTO();
            element.setCodOrigen(delItem.getStock().getAlmacen().getId());
            element.setDescription("Orden vacía sólo para elementos eliminados");
            element.setEstado(new EstadosSPDTO(EstadosSPEnum.FINAL.getValue()));
            element.setFecOrden(new Date());
            element.setFecFin(new Date());
            element.setIndOrden(TipoOrdenesEnum.ALMACEN_BASURA.getValue());
            element.setName("Orden vacía sólo para elementos eliminados");
            ivOrdenesCCDAO.save(element);

            articulo = crearArticuloOrden(numUnid, delItem, element, 1l);
            ivOrdenListaCCDAO.save(articulo);
        }
    }

    /**
     * @param numUnid
     * @param delItem
     * @param element
     * @param pos
     * @return
     */
    private IVOrdenListaCCDTO crearArticuloOrden(double numUnid, IVStocksAtributosCCDTO delItem, IVOrdenesCCDTO element, long pos) {
        IVOrdenListaCCDTO articulo;
        articulo = new IVOrdenListaCCDTO();
        articulo.setArticulo(delItem.getStock().getArticulo());
        articulo.setCodOrden(element.getId());
        articulo.setCodSeq(pos);
        articulo.setEstado(new EstadosSPDTO(EstadosSPEnum.FINAL.getValue()));
        articulo.setFacturado(false);
        articulo.setNumUnidades(numUnid);
        articulo.setFecFin(new Date());
        articulo.setOrden(element);
        return articulo;
    }

    /**
     * valida que los parametros obligatorios estén informados.
     * 
     * @param item
     * @return true correcto, false en caso contrario
     */
    private boolean validarStockAtrib(IVStocksAtributosCCDTO item) {
        return item != null && item.getStock() != null && item.getStock().getArticulo() != null && item.getStock().getArticulo().getId() != null
                && item.getStock().getAlmacen() != null && item.getStock().getAlmacen().getId() != null && item.getCodSeq() != null
                && item.getCodAtributo() != null;
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public List<IVStocksAtributosCCDTO> findByArticulo(IVStocksAtributosCCDTO dto) throws BusinessException, RuleException, ApiException {

        List<IVStocksAtributosCCDTO> listado = null;

        try {
            if (dto == null) {
                throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0001.getDescription()),
                        String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0001.getCode()));
            }

            if (dto.getStock() == null) {
                throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), STOCK),
                        String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
            }

            if (dto.getStock().getArticulo() == null) {
                throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), STOCK_ARTICULO),
                        String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
            }

            if (dto.getStock().getArticulo().getId() == null) {
                throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), STOCK_ARTICULO_ID),
                        String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
            }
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

        try {
            if (dto == null) {
                throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0001.getDescription()),
                        String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0001.getCode()));
            }
            if (dto.getNewCodAlmacen() == null) {
                throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), NEW_COD_ALMACEN),
                        String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
            }
            if (dto.getNewCodSeq() == null) {
                throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), NEW_COD_SEQ),
                        String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
            }
            if (dto.getCodSeq() == null) {
                throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), COD_SEQ),
                        String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
            }
            if (dto.getStock() == null) {
                throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), STOCK),
                        String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
            }
            if (dto.getStock().getAlmacen() == null) {
                throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), STOCK_ALMACEN),
                        String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
            }
            if (dto.getStock().getAlmacen().getId() == null) {
                throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), STOCK_ALMACEN_ID),
                        String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
            }
            if (dto.getStock().getArticulo() == null) {
                throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), STOCK_ARTICULO),
                        String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
            }
            if (dto.getStock().getArticulo().getId() == null) {
                throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), STOCK_ARTICULO_ID),
                        String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
            }
            getDao().updateAlmacenAlmacen(dto);
        } catch (GossanMapperException | SQLException e) {
            throw new BusinessException(e.getMessage(), e);
        }

    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public List<IVStocksAtributosCCDTO> findWithAbonado(IVStocksAtributosCCDTO dto) throws BusinessException, RuleException, ApiException {

        try {
            if (dto == null) {
                throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0001.getDescription()),
                        String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0001.getCode()));
            }
            if (dto.getStock() == null) {
                throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), STOCK),
                        String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
            }
            if (dto.getStock().getAlmacen() == null) {
                throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), STOCK_ALMACEN),
                        String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
            }
            if (dto.getStock().getAlmacen().getId() == null) {
                throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), STOCK_ALMACEN_ID),
                        String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
            }
            if (dto.getStock().getArticulo() == null) {
                throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), STOCK_ARTICULO),
                        String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
            }
            if (dto.getStock().getArticulo().getId() == null) {
                throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), STOCK_ARTICULO_ID),
                        String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
            }
            return getDao().findWithAbonado(dto);
        } catch (GossanMapperException | SQLException e) {
            throw new BusinessException(e.getMessage(), e);
        }
    }

    @Override
    public List<IVStocksAtributosCCDTO> obtenerTelefonos(IVStocksAtributosCCDTO dto) throws BusinessException, ApiException {
        if (dto == null) {
            throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0001.getDescription()),
                    String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0001.getCode()));
        }
        if (dto.getStock() == null) {
            throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), STOCK),
                    String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
        }
        if (dto.getStock().getArticulo() == null) {
            throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), STOCK_ARTICULO),
                    String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
        }
        if (dto.getStock().getArticulo().getId() == null) {
            throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), STOCK_ARTICULO_ID),
                    String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
        }
        try {
            dto.setStock(new IVStocksCCDTO(null, dto.getStock().getArticulo().getId()));
            return getDao().obtenerTelefonos(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    @Override
    public List<IVStocksAtributosCCDTO> findReferencia(IVStocksAtributosCCDTO dto) throws BusinessException, ApiException {
        if (dto == null) {
            throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0001.getDescription()),
                    String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0001.getCode()));
        }
        try {
            return getDao().findReferencia(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

}
