package es.gossan.be.app.co.cobros.business;

import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.co.cobros.devoluciones.business.IDevolucionesBancariasBussines;
import es.gossan.be.app.co.cobros.devoluciones.business.ILecturaDevolucionesFactoryMethod;
import es.gossan.be.app.co.cobros.devoluciones.business.ILecturaDevolucionesTemplate;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.core.utils.IUtilsMessages;
import es.gossan.common.dto.app.bi.facturacion.ErroresRecepcionCSBDTO;
import es.gossan.common.dto.app.bi.facturacion.GenCSBSEPADTO;
import es.gossan.common.dto.app.bi.facturacion.TipoFicheroDevolucion;
import es.gossan.common.dto.app.co.cobros.DevolucionDTO;
import es.gossan.common.lang.FinalKeyPropertiesEnum;

@Component("processDevolucionesBancariasBusiness")
@RequestScope
public class ProcessDevolucionesBancariasBusiness implements IProcessDevolucionesBancariasBusiness {

    private static final Logger logger = LoggerFactory.getLogger(ProcessDevolucionesBancariasBusiness.class);

    @Autowired
    private IUtilsMessages utilsMessages;
    @Autowired
    private ILecturaDevolucionesFactoryMethod lecturaDevolucionesFactoryMethod;
    @Autowired
    private IDevolucionesBancariasBussines devolucionesBancariasBusiness;

    @Override
    public List<ErroresRecepcionCSBDTO> loadFromFile(GenCSBSEPADTO dto) throws RuleException, BusinessException, ApiException {
        List<ErroresRecepcionCSBDTO> errores = new ArrayList<>();
        ErroresRecepcionCSBDTO err = null;
        TipoFicheroDevolucion tipoFichero = null;
        tipoFichero = selecctFileType(dto);

        ILecturaDevolucionesTemplate lecturaDevolucionesTemplate = lecturaDevolucionesFactoryMethod.crearLector(tipoFichero);

        List<DevolucionDTO> devoluciones = lecturaDevolucionesTemplate.leerDevoluciones(dto);
        if (devoluciones != null && !devoluciones.isEmpty()) {
            for (DevolucionDTO d : devoluciones) {
                devolucionesBancariasBusiness.comprobarRequisitos(d);
            }
            for (DevolucionDTO d : devoluciones) {
                try {
                    err = devolucionesBancariasBusiness.aplicarDevolucion(d);
                    if (err != null)
                        errores.add(err);
                } catch (RuleException ex) {
                    err = new ErroresRecepcionCSBDTO();
                    err.setCodigo(d.getRefInterna());
                    err.setNombre(d.getNombre());
                    err.setDetalleError(ex.getMessage());
                    errores.add(err);
                } catch (Exception ex) {
                    logger.error(ex.getMessage(), ex);
                    err = new ErroresRecepcionCSBDTO();
                    err.setCodigo(d.getRefInterna());
                    err.setNombre(d.getNombre());
                    err.setDetalleError(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CSB_ERROR_GENERICO));
                    errores.add(err);
                }
            }
        } else {
            err = new ErroresRecepcionCSBDTO();
            err.setCodigo("Fichero");
            err.setNombre(dto.getFileName());
            err.setDetalleError(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CSB_ERROR_VACIO, tipoFichero.name()));
            errores.add(err);
        }

        return errores;
    }

    private TipoFicheroDevolucion selecctFileType(GenCSBSEPADTO dto) {
        TipoFicheroDevolucion tipoFichero = null;
        if (dto.getTipoFichero() == null || TipoFicheroDevolucion.SEPA_XML.equals(TipoFicheroDevolucion.fromValue(dto.getTipoFichero()))) {
            if (StringUtils.endsWithIgnoreCase(dto.getFileName(), "X9D") || StringUtils.endsWithIgnoreCase(dto.getFileName(), "X9R")) {
                tipoFichero = TipoFicheroDevolucion.SEPA_X9D;
            } else {
                tipoFichero = TipoFicheroDevolucion.SEPA_XML;
            }
        } else {
            tipoFichero = TipoFicheroDevolucion.fromValue(dto.getTipoFichero());
        }
        return tipoFichero;
    }

}
