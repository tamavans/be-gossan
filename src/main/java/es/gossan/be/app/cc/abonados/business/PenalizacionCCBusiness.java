package es.gossan.be.app.cc.abonados.business;

import java.sql.SQLException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.cc.abonados.mapper.PenalizacionCCMapper;
import es.gossan.kernel.app.cc.log.business.ILogCCBusiness;
import es.gossan.kernel.app.cc.log.business.LogCCBusiness;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.common.dto.app.cc.abonados.PenalizacionCCDTO;
import es.gossan.common.dto.app.cc.log.LogCCDTO;
import es.gossan.common.lang.FinalKeyPropertiesEnum;
import es.gossan.common.utils.UtilsEnum;

@Component("penalizacionCCBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class PenalizacionCCBusiness extends AdapterBasicBusiness<PenalizacionCCDTO, PenalizacionCCMapper> implements IPenalizacionCCBusiness {

    /**
     * 
     */
    private static final long serialVersionUID = 5106964357313798486L;

    @Autowired
    private ILogCCBusiness logCCBusiness;

    @Override
    public void init() {
    }

    @Override
    @Autowired(required = true)
    public void setDao(PenalizacionCCMapper penalizacionCCDAO) {
        super.setDao(penalizacionCCDAO);
    }

    @Override
    protected void beforeCreate(PenalizacionCCDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);
        validarDTO(dto);
    }

    private void validarDTO(PenalizacionCCDTO dto) throws RuleException {
        if (dto.getNumImporte() == null || dto.getNumImporte().longValue() <= 0) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_PENALIZACION_VALID_IMPORTE));
        }
        if (dto.getNumDuracion() == null || dto.getNumDuracion().longValue() <= 0) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_PENALIZACION_VALID_DURACION));
        }
        if (dto.getIndTipo() == null) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_PENALIZACION_VALID_DURACION_TIPO));
        }
        if (dto.getCodConcepto() == null) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_PENALIZACION_VALID_CONCEPTO));
        }
    }

    @Override
    protected void beforeModify(PenalizacionCCDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeModify(dto);
        validarDTO(dto);
    }

    @Override
    protected void afterCreate(PenalizacionCCDTO dto, PenalizacionCCDTO created) throws RuleException, BusinessException, ApiException {
        super.afterCreate(dto, created);

        LogCCDTO logDTO = new LogCCDTO();
        logDTO.setCodAbonado(null);
        logDTO.setCodCliente(null);
        logDTO.setDescription(" [id: " + String.valueOf(created.getId()) + "] ");
        logDTO.setClass(this.getClass());
        logDTO.setTxtOperacion(LogCCBusiness.OPERACION.CREAR.name() + "_PENALIZACION");
        logCCBusiness.create(logDTO);
    }

    @Override
    protected void afterModify(PenalizacionCCDTO dto) throws RuleException, BusinessException, ApiException {
        super.afterModify(dto);

        LogCCDTO logDTO = new LogCCDTO();
        logDTO.setCodAbonado(null);
        logDTO.setCodCliente(null);
        logDTO.setDescription(" [" + UtilsEnum.instance.toStringObject(dto) + "] ");
        logDTO.setClass(this.getClass());
        logDTO.setTxtOperacion(LogCCBusiness.OPERACION.MODIFICAR.name() + "_PENALIZACION");
        logCCBusiness.create(logDTO);
    }

    @Override
    protected void beforeDelete(PenalizacionCCDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeDelete(dto);
        Long total = null;
        try {
            total = getDao().exists(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
        if (total != null && total > 0) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_PENALIZACION_VALID_CONCEPTO));
        }
    }

    @Override
    protected void afterDelete(PenalizacionCCDTO dto) throws RuleException, BusinessException, ApiException {
        super.afterDelete(dto);
        LogCCDTO logDTO = new LogCCDTO();
        logDTO.setCodAbonado(null);
        logDTO.setCodCliente(null);
        logDTO.setDescription(" [" + UtilsEnum.instance.toStringObject(dto) + "] ");
        logDTO.setClass(this.getClass());
        logDTO.setTxtOperacion(LogCCBusiness.OPERACION.ELIMINAR.name() + "_PENALIZACION");
        logCCBusiness.create(logDTO);
    }

    @Override
    public boolean enUso(PenalizacionCCDTO dto) throws BusinessException {
        Long result = null;
        try {
            result = getDao().exists(dto);
            if (result != null && result > 0) {
                return true;
            }
        } catch (GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        } catch (SQLException sql) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), sql);
        }
        return false;
    }

    public ILogCCBusiness getLogCCBusiness() {
        return logCCBusiness;
    }

    public void setLogCCBusiness(ILogCCBusiness logCCBusiness) {
        this.logCCBusiness = logCCBusiness;
    }

}
