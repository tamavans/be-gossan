package es.gossan.be.app.cc.clientes.business;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.be.config.ContextApp;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.system.param.business.IParamGSBusiness;
import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.app.gs.param.ParamGSDTO;
import es.gossan.common.utils.Constantes;

@Component("gestionDocumentalFactory")
@Scope("prototype")
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class GestionDocumentalFactoryImpl implements IGestionDocumentalFactory {

    @Autowired
    private IParamGSBusiness paramGSBusiness;

    @Autowired
    private ContextApp contextApp;

    @Override
    public IGestionDocumentalStrategy getStrategy() throws RuleException, BusinessException, ApiException {

        ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.GESTIONDOCUMENTAL_STORE);
        if (param != null) {
            return getStrategy(param.getValor());
        } else {
            return getStrategy(null);
        }
    }

    @Override
    public IGestionDocumentalStrategy getStrategy(String strategy) throws RuleException, BusinessException, ApiException {
        if (!StringUtils.isBlank(strategy) && Constantes.GestionDocumental.GOOGLE_DRIVE_STRATEGY.equals(strategy)) {
            return getGoogleDriveStrategy();
        } else {
            return getDiskStrategy();
        }
    }

    private IGestionDocumentalStrategy getGoogleDriveStrategy() throws RuleException, BusinessException, ApiException {
        IGestionDocumentalStrategy googleDriveStrategy = null;
        ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.GDRIVE_KEY_FILE);
        String pkFile = param.getValor();
        param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.GDRIVE_KEY_FOLDER);
        if (param == null || StringUtils.isBlank(param.getValor())) {
            GDGDrive gdTemp = new GDGDrive(pkFile, "");
            String directory = gdTemp.createDirectory(contextApp.getProfile().name());
            param = new ParamGSDTO();
            param.setKey(FinalParamGSEnum.GDRIVE_KEY_FOLDER.name());
            param.setValor(directory);
            param.setDescripcion("Id directorio gestión documental en GDRIVE");
            paramGSBusiness.create(param);
            googleDriveStrategy = gdTemp;
        } else {
            googleDriveStrategy = new GDGDrive(pkFile, param.getValor());
        }
        return googleDriveStrategy;
    }

    private IGestionDocumentalStrategy getDiskStrategy() throws RuleException, BusinessException {
        IGestionDocumentalStrategy diskFileStrategy = null;
        ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.GESTIONDOCUMENTAL_PWD);
        if (param != null && !StringUtils.isBlank(param.getValor())) {
            diskFileStrategy = new GDDisk(param.getValor());
        }
        param = null;
        return diskFileStrategy;
    }

}
