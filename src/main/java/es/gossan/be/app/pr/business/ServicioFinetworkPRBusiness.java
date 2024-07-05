package es.gossan.be.app.pr.business;

import java.sql.SQLException;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.pr.mapper.ServicioFinetworkPRMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.common.dto.app.pr.ServicioFinetworkPRDTO;
import es.gossan.common.lang.FinalKeyPropertiesEnum;

@Component("servicioFinetworkPRBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class ServicioFinetworkPRBusiness extends AdapterBasicBusiness<ServicioFinetworkPRDTO, ServicioFinetworkPRMapper>
        implements IServicioFinetworkPRBusiness {

    /**
     * 
     */
    private static final long serialVersionUID = 3874371074427465368L;

    @Override
    @Autowired(required = true)
    public void setDao(ServicioFinetworkPRMapper servicioFinetworkPRDAO) {
        super.setDao(servicioFinetworkPRDAO);
    }

    @Override
    public void init() {
    }

    private void validate(ServicioFinetworkPRDTO dto) throws RuleException, BusinessException {
        try {
            if (dto.getCodServicio() == null || dto.getCodServicio() == 0) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.SERVICIO_FINETWORK_VALIDACION_SERVICIO_GOSSAN_OBLIGATORIO));
            }

            if (dto.getIdFinetwork() == null || dto.getIdFinetwork() == 0) {
                throw new RuleException(
                        utilsMessages.getMessage(FinalKeyPropertiesEnum.SERVICIO_FINETWORK_VALIDACION_PRODUCTO_FINETWORK_OBLIGATORIO));
            }

            // Verifico que no haya otra entrada igual a la que se quiere crear
            List<ServicioFinetworkPRDTO> list = getDao().find(dto);

            if (!list.isEmpty()) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.SERVICIO_FINETWORK_VALIDACION_REGISTRO_DUPLICADO));
            }
        } catch (GossanMapperException | SQLException e) {
            throw new BusinessException(e.getMessage(), e);
        }
    }

    @Override
    protected void beforeCreate(ServicioFinetworkPRDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);

        validate(dto);
    }
}