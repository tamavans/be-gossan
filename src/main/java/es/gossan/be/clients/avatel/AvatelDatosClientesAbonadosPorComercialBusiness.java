package es.gossan.be.clients.avatel;

import java.sql.SQLException;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.clients.avatel.dto.AvatelDatosClientesAbonadosPorComercialDTO;
import es.gossan.be.clients.avatel.dto.clientes.ClienteCCLiteDTO;
import es.gossan.be.clients.avatel.mapper.AvatelDatosClientesAbonadosPorComercialMapper;
import es.gossan.be.config.ContextApp;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.kernel.security.dto.GosUserDTO;

@Component("avatelDatosClientesAbonadosPorComercialBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class AvatelDatosClientesAbonadosPorComercialBusiness
        extends AdapterBasicBusiness<AvatelDatosClientesAbonadosPorComercialDTO, AvatelDatosClientesAbonadosPorComercialMapper>
        implements IAvatelDatosClientesAbonadosPorComercialBusiness {

    /**
     * 
     */
    private static final long serialVersionUID = 2809636180905106066L;

    @Autowired
    private ContextApp contextApp;

    @Override
    @Autowired(required = true)
    public void setDao(AvatelDatosClientesAbonadosPorComercialMapper avatelDatosClientesAbonadosPorComercialDAO) {
        super.setDao(avatelDatosClientesAbonadosPorComercialDAO);
    }

    @Override
    public void init() {
    }

    @Override
    public List<ClienteCCLiteDTO> findPorComercial(AvatelDatosClientesAbonadosPorComercialDTO dto) throws BusinessException {
        List<ClienteCCLiteDTO> find = null;
        try {
            GosUserDTO gosUser = contextApp.getUser();
            if (gosUser.getDominios() != null && !gosUser.getDominios().isEmpty()) {
                dto.setListadoDominio(gosUser.getDominios());
            }

            find = getDao().findPorComercial(dto);
        } catch (GossanMapperException | SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
        return find;
    }
}