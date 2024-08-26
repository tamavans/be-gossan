package es.gossan.be.app.ra.tarificacion.business;

import java.util.List;

import org.apache.commons.beanutils.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.kernel.app.cc.log.business.ILogCCBusiness;
import es.gossan.kernel.app.cc.log.business.LogCCBusiness;
import es.gossan.kernel.app.ra.tarificacion.business.IRedondeoRABusiness;
import es.gossan.be.app.ra.tarificacion.mapper.AsigImportesRAMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.common.dto.app.cc.log.LogCCDTO;
import es.gossan.common.dto.app.ra.tarificacion.AsigImportesRADTO;
import es.gossan.common.dto.app.ra.tarificacion.RedondeoRADTO;
import es.gossan.common.utils.UtilsEnum;

@Component("asigImportesRABusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class AsigImportesRABusiness extends AdapterBasicBusiness<AsigImportesRADTO, AsigImportesRAMapper> implements IAsigImportesRABusiness {
    /**
     * serial uid
     */
    private static final long serialVersionUID = -5625073431194311750L;

    @Autowired
    private IRedondeoRABusiness redondeoRABusiness;
    @Autowired
    private ILogCCBusiness logCCBusiness;

    @Override
    @Autowired(required = true)
    public void setDao(AsigImportesRAMapper asigImportesRADAO) {
        super.setDao(asigImportesRADAO);
    }

    @Override
    public void init() {
    }

    @Override
    public List<AsigImportesRADTO> findExportar(AsigImportesRADTO dto) throws BusinessException {
        List<AsigImportesRADTO> list = null;
        try {
            list = getDao().findExportar(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
        return list;
    }

    public void modifyAll(List<AsigImportesRADTO> dtoList) throws BusinessException, RuleException, ApiException {
        if (dtoList != null && !dtoList.isEmpty()) {
            for (AsigImportesRADTO imp : dtoList) {
                try {
                    this.doModify(imp);
                } catch (Exception e) {
                    throw new BusinessException("### Error Al modificar el importe : " + UtilsEnum.instance.toStringObject(imp), e);
                }
                if (imp.getRedondeo() != null && Boolean.FALSE.equals(imp.getRedondeo().getValue())
                        && imp.getRedondeo().getDto().getImpEstablecimiento() != null) {
                    imp.getRedondeo().setValue(Boolean.TRUE);

                    if (imp.getRedondeo().getDto().getImpGenerico() == null) {
                        redondeoRABusiness.modify(imp.getRedondeo().getDto());
                    } else {
                        if (!imp.getRedondeo().getDto().getImpGenerico().equals(imp.getRedondeo().getDto().getImpEstablecimiento())) {
                            RedondeoRADTO r = new RedondeoRADTO();
                            try {
                                BeanUtils.copyProperties(r, imp.getRedondeo().getDto());
                            } catch (Exception e) {
                                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
                            }
                            r.setTarifa(imp.getTarifa());
                            redondeoRABusiness.create(r);
                        }
                    }
                }
            }

            LogCCDTO logDTO = new LogCCDTO();
            logDTO.setCodAbonado(null);
            logDTO.setCodCliente(null);
            logDTO.setDescription("PT [" + dtoList.get(0).getPlantarif().getCodPlantarif() + "] ");
            logDTO.setTxtOperacion(LogCCBusiness.OPERACION.EDITAR_PLAN_TARIFARIO.name());
            logDTO.setClass(AsigImportesRABusiness.class);
            logCCBusiness.create(logDTO);

        }
    }

}