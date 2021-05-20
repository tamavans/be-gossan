package es.gossan.be.app.cc.clientes.business;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import org.apache.commons.io.IOUtils;

import es.gossan.be.core.exceptions.BusinessErrorCode;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.common.dto.app.cc.clientes.GestionDocumentalCCDTO;
import es.gossan.common.utils.UtilsEnum;

public class GDDisk implements IGestionDocumentalStrategy {

    private static final long MAX = 10485760l;
    private String path = null;

    public GDDisk(String path) {
        this.path = path;
    }

    @Override
    public byte[] readFile(GestionDocumentalCCDTO dto) throws BusinessException {
        File f = new File(path + File.separator + String.valueOf(dto.getId()));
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
        File file = new File(path + File.separator + String.valueOf(dto.getId()));
        if (file.exists()) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "El fichero ya existe!");
        }

        try {
            FileOutputStream fos = new FileOutputStream(file);
            fos.write(dto.getBinFichero());
            fos.close();
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }

    }

    @Override
    public void deleteFile(GestionDocumentalCCDTO dto) throws BusinessException {
        try {
            Path p = Paths.get(path + File.separator + String.valueOf(dto.getId()));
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
            return Files.exists(Paths.get(path + File.separator + String.valueOf(dto.getId())));

        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
    }

}
