package es.gossan.be.app.bi.facturacion.business;

import java.util.List;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.bi.facturacion.mapper.ImpuestoBIMapper;
import es.gossan.be.core.AdapterBasicBusiness;
import es.gossan.be.core.exceptions.BusinessErrorCode;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.BusinessInternalException;
import es.gossan.common.dto.app.bi.facturacion.ImpuestoBIDTO;

@Component("impuestoBIBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class ImpuestoBIBusiness extends AdapterBasicBusiness<ImpuestoBIDTO, ImpuestoBIMapper> implements IImpuestoBIBusiness {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 6369479330993314307L;
    private static final Logger logger = Logger.getLogger(ImpuestoBIBusiness.class);

    @Override
    @Autowired(required = true)
    public void setDao(ImpuestoBIMapper impuestoBIDAO) {
        super.setDao(impuestoBIDAO);
    }

    @Override
    public void init() {
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public ImpuestoBIDTO obtenerImpuestoConcepto(ImpuestoBIDTO dto) throws BusinessException {
        if (dto == null || dto.getCodConcepto() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Error parametros");
        }
        try {
            List<ImpuestoBIDTO> l = getDao().obtenerImpuestoConcepto(dto);

            if (l != null && l.size() == 1) {
                return l.get(0);
            }

            if (l == null || l.isEmpty()) {
                logger.warn("El concepto no tiene impuesto asociado [" + String.valueOf(dto.getCodConcepto()) + "]");
                return null;
            }

            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                    "Tiene más de un impuesto asociado [" + String.valueOf(dto.getCodConcepto()) + "]: " + String.valueOf(l.size()));
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public Double obtenerImpuestoServicio(ImpuestoBIDTO dto) throws BusinessException {
        if (dto == null || dto.getCodServicio() == null || dto.getCodCatImpositiva() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Error parametros");
        }
        try {
            return getDao().obtenerImpuestoServicio(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

}
