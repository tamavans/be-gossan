package es.gossan.be.app.bi.facturacion.business;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.bi.facturacion.mapper.DatosGeneralesBIMapper;
import es.gossan.be.core.AdapterBasicBusiness;
import es.gossan.be.core.exceptions.BusinessErrorCode;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.BusinessInternalException;
import es.gossan.common.dto.app.bi.facturacion.DatosGeneralesBIDTO;

@Component("datosGeneralesBIBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class DatosGeneralesBIBusiness extends AdapterBasicBusiness<DatosGeneralesBIDTO, DatosGeneralesBIMapper> implements IDatosGeneralesBIBusiness {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -4938009300446890124L;

    @Override
    @Autowired(required = true)
    public void setDao(DatosGeneralesBIMapper datosGeneralesBIDAO) {
        super.setDao(datosGeneralesBIDAO);
    }

    @Override
    public void init() {
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public DatosGeneralesBIDTO obtenerDatosGenerales() throws BusinessException {
        DatosGeneralesBIDTO dato = null;
        List<DatosGeneralesBIDTO> list = null;
        try {
            list = getDao().getAll();
            if (list != null && !list.isEmpty()) {
                dato = list.get(0);
            }
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
        return dato;
    }
}