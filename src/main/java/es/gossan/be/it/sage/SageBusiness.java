package es.gossan.be.it.sage;

import java.util.List;
import java.util.Set;

import org.apache.commons.lang3.NotImplementedException;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.system.param.business.IParamGSBusiness;
import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.sage.GSContext;
import es.gossan.sage.GSContextImpl;
import es.gossan.sage.GSException;
import es.gossan.sage.dto.ConsultaNIFDTO;
import es.gossan.sage.dto.ImpagoDTO;
import es.gossan.sage.dto.SClienteDTO;
import es.gossan.sage.dto.SFacturaDTO;
import es.gossan.sage.impago.ConsultaImpagoAPI;
import es.gossan.sage.impago.ConsultaImpagoAPIImpl;
import jakarta.annotation.PostConstruct;

@Component("sageBusiness")
@RequestScope
public class SageBusiness implements ISageBusiness {

    private static final Logger logger = LoggerFactory.getLogger(SageBusiness.class);

    @Autowired
    private IParamGSBusiness paramGSBusiness;

    private GSContext sage;

    private ConsultaImpagoAPI sageImpago;

    @PostConstruct
    public void init() {
        try {
            String societat = paramGSBusiness.obtenerValor(FinalParamGSEnum.INTEGRACION_SAGE_SOCIETAT);
            if (StringUtils.isBlank(societat)) {
                societat = "RFER";
            }

            sage = new GSContextImpl(paramGSBusiness.obtenerValor(FinalParamGSEnum.INTEGRACION_SAGE_URL_SERVICE),
                    paramGSBusiness.obtenerValor(FinalParamGSEnum.INTEGRACION_SAGE_KEY), societat);

            sageImpago = new ConsultaImpagoAPIImpl(paramGSBusiness.obtenerValor(FinalParamGSEnum.INTEGRACION_SAGE_IMPAGO_URL_SERVICE),
                    paramGSBusiness.obtenerValor(FinalParamGSEnum.INTEGRACION_SAGE_IMPAGO_USERNAME),
                    paramGSBusiness.obtenerValor(FinalParamGSEnum.INTEGRACION_SAGE_IMPAGO_PASSWORD));

        } catch (BusinessException be) {
            logger.error("Sage Init Failed", be);
            sage = null;
        }
    }

    @Override
    public void crearCliente(SClienteDTO sclientedto) throws BusinessException {
        throw new NotImplementedException("Método crearCliente no implementado");
    }

    @Override
    public void actualizarCliente(SClienteDTO sclientedto) throws BusinessException {
        throw new NotImplementedException("Método actualizarCliente no implementado");

    }

    @Override
    public void eliminarCliente(SClienteDTO sclientedto) throws BusinessException {
        throw new NotImplementedException("Método eliminarCliente no implementado");

    }

    @Override
    public SClienteDTO obtenerCliente(SClienteDTO sclientedto) throws BusinessException {
        throw new NotImplementedException("Método obtenerCliente no implementado");
    }

    @Override
    public void deshabilitarCliente(SClienteDTO sclientedto) throws BusinessException {
        throw new NotImplementedException("Método deshabilitarCliente no implementado");

    }

    @Override
    public void habilitarCliente(SClienteDTO sclientedto) throws BusinessException {
        throw new NotImplementedException("Método habilitarCliente no implementado");

    }

    @Override
    public List<SFacturaDTO> obtenerFacturas(SClienteDTO sclientedto) throws BusinessException {
        throw new NotImplementedException("Método obtenerFacturas no implementado");
    }

    @Override
    public ConsultaNIFDTO consultarClienteNIF(ConsultaNIFDTO dto) throws BusinessException {
        throw new NotImplementedException("Método consultarClienteNIF no implementado");
    }

    @Override
    public List<ImpagoDTO> obtenerImpagos() throws BusinessException {
        try {
            return sage.obtenerImpagos();
        } catch (GSException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_SAGE, e);
        }
    }

    @Override
    public Set<String> obtenerImpagosNew() throws BusinessException {
        try {
            return sageImpago.obtenerImpagosNew();
        } catch (GSException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_SAGE, e);
        }
    }

    @Override
    public void actualizarImpagos(ImpagoDTO dto) throws BusinessException {
        try {
            sage.actualizarImpagos(dto);
        } catch (GSException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_SAGE, e);
        }

    }

    @Override
    public int getStatusFactures(String factura) throws BusinessException {
        try {
            return sage.getStatusFactures(factura);
        } catch (GSException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_SAGE, e);
        }
    }

    @Override
    public int pagarFactura(String factura) throws BusinessException {
        try {
            return sage.pagarFactura(factura, paramGSBusiness.obtenerValor(FinalParamGSEnum.INTEGRACION_SAGE_PAGO_BANC));
        } catch (GSException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_SAGE, e);
        }
    }

}
