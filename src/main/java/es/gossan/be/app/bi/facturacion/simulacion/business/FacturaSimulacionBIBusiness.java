package es.gossan.be.app.bi.facturacion.simulacion.business;

import java.sql.SQLException;
import java.util.List;

import org.apache.commons.beanutils.BeanUtils;
import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.bi.facturacion.simulacion.mapper.FacturaSimulacionBIMapper;
import es.gossan.be.config.ContextApp;
import es.gossan.be.core.AdapterBasicBusiness;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessErrorCode;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.BusinessInternalException;
import es.gossan.be.core.exceptions.GossanMapperException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.security.dto.GosUserDTO;
import es.gossan.be.system.ssh.ISSHBusiness;
import es.gossan.common.dto.app.bi.facturacion.FacturaBIDTO;
import es.gossan.common.dto.app.bi.facturacion.simulacion.FacturaSimulacionAbonadoBIDTO;
import es.gossan.common.dto.app.bi.facturacion.simulacion.FacturaSimulacionBIDTO;
import es.gossan.common.dto.app.bi.facturacion.simulacion.FacturaSimulacionConceptoBIDTO;
import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.security.DomainDTO;

@Component("facturaSimulacionBIBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class FacturaSimulacionBIBusiness extends AdapterBasicBusiness<FacturaSimulacionBIDTO, FacturaSimulacionBIMapper>
        implements IFacturaSimulacionBIBusiness {
    /**
     * 
     */
    private static final long serialVersionUID = 7650490256948514481L;

    private static final Logger logger = Logger.getLogger(FacturaSimulacionBIBusiness.class);

    @Autowired
    private ContextApp contextApp;
    @Autowired
    private IFacturaSimulacionAbonadoBIBusiness facturaSimulacionAbonadoBIBusiness;
    @Autowired
    private IFacturaSimulacionConceptoBIBusiness facturaSimulacionConceptoBIBusiness;
    @Autowired
    private ISSHBusiness sshBusiness;

    @Override
    @Autowired(required = true)
    public void setDao(FacturaSimulacionBIMapper facturaSimulacionBIMapper) {
        super.setDao(facturaSimulacionBIMapper);
    }

    @Override
    public void init() {
    }

    @Override
    protected void beforeDelete(FacturaSimulacionBIDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeDelete(dto);
        if (dto.getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                    "No se informado el dto.id de entrada - dao: " + getDao().getClass().getName());
        }
    }

    @Override
    protected void afterDelete(FacturaSimulacionBIDTO dto) throws RuleException, BusinessException, ApiException {
        super.afterDelete(dto);
        facturaSimulacionAbonadoBIBusiness.delete(new FacturaSimulacionAbonadoBIDTO(dto.getId()));
        facturaSimulacionConceptoBIBusiness.delete(new FacturaSimulacionConceptoBIDTO(dto.getId()));
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public Long facturasProcesadas(FacturaSimulacionBIDTO dto) throws BusinessException {
        try {
            if (dto == null) {
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), "Faltan parámetros");
            }
            return getDao().facturasProcesadas(dto);
        } catch (SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        } catch (GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public List<FacturaBIDTO> findLikeFactura(FacturaBIDTO dto) throws BusinessException {
        try {
            if (dto == null) {
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), "Faltan parámetros");
            }

            GosUserDTO guser = contextApp.getUser();
            FacturaBIDTO f = new FacturaBIDTO() {
                private static final long serialVersionUID = 1125412543452356L;

                @SuppressWarnings("unused")
                public List<DomainDTO> getListadoDominio() {
                    return guser.getDominios();
                }
            };

            try {
                BeanUtils.copyProperties(f, dto);
            } catch (Exception e) {
                logger.error(e.getMessage(), e);
            }
            return getDao().findLikeFactura(f);
        } catch (SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        } catch (GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public int borrarTodasSimulaciones() throws BusinessException {
        try {
            facturaSimulacionAbonadoBIBusiness.deleteAll();
            facturaSimulacionConceptoBIBusiness.deleteAll();
            return getDao().deleteAll();
        } catch (SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        } catch (GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    // @RequestMapping(path = "/simularFactura", method = RequestMethod.POST)
    public void crearFactura(FacturaSimulacionBIDTO factura) throws BusinessException, RuleException {
        if (factura == null || factura.getCodPeriodo() == null || factura.getCodCliente() == null)
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parametros");
        int result;
        result = sshBusiness.ejecutarComando(FinalParamGSEnum.BI_CLIENTESTART,
                new String[] { "-f" + String.valueOf(factura.getCodPeriodo()), "-c" + String.valueOf(factura.getCodCliente()), "-s1" });

        if (result != 0) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Error");
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public FacturaSimulacionBIDTO totalesFacturas(FacturaSimulacionBIDTO dto) throws BusinessException {
        try {
            return getDao().totalesFacturas(dto);
        } catch (SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        } catch (GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void deleteCiclo(FacturaSimulacionBIDTO dto) throws BusinessException {
        try {
            getDao().deleteCiclo(dto);
        } catch (SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        } catch (GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }
}