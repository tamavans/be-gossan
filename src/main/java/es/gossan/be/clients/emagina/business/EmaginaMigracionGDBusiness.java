package es.gossan.be.clients.emagina.business;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.kernel.app.cc.clientes.business.IClienteCCBusiness;
import es.gossan.kernel.app.cc.clientes.business.IGestionDocumentalCCBusiness;
import es.gossan.kernel.app.sp.incidencias.business.IIncidenciasSPBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.app.cc.clientes.GestionDocumentalCCDTO;
import es.gossan.common.dto.app.sp.incidencias.IncidenciasSPDTO;

@Component("emaginaMigracionGDBusiness")
@RequestScope
public class EmaginaMigracionGDBusiness implements IEmaginaMigracionGDBusiness {

    private static final Logger logger = LoggerFactory.getLogger(EmaginaMigracionGDBusiness.class);

    @Autowired
    private IGestionDocumentalCCBusiness gestionDocumentalCCBusiness;

    @Autowired
    private IClienteCCBusiness clienteCCBusiness;

    @Autowired
    private IIncidenciasSPBusiness incidenciasSPBusiness;

    public EmaginaMigracionGDBusiness() {
        super();
    }

    private static final String PATHMIGRACION_DOCUMENTOS_CLIENTES = "/home/salesforce/documentacion";
    private static final String PATHMIGRACION_DOCUMENTOS_INCIDENCIAS = "/home/salesforce/indicencias";

    private Map<Long, String> indfiscalMap = new HashMap<>();

    @Override
    public void controlMigracionGestionDocumental(Long codCliente) throws RuleException, BusinessException, ApiException {
        List<GestionDocumentalCCDTO> documentList;

        if (codCliente == null) {
            documentList = gestionDocumentalCCBusiness.findAll(new GestionDocumentalCCDTO());
        } else {
            GestionDocumentalCCDTO gestionDocumentalFilter = new GestionDocumentalCCDTO();
            gestionDocumentalFilter.setCodCliente(codCliente);
            documentList = gestionDocumentalCCBusiness.find(gestionDocumentalFilter);
        }

        if (documentList != null) {

            Iterator<GestionDocumentalCCDTO> itDocumentList = documentList.iterator();

            while (itDocumentList.hasNext()) {
                GestionDocumentalCCDTO gestionDocumental = itDocumentList.next();

                // Verifico si es la gestión documental de una incidencia
                boolean esIncidencia = ((gestionDocumental.getCodCliente() == null || gestionDocumental.getCodCliente().longValue() == 0)
                        && gestionDocumental.getCodIncidencia() != null && gestionDocumental.getCodIncidencia() > 0);

                if (esIncidencia) {
                    List<IncidenciasSPDTO> listIncidencias = incidenciasSPBusiness.find(new IncidenciasSPDTO(gestionDocumental.getCodIncidencia()));

                    if (listIncidencias == null || listIncidencias.isEmpty()) {
                        logger.info(String.format("Error incidencia %d no encontrada", gestionDocumental.getCodIncidencia()));
                        continue;
                    } else {
                        gestionDocumental.setCodCliente(listIncidencias.get(0).getCliente().getId());
                    }
                }

                if (!indfiscalMap.containsKey(gestionDocumental.getCodCliente())) {
                    List<ClienteCCDTO> listCliente = clienteCCBusiness.find(new ClienteCCDTO(gestionDocumental.getCodCliente()));

                    if (listCliente == null || listCliente.isEmpty()) {
                        logger.info(String.format("Error cliente %d no encontrado", gestionDocumental.getCodCliente()));
                        continue;
                    } else {
                        indfiscalMap.put(gestionDocumental.getCodCliente(), listCliente.get(0).getTxtIndfiscal());
                    }
                }

                controlMigracionGestionDocumentalPorDocumento(gestionDocumental,
                        esIncidencia ? PATHMIGRACION_DOCUMENTOS_INCIDENCIAS : PATHMIGRACION_DOCUMENTOS_CLIENTES);

                itDocumentList.remove();
            }
        }
    }

    private void controlMigracionGestionDocumentalPorDocumento(GestionDocumentalCCDTO gestionDocumental, String pathMigracion)
            throws BusinessException {

        boolean realizarMigracion = false;
        boolean marcarTratado = false;

        if (!gestionDocumentalCCBusiness.existsFile(gestionDocumental)) {
            realizarMigracion = false;

            File fileMigrado = new File(getFullpath(gestionDocumental, pathMigracion));

            marcarTratado = fileMigrado.exists();
        } else {
            realizarMigracion = true;
            marcarTratado = true;
        }

        if (realizarMigracion) {
            try {
                gestionDocumentalCCBusiness.getFile(gestionDocumental);

                migrar(gestionDocumental, pathMigracion);
            } catch (BusinessException e) {
                e.printStackTrace();
                logger.error(String.format("Migrado id:[%d] DNI:[%s] Tipo:[%s] File:[%s] Error: %s", //
                        gestionDocumental.getId(), //
                        indfiscalMap.getOrDefault(gestionDocumental.getCodCliente(), String.format("UNKNOWN-%d", gestionDocumental.getCodCliente())), //
                        normalizar(gestionDocumental.getTipo()), //
                        normalizar(gestionDocumental.getName()), //
                        e.getMessage() //
                ), e);
                return;
            }
        }

        if (marcarTratado) {
            try {
                gestionDocumental.setIndEstado(10); // Los tuplas tratadas se marcan con un 10
                gestionDocumentalCCBusiness.modificarEstado(gestionDocumental);
            } catch (BusinessException | ApiException e) {
                logger.error(String.format("Error al eliminar el documento %d", gestionDocumental.getId()), e);
            }
        }
    }

    private void migrar(GestionDocumentalCCDTO dto, String pathMigracion) throws BusinessException {
        File file = tratarDuplicados(getFullpath(dto, pathMigracion));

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

        logger.info(String.format("Migrado id:[%d] DNI:[%s] Tipo:[%s] File:[%s]", //
                dto.getId(), //
                indfiscalMap.getOrDefault(dto.getCodCliente(), String.format("UNKNOWN-%d", dto.getCodCliente())), //
                normalizar(dto.getTipo()), //
                normalizar(file.getName()) //
        ));
    }

    private File tratarDuplicados(String fileName) {
        File file = new File(fileName);

        int index = 1;

        String name = file.getName();

        while (file.exists()) {
            int lastIndexOfPunto = StringUtils.lastIndexOf(name, ".");
            if (lastIndexOfPunto > -1) {
                String newName = StringUtils.substring(name, 0, lastIndexOfPunto) + "_" + index + StringUtils.substring(name, lastIndexOfPunto);

                file = new File(file.getParent() + File.separator + newName);
            } else {
                file = new File(fileName + "_" + index);
            }

            index++;
        }

        return file;
    }

    private String getFullpath(GestionDocumentalCCDTO dto, String pathMigracion) {
        String txtTipo = StringUtils.isBlank(dto.getTipo()) ? "Sin tipo" : dto.getTipo();
        return pathMigracion + File.separator + indfiscalMap.getOrDefault(dto.getCodCliente(), //
                String.format("UNKNOWN-%d", dto.getCodCliente())) + File.separator + //
                normalizar(txtTipo) + File.separator + normalizar(dto.getName());
    }

    private String normalizar(String tipo) {
        return (StringUtils.isBlank(tipo) ? StringUtils.EMPTY : tipo).replaceAll("(/|\\:|\\*|\\?|\\\"|<|>|\\|)", "_");
    }
}
