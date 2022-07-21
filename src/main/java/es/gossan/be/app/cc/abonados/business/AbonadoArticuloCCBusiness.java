package es.gossan.be.app.cc.abonados.business;

import java.sql.SQLException;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.cc.abonados.mapper.AbonadoArticuloCCMapper;
import es.gossan.be.app.cc.almacen.business.IIVStocksAtributosCCBusiness;
import es.gossan.be.core.AdapterBasicBusiness;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessErrorCode;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.BusinessInternalException;
import es.gossan.be.core.exceptions.GossanMapperException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.common.dto.app.cc.abonados.AbonadoArticuloCCDTO;
import es.gossan.common.dto.app.cc.almacen.IVStocksAtributosCCDTO;

@Component("abonadoArticuloCCBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class AbonadoArticuloCCBusiness extends AdapterBasicBusiness<AbonadoArticuloCCDTO, AbonadoArticuloCCMapper>
        implements IAbonadoArticuloCCBusiness {
    /**
     * serial uid
     */
    private static final long serialVersionUID = -7356091892572615402L;

    @Autowired
    private IIVStocksAtributosCCBusiness ivStocksAtributosCCBusiness;

    @Override
    @Autowired(required = true)
    public void setDao(AbonadoArticuloCCMapper abonadoArticuloCCDAO) {
        super.setDao(abonadoArticuloCCDAO);
    }

    @Override
    public void init() {
    }

    @Override
    protected AbonadoArticuloCCDTO doCreate(AbonadoArticuloCCDTO dto) throws BusinessInternalException {

        long codSec = 0l;

        try {

            if (dto.getId() == null && dto.getEquipo() != null) { // solo si tiene stock
                // Es una operación de alta.
                IVStocksAtributosCCDTO item = new IVStocksAtributosCCDTO();
                item.setCodAtributo(1l);
                item.setStock(dto.getEquipo().getStock());
                item.setTxtAtributo(dto.getRefArticulo());
                if (dto.getEquipo().getCodSeq() != null && dto.getEquipo().getCodSeq().intValue() > 0) {
                    item.setCodSeq(dto.getEquipo().getCodSeq());
                }

                List<IVStocksAtributosCCDTO> listado = ivStocksAtributosCCBusiness.find(item);
                if (listado != null && listado.size() == 1) {
                    item = listado.get(0);
                    item.setCodAbonado(dto.getAbonado().getId());
                    ivStocksAtributosCCBusiness.modify(item);
                }
            }

            codSec = getDao().existeAbonadoArticulo(dto);

            dto.setId(codSec + 1);

            super.doCreate(dto);
        } catch (SQLException e) {
            throw new BusinessInternalException(e.getMessage(), e);
        } catch (GossanMapperException e) {
            throw new BusinessInternalException(e.getMessage(), e);
        }

        return dto;
    }

    @Override
    protected void beforeModify(AbonadoArticuloCCDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeModify(dto);
        dto.setIndSnmpCiclico(0);
        dto.setNumReintentosSnmp(0l);
        dto.setNumSegundosCiclo(0l);
        dto.setMarcaDesinstalar(false);
        dto.setRefArticulo(StringUtils.trim(dto.getRefArticulo()));
        dto.setNumSerie(StringUtils.trim(dto.getNumSerie()));

        AbonadoArticuloCCDTO orig;
        try {
            orig = getDao().getById(dto);
            dto.setMarcaDesinstalar(orig.getFecDesinst() == null && dto.getFecDesinst() != null);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    @Override
    protected void afterModify(AbonadoArticuloCCDTO dto) throws RuleException, BusinessException, ApiException {
        // TODO Auto-generated method stub
        super.afterModify(dto);

        if (dto.getFecDesinst() != null && dto.isMarcaDesinstalar()) {
            // TXT_ATRIBUTO = ?, COD_ABONADO = ? WHERE COD_ARTICULO = ? AND COD_ALMACEN = ? AND COD_SEQ = ? AND COD_ATRIBUTO =?
            if (dto.getEquipo() != null && dto.getEquipo().getTxtAtributo() != null && dto.getEquipo().getStock() != null
                    && dto.getEquipo().getStock().getAlmacen() != null && dto.getEquipo().getStock().getArticulo() != null
                    && dto.getEquipo().getStock().getAlmacen().getId() != null && dto.getEquipo().getStock().getArticulo().getId() != null
                    && dto.getEquipo().getCodSeq() != null && dto.getEquipo().getCodAtributo() != null) {
                dto.getEquipo().setCodAbonado(null);
                ivStocksAtributosCCBusiness.modify(dto.getEquipo());
            }
        }
    }

    @Override
    protected void beforeCreate(AbonadoArticuloCCDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);
        dto.setIndSnmpCiclico(0);
        dto.setNumReintentosSnmp(0l);
        dto.setNumSegundosCiclo(0l);
        dto.setRefArticulo(StringUtils.trim(dto.getRefArticulo()));
        dto.setNumSerie(StringUtils.trim(dto.getNumSerie()));
    }

    @Override
    protected void afterDelete(AbonadoArticuloCCDTO dto) throws RuleException, BusinessException, ApiException {
        super.afterDelete(dto);

        if (dto.getEquipo() != null && dto.getEquipo().getTxtAtributo() != null && dto.getEquipo().getStock() != null
                && dto.getEquipo().getStock().getAlmacen() != null && dto.getEquipo().getStock().getArticulo() != null
                && dto.getEquipo().getStock().getAlmacen().getId() != null && dto.getEquipo().getStock().getArticulo().getId() != null
                && dto.getEquipo().getCodSeq() != null && dto.getEquipo().getCodAtributo() != null) {
            dto.getEquipo().setCodAbonado(null);
            ivStocksAtributosCCBusiness.modify(dto.getEquipo());
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void actualizarProcesoEnvio(AbonadoArticuloCCDTO dto) throws BusinessException {
        if (dto == null || dto.getCodUltimaAlarma() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parametros");
        }
        try {
            getDao().actualizarProcesoEnvio(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public List<AbonadoArticuloCCDTO> obtenerArticulosInstalados(AbonadoArticuloCCDTO dto) throws BusinessException {
        if (dto == null || dto.getArticulosAFiltrar() == null || dto.getAbonado() == null || dto.getAbonado().getCliente() == null
                || dto.getAbonado().getCliente().getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parametros");
        }
        try {
            return getDao().obtenerArticulosInstalados(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
    }

    /**
     * Devuelve todas las referencias de los artículos asociados al cliente a través de sus abonados.
     */
    public List<AbonadoArticuloCCDTO> obtenerMacClientes(AbonadoArticuloCCDTO dto) throws BusinessException {
        if (dto == null || dto.getAbonado() == null || dto.getAbonado().getCliente() == null || dto.getAbonado().getCliente().getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan Parámetros. Código de Cliente");
        }
        try {
            return getDao().obtenerMacClientes(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
    }

}