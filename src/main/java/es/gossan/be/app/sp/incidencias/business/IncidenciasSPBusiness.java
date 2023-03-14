package es.gossan.be.app.sp.incidencias.business;

import java.sql.SQLException;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.sp.incidencias.mapper.IncidenciasSPMapper;
import es.gossan.be.core.AdapterBasicBusiness;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessErrorCode;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.BusinessInternalException;
import es.gossan.be.core.exceptions.GossanMapperException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.common.dto.app.sp.incidencias.IncidenciasSPDTO;

/**
 * 
 * @author jmsanchezmartagon
 * 
 */
@Component("incidenciasSPBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class IncidenciasSPBusiness extends AdapterBasicBusiness<IncidenciasSPDTO, IncidenciasSPMapper> implements IIncidenciasSPBusiness {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -2238245135474445773L;

    @Override
    @Autowired(required = true)
    public void setDao(IncidenciasSPMapper incidenciasSPDAO) {
        super.setDao(incidenciasSPDAO);
    }

    @Override
    public void init() {
    }

    @Override
    protected void beforeCreate(IncidenciasSPDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);
        if (dto.getIndBloqueo() == null) {
            dto.setIndBloqueo(0);
        }
    }

    @Override
    protected void beforeModify(IncidenciasSPDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeModify(dto);
        if (dto.getIndBloqueo() == null) {
            dto.setIndBloqueo(0);
        }
    }

    @Override
    public List<IncidenciasSPDTO> incidenciasPendientes(IncidenciasSPDTO dto) throws BusinessException {
        if (dto != null) {
            try {
                return getDao().incidenciasPendientes(dto);
            } catch (GossanMapperException e) {
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), e);
            } catch (SQLException e) {
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), e);
            }
        } else {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), "Parametros incorrectos");
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void cambiarAbonadoCliente(IncidenciasSPDTO dto) throws BusinessException {
        if (dto == null || dto.getAbonado() == null || dto.getAbonado().getId() == null || dto.getCliente() == null
                || dto.getCliente().getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan Parametros");
        }

        try {
            getDao().cambiarAbonadoCliente(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }

    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public Long tieneIncidencias(IncidenciasSPDTO dto) throws BusinessException {
        if (dto == null || dto.getCliente() == null || dto.getCliente().getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan Parametros");
        }

        try {
            return getDao().tieneIncidencias(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public Long tieneIncidenciasPendientes(IncidenciasSPDTO dto) throws BusinessException {
        if (dto == null || dto.getCliente() == null || dto.getCliente().getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan Parametros");
        }

        try {
            return getDao().tieneIncidenciasPendientes(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void updateAbono(IncidenciasSPDTO dto) throws BusinessException {
        if (dto == null || dto.getCliente() == null || dto.getCliente().getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan Parametros");
        }

        try {
            getDao().updateAbono(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
    }
}