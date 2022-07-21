package es.gossan.be.app.pr.business;

import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.pr.mapper.ServicioGolixPRMapper;
import es.gossan.be.core.AdapterBasicBusiness;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessErrorCode;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.BusinessInternalException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.common.dto.app.pr.ServicioGolixPRDTO;

@Component("servicioGolixPRBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class ServicioGolixPRBusiness extends AdapterBasicBusiness<ServicioGolixPRDTO, ServicioGolixPRMapper> implements IServicioGolixPRBusiness {

    /**
     * 
     */
    private static final long serialVersionUID = 140063097356177574L;

    @Override
    @Autowired(required = true)
    public void setDao(ServicioGolixPRMapper servicioGolixPRDAO) {
        super.setDao(servicioGolixPRDAO);
    }

    @Override
    public void init() {
        // TODO Auto-generated method stub

    }

    private void validar(ServicioGolixPRDTO dto) throws BusinessException {
        if (dto.getServicio() == null || dto.getServicio().getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Indique el servicio");
        }

        if (StringUtils.isBlank(dto.getTemplate()) && !dto.getbCatv() && !dto.getbIptv() && !dto.getbVoip() && !dto.getbCustom1()
                && !dto.getbCustom2() && !dto.getbCustom3()) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                    "Indique algún valor: Template, CATV, IPTV, VOIP, Custom1, Custom2 o Custom3");
        }
    }

    @Override
    protected void beforeCreate(ServicioGolixPRDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);

        validar(dto);
    }

    @Override
    protected void beforeModify(ServicioGolixPRDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeModify(dto);

        validar(dto);
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void modifyAll(List<ServicioGolixPRDTO> dto) throws BusinessException, RuleException, ApiException {
        if (dto != null && !dto.isEmpty()) {
            for (ServicioGolixPRDTO item : dto) {
                modify(item);
            }
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void createAll(List<ServicioGolixPRDTO> dto) throws BusinessException, RuleException, ApiException {
        if (dto != null && !dto.isEmpty()) {
            for (ServicioGolixPRDTO item : dto) {
                create(item);
            }
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void deleteAll(List<ServicioGolixPRDTO> dto) throws BusinessException, RuleException, ApiException {
        if (dto != null && !dto.isEmpty()) {
            for (ServicioGolixPRDTO item : dto) {
                delete(item);
            }
        }
    }
}