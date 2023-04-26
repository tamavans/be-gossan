package es.gossan.be.clients.emagina.business;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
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
import es.gossan.be.core.exceptions.BusinessErrorCode;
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

    private String pathMigracion = null;
    private Map<Long, String> indfiscalMap;

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRES_NEW)
    public String controlMigracionGestionDocumental(Long codCliente) throws RuleException, BusinessException {
        ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.EMAGINA_MIGRACION_GD_PATH);

        if (param == null || StringUtils.isBlank(param.getValor())) {
            throw new BusinessException(String.format("No se ha definido el gparam %s", FinalParamGSEnum.EMAGINA_MIGRACION_GD_PATH),
                    new InternalErrorException());
        }

        pathMigracion = param.getValor();

        List<GestionDocumentalCCDTO> documentList;

        if (codCliente == null) {
            documentList = gestionDocumentalCCBusiness.findAll(new GestionDocumentalCCDTO());
        } else {
            GestionDocumentalCCDTO gestionDocumentalFilter = new GestionDocumentalCCDTO();
            gestionDocumentalFilter.setCodCliente(codCliente);
            documentList = gestionDocumentalCCBusiness.find(gestionDocumentalFilter);
        }

        if (documentList != null) {
            indfiscalMap = new HashMap<>();

            for (GestionDocumentalCCDTO documento : documentList) {
                if (!indfiscalMap.containsKey(documento.getCodCliente())) {
                    List<ClienteCCDTO> clienteList = clienteCCBusiness.find(new ClienteCCDTO(documento.getCodCliente()));

                    if (clienteList == null || clienteList.isEmpty()) {
                        logger.info(String.format("Error cliente %d no encontrado", documento.getCodCliente()));
                        continue;
                    } else {
                        indfiscalMap.put(documento.getCodCliente(), clienteList.get(0).getTxtIndfiscal());
                    }
                }

                gestionDocumentalCCBusiness.getFile(documento);

                try {
                    migrar(documento);
                } catch (BusinessException e) {
                    e.printStackTrace();
                    logger.error(String.format("Migrado id:[%d] DNI:[%s] Tipo:[%s] File:[%s] Error: %s", //
                            documento.getId(), //
                            indfiscalMap.getOrDefault(documento.getCodCliente(), String.format("UNKNOWN-%d", documento.getCodCliente())), //
                            normalizar(documento.getTipo()), //
                            normalizar(documento.getName()), //
                            e.getMessage() //
                    ));
                    continue;
                }

                logger.info(String.format("Migrado id:[%d] DNI:[%s] Tipo:[%s] File:[%s]", //
                        documento.getId(), //
                        indfiscalMap.getOrDefault(documento.getCodCliente(), String.format("UNKNOWN-%d", documento.getCodCliente())), //
                        normalizar(documento.getTipo()), //
                        normalizar(documento.getName()) //
                ));

                try {
                    gestionDocumentalCCBusiness.delete(documento);
                } catch (BusinessException | RuleException | ApiException e) {
                    logger.error(String.format("Error al eliminar el documento %d", documento.getId()), e);
                }
            }
        }
        return "";
    }

    private void migrar(GestionDocumentalCCDTO dto) throws BusinessException {
        File file = new File(getFullpath(dto));

        if (file.exists()) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                    String.format("El fichero %s ya existe. Id gestión documental: %d", file.getPath(), dto.getId()));
        }

        try {
            Path parent = Paths.get(file.getParent());

            if (Files.notExists(parent)) {
                Files.createDirectories(parent);
            }
        } catch (IOException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }

        try (FileOutputStream fos = new FileOutputStream(file);) {
            fos.write(dto.getBinFichero());
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }

    }

    private String getFullpath(GestionDocumentalCCDTO dto) {
        String txtTipo = StringUtils.isBlank(dto.getTipo()) ? "Sin tipo" : dto.getTipo();
        return pathMigracion + File.separator + indfiscalMap.getOrDefault(dto.getCodCliente(), //
                String.format("UNKNOWN-%d", dto.getCodCliente())) + File.separator + //
                normalizar(txtTipo) + File.separator + normalizar(dto.getName());
    }

    private String normalizar(String tipo) {
        return (StringUtils.isBlank(tipo) ? StringUtils.EMPTY : tipo).replaceAll("(/|\\:|\\*|\\?|\\\"|<|>|\\|)", "_");
    }
}
