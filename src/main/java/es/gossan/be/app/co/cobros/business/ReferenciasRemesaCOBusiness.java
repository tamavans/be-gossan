package es.gossan.be.app.co.cobros.business;

import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.Date;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.co.cobros.mapper.ReferenciasRemesaCOMapper;
import es.gossan.be.core.AdapterBasicBusiness;
import es.gossan.be.core.exceptions.BusinessErrorCode;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.BusinessInternalException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.common.dto.app.co.cobros.ReferenciasRemesaCODTO;

@Component("referenciasRemesaCOBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class ReferenciasRemesaCOBusiness extends AdapterBasicBusiness<ReferenciasRemesaCODTO, ReferenciasRemesaCOMapper>
        implements IReferenciasRemesaCOBusiness {

    /**
     * 
     */
    private static final long serialVersionUID = -190656420929146287L;

    @Override
    @Autowired(required = true)
    public void setDao(ReferenciasRemesaCOMapper referenciasRemesaCODAO) {
        super.setDao(referenciasRemesaCODAO);
    }

    @Override
    public void init() {
    }

    @Override
    protected void beforeCreate(ReferenciasRemesaCODTO dto) throws RuleException, BusinessException {
        super.beforeCreate(dto);
        if (StringUtils.isBlank(dto.getRefRemesa())) {
            dto.setRefRemesa(generaRefRemesa(dto));
        }
    }

    /**
     * @param dto
     * @return
     */
    public String generaRefRemesa(ReferenciasRemesaCODTO dto) {
        return (new SimpleDateFormat("yyyyMMddHHmmssSSS").format(new Date())) + new DecimalFormat("0000000000").format(dto.getCodCliente());
    }

    @Override
    protected void beforeFindById(ReferenciasRemesaCODTO dto) throws RuleException, BusinessException {
        if (dto == null || dto.getCodCliente() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                    "No se informado el id en la consulta al dao: " + getDao().getClass().getName());
        }
    }

    @Override
    protected void afterFindById(ReferenciasRemesaCODTO dto) throws RuleException, BusinessException {
    }

    @Transactional(rollbackFor = BusinessInternalException.class)
    public void actualizarCuenta(ReferenciasRemesaCODTO dto) throws BusinessException {
        if (dto == null || dto.getCodCliente() == null || StringUtils.isBlank(dto.getTxtCtaAct())) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan datos");
        }

        try {
            getDao().actualizarCuenta(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
    }

    @Transactional(rollbackFor = BusinessInternalException.class)
    public int tipoCliente(ReferenciasRemesaCODTO dto) throws RuleException, BusinessException {
        if (dto == null || dto.getCodCliente() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan datos");
        }

        try {
            return getDao().tipoCliente(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
    }

    @Transactional(rollbackFor = BusinessInternalException.class)
    public void eliminarMandato(ReferenciasRemesaCODTO dto) throws RuleException, BusinessException {
        if (dto == null || dto.getCodCliente() == null || StringUtils.isBlank(dto.getTxtCtaAct())) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan datos");
        }

        try {
            getDao().eliminarMandato(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
    }

}