package es.gossan.be.app.pr.business;

import java.sql.SQLException;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.pr.mapper.ServicioMasmovilExternalClientPRMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.common.dto.app.pr.ServicioMasmovilExternalClientPRDTO;
import es.gossan.common.lang.FinalKeyPropertiesEnum;

@Component("servicioMasmovilExternalClientPRBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class ServicioMasmovilExternalClientPRBusiness
        extends AdapterBasicBusiness<ServicioMasmovilExternalClientPRDTO, ServicioMasmovilExternalClientPRMapper>
        implements IServicioMasmovilExternalClientPRBusiness {

    /**
     * 
     */
    private static final long serialVersionUID = -7031297512140471389L;

    @Override
    @Autowired(required = true)
    public void setDao(ServicioMasmovilExternalClientPRMapper servicioMasmovilExternalClientPRDAO) {
        super.setDao(servicioMasmovilExternalClientPRDAO);
    }

    @Override
    public void init() {
    }

    private void validate(ServicioMasmovilExternalClientPRDTO dto) throws RuleException, BusinessException {
        try {
            if (dto.getCodPaquete() == null || dto.getCodPaquete() == 0) {
                throw new RuleException(
                        utilsMessages.getMessage(FinalKeyPropertiesEnum.SERVICIOS_MASMOVIL_CLIENTE_EXTERNO_VALIDACION_COD_PAQUETE_OBLIGATORIO));
            }

            if (dto.getCodServicio() == null || dto.getCodServicio() == 0) {
                throw new RuleException(
                        utilsMessages.getMessage(FinalKeyPropertiesEnum.SERVICIOS_MASMOVIL_CLIENTE_EXTERNO_VALIDACION_COD_SERVICIO_OBLIGATORIO));
            }

            if (StringUtils.isBlank(dto.getPackageId())) {
                throw new RuleException(
                        utilsMessages.getMessage(FinalKeyPropertiesEnum.SERVICIOS_MASMOVIL_CLIENTE_EXTERNO_VALIDACION_PACKAGE_ID_OBLIGATORIO));
            }

            if (dto.getPackageType() == null) {
                throw new RuleException(
                        utilsMessages.getMessage(FinalKeyPropertiesEnum.SERVICIOS_MASMOVIL_CLIENTE_EXTERNO_VALIDACION_PACKAGE_TYPE_OBLIGATORIO));
            }

            // Verifico que no haya otra entrada igual a la que se quiere crear
            List<ServicioMasmovilExternalClientPRDTO> list = getDao().find(dto);

            if (!list.isEmpty()) {
                throw new RuleException(
                        utilsMessages.getMessage(FinalKeyPropertiesEnum.SERVICIOS_MASMOVIL_CLIENTE_EXTERNO_VALIDACION_REGISTRO_DUPLICADO));
            }
        } catch (GossanMapperException | SQLException e) {
            throw new BusinessException(e.getMessage(), e);
        }
    }

    @Override
    protected void beforeCreate(ServicioMasmovilExternalClientPRDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);

        validate(dto);
    }
}