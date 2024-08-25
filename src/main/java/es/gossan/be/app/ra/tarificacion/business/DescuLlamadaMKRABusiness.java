package es.gossan.be.app.ra.tarificacion.business;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.ra.tarificacion.mapper.DescuLlamadaMKRAMapper;
import es.gossan.kernel.app.ra.tarificacion.business.IBolsasMKRABusiness;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.common.dto.app.ra.tarificacion.DescuLlamadaMKRADTO;

@Component("descuLlamadaMKRABusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class DescuLlamadaMKRABusiness extends AdapterBasicBusiness<DescuLlamadaMKRADTO, DescuLlamadaMKRAMapper> implements IDescuLlamadaMKRABusiness {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -2818739089254736061L;

    @Autowired
    private IBolsasMKRABusiness bolsasMKRABusiness;

    @Override
    @Autowired(required = true)
    public void setDao(DescuLlamadaMKRAMapper descuLlamadaMKRADAO) {
        super.setDao(descuLlamadaMKRADAO);
    }

    @Override
    public void init() {
    }

    @Override
    protected void beforeCreate(DescuLlamadaMKRADTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);

        if (dto.getImpEstablecimiento() == null || dto.getImpEstablecimiento().doubleValue() < 0) {
            dto.setImpEstablecimiento(0d);
        }

        if (dto.getTipValor() == null || dto.getTipValor().getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parametros");
        }

        // el tipo 9 aplica el importe el resto de tipos que tienen bolsa no lo hacen
        if (dto.getTipValor().getIndBolsa() != null && dto.getTipValor().getIndBolsa().intValue() == 1
                && dto.getTipValor().getId().longValue() != 9) {
            dto.setImpDescuento(0d);
        }

        if (dto.getBolsa() != null && dto.getBolsa().getId() == null) {
            if ((dto.getBolsa().getNumMinutos() != null && dto.getBolsa().getNumMinutos().longValue() > 0)
                    || (dto.getBolsa().getImpConsumoMinimo() != null && dto.getBolsa().getImpConsumoMinimo().doubleValue() > 0)) {
                bolsasMKRABusiness.create(dto.getBolsa());
            }
        }
    }

    @Override
    public List<String> obtenerPrefijos() throws BusinessException {
        try {
            return getDao().obtenerPrefijos();
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    /**
     * @return the bolsasMKRABusiness
     */
    public IBolsasMKRABusiness getBolsasMKRABusiness() {
        return bolsasMKRABusiness;
    }

    /**
     * @param bolsasMKRABusiness
     *            the bolsasMKRABusiness to set
     */
    public void setBolsasMKRABusiness(IBolsasMKRABusiness bolsasMKRABusiness) {
        this.bolsasMKRABusiness = bolsasMKRABusiness;
    }

}