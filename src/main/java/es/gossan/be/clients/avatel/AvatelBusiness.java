package es.gossan.be.clients.avatel;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.co.cobros.business.ICarteraCOBusiness;
import es.gossan.be.app.sp.incidencias.business.IIncidenciasPasosSPBusiness;
import es.gossan.kernel.app.co.cobros.business.IFormaPagoCOBusiness;
import es.gossan.kernel.app.co.cobros.business.IIntroCarteraCOBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.system.param.business.IParamGSBusiness;
import es.gossan.common.dto.app.bi.facturacion.TipoDocumentoEnum;
import es.gossan.common.dto.app.cc.abonados.AbonadosCCDTO;
import es.gossan.common.dto.app.cc.almacen.EstadosSPEnum;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.app.co.cobros.CarteraCODTO;
import es.gossan.common.dto.app.co.cobros.FormaPagoCODTO;
import es.gossan.common.dto.app.co.cobros.IntroCarteraCODTO;
import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.app.gs.param.ParamGSDTO;
import es.gossan.common.dto.app.sp.incidencias.AsignacionesSPDTO;
import es.gossan.common.dto.app.sp.incidencias.EstadosSPDTO;
import es.gossan.common.dto.app.sp.incidencias.IncidenciasPasosSPDTO;
import es.gossan.common.dto.app.sp.incidencias.IncidenciasSPDTO;
import es.gossan.common.dto.app.sp.incidencias.PrioridadesSPDTO;
import es.gossan.common.dto.app.sp.incidencias.TiposSPDTO;
import es.gossan.common.dto.app.sp.incidencias.TrabajosSPDTO;

@Component("avatelBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class AvatelBusiness implements IAvatelBusiness {

    private static final Logger logger = LoggerFactory.getLogger(AvatelBusiness.class);

    @Autowired
    private IFormaPagoCOBusiness formaPagoCOBusiness;
    @Autowired
    private ICarteraCOBusiness carteraCOBusiness;
    @Autowired
    private IIncidenciasPasosSPBusiness incidenciasPasosSPBusiness;
    @Autowired
    private IParamGSBusiness paramGSBusiness;
    @Autowired
    private IIntroCarteraCOBusiness introCarteraCOBusiness;

    @Transactional(propagation = Propagation.NEVER)
    @Override
    public void controlImpagosEfectivo(int diasAntiguedad, String txtFechaLimite) throws RuleException, BusinessException, ApiException {
        List<Long> listCodigosFormaPagoEfectivo = codigosFormaPagoEfectivo();
        Calendar fechaDiasAntiguedad = GregorianCalendar.getInstance();
        fechaDiasAntiguedad.add(Calendar.DAY_OF_MONTH, -1 * diasAntiguedad);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
        Date fechaLimite;

        try {
            fechaLimite = sdf.parse(txtFechaLimite);
        } catch (ParseException e) {
            throw new RuleException("Fecha límite no valida, indique una fecha válida en formato YYYYMMDD");
        }

        if (fechaLimite.compareTo(fechaDiasAntiguedad.getTime()) >= 0) {
            throw new RuleException(
                    "La fecha límite tiene que ser anterior a " + new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(fechaDiasAntiguedad.getTime()));
        }

        List<CarteraCODTO> listCartera = carteraCOBusiness.findAll(null);
        if (listCartera != null) {
            for (CarteraCODTO iCartera : listCartera) {
                try {
                    IntroCarteraCODTO introCartera = new IntroCarteraCODTO();
                    introCartera.setCodIntroCartera(iCartera.getId());
                    introCartera = introCarteraCOBusiness.findById(introCartera);

                    if (introCartera != null && //
                            introCartera.getFecIntro().compareTo(fechaLimite) > 0 && //
                            introCartera.getCodIncidencia() == null && //
                            listCodigosFormaPagoEfectivo.contains(introCartera.getIndFormapago()) && //
                            introCartera.getTipDocum() != TipoDocumentoEnum.ABONO.getId() && //
                            introCartera.getFecIntro().compareTo(fechaDiasAntiguedad.getTime()) < 0) {

                        generarIncidencia(introCartera);
                    }
                } catch (Exception ex) {
                    logger.error(ex.getMessage(), ex);
                }
            }
        }
    }

    private void generarIncidencia(IntroCarteraCODTO introCartera) throws BusinessException, RuleException, ApiException {
        ParamGSDTO param = null;
        Long estado = null;
        String descripcion = null;
        Long asignacion = null;
        Long trabajo = null;
        Long prioridad = null;
        Long tipo = null;

        try {
            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.GESTIONDEUDA_MENSAJE_CONTROL_IMPAGO_EFECTIVO);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                descripcion = StringUtils.trim(param.getValor());
            }
        } catch (Exception ex) {
            logger.warn(ex.getMessage(), ex);
        }

        try {
            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.GESTIONDEUDA_ESTADO);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                estado = Long.parseLong(param.getValor());
            }
        } catch (Exception ex) {
            estado = EstadosSPEnum.INICIAL.getValue();
            logger.warn(ex.getMessage(), ex);
        }

        try {
            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.GESTIONDEUDA_ASIGNA);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                asignacion = Long.parseLong(param.getValor());
            }
        } catch (Exception ex) {
            logger.warn(ex.getMessage(), ex);
        }

        try {
            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.GESTIONDEUDA_TRABAJO);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                trabajo = Long.parseLong(param.getValor());

            }
        } catch (Exception ex) {
            logger.warn(ex.getMessage(), ex);
        }

        try {
            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.GESTIONDEUDA_PRIORID);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                prioridad = Long.parseLong(param.getValor());

            }
        } catch (Exception ex) {
            logger.warn(ex.getMessage(), ex);
        }

        try {
            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.GESTIONDEUDA_TIPO);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                tipo = Long.parseLong(param.getValor());
            }
        } catch (Exception ex) {
            logger.warn(ex.getMessage(), ex);
        }

        IncidenciasPasosSPDTO incidencia = new IncidenciasPasosSPDTO();

        incidencia.setIncidencia(new IncidenciasSPDTO());
        incidencia.getIncidencia().setCliente(new ClienteCCDTO(introCartera.getCodCliente()));
        incidencia.getIncidencia().setAbonado(new AbonadosCCDTO());

        if (introCartera.getFactura() != null)
            incidencia.getIncidencia().setFactura(introCartera.getFactura());

        incidencia.setTxtDescripcion(descripcion);

        incidencia.setEstado(new EstadosSPDTO());
        if (estado != null)
            incidencia.getEstado().setId(estado);

        incidencia.setTrabajo(new TrabajosSPDTO());
        if (trabajo != null)
            incidencia.getTrabajo().setId(trabajo);

        incidencia.setPrioridad(new PrioridadesSPDTO());
        if (prioridad != null)
            incidencia.getPrioridad().setId(prioridad);

        incidencia.setTipo(new TiposSPDTO());
        if (tipo != null)
            incidencia.getTipo().setId(tipo);

        if (asignacion != null) {
            incidencia.setAsignaciones(Arrays.asList(new AsignacionesSPDTO(asignacion)));
        }

        incidenciasPasosSPBusiness.create(incidencia);

        introCartera.setCodIncidencia(incidencia.getIncidencia().getId());
        introCarteraCOBusiness.updateIncidencia(introCartera);
    }

    private List<Long> codigosFormaPagoEfectivo() throws BusinessException, RuleException, ApiException {
        List<Long> listCodigosFormaPagoEfectivo = new ArrayList<>();

        FormaPagoCODTO formaPago = new FormaPagoCODTO();
        formaPago.setCodN19(0);
        List<FormaPagoCODTO> listFormaPago = formaPagoCOBusiness.find(formaPago);
        if (listFormaPago != null) {
            for (FormaPagoCODTO iFormapago : formaPagoCOBusiness.find(formaPago)) {
                listCodigosFormaPagoEfectivo.add(iFormapago.getId());
            }
        }

        return listCodigosFormaPagoEfectivo;
    }
}
