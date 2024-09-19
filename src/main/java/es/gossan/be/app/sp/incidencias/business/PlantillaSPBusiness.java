package es.gossan.be.app.sp.incidencias.business;

import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.sp.incidencias.mapper.PlantillaSPMapper;
import es.gossan.kernel.app.sp.incidencias.business.IPlantillaIncidenciaSPBusiness;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.common.dto.app.sp.incidencias.PlantillaIncidenciaSPDTO;
import es.gossan.common.dto.app.sp.incidencias.PlantillaSPDTO;
import es.gossan.common.lang.FinalKeyPropertiesEnum;

@Component("plantillaSPBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class PlantillaSPBusiness extends AdapterBasicBusiness<PlantillaSPDTO, PlantillaSPMapper> implements IPlantillaSPBusiness {
    /**
     * 
     */
    private static final long serialVersionUID = 3224806192654213789L;

    @Autowired
    private IPlantillaIncidenciaSPBusiness plantillaIncidenciaSPBusiness;

    @Override
    @Autowired(required = true)
    public void setDao(PlantillaSPMapper plantillaSPDAO) {
        super.setDao(plantillaSPDAO);
    }

    @Override
    public void init() {
    }

    @Override
    protected void beforeDelete(PlantillaSPDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeDelete(dto);

        List<PlantillaIncidenciaSPDTO> plantillasIncidencias;

        plantillasIncidencias = plantillaIncidenciaSPBusiness.find((new PlantillaIncidenciaSPDTO()).setPlantillaObject(dto));

        for (PlantillaIncidenciaSPDTO plantillaIncidencia : plantillasIncidencias) {
            plantillaIncidenciaSPBusiness.delete(plantillaIncidencia);
        }
    }

    @Override
    protected void afterCreate(PlantillaSPDTO dto, PlantillaSPDTO created) throws RuleException, BusinessException, ApiException {
        super.afterCreate(dto, created);
        //
        // Guardo las incidencias
        //
        if (dto.getIncidencias() != null && !dto.getIncidencias().isEmpty()) {
            for (PlantillaIncidenciaSPDTO plantillaIncidencia : dto.getIncidencias()) {

                plantillaIncidencia.setPlantilla(dto);

                plantillaIncidenciaSPBusiness.create(plantillaIncidencia);
            }
        }
    }

    @Override
    protected void afterModify(PlantillaSPDTO dto) throws RuleException, BusinessException, ApiException {
        super.afterModify(dto);
        //
        // Actualizo las incidencia
        //
        if (dto.getIncidencias() != null && !dto.getIncidencias().isEmpty()) {
            for (PlantillaIncidenciaSPDTO plantillaIncidencia : dto.getIncidencias()) {

                plantillaIncidencia.setPlantilla(dto);

                if (plantillaIncidencia.getId() != null) {
                    plantillaIncidenciaSPBusiness.modify(plantillaIncidencia);
                } else {
                    plantillaIncidenciaSPBusiness.create(plantillaIncidencia);
                }
            }
        }
    }

    @Override
    protected void beforeCreate(PlantillaSPDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);

        if (StringUtils.isBlank(dto.getName())) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_FALTAN_PARAMETROS));
        }
    }

    @Override
    protected void beforeModify(PlantillaSPDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);

        if (StringUtils.isBlank(dto.getName())) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_FALTAN_PARAMETROS));
        }
    }

}