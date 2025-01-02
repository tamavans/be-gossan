package es.gossan.be.clients.parlem.business;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.clients.parlem.dto.crm.Address;
import es.gossan.be.clients.parlem.dto.crm.Contract;
import es.gossan.be.clients.parlem.dto.crm.ContractProduct;
import es.gossan.be.clients.parlem.dto.crm.ContractRate;
import es.gossan.be.clients.parlem.dto.crm.Customer;
import es.gossan.common.dto.app.bi.facturacion.CatImpositivaBIDTO;
import es.gossan.common.dto.app.bi.facturacion.CiclosBIDTO;
import es.gossan.common.dto.app.bi.facturacion.NumSerieBIDTO;
import es.gossan.common.dto.app.cc.abonados.AbonadoObsCCDTO;
import es.gossan.common.dto.app.cc.abonados.AbonadoServicioCCDTO;
import es.gossan.common.dto.app.cc.abonados.AbonadosCCDTO;
import es.gossan.common.dto.app.cc.abonados.PenalizacionAbonadoCCDTO;
import es.gossan.common.dto.app.cc.abonados.PenalizacionCCDTO;
import es.gossan.common.dto.app.cc.clientes.AtributosDTO;
import es.gossan.common.dto.app.cc.clientes.CATClienteDTO;
import es.gossan.common.dto.app.cc.clientes.ClienteAtributoCCDTO;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.app.cc.clientes.DireccionClienteCCDTO;
import es.gossan.common.dto.app.cc.clientes.GRPImpresionDTO;
import es.gossan.common.dto.app.cc.clientes.TipoIdentificacionEnum;
import es.gossan.common.dto.app.cc.clientes.TipoIdentificadorCCDTO;
import es.gossan.common.dto.app.co.cobros.FormaPagoCODTO;
import es.gossan.common.dto.app.ge.MotivosOperGEDTO;
import es.gossan.common.dto.app.ge.TipoImpresionGEDTO;
import es.gossan.common.dto.app.ge.direccion.DireccionCCDTO;
import es.gossan.common.dto.app.ge.direccion.LocalidadGEDTO;
import es.gossan.common.dto.app.ge.direccion.PaisGEDTO;
import es.gossan.common.dto.app.ge.direccion.ProvinciaGEDTO;
import es.gossan.common.dto.app.ge.direccion.TipoCalleCCDTO;
import es.gossan.common.dto.app.ge.direccion.TipoDireccionCCDTO;
import es.gossan.common.dto.app.ge.direccion.TipoDireccionEnum;
import es.gossan.common.dto.app.mk.comercial.PaquetesMKDTO;
import es.gossan.common.dto.app.mk.comercial.ServiciosMKDTO;
import es.gossan.common.utils.Constantes.Atributos;
import es.gossan.common.utils.UtilsEnum;
import es.gossan.kernel.app.cc.abonados.business.IAbonadosCCBusiness;
import es.gossan.kernel.app.cc.clientes.business.IClienteAtributoCCBusiness;
import es.gossan.kernel.app.cc.clientes.business.IClienteCCBusiness;
import es.gossan.kernel.app.ge.direccion.business.ILocalidadGEBusiness;
import es.gossan.kernel.app.ge.direccion.business.IPaisGEBusiness;
import es.gossan.kernel.app.ge.direccion.business.IProvinciaGEBusiness;
import es.gossan.kernel.clients.parlem.business.IParlemCatalogPRBusiness;
import es.gossan.kernel.clients.parlem.dto.ParlemCatalogPRDTO;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;

@Component("parlemCrmSellsBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class ParlemCrmSellsBusiness implements IParlemCrmSellsBusiness {

    private static final long CICLO_ID = 1;
    private static final long FORMA_PAGO_ID = 1;
    private static final long TIPO_CALLE_ID = 1;
    private static final long CAT_IMPOSITIVA_ID = 1;
    private static final long TIPO_IMPRESION_ID = 0;
    private static final long CAT_CLIENTE_ID = 0;
    private static final long GRP_IMPRESION_ID = 1;
    private static final long SERIE_ID = 1;
    private static final long MOTIVO_BAJA_ID = 1;

    private static final long serialVersionUID = 5018229611190049505L;

    private static Logger logger = LoggerFactory.getLogger(ParlemCrmSellsBusiness.class);

    @Autowired
    private IClienteCCBusiness clienteCCBusiness;
    @Autowired
    private IPaisGEBusiness paisGEBusiness;
    @Autowired
    private IProvinciaGEBusiness provinciaGEBusiness;
    @Autowired
    private ILocalidadGEBusiness localidadGEBusiness;
    @Autowired
    private IParlemCatalogPRBusiness parlemCatalogPRBusiness;
    @Autowired
    private IAbonadosCCBusiness abonadosCCBusiness;
    @Autowired
    private IClienteAtributoCCBusiness clienteAtributoCCBusiness;

    @Override
    public void create(Customer customer) throws RuleException, BusinessException, ApiException {
        try {
            logger.info("Inicio petición alta");
            logger.info(customer.toString());

            ClienteCCDTO cliente = createCliente(customer);

            if (customer.getContracts() != null) {
                for (Contract contractLoop : customer.getContracts()) {
                    if (contractLoop.getRates() != null) {
                        for (ContractRate contractRateLoop : contractLoop.getRates())
                            createAbonados(cliente, contractRateLoop);
                    }
                }
            }
        } finally {
            logger.info("Fin petición alta");
        }
    }

    @Override
    public void delete(String customerId) throws RuleException, BusinessException, ApiException {
        try {
            logger.info("Inicio petición baja");
            logger.info(customerId);

            List<ClienteAtributoCCDTO> listClienteAtributo = clienteAtributoCCBusiness
                    .find(new ClienteAtributoCCDTO(new AtributosDTO(Atributos.CLIENTE_EXTERNAL_ID), customerId));

            if (listClienteAtributo != null && !listClienteAtributo.isEmpty()) {
                if (listClienteAtributo.size() == 1) {
                    ClienteCCDTO cliente = listClienteAtributo.get(0).getCliente();

                    bajaAbonados(cliente);

                    clienteCCBusiness.bajaLogicaCliente(cliente);
                } else {
                    throw new RuleException("Se ha encontrado más de un registro para el external id " + customerId);
                }
            } else {
                throw new RuleException("El external id " + customerId + " no existe");
            }
        } finally {
            logger.info("Fin petición baja");
        }
    }

    /**
     * Sólo se tiene en cuenta un nivel de descendencia
     * 
     * @throws ApiException
     */
    private void bajaAbonados(ClienteCCDTO cliente) throws BusinessException, RuleException, ApiException {
        AbonadosCCDTO abonado = new AbonadosCCDTO();
        abonado.setCliente(cliente);
        List<AbonadosCCDTO> listAbonados = abonadosCCBusiness.findBasic(abonado);

        if (listAbonados != null) {

            // Hijos
            for (AbonadosCCDTO abonadoLoop : listAbonados) {
                if (abonadoLoop.getCodAbonadoPadre() != null) {
                    abonadoLoop.setFecBaja(new Date());
                    abonadoLoop.setAbonadoObs(new AbonadoObsCCDTO());
                    abonadoLoop.getAbonadoObs().setMotivo(new MotivosOperGEDTO(MOTIVO_BAJA_ID));
                    abonadosCCBusiness.bajaAbonado(abonadoLoop);
                }
            }

            // Padres
            for (AbonadosCCDTO abonadoLoop : listAbonados) {
                if (abonadoLoop.getCodAbonadoPadre() == null) {
                    abonadoLoop.setFecBaja(new Date());
                    abonadoLoop.setAbonadoObs(new AbonadoObsCCDTO());
                    abonadoLoop.getAbonadoObs().setMotivo(new MotivosOperGEDTO(MOTIVO_BAJA_ID));
                    abonadosCCBusiness.bajaAbonado(abonadoLoop);
                }
            }
        }
    }

    private List<AbonadosCCDTO> createAbonados(ClienteCCDTO cliente, ContractRate contractRate)
            throws BusinessException, RuleException, ApiException {
        List<AbonadosCCDTO> listAbonados = new ArrayList<>();

        ParlemCatalogPRDTO parlemCatalog = new ParlemCatalogPRDTO();
        parlemCatalog.setDisplayPimBusinessKey(contractRate.getRateCode());

        List<ParlemCatalogPRDTO> listParlemCatalog = parlemCatalogPRBusiness.find(parlemCatalog);

        if (listParlemCatalog == null || listParlemCatalog.isEmpty()) {
            throw new RuleException("RateCode " + contractRate.getRateCode() + " no encontrado en el catálogo");
        }

        parlemCatalog = listParlemCatalog.get(0);

        logger.info(parlemCatalog.toString());

        if (contractRate.getProducts() != null && !contractRate.getProducts().isEmpty()) {

            // Producto padre por defecto
            ContractProduct contractProductPadre = contractRate.getProducts().get(0);

            // Buscamos el producto padre
            for (ContractProduct contractProductLoop : contractRate.getProducts()) {
                if (StringUtils.isBlank(contractProductLoop.getMobileNumber()) && StringUtils.isBlank(contractProductLoop.getFiberNumber())) {
                    contractProductPadre = contractProductLoop;
                }
            }

            AbonadosCCDTO abonadoPadre = createAbonado(cliente, null, contractProductPadre, contractRate, parlemCatalog);

            for (ContractProduct contractProductLoop : contractRate.getProducts()) {
                if (!contractProductLoop.equals(contractProductPadre)) {
                    listAbonados.add(createAbonado(cliente, abonadoPadre, contractProductLoop, contractRate, null));
                }
            }
        }

        return listAbonados;
    }

    private AbonadosCCDTO createAbonado(ClienteCCDTO cliente, AbonadosCCDTO abonadoPadre, ContractProduct contractProduct, ContractRate contractRate,
            ParlemCatalogPRDTO parlemCatalog) throws BusinessException, RuleException, ApiException {
        AbonadosCCDTO abonado = new AbonadosCCDTO();

        // Obligatorios
        abonado.setCliente(cliente);

        if (StringUtils.isNoneBlank(contractProduct.getMobileNumber())) {
            abonado.setTxtTerminal(contractProduct.getMobileNumber());
        } else if (StringUtils.isNoneBlank(contractProduct.getFiberNumber())) {
            abonado.setTxtTerminal(contractProduct.getFiberNumber());
        } else {
            abonado.setTxtTerminal(cliente.getId() + " - " + contractProduct.getName());
        }

        abonado.setCiclo(cliente.getCiclo());

        if (abonadoPadre != null) {
            abonado.setCodAbonadoPadre(abonadoPadre.getId());
        }

        // Opcionales
        abonado.setFecInstalacion(UtilsEnum.instance.limpiarFecha(contractRate.getContractDate()));

        if (parlemCatalog != null) {
            abonado.setPaquete(new PaquetesMKDTO(parlemCatalog.getCodPaquete()));

            abonado.setServicios(new ArrayList<>());

            // Promoción
            if (parlemCatalog.getCodServicioPromocion() != null) {
                abonado.getServicios().add(createServicioPromocion(parlemCatalog, contractRate));
            }

            // Penalización
            if (parlemCatalog.getCodPenalizacion() != null) {
                abonado.setPenalizacion(createPenalizacionAbonado(parlemCatalog, contractRate));
            }
        }

        return abonadosCCBusiness.create(abonado);
    }

    private PenalizacionAbonadoCCDTO createPenalizacionAbonado(ParlemCatalogPRDTO parlemCatalog, ContractRate contractRate) {
        PenalizacionAbonadoCCDTO penalizacionAbonado = new PenalizacionAbonadoCCDTO();

        penalizacionAbonado.setPenalizacion(new PenalizacionCCDTO(parlemCatalog.getCodPenalizacion()));
        penalizacionAbonado.setIndTipo(PenalizacionAbonadoCCDTO.IMP_PRORRATEO);
        penalizacionAbonado.setFecDesde(UtilsEnum.instance.limpiarFecha(contractRate.getContractDate()));

        return penalizacionAbonado;
    }

    private AbonadoServicioCCDTO createServicioPromocion(ParlemCatalogPRDTO parlemCatalog, ContractRate contractRate) throws RuleException {
        AbonadoServicioCCDTO abonadoServicio = new AbonadoServicioCCDTO();

        abonadoServicio.setServicio(new ServiciosMKDTO(parlemCatalog.getCodServicioPromocion()));
        abonadoServicio.setImpPrecio(contractRate.getPromotionalPrice());

        if (StringUtils.equalsIgnoreCase(parlemCatalog.getOfferPricePromotionalDurationCalculationMethod(), "Finalització a data fixa")) {
            Calendar calendarDesde = Calendar.getInstance();
            calendarDesde.setTime(UtilsEnum.instance.limpiarFecha(contractRate.getContractDate()));

            Calendar calendarHasta = Calendar.getInstance();
            calendarHasta.setTime(UtilsEnum.instance.limpiarFecha(contractRate.getPromotionalPriceEndDate()));

            if (calendarDesde.compareTo(calendarHasta) < 0) {
                abonadoServicio.setFecDesde(calendarDesde.getTime());
                abonadoServicio.setFecHasta(calendarHasta.getTime());
            } else {
                logger.info("La fecha " + UtilsEnum.instance.limpiarFecha(contractRate.getContractDate()) + " es posterior al fin de la promoción");
            }

        } else if (StringUtils.equalsIgnoreCase(parlemCatalog.getOfferPricePromotionalDurationCalculationMethod(),
                "Finalització transcurregut uns dies")) {
            abonadoServicio.setFecDesde(UtilsEnum.instance.limpiarFecha(contractRate.getContractDate()));

            Calendar calendar = Calendar.getInstance();
            calendar.setTime(abonadoServicio.getFecDesde());
            calendar.add(Calendar.DAY_OF_MONTH, parlemCatalog.getOfferPriceDurationDaysPromotionalPrize());

            abonadoServicio.setFecHasta(calendar.getTime());
        } else {
            throw new RuleException("PromotionalDurationCalculationMethod [" + parlemCatalog.getOfferPricePromotionalDurationCalculationMethod()
                    + "] no válido. PIM " + parlemCatalog.getDisplayPimBusinessKey());
        }

        return abonadoServicio;
    }

    private ClienteCCDTO createCliente(Customer customer) throws BusinessException, RuleException, ApiException {
        ClienteCCDTO cliente = new ClienteCCDTO();

        // Oblitatorios
        cliente.setTxtNombre(customer.getName());
        cliente.setTxtApellido(customer.getFirstName());
        cliente.setDirecciones(createDireccionesCliente(customer));
        cliente.setTipoIdentificador(mapperTipoIdentificador(customer));
        cliente.setTxtIndfiscal(customer.getDocumentNumber());
        cliente.setNacionalidad(createPais(customer.getBillingAddress()));
        cliente.setCatCliente(new CATClienteDTO(CAT_CLIENTE_ID));
        cliente.setCatImpositiva(new CatImpositivaBIDTO(CAT_IMPOSITIVA_ID));
        cliente.setTipoImpresion(new TipoImpresionGEDTO(TIPO_IMPRESION_ID));
        cliente.setGrpImpresion(new GRPImpresionDTO(GRP_IMPRESION_ID));
        cliente.setCiclo(new CiclosBIDTO(CICLO_ID));
        cliente.setFormapago(new FormaPagoCODTO(FORMA_PAGO_ID));

        // Opcionales
        cliente.setTxtLastApellido(customer.getSecondName());
        cliente.setTxtEmail(customer.getEmail());
        cliente.setTxtNumformatopago(customer.getIban()); // Condicionada a si la forma de pago es bancaria
        cliente.setTxtNumtelf1(customer.getPhone());
        cliente.setNumSerie(new NumSerieBIDTO(SERIE_ID));

        // Atributos
        cliente.setAtributos(crearClienteAtributos(customer));

        return clienteCCBusiness.create(cliente);
    }

    private List<ClienteAtributoCCDTO> crearClienteAtributos(Customer customer) {
        List<ClienteAtributoCCDTO> listClienteAtributos = new ArrayList<>();

        listClienteAtributos.add(new ClienteAtributoCCDTO(new AtributosDTO(Atributos.CLIENTE_EXTERNAL_ID), customer.getId()));

        return listClienteAtributos;
    }

    private TipoIdentificadorCCDTO mapperTipoIdentificador(Customer customer) {
        TipoIdentificadorCCDTO tipoIdentificador = new TipoIdentificadorCCDTO(TipoIdentificacionEnum.CLIENTE_PREFERENTE.getValue(), null);

        // Según Roberto:
        // Lo escalo, pero utilizamos DNI/NIE/PASSPORT/OTHER
        // Correo 04/05/2022 15:11
        if (StringUtils.equalsIgnoreCase(customer.getDocumentType(), "DNI")) {
            tipoIdentificador = new TipoIdentificadorCCDTO(TipoIdentificacionEnum.DNI.getValue(), null);
        } else if (StringUtils.equalsIgnoreCase(customer.getDocumentType(), "NIE")) {
            tipoIdentificador = new TipoIdentificadorCCDTO(TipoIdentificacionEnum.NIE.getValue(), null);
        } else if (StringUtils.equalsIgnoreCase(customer.getDocumentType(), "PASSPORT")) {
            tipoIdentificador = new TipoIdentificadorCCDTO(TipoIdentificacionEnum.PASAPORTE.getValue(), null);
        } else {
            tipoIdentificador = new TipoIdentificadorCCDTO(TipoIdentificacionEnum.CLIENTE_PREFERENTE.getValue(), null);
        }

        return tipoIdentificador;
    }

    private List<DireccionClienteCCDTO> createDireccionesCliente(Customer customer) throws BusinessException, RuleException, ApiException {
        List<DireccionClienteCCDTO> direccionesCliente = new ArrayList<>();

        direccionesCliente.add(new DireccionClienteCCDTO(null, createDireccion(customer.getBillingAddress(), TipoDireccionEnum.FACTURACION)));
        direccionesCliente.add(new DireccionClienteCCDTO(null, createDireccion(customer.getShippingAddress(), TipoDireccionEnum.INSTALACION)));

        return direccionesCliente;
    }

    private DireccionCCDTO createDireccion(Address address, TipoDireccionEnum tipoDireccion) throws BusinessException, RuleException, ApiException {
        DireccionCCDTO direccion = new DireccionCCDTO();

        if (address != null) {
            direccion.setTxtCalle(address.getStreet());
            direccion.setTipoDireccion(new TipoDireccionCCDTO(tipoDireccion.getValue()));
            direccion.setTipoCalle(new TipoCalleCCDTO(TIPO_CALLE_ID));
            direccion.setLocalidad(createLocalidad(address));
            direccion.setCodPostal(address.getPostalCode());
        }

        return direccion;
    }

    private LocalidadGEDTO createLocalidad(Address address) throws BusinessException, RuleException, ApiException {
        LocalidadGEDTO localidad = new LocalidadGEDTO();

        if (address != null) {
            localidad.setName(address.getCity());

            List<LocalidadGEDTO> listLocalidad = localidadGEBusiness.find(localidad);

            if (listLocalidad != null && !listLocalidad.isEmpty()) {
                localidad = listLocalidad.get(0);
            } else {
                localidad.setPostalCode(address.getPostalCode());
                localidad.setProvinciaGEDTO(createProvincia(address));
                localidad.setPaisGEDTO(createPais(address));

                localidad = localidadGEBusiness.create(localidad);
            }
        }

        return localidad;
    }

    private ProvinciaGEDTO createProvincia(Address address) throws BusinessException, RuleException, ApiException {
        ProvinciaGEDTO provincia = new ProvinciaGEDTO();

        provincia.setName(address.getState());

        if (address != null) {
            List<ProvinciaGEDTO> listProvincia = provinciaGEBusiness.find(provincia);

            if (listProvincia != null && !listProvincia.isEmpty()) {
                provincia = listProvincia.get(0);
            } else {
                provincia.setPaisGEDTO(createPais(address));

                provincia = provinciaGEBusiness.create(provincia);
            }
        }

        return provincia;
    }

    private PaisGEDTO createPais(Address address) throws BusinessException, RuleException, ApiException {
        PaisGEDTO pais = new PaisGEDTO();

        if (address != null) {
            pais.setName(address.getCountry());

            List<PaisGEDTO> listPais = paisGEBusiness.find(pais);

            if (listPais != null && !listPais.isEmpty()) {
                pais = listPais.get(0);
            } else {
                pais = paisGEBusiness.create(pais);
            }
        }

        return pais;
    }
}
