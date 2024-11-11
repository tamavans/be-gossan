package es.gossan.be.app.st.personalizacion.validaciones.clientes;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.cc.clientes.mapper.ClienteCCMapper;
import es.gossan.be.app.st.personalizacion.validaciones.ValidarEntidades;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.app.gs.param.ParamGSDTO;
import es.gossan.common.lang.FinalKeyPropertiesEnum;
import es.gossan.common.utils.Constantes;
import es.gossan.common.utils.UtilsEnum;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.core.utils.IUtilsMessages;
import es.gossan.kernel.system.param.business.IParamGSBusiness;

@Component("genericoValidarCliente")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class ValidarClienteImpl implements ValidarEntidades<ClienteCCDTO> {

    private static Logger LOGGER = LoggerFactory.getLogger(ValidarClienteImpl.class);

    @Autowired
    @Qualifier("clienteCCDAO")
    private ClienteCCMapper dao;
    @Autowired
    protected IUtilsMessages utilsMessages;
    @Autowired
    private IParamGSBusiness paramGSBusiness;

    @Override
    public void validar(ClienteCCDTO cliente) throws RuleException, BusinessException, ApiException {
        if (cliente != null) {

            generarUsuarioAreaCliente(cliente);

            validarUsuarioWeb(cliente);
        }

    }

    /**
     * @param cliente
     * @throws RuleException
     */

    void validarUsuarioWeb(ClienteCCDTO dto) throws RuleException, BusinessException {

        // Validamos el usu web
        if (dto.getTxtUsuarioWeb() != null && !StringUtils.isBlank(dto.getTxtUsuarioWeb())) {
            Long valor = null;
            try {
                valor = getDao().buscarWebUserUnico(dto);
            } catch (Exception e) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
            }
            if (valor != null && valor.longValue() > 0) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_EDITAR_CLIENTE_USU_WEB_UNICO));
            }
        }
    }

    void generarUsuarioAreaCliente(ClienteCCDTO cliente) {
        if (StringUtils.isBlank(cliente.getTxtUsuarioWeb())) {
            try {
                ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.GEN_USUARIO_AREA_CLIENTE);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    if (StringUtils.equals(Constantes.AreaCliente.USUARIO_DNI, param.getValor())) {
                        cliente.setTxtUsuarioWeb(cliente.getTxtIndfiscal());
                    } else {
                        // if (StringUtils.equals(Constantes.AreaCliente.USUARIO_COD_CLIENTE, param.getValor()))
                        cliente.setTxtUsuarioWeb(String.valueOf(cliente.getCodCliente()));
                    }
                    cliente.setTxtPasswordWeb(UtilsEnum.instance.generarCadenaAleatoria(12));
                }
            } catch (BusinessException e) {
                LOGGER.error(e.getMessage(), e);
            }
        }
    }

    /**
     * @return the dao
     */
    public ClienteCCMapper getDao() {
        return dao;
    }

    /**
     * @param dao
     *            the dao to set
     */
    public void setDao(ClienteCCMapper dao) {
        this.dao = dao;
    }

    public IParamGSBusiness getParamGSBusiness() {
        return paramGSBusiness;
    }

    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }
}
