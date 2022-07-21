package es.gossan.be.app.bi.facturacion.business;

import java.util.Date;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.bi.facturacion.mapper.FacturaConceptoBIMapper;
import es.gossan.be.core.AdapterBasicBusiness;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessErrorCode;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.BusinessInternalException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.common.dto.app.bi.facturacion.FacturaConceptoBIDTO;

@Component("facturaConceptoBIBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class FacturaConceptoBIBusiness extends AdapterBasicBusiness<FacturaConceptoBIDTO, FacturaConceptoBIMapper>
        implements IFacturaConceptoBIBusiness {
    /**
     * 
     */
    private static final long serialVersionUID = 1407856616144399566L;

    @Override
    @Autowired(required = true)
    public void setDao(FacturaConceptoBIMapper facturaConceptoBIDAO) {
        super.setDao(facturaConceptoBIDAO);
    }

    @Override
    public void init() {
    }

    @Override
    protected void beforeCreate(FacturaConceptoBIDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);
        if (dto.getFecEfectividad() == null) {
            dto.setFecEfectividad(new Date());
        }

        dto.setFecSistema(new Date());
        revisarTXTRelacion(dto);
    }

    @Override
    protected void beforeModify(FacturaConceptoBIDTO dto) throws RuleException, BusinessException {
        if (dto == null || dto.getIndOrden() == null || dto.getFactura() == null || dto.getFactura().getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parametros");
        }
        dto.setFecSistema(new Date());
        revisarTXTRelacion(dto);
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void modificarConcepto(FacturaConceptoBIDTO dto) throws RuleException, BusinessException {
        beforeModify(dto);
        try {
            if (dto.getIndOrdenNuevo() == null || dto.getIndOrdenNuevo().longValue() < 0) {
                dto.setIndOrdenNuevo(dto.getIndOrden());
            }
            revisarTXTRelacion(dto);
            getDao().modificarConcepto(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
    }

    @Override
    protected void afterFind(List<FacturaConceptoBIDTO> list, FacturaConceptoBIDTO dto) throws RuleException, BusinessException {
        super.afterFind(list, dto);

        if (list != null && !list.isEmpty()) {
            for (FacturaConceptoBIDTO c : list) {
                if (!StringUtils.isEmpty(c.getTxtRelacion2()))
                    c.setTxtRelacion((StringUtils.isBlank(c.getTxtRelacion()) ? "" : c.getTxtRelacion()) + c.getTxtRelacion2());
            }
        }
    }

    @Override
    protected void beforeDelete(FacturaConceptoBIDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeDelete(dto);

        if (dto.getFactura() == null && dto.getFactura().getId() != null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                    "No se informado el dto.id de entrada - dao: " + getDao().getClass().getName());
        }
    }

    private void revisarTXTRelacion(FacturaConceptoBIDTO dto) {
        if (!StringUtils.isBlank(dto.getTxtRelacion()) && dto.getTxtRelacion().length() > 4000) {
            String trel = dto.getTxtRelacion();
            dto.setTxtRelacion(StringUtils.substring(trel, 0, 4000));
            dto.setTxtRelacion2(StringUtils.substring(trel, 4000));
        } else {
            dto.setTxtRelacion2(null);
        }
    }
}