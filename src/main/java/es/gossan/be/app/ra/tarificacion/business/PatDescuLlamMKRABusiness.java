package es.gossan.be.app.ra.tarificacion.business;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.ra.tarificacion.mapper.PatDescuLlamMKRAMapper;
import es.gossan.kernel.app.ra.tarificacion.business.IDescuLlamadaMKRABusiness;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.common.dto.app.ra.tarificacion.DescuLlamadaMKRADTO;
import es.gossan.common.dto.app.ra.tarificacion.PatDescuLlamMKRADTO;

@Component("patDescuLlamMKRABusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class PatDescuLlamMKRABusiness extends AdapterBasicBusiness<PatDescuLlamMKRADTO, PatDescuLlamMKRAMapper> implements IPatDescuLlamMKRABusiness {
    /**
     * serial uid
     */
    private static final long serialVersionUID = -390815363009537251L;

    @Autowired
    private IDescuLlamadaMKRABusiness descuLlamadaMKRABusiness;

    @Override
    @Autowired(required = true)
    public void setDao(PatDescuLlamMKRAMapper patDescuLlamMKRADAO) {
        super.setDao(patDescuLlamMKRADAO);
    }

    @Override
    public void init() {
    }

    @Override
    protected void beforeCreate(PatDescuLlamMKRADTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);
        if (dto.getImpPrecio() == null || dto.getImpPrecio().doubleValue() < 0) {
            dto.setImpPrecio(0d);
        }
        if (dto.getIndVisible() == null) {
            dto.setIndVisible(1);
        }
    }

    @Override
    protected void afterCreate(PatDescuLlamMKRADTO dto, PatDescuLlamMKRADTO created) throws RuleException, BusinessException, ApiException {
        super.afterCreate(dto, created);
        if (dto.getDescuentos() != null && !dto.getDescuentos().isEmpty()) {
            for (DescuLlamadaMKRADTO item : dto.getDescuentos()) {
                item.setPatronDescuento(dto);
                descuLlamadaMKRABusiness.create(item);
                item.setPatronDescuento(null); // Lo ponemos a null para que no se cree un ciclo
            }
        }
    }

    @Override
    protected void beforeModify(PatDescuLlamMKRADTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeModify(dto);

        DescuLlamadaMKRADTO ele = new DescuLlamadaMKRADTO();
        ele.setPatronDescuento(dto);
        this.descuLlamadaMKRABusiness.delete(ele); // limpiamos y seteamos lo nuevo.

        if (dto.getDescuentos() != null && !dto.getDescuentos().isEmpty()) {
            for (DescuLlamadaMKRADTO item : dto.getDescuentos()) {
                item.setPatronDescuento(dto);
                descuLlamadaMKRABusiness.create(item);
                item.setPatronDescuento(null); // Lo ponemos a null para que no se cree un ciclo
            }
        }
        if (dto.getImpPrecio() == null || dto.getImpPrecio().doubleValue() < 0) {
            dto.setImpPrecio(0d);
        }
        if (dto.getIndVisible() == null) {
            dto.setIndVisible(1);
        }
    }

    /**
     * @return the descuLlamadaMKRABusiness
     */
    public IDescuLlamadaMKRABusiness getDescuLlamadaMKRABusiness() {
        return descuLlamadaMKRABusiness;
    }

    /**
     * @param descuLlamadaMKRABusiness
     *            the descuLlamadaMKRABusiness to set
     */
    public void setDescuLlamadaMKRABusiness(IDescuLlamadaMKRABusiness descuLlamadaMKRABusiness) {
        this.descuLlamadaMKRABusiness = descuLlamadaMKRABusiness;
    }

}