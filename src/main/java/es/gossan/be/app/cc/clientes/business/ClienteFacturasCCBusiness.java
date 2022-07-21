package es.gossan.be.app.cc.clientes.business;

import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.bi.facturacion.business.INumSerieBIBusiness;
import es.gossan.be.app.cc.clientes.mapper.ClienteFacturasCCMapper;
import es.gossan.be.app.co.cobros.business.IFormaPagoCOBusiness;
import es.gossan.be.app.co.cobros.business.IReferenciasRemesaCOBusiness;
import es.gossan.be.core.AdapterBasicBusiness;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessErrorCode;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.BusinessInternalException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.common.dto.app.bi.facturacion.NumSerieBIDTO;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.app.cc.clientes.ClienteFacturasCCDTO;
import es.gossan.common.dto.app.co.cobros.FormaPagoCODTO;
import es.gossan.common.dto.app.co.cobros.ReferenciasRemesaCODTO;
import es.gossan.common.lang.FinalKeyPropertiesEnum;
import es.gossan.common.utils.validate.ValidateCCCIBAN;

@Component("clienteFacturasCCBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class ClienteFacturasCCBusiness extends AdapterBasicBusiness<ClienteFacturasCCDTO, ClienteFacturasCCMapper>
        implements IClienteFacturasCCBusiness {
    /**
     * serial uid
     */
    private static final long serialVersionUID = 1848660281516557732L;

    @Autowired
    private IReferenciasRemesaCOBusiness referenciasRemesaCOBusiness;
    @Autowired
    private IClienteCCBusiness clienteCCBusiness;
    @Autowired
    private IFormaPagoCOBusiness formaPagoCOBusiness;
    @Autowired
    private INumSerieBIBusiness numSerieBIBusiness;

    @Override
    @Autowired(required = true)
    public void setDao(ClienteFacturasCCMapper clienteFacturasCCDAO) {
        super.setDao(clienteFacturasCCDAO);
    }

    @Override
    public void init() {
    }

    @Override
    protected void beforeCreate(ClienteFacturasCCDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);

        if (dto.getCliente() == null || dto.getCliente().getId() == null) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "cliente"));
        }

        if (StringUtils.isBlank(dto.getName())) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "name"));
        }

        if (dto.getFormapago() == null || dto.getFormapago().getId() == null) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "formapago"));
        }

        FormaPagoCODTO formaPago = formaPagoCOBusiness.findById(new FormaPagoCODTO(dto.getFormapago().getId()));

        if (formaPago.getCodN19() != null && formaPago.getCodN19() > 0) {
            if (!StringUtils.isBlank(dto.getTxtNumformatopago())) {
                String ccc = StringUtils.replace(StringUtils.replace(dto.getTxtNumformatopago(), " ", ""), "-", "");

                if (!StringUtils.isBlank(ccc) && ccc.length() == 20 && ValidateCCCIBAN.instance.validarCCCC(ccc)) {
                    ccc = ValidateCCCIBAN.instance.getIBAN(ccc);
                }

                if (!ValidateCCCIBAN.instance.validarIBAN(ccc)) {
                    throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_CCC_NVALID));
                } else {
                    dto.setTxtNumformatopago(ccc);
                }

            } else {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_CCC_OBLIGATORIO));
            }
        }

        // existe cliente
        if (clienteCCBusiness.clienteBasicoPorID(new ClienteCCDTO(dto.getCliente().getId())) == null) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_RECURSO_NO_ENCONTRADO));
        }

        // existe numSerie
        if (dto.getNumSerie() != null && dto.getNumSerie().getId() != null
                && numSerieBIBusiness.findById(new NumSerieBIDTO(dto.getNumSerie().getId())) == null) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_RECURSO_NO_ENCONTRADO));
        }

    }

    @Override
    protected void beforeFindById(ClienteFacturasCCDTO dto) throws RuleException, BusinessException {
        if (dto == null || dto.getContador() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                    "No se informado el id en la consulta al dao: " + getDao().getClass().getName());
        }
    }

    @Override
    protected void beforeModify(ClienteFacturasCCDTO dto) throws RuleException, BusinessException {
        if (dto == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                    "No se informado el dto de entrada - dao: " + getDao().getClass().getName() + "Desc: dto nulo");
        }

        if (dto.getContador() != null && dto.getContador().intValue() == 1) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CONFIGURACION_FACTURAS_EDIT_GENERICO));
        }
    }

    @Override
    protected void beforeDelete(ClienteFacturasCCDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeDelete(dto);

        if (dto.getContador() != null && dto.getContador().intValue() == 1) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CONFIGURACION_FACTURAS_DEL_GENERICO));
        }

        List<String> abonados = validarDelete(dto);
        if (!abonados.isEmpty()) {

            // No se pude eliminar, los abonados: lo están usando.
            StringBuilder sbuild = new StringBuilder();
            for (String ab : abonados) {
                sbuild.append(ab).append(", ");
            }
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CONFIGURACION_FACTURAS_DEL_ENUSO,
                    StringUtils.substringBeforeLast(sbuild.toString(), ",") + ";"));

        }
    }

    @Override
    protected void afterDelete(ClienteFacturasCCDTO dto) throws RuleException, BusinessException, ApiException {
        super.afterDelete(dto);
        try {
            if (!StringUtils.isBlank(dto.getTxtNumformatopago()) && !seUsaEnOtrasFormasDePago(dto) && getDao().validarExisteCliente(dto) == 0
                    && getDao().validarExisteCoRefRemesa(dto) > 0) {
                ReferenciasRemesaCODTO ref = new ReferenciasRemesaCODTO();
                ref.setCodCliente(dto.getCliente().getId());
                ref.setTxtCtaAct(dto.getTxtNumformatopago());
                referenciasRemesaCOBusiness.eliminarMandato(ref);
            }
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parametros");
        }
    }

    @Transactional(rollbackFor = BusinessInternalException.class)
    private boolean seUsaEnOtrasFormasDePago(ClienteFacturasCCDTO dto) throws BusinessException {
        try {
            return getDao().seUsaEnOtrasFormasDePago(dto) > 0;
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public List<String> validarDelete(ClienteFacturasCCDTO dto) throws BusinessException {
        if (dto == null || dto.getCliente() == null || dto.getCliente().getId() == null || dto.getContador() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parametros");
        }
        try {
            return getDao().validarDelete(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
    }
}