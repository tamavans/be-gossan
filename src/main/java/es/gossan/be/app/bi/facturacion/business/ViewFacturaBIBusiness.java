package es.gossan.be.app.bi.facturacion.business;

import java.sql.SQLException;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.bi.facturacion.mapper.ViewFacturaBIMapper;
import es.gossan.kernel.app.co.cobros.business.ICarteraCOBusiness;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.common.dto.app.bi.facturacion.FacturaBIDTO;
import es.gossan.common.dto.app.bi.facturacion.ViewFacturaBIDTO;
import es.gossan.common.dto.app.co.cobros.CarteraCODTO;

@Component("viewFacturaBIBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class ViewFacturaBIBusiness extends AdapterBasicBusiness<ViewFacturaBIDTO, ViewFacturaBIMapper> implements IViewFacturaBIBusiness {
    /**
     * 
     */
    private static final long serialVersionUID = -5203983206708615196L;

    @Autowired
    private ICarteraCOBusiness carteraCOBusiness;

    @Override
    @Autowired(required = true)
    public void setDao(ViewFacturaBIMapper viewFacturaBIDAO) {
        super.setDao(viewFacturaBIDAO);
    }

    @Override
    public void init() {
    }

    @Override
    protected void beforeFindById(ViewFacturaBIDTO dto) throws RuleException, BusinessException {
        if (dto == null || dto.getNumFactinterno() == null || dto.getTipoFactura() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                    "No se informado el id en la consulta al dao: " + getDao().getClass().getName());
        }
    }

    @Override
    public List<ViewFacturaBIDTO> findFacturasByCliente(ViewFacturaBIDTO dto) throws BusinessException, RuleException, ApiException {
        List<ViewFacturaBIDTO> list = null;
        List<CarteraCODTO> carteraList = null;

        if (dto != null && dto.getCodCliente() != null) {
            try {
                list = getDao().findFacturasByCliente(dto);

                for (ViewFacturaBIDTO viewFacturaLoop : list) {
                    carteraList = carteraCOBusiness.find(new CarteraCODTO(new FacturaBIDTO(viewFacturaLoop.getNumFactinterno())));

                    viewFacturaLoop.setImporteEnCartera(0d);

                    for (CarteraCODTO carteraLoop : carteraList) {
                        viewFacturaLoop.setImporteEnCartera(viewFacturaLoop.getImporteEnCartera() + carteraLoop.getImpDebe());
                    }
                }
            } catch (GossanMapperException e) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
            } catch (SQLException sql) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), sql);
            }
        } else {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), new Exception("findFacturasByCliente"));
        }
        return list;
    }
}