package es.gossan.be.clients.emagina.business;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;

import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;

import es.gossan.be.app.cc.clientes.business.IGestionDocumentalStrategy;
import es.gossan.be.core.exceptions.BusinessErrorCode;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.common.dto.app.cc.clientes.GestionDocumentalCCDTO;
import es.gossan.common.utils.UtilsEnum;

public class GDFTP implements IGestionDocumentalStrategy {

    private static final long MAX = 10485760l;
    private String path = null;
    private Map<Long, String> indfiscalMap;

    public GDFTP(String path) {
        this.path = path;
        this.indfiscalMap = new HashMap<>();
    }

    public GDFTP(String path, Map<Long, String> indfiscalMap) {
        this.path = path;
        this.indfiscalMap = indfiscalMap;
    }

    @Override
    public byte[] readFile(GestionDocumentalCCDTO dto) throws BusinessException {
        File f = new File(getFullpath(dto));
        if (f.length() <= MAX) {
            try {
                return IOUtils.toByteArray(new FileInputStream(f));
            } catch (Exception e) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), new Exception(UtilsEnum.instance.toStringObject(dto), e));
            }
        }
        return null;
    }

    @Override
    public void persistFile(GestionDocumentalCCDTO dto) throws BusinessException {
        File file = new File(getFullpath(dto));
        if (file.exists()) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "El fichero ya existe!");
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

    @Override
    public void deleteFile(GestionDocumentalCCDTO dto) throws BusinessException {
        try {
            Path p = Paths.get(getFullpath(dto));
            if (Files.exists(p)) {
                if (Files.isDirectory(p)) {
                    throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "No ES UN FICHERO");
                }
                Files.delete(p);
            }
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }

    }

    @Override
    public boolean exists(GestionDocumentalCCDTO dto) throws BusinessException {
        try {
            return Files.exists(Paths.get(getFullpath(dto)));

        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
    }

    private String getFullpath(GestionDocumentalCCDTO dto) {
        String txtTipo = StringUtils.isBlank(dto.getTipo()) ? "Sin tipo" : dto.getTipo();
        return path + File.separator + indfiscalMap.getOrDefault(dto.getCodCliente(), //
                String.format("UNKNOWN-%d", dto.getCodCliente())) + File.separator + //
                normalizar(txtTipo) + File.separator + normalizar(dto.getName());
    }

    public static String normalizar(String tipo) {
        return (StringUtils.isBlank(tipo) ? StringUtils.EMPTY : tipo).replaceAll("(/|\\:|\\*|\\?|\\\"|<|>|\\|)", "_");
    }

    public Map<Long, String> getIndfiscalMap() {
        return indfiscalMap;
    }

}
