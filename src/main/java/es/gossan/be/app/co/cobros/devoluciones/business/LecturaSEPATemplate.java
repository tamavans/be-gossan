package es.gossan.be.app.co.cobros.devoluciones.business;

import java.io.ByteArrayInputStream;
import java.util.List;

import org.apache.log4j.Logger;

import es.gossan.be.app.co.cobros.devoluciones.business.LectorSEPAXML.LectorSEPAXMLBuilder;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.common.dto.app.bi.facturacion.GenCSBSEPADTO;
import es.gossan.common.dto.app.co.cobros.DevolucionDTO;
import es.gossan.common.dto.core.WrapperDTO;
import es.gossan.common.lang.FinalKeyPropertiesEnum;
import es.gossan.common.utils.IUtilsMessages;

public class LecturaSEPATemplate implements ILecturaDevolucionesTemplate {

    private static final Logger logger = Logger.getLogger(LecturaSEPATemplate.class);

    private List<WrapperDTO<String, String>> tokensNFactura = null;
    private IUtilsMessages utilsMessages;
    private String prefixCodRemesa;

    public LecturaSEPATemplate(List<WrapperDTO<String, String>> tokensNFactura, IUtilsMessages utilsMessages, String prefixCodRemesa) {
        this.tokensNFactura = tokensNFactura;
        this.utilsMessages = utilsMessages;
        this.prefixCodRemesa = prefixCodRemesa;
    }

    @Override
    public List<DevolucionDTO> leerDevoluciones(GenCSBSEPADTO dto) throws BusinessException, RuleException {
        List<DevolucionDTO> devoluciones = null;

        // tokens para buscar

        try {

            devoluciones = new LectorSEPAXMLBuilder().fechaDevolucion(dto.getFechaDevolucion()).fileName(dto.getFileName())

                    .prefixCodRemesa(prefixCodRemesa)

                    .validateCodRemesa(Boolean.TRUE.equals(dto.getValidarCodigoRemesa()))

                    .validateRefereciaSEPA(Boolean.TRUE.equals(dto.getValidarReferenciaSEPA()))

                    .xmlStream(new ByteArrayInputStream(dto.getIs())).tokensNFactura(tokensNFactura).build().leerDevoluciones();
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CSB_ERROR_LECTURA));
        }
        return devoluciones;
    }

}
