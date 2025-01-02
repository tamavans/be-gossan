package es.gossan.be.clients.parlem.business;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.kernel.app.cc.abonados.business.IAbonadoServicioCCBusiness;
import es.gossan.kernel.app.cc.abonados.business.IAbonadosCCBusiness;
import es.gossan.kernel.app.cc.clientes.business.IClienteAtributoCCBusiness;
import es.gossan.kernel.app.cc.clientes.business.IClienteCCBusiness;
import es.gossan.kernel.app.ge.direccion.business.ILocalidadGEBusiness;
import es.gossan.be.clients.parlem.dto.AplicarCambiosPimDTO;
import es.gossan.be.clients.parlem.dto.PimClient;
import es.gossan.common.dto.app.cc.abonados.AbonadoObsCCDTO;
import es.gossan.common.dto.app.cc.abonados.AbonadoServicioCCDTO;
import es.gossan.common.dto.app.cc.abonados.AbonadosCCDTO;
import es.gossan.common.dto.app.cc.clientes.AtributosDTO;
import es.gossan.common.dto.app.cc.clientes.ClienteAtributoCCDTO;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.app.cc.clientes.DireccionClienteCCDTO;
import es.gossan.common.dto.app.cc.clientes.TipoIdentificacionEnum;
import es.gossan.common.dto.app.cc.clientes.TipoIdentificadorCCDTO;
import es.gossan.common.dto.app.co.cobros.FormaPagoCODTO;
import es.gossan.common.dto.app.ge.MotivosOperGEDTO;
import es.gossan.common.dto.app.ge.direccion.DireccionCCDTO;
import es.gossan.common.dto.app.ge.direccion.LocalidadGEDTO;
import es.gossan.common.dto.app.ge.direccion.PaisGEDTO;
import es.gossan.common.dto.app.ge.direccion.ProvinciaGEDTO;
import es.gossan.common.dto.app.ge.direccion.TipoDireccionCCDTO;
import es.gossan.common.dto.app.ge.direccion.TipoDireccionEnum;
import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.app.gs.param.ParamGSDTO;
import es.gossan.common.dto.app.mk.comercial.PaquetesMKDTO;
import es.gossan.common.dto.app.mk.comercial.ServiciosMKDTO;
import es.gossan.common.utils.Constantes;
import es.gossan.kernel.app.ge.direccion.business.IPaisGEBusiness;
import es.gossan.kernel.app.ge.direccion.business.IProvinciaGEBusiness;
import es.gossan.kernel.clients.parlem.business.IParlemPimServiciosPRBusiness;
import es.gossan.kernel.clients.parlem.dto.ParlemPimServiciosPRDTO;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.system.param.business.IParamGSBusiness;

@Component("parlemPIMBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class ParlemPimBusiness implements IParlemPIMBusiness {

    private static final long serialVersionUID = 8338726470785593573L;

    private static Logger logger = LoggerFactory.getLogger(ParlemPimBusiness.class);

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
    @Autowired
    private IClienteAtributoCCBusiness clienteAtributoCCBusiness;
    @Autowired
    private IPaisGEBusiness paisGEBusiness;
    @Autowired
    private IProvinciaGEBusiness provinciaGEBusiness;
    @Autowired
    private ILocalidadGEBusiness localidadGEBusiness;

    @Override
    public void aplicarCambiosPim(AplicarCambiosPimDTO aplicarCambiosPim) throws BusinessException, RuleException, ApiException {
        AbonadosCCDTO abonadoPadre = null;
        long codPaquete;
        long codMotivoOperacionBaja;

        ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.PARLEM_CAMBIOS_PIM_COD_PAQUETE);

        if (param == null || StringUtils.isBlank(param.getValor())) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO,
                    "Parámetro " + FinalParamGSEnum.PARLEM_CAMBIOS_PIM_COD_PAQUETE.name() + " no configurado");
        }

        codPaquete = Long.parseLong(param.getValor());

        param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.PARLEM_CAMBIOS_PIM_COD_MOTIVO_OPERACION_BAJA);

        if (param == null || StringUtils.isBlank(param.getValor())) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO,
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
                    abonado.setFechaOperacion(aplicarCambiosPim.getFechaOperacion());
                    abonado.setHistorico(true);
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

    private void aplicarServiciosPim(AbonadosCCDTO abonado, AplicarCambiosPimDTO aplicarCambiosPim)
            throws BusinessException, RuleException, ApiException {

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
                abonadoServicio.setImpPrecio(parlemPimServiciosLoop.getImpServicioPromo());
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

    /**
     * <p>
     * Crea o actualiza el cliente en Gossan
     * </p>
     * <p>
     * Devuelve el cliente creado o modificado
     * </p>
     * <p>
     * Se relaciona el cliente SalesForce con Gossan a través del atributo
     * 
     * <pre>
     * Constantes.Atributos.SalesForce.CUSTOMER_ID
     * </pre>
     * <p>
     * 
     * @throws ApiException
     */
    public ClienteCCDTO sincroniceCliente(PimClient pimCliente) throws BusinessException, RuleException, ApiException {
        ClienteCCDTO cliente;
        List<ClienteAtributoCCDTO> listClienteAtributo = clienteAtributoCCBusiness
                .find(new ClienteAtributoCCDTO(new AtributosDTO(Constantes.Atributos.SalesForce.CUSTOMER_ID), pimCliente.getId()));

        if (listClienteAtributo.isEmpty()) {
            cliente = new ClienteCCDTO();
            pimClienteToGossanCliente(pimCliente, cliente);
            cliente = clienteCCBusiness.create(cliente);
            cliente.addAtribute(clienteAtributoCCBusiness
                    .persistir(new ClienteAtributoCCDTO(cliente, new AtributosDTO(Constantes.Atributos.SalesForce.CUSTOMER_ID))));
        } else {
            cliente = clienteCCBusiness.findById(listClienteAtributo.get(0).getCliente());
            pimClienteToGossanCliente(pimCliente, cliente);
            cliente = clienteCCBusiness.modify(cliente);
            cliente.setAtributos(clienteAtributoCCBusiness.find(new ClienteAtributoCCDTO(cliente)));
        }

        return cliente;
    }

    /**
     * <p>
     * Toma la dirección Gossan y le asginar los valores de la dirección PIM
     * <p>
     * 
     * @throws ApiException
     */
    private void pimAddressToGossanDireccion(PimClient.Address pimAddress, DireccionCCDTO gossanDireccion)
            throws BusinessException, RuleException, ApiException {
        PaisGEDTO pais = new PaisGEDTO();
        pais.setName(pimAddress.getCountry());
        List<PaisGEDTO> listPais = paisGEBusiness.findAll(pais);
        if (listPais.isEmpty()) {
            pais = paisGEBusiness.create(pais);
        } else {
            pais = listPais.get(0);
        }

        ProvinciaGEDTO provincia = new ProvinciaGEDTO();
        provincia.setName(pimAddress.getState());
        provincia.setPaisGEDTO(pais);
        List<ProvinciaGEDTO> listProvincia = provinciaGEBusiness.find(provincia);
        if (listProvincia.isEmpty()) {
            provincia = provinciaGEBusiness.create(provincia);
        } else {
            provincia = listProvincia.get(0);
        }

        LocalidadGEDTO localidad = new LocalidadGEDTO();
        localidad.setName(pimAddress.getCity());
        localidad.setPaisGEDTO(pais);
        localidad.setProvinciaGEDTO(provincia);
        List<LocalidadGEDTO> listLocalidad = localidadGEBusiness.find(localidad);
        if (listLocalidad.isEmpty()) {
            localidad.setPostalCode(pimAddress.getPostalCode());
            localidad = localidadGEBusiness.create(localidad);
        } else {
            localidad = listLocalidad.get(0);
        }

        gossanDireccion.setTxtCalle(pimAddress.getStreet());
        gossanDireccion.setCodPostal(pimAddress.getPostalCode());
        gossanDireccion.setLocalidad(localidad);
    }

    /**
     * <p>
     * Devuelve la dirección del cliente del tipo indicado. Si el cliente no tiene asociado una dirección del tipo indicado, devuelve una dirección
     * con el tipo indicado
     * </p>
     */
    private DireccionCCDTO direccionCliente(ClienteCCDTO cliente, TipoDireccionEnum tipoDireccion) {
        DireccionCCDTO direccion = new DireccionCCDTO();
        direccion.setTipoDireccion(new TipoDireccionCCDTO(tipoDireccion.getValue()));

        if (cliente.getDirecciones() != null) {
            for (DireccionClienteCCDTO direccionClienteLoop : cliente.getDirecciones()) {
                if (direccionClienteLoop.getDireccion().getTipoCalle().getId().equals(tipoDireccion.getValue())) {
                    direccion = direccionClienteLoop.getDireccion();
                    break;
                }
            }
        }

        return direccion;
    }

    /**
     * <p>
     * Toma el cliente Gossan y le asginar los valores del cliente PIM
     * <p>
     * 
     * @throws ApiException
     */
    private void pimClienteToGossanCliente(PimClient pimCliente, ClienteCCDTO gossanCliente) throws BusinessException, RuleException, ApiException {
        gossanCliente.setTxtNumtelf1(pimCliente.getPhone());
        gossanCliente.setTxtLastApellido(pimCliente.getLastName());
        gossanCliente.setTxtApellido(pimCliente.getFirstName());
        gossanCliente.setTxtNumformatopago(pimCliente.getIban());
        gossanCliente.setTipoIdentificador(new TipoIdentificadorCCDTO(TipoIdentificacionEnum.DNI_SIN_VALIDAR.getValue(), null));
        gossanCliente.setTxtIndfiscal(pimCliente.getDocumentNumber());
        gossanCliente.setTxtNombre(pimCliente.getName());
        gossanCliente.setTxtEmail(pimCliente.getEmail());
        gossanCliente.setFormapago(new FormaPagoCODTO(1l));
        gossanCliente.setDirecciones(new ArrayList<>());

        DireccionCCDTO direccion = direccionCliente(gossanCliente, TipoDireccionEnum.INSTALACION);
        pimAddressToGossanDireccion(pimCliente.getShippingAddress(), direccion);
        gossanCliente.getDirecciones().add(new DireccionClienteCCDTO(gossanCliente, direccion));

        direccion = direccionCliente(gossanCliente, TipoDireccionEnum.FACTURACION);
        pimAddressToGossanDireccion(pimCliente.getBillingAddress(), direccion);
        gossanCliente.getDirecciones().add(new DireccionClienteCCDTO(gossanCliente, direccion));
    }
}
