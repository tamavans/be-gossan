package es.gossan.be.clients.emagina.business;

import java.util.List;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.cc.clientes.business.IClienteCCBusiness;
import es.gossan.be.app.cc.clientes.business.IGestionDocumentalCCBusiness;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.BusinessInternalException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.be.system.param.business.IParamGSBusiness;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.app.cc.clientes.GestionDocumentalCCDTO;
import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.app.gs.param.ParamGSDTO;

@Component("emaginaMigracionGDBusiness")
@RequestScope
public class EmaginaMigracionGDBusiness implements IEmaginaMigracionGDBusiness {

    private static final Logger logger = Logger.getLogger(EmaginaMigracionGDBusiness.class);

    @Autowired
    private IParamGSBusiness paramGSBusiness;

    @Autowired
    private IGestionDocumentalCCBusiness gestionDocumentalCCBusiness;

    @Autowired
    private IClienteCCBusiness clienteCCBusiness;

    public EmaginaMigracionGDBusiness() {
        super();
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRES_NEW)
    public String controlMigracionGestionDocumental() throws RuleException, BusinessException {
        ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.GDFTP_PATH);

        if (param == null || StringUtils.isBlank(param.getValor())) {
            throw new BusinessException("No se ha definido el gparam GDFTP_PATH", new InternalErrorException());
        }

        GDFTP vFTPStrategy = new GDFTP(param.getValor());

        List<GestionDocumentalCCDTO> documentList = gestionDocumentalCCBusiness.findAll(new GestionDocumentalCCDTO());
        Map<Long, String> clientMap = vFTPStrategy.getIndfiscalMap();

        for (GestionDocumentalCCDTO documento : documentList) {
            if (documento != null && !clientMap.containsKey(documento.getCodCliente())) {
                ClienteCCDTO cliente = clienteCCBusiness.findById(new ClienteCCDTO(documento.getCodCliente()));

                if (cliente != null && !StringUtils.isBlank(cliente.getTxtIndfiscal())) {
                    clientMap.put(documento.getCodCliente(), cliente.getTxtIndfiscal());
                }
            }

            gestionDocumentalCCBusiness.getFile(documento);

            try {
                vFTPStrategy.persistFile(documento);
            } catch (BusinessException e) {
                e.printStackTrace();
                logger.error(String.format("Migrado id:[%d] DNI:[%s] Tipo:[%s] File:[%s] Error: %s", //
                        documento.getId(), //
                        clientMap.getOrDefault(documento.getCodCliente(), String.format("UNKNOWN-%d", documento.getCodCliente())), //
                        GDFTP.normalizar(documento.getTipo()), //
                        GDFTP.normalizar(documento.getName()), //
                        e.getMessage() //
                ));
                continue;
            }

            logger.info(String.format("Migrado id:[%d] DNI:[%s] Tipo:[%s] File:[%s]", //
                    documento.getId(), //
                    clientMap.getOrDefault(documento.getCodCliente(), String.format("UNKNOWN-%d", documento.getCodCliente())), //
                    GDFTP.normalizar(documento.getTipo()), //
                    GDFTP.normalizar(documento.getName()) //
            ));

            try {
                gestionDocumentalCCBusiness.delete(documento);
            } catch (BusinessException | RuleException | ApiException e) {
                logger.error(String.format("Error al eliminar el documento %d", documento.getId()));
                e.printStackTrace();
            }
        }

        return "";
    }

}
