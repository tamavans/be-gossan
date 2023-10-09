package es.gossan.be.app.co.cobros.devoluciones.business;

import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import es.gossan.be.app.co.cobros.business.IFormaPagoCOBusiness;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessErrorCode;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.system.param.business.IParamGSBusiness;
import es.gossan.common.dto.app.bi.facturacion.TipoFicheroDevolucion;
import es.gossan.common.dto.app.co.cobros.FormaPagoCODTO;
import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.app.gs.param.ParamGSDTO;
import es.gossan.common.dto.core.WrapperDTO;
import es.gossan.common.utils.IUtilsMessages;

@Component("lecturaDevolucionesFactoryMethodImpl")
@Scope("prototype")
public class LecturaDevolucionesFactoryMethodImpl implements ILecturaDevolucionesFactoryMethod {

    private static final Logger logger = Logger.getLogger(LecturaDevolucionesFactoryMethodImpl.class);

    @Autowired
    private IFormaPagoCOBusiness formaPagoCOBusiness;
    @Autowired
    private IUtilsMessages utilsMessages;
    @Autowired
    private IParamGSBusiness paramGSBusiness;

    @Override
    public ILecturaDevolucionesTemplate crearLector(TipoFicheroDevolucion tipo) throws BusinessException, ApiException {
        ILecturaDevolucionesTemplate lector = null;

        if (tipo == null)
            tipo = TipoFicheroDevolucion.SEPA_XML;

        switch (tipo) {
            case SEPA_XML:
                lector = crearLecturaSEPAXML();
                break;
            case SEPA_X9D:
                lector = crearLecturaSEPAX9D();
            case SEPA_TXT:
                lector = new LecturaSEPATextoTemplate();
                break;
            case N19:
                lector = new LecturaN19TextoDevolucionesTemplate();
                break;
            default:
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Fichero desconocido");
        }
        return lector;
    }

    private ILecturaDevolucionesTemplate crearLecturaSEPAXML() throws BusinessException, ApiException {
        List<WrapperDTO<String, String>> tokensNFactura = recuperarNFacturaTemplates();
        return new LecturaSEPATemplate(tokensNFactura, utilsMessages, getPrefixRemesa());
    }

    private ILecturaDevolucionesTemplate crearLecturaSEPAX9D() throws BusinessException, ApiException {
        List<WrapperDTO<String, String>> tokensNFactura = recuperarNFacturaTemplates();
        return new LecturaSEPAX9DTemplate(tokensNFactura, utilsMessages, getPrefixRemesa());
    }

    private String getPrefixRemesa() {
        try {
            ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.PREFIJO_REMESA_SEPA);
            if (param != null && StringUtils.isNotBlank(param.getValor()))
                return param.getValor();
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
        }
        return null;
    }

    private List<WrapperDTO<String, String>> recuperarNFacturaTemplates() throws BusinessException, ApiException {
        List<WrapperDTO<String, String>> tokensNFactura = new ArrayList<>();
        FormaPagoCODTO filtro = new FormaPagoCODTO();
        filtro.setFiltroN19(Boolean.TRUE);
        List<FormaPagoCODTO> listFPago = null;
        try {
            listFPago = formaPagoCOBusiness.find(filtro);
        } catch (RuleException re) {
            logger.error(re.getMessage(), re);
        }

        if (listFPago != null && !listFPago.isEmpty()) {
            String[] aux;
            for (FormaPagoCODTO e : listFPago) {
                if (!StringUtils.isBlank(e.getTxtDescripcionDefecto())) {
                    aux = e.getTxtDescripcionDefecto().split("%NUMFACTURA%");
                    if (aux.length > 1) {
                        tokensNFactura.add(new WrapperDTO<String, String>(aux[0], StringUtils.substringBetween(aux[1], "", "%")));
                    }
                }
            }
        }
        listFPago = null;
        return tokensNFactura;
    }

}
