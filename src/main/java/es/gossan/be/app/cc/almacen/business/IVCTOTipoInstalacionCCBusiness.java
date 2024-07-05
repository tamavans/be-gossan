package es.gossan.be.app.cc.almacen.business;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.cc.almacen.mapper.IVCTOTipoInstalacionCCMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.common.dto.app.cc.almacen.IVCTOTipoInstalacionCCDTO;

@Component("ivCTOTipoInstalacionCCBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class IVCTOTipoInstalacionCCBusiness extends AdapterBasicBusiness<IVCTOTipoInstalacionCCDTO, IVCTOTipoInstalacionCCMapper>
        implements IIVCTOTipoInstalacionCCBusiness {
    /**
     * serail uid
     */
    private static final long serialVersionUID = -8004490215660352560L;

    @Override
    @Autowired(required = true)
    public void setDao(IVCTOTipoInstalacionCCMapper ivCTOTipoInstalacionCCDAO) {
        super.setDao(ivCTOTipoInstalacionCCDAO);
    }

    @Override
    public void init() {
    }
}