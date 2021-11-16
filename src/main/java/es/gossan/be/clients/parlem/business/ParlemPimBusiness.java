package es.gossan.be.clients.parlem.business;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.cc.abonados.business.IAbonadoServicioCCBusiness;
import es.gossan.be.app.cc.abonados.business.IAbonadosCCBusiness;
import es.gossan.be.app.cc.clientes.business.IClienteCCBusiness;
import es.gossan.be.clients.parlem.dto.AplicarCambiosPimDTO;
import es.gossan.be.clients.parlem.dto.ParlemPimServiciosPRDTO;
import es.gossan.be.core.exceptions.BusinessErrorCode;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.BusinessInternalException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.system.param.business.IParamGSBusiness;
import es.gossan.common.dto.app.cc.abonados.AbonadoObsCCDTO;
import es.gossan.common.dto.app.cc.abonados.AbonadoServicioCCDTO;
import es.gossan.common.dto.app.cc.abonados.AbonadosCCDTO;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.app.ge.MotivosOperGEDTO;
import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.app.gs.param.ParamGSDTO;
import es.gossan.common.dto.app.mk.comercial.PaquetesMKDTO;
import es.gossan.common.dto.app.mk.comercial.ServiciosMKDTO;

@Component("parlemPIMBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class ParlemPimBusiness implements IParlemPIMBusiness {

    /**
     * 
     */
    private static final long serialVersionUID = 8338726470785593573L;

    private static Logger logger = Logger.getLogger(ParlemPimBusiness.class);

    @Autowired
    private IAbonadosCCBusiness abonadosCCBusiness;
    @Autowired
    private IAbonadoServicioCCBusiness abonadoServicioCCBusiness;
    @Autowired
    private IParlemPimServiciosPRBusiness parlemPimServiciosPRBusiness;
    @Autowired
    private IParamGSBusiness paramGSBusiness;
    @Autowired
    private IClienteCCBusiness clienteCCBusiness;

    @Override
    public void aplicarCambiosPim(AplicarCambiosPimDTO aplicarCambiosPim) throws BusinessException, RuleException {
        AbonadosCCDTO abonadoPadre = null;
        long codPaquete;
        long codMotivoOperacionBaja;

        ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.PARLEM_CAMBIOS_PIM_COD_PAQUETE);

        if (param == null || StringUtils.isBlank(param.getValor())) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                    "Parámetro " + FinalParamGSEnum.PARLEM_CAMBIOS_PIM_COD_PAQUETE.name() + " no configurado");
        }

        codPaquete = Long.parseLong(param.getValor());

        param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.PARLEM_CAMBIOS_PIM_COD_MOTIVO_OPERACION_BAJA);

        if (param == null || StringUtils.isBlank(param.getValor())) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                    "Parámetro " + FinalParamGSEnum.PARLEM_CAMBIOS_PIM_COD_MOTIVO_OPERACION_BAJA.name() + " no configurado");
        }

        codMotivoOperacionBaja = Long.parseLong(param.getValor());

        if (aplicarCambiosPim.getBaja() != null && aplicarCambiosPim.getBaja().equals(Boolean.TRUE)) {
            // Sólo hacemos la baja del padre (primera línea informada) ya que al ser el resto hijos se derán de baja automáticamente
            if (!aplicarCambiosPim.getLineas().isEmpty()) {
                AbonadosCCDTO abonado = new AbonadosCCDTO();
                abonado.setCliente(new ClienteCCDTO(aplicarCambiosPim.getCodCliente()));
                abonado.setTxtTerminal(aplicarCambiosPim.getLineas().get(0));
                List<AbonadosCCDTO> listAbonados = abonadosCCBusiness.find(abonado);

                if (listAbonados != null) {
                    for (AbonadosCCDTO abonadoLoop : listAbonados) {
                        abonadoLoop.setFecBaja(aplicarCambiosPim.getFechaOperacion());
                        abonadoLoop.setAbonadoObs(new AbonadoObsCCDTO());
                        abonadoLoop.getAbonadoObs().setMotivo(new MotivosOperGEDTO(codMotivoOperacionBaja));
                        abonadosCCBusiness.bajaAbonado(abonadoLoop);
                    }
                }
            }
        } else {
            List<Long> listCodAbonadosHijosTratados = new ArrayList<>();

            for (String lineaLoop : aplicarCambiosPim.getLineas()) {
                AbonadosCCDTO abonado = new AbonadosCCDTO();
                abonado.setCliente(new ClienteCCDTO(aplicarCambiosPim.getCodCliente()));
                abonado.setTxtTerminal(lineaLoop);
                List<AbonadosCCDTO> listAbonados = abonadosCCBusiness.find(abonado);

                if (listAbonados != null && !listAbonados.isEmpty()) {
                    abonado = listAbonados.get(0);
                    abonado.setServicios(abonadoServicioCCBusiness.find(new AbonadoServicioCCDTO(abonado)));
                }

                abonado.setCliente(clienteCCBusiness.findById(abonado.getCliente()));

                if (abonadoPadre == null) { // La iteración corresponde al abonado padre
                    abonado.setPaquete(new PaquetesMKDTO(codPaquete));
                    aplicarServiciosPim(abonado, aplicarCambiosPim);
                } else {
                    abonado.setCodAbonadoPadre(abonadoPadre.getId());
                    abonado.setPaquete(null);
                    abonado.setServiciosBorrados(abonado.getServicios());
                    abonado.setServicios(new ArrayList<>());
                }

                if (abonado.getId() == null) {
                    abonado.setCiclo(abonado.getCliente().getCiclo());
                    abonado.setFecInstalacion(aplicarCambiosPim.getFechaOperacion());
                    abonado = abonadosCCBusiness.create(abonado);
                } else {
                    abonado = abonadosCCBusiness.modify(abonado);
                }

                if (abonadoPadre == null) {
                    abonadoPadre = abonado;
                } else {
                    listCodAbonadosHijosTratados.add(abonado.getId());
                }
            }

            // Si el abonado padre deja de tener un hijo lo desvinculamos
            List<AbonadosCCDTO> listAbonadosHijos = abonadosCCBusiness.getChilds(abonadoPadre);
            for (AbonadosCCDTO abonadoLoop : listAbonadosHijos) {
                if (!listCodAbonadosHijosTratados.contains(abonadoLoop.getId())) {
                    abonadoLoop.setCodAbonadoPadre(null);
                    abonadosCCBusiness.modify(abonadoLoop);
                }
            }
        }
    }

    private boolean isParlemServicios(List<ParlemPimServiciosPRDTO> listParlemPimServicios, long codServicio) {
        if (listParlemPimServicios != null) {
            for (ParlemPimServiciosPRDTO parlemPimServiciosLoop : listParlemPimServicios) {
                if (parlemPimServiciosLoop.getCodServicio().equals(codServicio) || (parlemPimServiciosLoop.getCodServicioPromo() != null
                        && parlemPimServiciosLoop.getCodServicioPromo().equals(codServicio))) {
                    return true;
                }
            }
        }

        return false;
    }

    private AbonadoServicioCCDTO servicioActivo(List<AbonadoServicioCCDTO> listAbonadoServicio, long codServicio) {
        if (listAbonadoServicio != null) {
            for (AbonadoServicioCCDTO abonadoServicio : listAbonadoServicio) {
                if (abonadoServicio.getServicio().getId().equals(codServicio)) {
                    return abonadoServicio;
                }
            }
        }

        return null;
    }

    private void aplicarServiciosPim(AbonadosCCDTO abonado, AplicarCambiosPimDTO aplicarCambiosPim) throws BusinessException, RuleException {

        if (abonado.getServicios() == null) {
            abonado.setServicios(new ArrayList<>());
        }

        ParlemPimServiciosPRDTO parlemPimServiciosFind = new ParlemPimServiciosPRDTO();
        parlemPimServiciosFind.setCodPim(aplicarCambiosPim.getCodPim());
        List<ParlemPimServiciosPRDTO> listParlemPimServicios = parlemPimServiciosPRBusiness.find(parlemPimServiciosFind);

        // Bajas
        for (AbonadoServicioCCDTO abonadoServicioLoop : abonado.getServicios()) {
            if (!isParlemServicios(listParlemPimServicios, abonadoServicioLoop.getServicio().getId()) //
                    && (abonadoServicioLoop.getFecHasta() == null
                            || abonadoServicioLoop.getFecHasta().compareTo(aplicarCambiosPim.getFechaOperacion()) > 0)) {
                abonadoServicioLoop.setFecHasta(aplicarCambiosPim.getFechaOperacion());
            }
        }

        // Altas
        for (ParlemPimServiciosPRDTO parlemPimServiciosLoop : listParlemPimServicios) {
            AbonadoServicioCCDTO abonadoServicio = servicioActivo(abonado.getServicios(), parlemPimServiciosLoop.getCodServicio());

            if (abonadoServicio == null || abonadoServicio.getFecHasta() != null) {
                abonadoServicio = new AbonadoServicioCCDTO();
                abonadoServicio.setServicio(new ServiciosMKDTO(parlemPimServiciosLoop.getCodServicio()));
                abonadoServicio.setImpPrecio(parlemPimServiciosLoop.getImpServicio());
                abonadoServicio.setFecDesde(aplicarCambiosPim.getFechaOperacion());
                abonadoServicio.setIndFacturable(1); // Necesario cuando es una modificación del abonado
                abonado.getServicios().add(abonadoServicio);
            }

            // Si es un alta nueva le añadimos el servicio de promo
            if (abonado.getId() == null && parlemPimServiciosLoop.getCodServicioPromo() != null) {
                abonadoServicio = new AbonadoServicioCCDTO();
                abonadoServicio.setServicio(new ServiciosMKDTO(parlemPimServiciosLoop.getCodServicioPromo()));
                abonadoServicio.setImpPrecio(parlemPimServiciosLoop.getImpPromo());
                abonadoServicio.setFecDesde(aplicarCambiosPim.getFechaOperacion());
                Calendar calendar = Calendar.getInstance();
                calendar.setTime(aplicarCambiosPim.getFechaOperacion());
                calendar.add(Calendar.MONTH, parlemPimServiciosLoop.getNumMesesPromo());
                abonadoServicio.setFecHasta(calendar.getTime());
                abonadoServicio.setIndFacturable(1); // Necesario cuando es una modificación del abonado
                abonado.getServicios().add(abonadoServicio);
            }
        }
    }
}
