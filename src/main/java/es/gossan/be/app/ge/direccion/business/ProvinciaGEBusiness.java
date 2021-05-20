package es.gossan.be.app.ge.direccion.business;

import java.sql.SQLException;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.bi.facturacion.business.IZonaImpositivaBIBusiness;
import es.gossan.be.app.bi.facturacion.business.IZonaImpositivaProvinciaBIBusiness;
import es.gossan.be.app.ge.direccion.mapper.ProvinciaGEMapper;
import es.gossan.be.core.AdapterBasicBusiness;
import es.gossan.be.core.exceptions.BusinessErrorCode;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.BusinessInternalException;
import es.gossan.be.core.exceptions.GossanMapperException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.system.ssh.ISSHBusiness;
import es.gossan.common.dto.app.bi.facturacion.ZonaImpositivaBIDTO;
import es.gossan.common.dto.app.bi.facturacion.ZonaImpositivaProvinciaBIDTO;
import es.gossan.common.dto.app.ge.direccion.ProvinciaGEDTO;
import es.gossan.common.lang.FinalKeyPropertiesEnum;

@Component("provinciaGEBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class ProvinciaGEBusiness extends AdapterBasicBusiness<ProvinciaGEDTO, ProvinciaGEMapper> implements IProvinciaGEBusiness {

    /**
     * 
     */
    private static final long serialVersionUID = 851064055401237838L;
    private static final Logger logger = Logger.getLogger(ProvinciaGEBusiness.class);

    @Autowired
    private IZonaImpositivaBIBusiness zonaImpositivaBIBusiness;
    @Autowired
    private IZonaImpositivaProvinciaBIBusiness zonaImpositivaProvinciaBIBusiness;
    @Autowired
    private ISSHBusiness sshBusiness;

    @Override
    @Autowired(required = true)
    public void setDao(ProvinciaGEMapper provinciaGEDAO) {
        super.setDao(provinciaGEDAO);
    }

    @Override
    public void init() {
    }

    @Override
    protected void beforeCreate(ProvinciaGEDTO dto) throws RuleException, BusinessException {
        super.beforeCreate(dto);
        List<ProvinciaGEDTO> list = null;

        if (StringUtils.isBlank(dto.getName())) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_PROV_VAL_NAME));
        } else {
            dto.setName(StringUtils.trim(dto.getName()));
        }

        if (dto.getOrder() != null && dto.getOrder().intValue() <= 0) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_PROV_VAL_DEFAULT));
        }

        if (dto.getPaisGEDTO() != null && dto.getPaisGEDTO().getId() != null && dto.getPaisGEDTO().getId().intValue() <= 0) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_PROV_VAL_COUNTRY));
        }

        try {
            list = getDao().exists(dto);
            if (list != null && !list.isEmpty()) {
                for (ProvinciaGEDTO item : list) {
                    if (item.getPaisGEDTO().getId().equals(dto.getPaisGEDTO().getId())) {
                        throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_PROV_VAL_EXISTS));
                    }
                }
            }
        } catch (GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        } catch (SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    @Override
    protected void beforeModify(ProvinciaGEDTO dto) throws RuleException, BusinessException {
        super.beforeModify(dto);
        List<ProvinciaGEDTO> list = null;

        if (StringUtils.isBlank(dto.getName())) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_PROV_VAL_NAME));
        } else {
            dto.setName(StringUtils.trim(dto.getName()));
        }

        if (dto.getOrder() != null && dto.getOrder().intValue() <= 0) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_PROV_VAL_DEFAULT));
        }

        if (dto.getPaisGEDTO() != null && dto.getPaisGEDTO().getId() != null && dto.getPaisGEDTO().getId().intValue() <= 0) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_PROV_VAL_COUNTRY));
        }

        try {
            list = getDao().exists(dto);
            if (list != null && !list.isEmpty()) {
                for (ProvinciaGEDTO item : list) {
                    if (item.getPaisGEDTO().getId().equals(dto.getPaisGEDTO().getId()) && !dto.getId().equals(item.getId())) {
                        throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_PROV_VAL_EXISTS));
                    }
                }
            }
        } catch (GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        } catch (SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    @Override
    protected void beforeDelete(ProvinciaGEDTO dto) throws RuleException, BusinessException {
        super.beforeDelete(dto);
        try {
            if (getDao().erasable(dto).intValue() != 0) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_RESTRIC_PROV));
            }
        } catch (GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                    "Error al procesar la query - dao: " + getDao().getClass().getName());
        } catch (SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                    "Error al procesar la query - dao: " + getDao().getClass().getName());
        }
    }

    @Override
    protected void afterCreate(ProvinciaGEDTO dto, ProvinciaGEDTO created) throws RuleException, BusinessException {
        super.afterCreate(dto, created);

        ZonaImpositivaProvinciaBIDTO zonaImpositivaProvincia;
        Calendar calendar;

        calendar = Calendar.getInstance();
        calendar.set(calendar.get(Calendar.YEAR) - 1, 0, 1, 0, 0, 0);

        zonaImpositivaProvincia = new ZonaImpositivaProvinciaBIDTO();
        zonaImpositivaProvincia.setCodProvincia(created.getId());
        if (created.getZonaImpositiva() == null || created.getZonaImpositiva().getId() == null) {
            List<ZonaImpositivaBIDTO> zList = zonaImpositivaBIBusiness.obtenerZonaImpositivaDefault();
            if (zList != null && !zList.isEmpty()) {
                zonaImpositivaProvincia.setCodZonaImpositiva(zList.get(0).getId());
            } else {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Se solicita crear una provincia sin zona impositiva.");
            }
        } else {
            zonaImpositivaProvincia.setCodZonaImpositiva(created.getZonaImpositiva().getId());
        }
        zonaImpositivaProvincia.setFecDesde(calendar.getTime());

        zonaImpositivaProvinciaBIBusiness.create(zonaImpositivaProvincia);

        new Thread(new Runnable() {

            @Override
            public void run() {
                try {
                    if (sshBusiness.comprobarEstadoProceso()) {
                        sshBusiness.pararProcesoFactuacion();
                    }
                } catch (Exception ex) {
                    logger.error(ex.getMessage(), ex);
                }

            }
        }).start();
    }

    @Override
    protected void afterModify(ProvinciaGEDTO dto) throws RuleException, BusinessException {
        super.afterModify(dto);

        ZonaImpositivaProvinciaBIDTO zonaImpositivaProvinciaOld;
        List<ZonaImpositivaProvinciaBIDTO> listZonaImpositivaProvincia;
        ZonaImpositivaProvinciaBIDTO zonaImpositivaProvinciaNew;
        Date fechaModificacion = new Date();
        /*
         * Busco la última estrada de la zona impositiva de la provincia
         */
        zonaImpositivaProvinciaOld = new ZonaImpositivaProvinciaBIDTO();
        zonaImpositivaProvinciaOld.setCodProvincia(dto.getId());

        listZonaImpositivaProvincia = zonaImpositivaProvinciaBIBusiness.find(zonaImpositivaProvinciaOld);

        if (listZonaImpositivaProvincia != null) {
            /*
             * Sólo puede existir una tupla
             */
            if (listZonaImpositivaProvincia.size() > 1) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                        "Se ha encontrado más de una Zona Impositiva para una Provincia para el último COD_SEC");
            }

            zonaImpositivaProvinciaOld = listZonaImpositivaProvincia.get(0);
        }
        /*
         * Si la zona impositiva no ha sufrido cambio no hacemos nada
         */
        if (!dto.getZonaImpositiva().getId().equals(zonaImpositivaProvinciaOld.getCodZonaImpositiva())) {
            zonaImpositivaProvinciaOld.setFecHasta(fechaModificacion);

            zonaImpositivaProvinciaBIBusiness.modify(zonaImpositivaProvinciaOld);
            /*
             * Creo la nueva entrada con la fecha de cambio
             */
            zonaImpositivaProvinciaNew = new ZonaImpositivaProvinciaBIDTO();
            zonaImpositivaProvinciaNew.setCodProvincia(dto.getId());
            zonaImpositivaProvinciaNew.setCodZonaImpositiva(dto.getZonaImpositiva().getId());
            zonaImpositivaProvinciaNew.setFecDesde(fechaModificacion);

            zonaImpositivaProvinciaBIBusiness.create(zonaImpositivaProvinciaNew);
        }
    }

    @Override
    protected void afterDelete(ProvinciaGEDTO dto) throws RuleException, BusinessException {
        super.afterDelete(dto);

        ZonaImpositivaProvinciaBIDTO zonaImpositivaProvincia;

        zonaImpositivaProvincia = new ZonaImpositivaProvinciaBIDTO();
        zonaImpositivaProvincia.setCodProvincia(dto.getId());

        zonaImpositivaProvinciaBIBusiness.delete(zonaImpositivaProvincia);
    }

}
