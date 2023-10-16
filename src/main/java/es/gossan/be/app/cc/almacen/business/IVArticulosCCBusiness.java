package es.gossan.be.app.cc.almacen.business;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.bi.facturacion.business.IConceptosBIBusiness;
import es.gossan.be.app.bi.facturacion.business.IDatosGeneralesBIBusiness;
import es.gossan.be.app.cc.almacen.mapper.IVArticulosCCMapper;
import es.gossan.be.app.mk.business.IGRPServicioConceptoBusiness;
import es.gossan.be.core.AdapterBasicBusiness;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessErrorCode;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.BusinessInternalException;
import es.gossan.be.core.exceptions.GossanMapperException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.error.management.ClassIdEnum;
import es.gossan.be.error.management.ErrorManagement;
import es.gossan.be.error.management.GenericErrorEnum;
import es.gossan.be.security.GosSecurity;
import es.gossan.be.system.param.business.IParamGSBusiness;
import es.gossan.common.dto.app.bi.facturacion.ConceptosBIDTO;
import es.gossan.common.dto.app.bi.facturacion.DatosGeneralesBIDTO;
import es.gossan.common.dto.app.bi.facturacion.TipoConcepto;
import es.gossan.common.dto.app.cc.almacen.IVArticulosCCDTO;
import es.gossan.common.dto.app.co.cobros.ConceptoCobroEnum;
import es.gossan.common.dto.app.co.cobros.ConceptosCODTO;
import es.gossan.common.dto.app.ge.ProductoGEDTO;
import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.app.gs.param.ParamGSDTO;
import es.gossan.common.dto.app.mk.comercial.GRPServicioBIDTO;
import es.gossan.common.dto.app.mk.comercial.GRPServicioConceptoDTO;
import es.gossan.common.lang.FinalKeyPropertiesEnum;
import es.gossan.common.utils.security.GosPermisosEnum;

@Component("ivArticulosCCBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class IVArticulosCCBusiness extends AdapterBasicBusiness<IVArticulosCCDTO, IVArticulosCCMapper> implements IIVArticulosCCBusiness {

    private static final int MAX_TXT_CONCEPTO = 100;

    private static final long serialVersionUID = -3278420746598357556L;
    private static final Logger logger = Logger.getLogger(IVArticulosCCBusiness.class);

    private static final String ID = "id";
    private static final String TXT_MARCA = "txtMarca";
    private static final String TXT_MODELO = "txtModelo";
    private static final String NAME = "name";
    private static final String COD_GRUPO_SERVICIO = "codGrupoServicio";
    private static final String COD_PRODUCTO = "codProducto";
    private static final String CONCEPTO = "concepto";

    @Autowired
    private GosSecurity gosSecurity;
    @Autowired
    private IDatosGeneralesBIBusiness datosGeneralesBIBusiness;
    @Autowired
    private IConceptosBIBusiness conceptosBIBusiness;
    @Autowired
    private IParamGSBusiness paramGSBusiness;
    @Autowired
    private IGRPServicioConceptoBusiness grpServicioConceptoBusiness;

    @Override
    @Autowired(required = true)
    public void setDao(IVArticulosCCMapper ivArticulosCCDAO) {
        super.setDao(ivArticulosCCDAO);
    }

    @Override
    public void init() {
    }

    @Override
    protected void securityCreate(IVArticulosCCDTO dto) throws RuleException, BusinessException {
        super.securityCreate(dto);

        if (!gosSecurity.tienePermiso(GosPermisosEnum.ALTA_ARTICULO)) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.FALTAN_PERMISOS));
        }
    }

    @Override
    protected void securityModify(IVArticulosCCDTO dto) throws RuleException, BusinessException {
        super.securityModify(dto);

        if (!gosSecurity.tienePermiso(GosPermisosEnum.EDITAR_ARTICULO)) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.FALTAN_PERMISOS));
        }
    }

    @Override
    protected void beforeCreate(IVArticulosCCDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);
        dto.setFecActualizacion(new Date());
        validateCC(dto);

        crearConceptos(dto);

        if (dto.getIdentificadorAbonado() == null) {
            dto.setIdentificadorAbonado(0);
        }

        if (dto.isBidentificadorAbonado()) {
            dto.setNumAtributos(1l);
        }

        if (dto.getNumAtributos() == null) {
            dto.setNumAtributos(1l);
        }
    }

    private void validateCC(IVArticulosCCDTO dto) throws RuleException, BusinessException, ApiException {
        if (StringUtils.isBlank(dto.getTxtMarca())) {
            throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), TXT_MARCA),
                    String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
        }

        if (StringUtils.isBlank(dto.getTxtModelo())) {
            throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), TXT_MODELO),
                    String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
        }

        if (StringUtils.isBlank(dto.getName())) {
            throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), NAME),
                    String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
        }

        try {
            ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.ARTICULO_ACTIVAR_VAL_UNICO_MARCA_MODELO);
            if (param == null || StringUtils.isBlank(param.getValor())) {
                if (getDao().exists(dto) > 0) {
                    throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_IV_ARTICULO_VAL_EXISTS));
                }
            } else {

                if (getDao().existsMarcaModelo(dto) > 0) {
                    throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_IV_ARTICULO_VAL_EXISTS));
                }
            }
            param = null;
        } catch (GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        } catch (SQLException sql) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), sql);
        }
    }

    private void crearConceptos(IVArticulosCCDTO dto) throws BusinessException, RuleException, ApiException {
        if (dto.getConcepto() == null || dto.getConcepto().getId() == null) {
            // Validar que se informa grpServicio.
            if (dto.getCodGrupoServicio() == null) {
                throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), COD_GRUPO_SERVICIO),
                        String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
            }
            if (dto.getCodProducto() == null) {
                throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), COD_PRODUCTO),
                        String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
            }

            // obtener datos generales
            DatosGeneralesBIDTO datosGenerales = datosGeneralesBIBusiness.obtenerDatosGenerales();
            ConceptosBIDTO concepto = null;
            GRPServicioConceptoDTO grp = null;
            GregorianCalendar gc = new GregorianCalendar();
            gc.add(GregorianCalendar.YEAR, -1);
            List<ConceptosBIDTO> list = new ArrayList<>();

            concepto = new ConceptosBIDTO();
            dto.setConcepto(concepto);

            // nombre del concepto
            String name = generarNombreConceptoCargo(dto);

            // Concepto cargo ########################################
            concepto.setName(name);

            concepto.setProducto(new ProductoGEDTO(dto.getCodProducto()));

            // 1 Cargo a cliente debe pagar
            // 3, --Cargo; 2 - descuento
            concepto.setIndDebe(1l);// El cliente paga

            concepto.setTipConcepto(TipoConcepto.CARGOS.getValue());
            concepto.setCodCtacontable(dto.getCodCtacontable());
            concepto.setCodModulo(3l);
            concepto.setIndActivo(1l);
            concepto.setIndAdelantado(1l); // modo cobro
            concepto.setConceptoCobros(
                    new ConceptosCODTO((concepto.getIndDebe() != null && concepto.getIndDebe().longValue() == 1) ? ConceptoCobroEnum.CARGO.getValue()
                            : ConceptoCobroEnum.ABONO.getValue()));
            concepto.setIndRedondeoFinal(datosGenerales.getNumMonedaPrecision());
            concepto.setIndSinprorrateo(null);
            concepto.setImporte(dto.getImpVenta());

            grp = new GRPServicioConceptoDTO();
            grp.setConcepto(concepto);
            grp.setGrupoServicio(new GRPServicioBIDTO());
            grp.getGrupoServicio().setId(dto.getCodGrupoServicio());
            grp.setFecDesde(gc.getTime());

            concepto.setGrpservicios(Arrays.asList(grp));

            list.add(concepto);

            // ##### Concepto devolución cargo ########################################
            concepto = new ConceptosBIDTO();
            concepto.setName(generarNombreConceptoCargoDevolucion(name));
            concepto.setProducto(new ProductoGEDTO(dto.getCodProducto()));

            concepto.setIndDebe(0l);
            concepto.setTipConcepto(TipoConcepto.CARGOS.getValue());
            concepto.setCodCtacontable(dto.getCodCtacontable());
            concepto.setCodModulo(3l);
            concepto.setIndActivo(1l);
            // concepto.setIndAdelantado(datosGenerales.getConceptoIndAdelantado());
            concepto.setIndAdelantado(1l); // modo cobro
            concepto.setImporte(dto.getImpVenta());
            concepto.setConceptoCobros(
                    new ConceptosCODTO((concepto.getIndDebe() != null && concepto.getIndDebe().longValue() == 1) ? ConceptoCobroEnum.CARGO.getValue()
                            : ConceptoCobroEnum.ABONO.getValue()));
            concepto.setIndRedondeoFinal(datosGenerales.getNumMonedaPrecision());
            concepto.setIndSinprorrateo(null);

            grp = new GRPServicioConceptoDTO();
            grp.setConcepto(concepto);
            grp.setGrupoServicio(new GRPServicioBIDTO());
            grp.getGrupoServicio().setId(dto.getCodGrupoServicio());
            grp.setFecDesde(gc.getTime());

            concepto.setGrpservicios(Arrays.asList(grp));

            list.add(concepto);

            // ##### Concepto Descuento cargo ########################################
            concepto = new ConceptosBIDTO();
            concepto.setName(generarNombreConceptoDescuento(name));
            concepto.setProducto(new ProductoGEDTO(dto.getCodProducto()));

            concepto.setIndDebe(0l);
            concepto.setTipConcepto(TipoConcepto.DESCUENTO.getValue());
            concepto.setCodCtacontable(dto.getCodCtacontable());
            concepto.setCodModulo(3l);
            concepto.setIndActivo(1l);
            concepto.setImporte(dto.getImpVenta());
            // concepto.setIndAdelantado(datosGenerales.getConceptoIndAdelantado());
            concepto.setIndAdelantado(1l); // modo cobro
            concepto.setConceptoCobros(
                    new ConceptosCODTO((concepto.getIndDebe() != null && concepto.getIndDebe().longValue() == 1) ? ConceptoCobroEnum.CARGO.getValue()
                            : ConceptoCobroEnum.ABONO.getValue()));
            concepto.setIndRedondeoFinal(datosGenerales.getNumMonedaPrecision());
            concepto.setIndSinprorrateo(null);

            grp = new GRPServicioConceptoDTO();
            grp.setConcepto(concepto);
            grp.setGrupoServicio(new GRPServicioBIDTO());
            grp.getGrupoServicio().setId(dto.getCodGrupoServicio());
            grp.setFecDesde(gc.getTime());

            concepto.setGrpservicios(Arrays.asList(grp));

            list.add(concepto);

            // ##### Concepto Devolucion Descuento cargo ########################################
            concepto = new ConceptosBIDTO();
            concepto.setName(generarNombreConceptoDescuentoDevolucion(name));
            concepto.setProducto(new ProductoGEDTO(dto.getCodProducto()));

            // 3, --Cargo; 2 - descuento
            concepto.setIndDebe(1l);

            concepto.setTipConcepto(TipoConcepto.DESCUENTO.getValue());
            concepto.setCodCtacontable(dto.getCodCtacontable());
            concepto.setCodModulo(3l);
            concepto.setIndActivo(1l);
            concepto.setImporte(dto.getImpVenta());
            // concepto.setIndAdelantado(datosGenerales.getConceptoIndAdelantado());
            concepto.setIndAdelantado(1l); // modo cobro
            concepto.setConceptoCobros(
                    new ConceptosCODTO((concepto.getIndDebe() != null && concepto.getIndDebe().longValue() == 1) ? ConceptoCobroEnum.CARGO.getValue()
                            : ConceptoCobroEnum.ABONO.getValue()));
            concepto.setIndRedondeoFinal(datosGenerales.getNumMonedaPrecision());
            concepto.setIndSinprorrateo(null);

            grp = new GRPServicioConceptoDTO();
            grp.setConcepto(concepto);
            grp.setGrupoServicio(new GRPServicioBIDTO());
            grp.getGrupoServicio().setId(dto.getCodGrupoServicio());
            grp.setFecDesde(gc.getTime());

            concepto.setGrpservicios(Arrays.asList(grp));

            list.add(concepto);

            // crear los cuatro conceptos.
            Long idConceptoOrigen = null;
            if (!list.isEmpty()) {
                // persistimos los conceptos creados.
                for (ConceptosBIDTO item : list) {
                    if (idConceptoOrigen == null) {
                        conceptosBIBusiness.create(item);
                        idConceptoOrigen = item.getId();
                    } else {
                        item.setCodConceptoOrig(idConceptoOrigen);
                        conceptosBIBusiness.create(item);
                    }
                }

                // informamos el concpeto al que pertenecerá el artículo.
                dto.setConcepto(list.get(0));
            }
        }
    }

    private String generarNombreConceptoCargo(IVArticulosCCDTO dto) {
        String nombre = "";

        if (StringUtils.isBlank(dto.getConcepto().getName())) {
            if (!StringUtils.isBlank(dto.getName())) {
                nombre = dto.getName();
            }
            if (!StringUtils.isBlank(dto.getTxtMarca())) {
                nombre += " " + StringUtils.trim(dto.getTxtMarca());
            }
            if (!StringUtils.isBlank(dto.getTxtModelo())) {
                nombre += " " + StringUtils.trim(dto.getTxtModelo());
            }
            nombre = StringUtils.substring(nombre, 0, MAX_TXT_CONCEPTO);
        } else {
            nombre = dto.getConcepto().getName();
        }

        return nombre.trim();
    }

    private String generarNombreConceptoCargoDevolucion(String nombre) {
        nombre = utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_BUSINESS_SERVICIOS_DEVOLUCION_CARGO, nombre);
        if (nombre.length() > MAX_TXT_CONCEPTO) {
            nombre = nombre.substring(0, MAX_TXT_CONCEPTO - 1);
        }
        return nombre;
    }

    @Override
    protected void beforeModify(IVArticulosCCDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeModify(dto);
        dto.setFecActualizacion(new Date());
        validateCC(dto);

        modificarConceptos(dto);

        if (dto.getNumAtributos() == null) {
            dto.setNumAtributos(1l);
        }
    }

    private void modificarConceptos(IVArticulosCCDTO dto) throws BusinessException, RuleException, ApiException {
        if (dto.getConcepto() == null) {
            throw new ApiException(ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), CONCEPTO),
                    String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
        }

        ConceptosBIDTO conceptoCargo = conceptosBIBusiness.findById(dto.getConcepto());

        GRPServicioConceptoDTO grpServicioConceptoFind = new GRPServicioConceptoDTO();
        grpServicioConceptoFind.setConcepto(conceptoCargo);

        conceptoCargo.setGrpservicios(grpServicioConceptoBusiness.find(grpServicioConceptoFind));
        conceptoCargo.setName(generarNombreConceptoCargo(dto));
        conceptoCargo.setImporte(dto.getImpVenta());

        conceptosBIBusiness.modify(conceptoCargo);

        ConceptosBIDTO conceptoFind = new ConceptosBIDTO();
        conceptoFind.setCodConceptoOrig(conceptoCargo.getId());

        List<ConceptosBIDTO> otrosConceptos = conceptosBIBusiness.find(conceptoFind);

        for (ConceptosBIDTO conceptoLoop : otrosConceptos) {

            grpServicioConceptoFind.setConcepto(conceptoLoop);

            conceptoLoop.setGrpservicios(grpServicioConceptoBusiness.find(grpServicioConceptoFind));

            if (conceptoLoop.getTipConcepto() == TipoConcepto.CARGOS.getValue() && conceptoLoop.getIndDebe() == 0) {
                conceptoLoop.setName(generarNombreConceptoCargoDevolucion(conceptoCargo.getName()));
            } else if (conceptoLoop.getTipConcepto() == TipoConcepto.DESCUENTO.getValue() && conceptoLoop.getIndDebe() == 0) {
                conceptoLoop.setName(generarNombreConceptoDescuento(conceptoCargo.getName()));
            } else if (conceptoLoop.getTipConcepto() == TipoConcepto.DESCUENTO.getValue() && conceptoLoop.getIndDebe() == 1) {
                conceptoLoop.setName(generarNombreConceptoDescuentoDevolucion(conceptoCargo.getName()));
            }

            conceptoLoop.setImporte(conceptoCargo.getImporte());
            conceptosBIBusiness.modify(conceptoLoop);
        }
    }

    private String generarNombreConceptoDescuento(String nombre) {
        nombre = utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_BUSINESS_SERVICIOS_DESCUENTO, nombre);
        if (nombre.length() > MAX_TXT_CONCEPTO) {
            nombre = nombre.substring(0, MAX_TXT_CONCEPTO - 1);
        }
        return nombre;
    }

    private String generarNombreConceptoDescuentoDevolucion(String nombre) {
        nombre = utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_BUSINESS_SERVICIOS_DESCUENTO_DEV, nombre);
        if (nombre.length() > MAX_TXT_CONCEPTO) {
            nombre = nombre.substring(0, MAX_TXT_CONCEPTO - 1);
        }
        return nombre;
    }

    @Override
    protected void beforeDelete(IVArticulosCCDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeDelete(dto);
        try {
            if (getDao().enUso(dto) > 0) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_IV_ARTICULO_VAL_DELETE));
            }
        } catch (GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        } catch (SQLException sql) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), sql);
        }
    }

    @Override
    public List<IVArticulosCCDTO> getComboArticulosCC() throws RuleException, BusinessException {
        List<IVArticulosCCDTO> result = null;
        try {
            result = getDao().getComboAll();
        } catch (GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        } catch (SQLException sql) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), sql);
        }
        return result;
    }

    @Override
    public IVArticulosCCDTO buscarPorConcepto(IVArticulosCCDTO dto) throws BusinessException {
        if (dto == null || dto.getConcepto() == null || dto.getConcepto().getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parametros");
        }
        try {
            return getDao().buscarPorConcepto(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    @Override
    public List<IVArticulosCCDTO> findArticuloMarcaModelo(IVArticulosCCDTO dto) throws BusinessException {
        if (dto == null || dto.getName() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parametros");
        }
        try {
            return getDao().findArticuloMarcaModelo(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    @Override
    public IVArticulosCCDTO findByIdMin(IVArticulosCCDTO dto) throws BusinessException {
        if (dto == null || dto.getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parametros");
        }
        try {
            return getDao().getByIdMin(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }
}
