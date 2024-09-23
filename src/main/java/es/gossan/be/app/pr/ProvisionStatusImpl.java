package es.gossan.be.app.pr;

import java.util.Set;
import java.util.TreeSet;

import jakarta.annotation.PostConstruct;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.system.param.business.IParamGSBusiness;
import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.app.gs.param.ParamGSDTO;
import es.gossan.common.dto.app.pr.ProvisionEnum;

@Component("provisionStatus")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.SUPPORTS)
public class ProvisionStatusImpl implements IProvisionStatus {

    private Logger logger = LoggerFactory.getLogger(ProvisionStatusImpl.class);

    @Autowired
    private IParamGSBusiness paramGSBusiness;
    private Set<ProvisionEnum> provisionesActivas = null;

    @PostConstruct
    public void init() {
        provisionesActivas = new TreeSet<>();

        try {
            ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.ALEA_FELIX);
            if (param != null && !StringUtils.isBlank(param.getValor()))
                provisionesActivas.add(ProvisionEnum.FELIX);

            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.GS_KWS_URL);
            if (param != null && !StringUtils.isBlank(param.getValor()))
                provisionesActivas.add(ProvisionEnum.KRILL);

            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.ATENEA_AUTH_URL);
            if (param != null && !StringUtils.isBlank(param.getValor()))
                provisionesActivas.add(ProvisionEnum.ATENEA);

            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.AIRE_MOVIL_WSDL);
            if (param != null && !StringUtils.isBlank(param.getValor()))
                provisionesActivas.add(ProvisionEnum.AIRENETWORK);

            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.GOLIX_URL);
            if (param != null && !StringUtils.isBlank(param.getValor()))
                provisionesActivas.add(ProvisionEnum.GOLIX);

        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
        }
    }

    @Override
    public boolean isActive(ProvisionEnum provision) {
        return provisionesActivas.contains(provision);
    }

}
