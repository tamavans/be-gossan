package es.gossan.be.app.pr.business;

import java.sql.SQLException;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.pr.mapper.ServicioPTVMovilPRMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.common.dto.app.pr.PTVMovilServicioTipoEnum;
import es.gossan.common.dto.app.pr.ServicioPTVMovilPRDTO;
import es.gossan.common.lang.FinalKeyPropertiesEnum;

@Component("servicioPTVMovilPRBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class ServicioPTVMovilPRBusiness extends AdapterBasicBusiness<ServicioPTVMovilPRDTO, ServicioPTVMovilPRMapper>
        implements IServicioPTVMovilPRBusiness {

    /**
     * 
     */
    private static final long serialVersionUID = -4699922407812203918L;

    @Override
    @Autowired(required = true)
    public void setDao(ServicioPTVMovilPRMapper servicioPTVMovilPRDAO) {
        super.setDao(servicioPTVMovilPRDAO);
    }

    @Override
    public void init() {
    }

    private void validate(ServicioPTVMovilPRDTO dto) throws RuleException, BusinessException {
        try {
            if (dto.getCodServicio() == null || dto.getCodServicio() == 0) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.SERVICIOS_PTV_MOVIL_VALIDACION_SERVICIO_GOSSAN_OBLIGATORIO));
            }

            if (StringUtils.isBlank(dto.getIdPTV())) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.SERVICIOS_PTV_MOVIL_VALIDACION_ID_PTV_OBLIGATORIO));
            }

            if (dto.getIndTipo() == null) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.SERVICIOS_PTV_MOVIL_VALIDACION_IND_TIPO_OBLIGATORIO));
            }

            if (PTVMovilServicioTipoEnum.of(dto.getIndTipo()) == null) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.SERVICIOS_PTV_MOVIL_VALIDACION_IND_TIPO_NO_VALIDO));
            }

            // Verifico que no haya otra entrada igual a la que se quiere crear
            List<ServicioPTVMovilPRDTO> list = getDao().find(dto);

            if (!list.isEmpty()) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.SERVICIOS_PTV_MOVIL_VALIDACION_REGISTRO_DUPLICADO));
            }

            // Verifico que no haya otro entrada del tipo tarifa para el mismo servicio
            ServicioPTVMovilPRDTO filter = new ServicioPTVMovilPRDTO(dto.getCodServicio(), null, PTVMovilServicioTipoEnum.TARIFA.ordinal());
            list = getDao().find(filter);

            if (!list.isEmpty()) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.SERVICIOS_PTV_MOVIL_VALIDACION_UN_SERVICIO_UNA_TARIFA));
            }
        } catch (GossanMapperException | SQLException e) {
            throw new BusinessException(e.getMessage(), e);
        }
    }

    @Override
    protected void beforeCreate(ServicioPTVMovilPRDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);

        validate(dto);
    }
}