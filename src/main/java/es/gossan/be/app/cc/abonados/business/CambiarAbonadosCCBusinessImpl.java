package es.gossan.be.app.cc.abonados.business;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.bi.facturacion.business.IAbonadosBIBusiness;
import es.gossan.be.app.bi.facturacion.business.ICargosBIBusiness;
import es.gossan.be.app.cc.abonados.mapper.AbonadosCCMapper;
import es.gossan.be.app.cc.clientes.business.IClienteCCBusiness;
import es.gossan.be.app.cc.log.business.ILogCCBusiness;
import es.gossan.be.app.cc.log.business.LogCCBusiness;
import es.gossan.be.app.ra.llamadas.business.IAcumuladoRABusiness;
import es.gossan.be.app.ra.llamadas.business.ILlamadaRABusiness;
import es.gossan.be.app.sp.incidencias.business.IIncidenciasSPBusiness;
import es.gossan.be.config.ContextApp;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessErrorCode;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.BusinessInternalException;
import es.gossan.be.core.exceptions.GossanMapperException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.security.dto.GosUserDTO;
import es.gossan.be.system.lucene.business.IGosLuceneBusiness;
import es.gossan.common.dto.app.bi.facturacion.AbonadosBIDTO;
import es.gossan.common.dto.app.bi.facturacion.CargosBIDTO;
import es.gossan.common.dto.app.cc.abonados.AbonadoCCUtils;
import es.gossan.common.dto.app.cc.abonados.AbonadoConsumoMinimoCCDTO;
import es.gossan.common.dto.app.cc.abonados.AbonadoLockStatus;
import es.gossan.common.dto.app.cc.abonados.AbonadosCCDTO;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.app.cc.log.LogCCDTO;
import es.gossan.common.dto.app.ra.llamadas.AcumuladoRADTO;
import es.gossan.common.dto.app.ra.llamadas.LlamadaRADTO;
import es.gossan.common.dto.app.sp.incidencias.IncidenciasSPDTO;
import es.gossan.common.lang.FinalKeyPropertiesEnum;
import es.gossan.common.utils.IUtilsMessages;

@Component("cambiaAbonadosCCBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class CambiarAbonadosCCBusinessImpl implements CambiaAbonadosCCBusiness {

    /**
     * 
     */
    private static final long serialVersionUID = -528137222961884035L;

    @Autowired
    private AbonadosCCMapper dao;
    @Autowired
    private IClienteCCBusiness clienteCCBusiness;
    @Autowired
    private ICargosBIBusiness cargosBIBusiness;
    @Autowired
    private ILlamadaRABusiness llamadaRABusiness;
    @Autowired
    private IAbonadosBIBusiness abonadosBIBusiness;
    @Autowired
    private IAbonadosCCBusiness abonadosCCBusiness;
    @Autowired
    private IAcumuladoRABusiness acumuladoRABusiness;
    @Autowired
    private IIncidenciasSPBusiness incidenciasSPBusiness;
    @Autowired
    private IAbonadoConsumoMinimoCCBusiness abonadoConsumoMinimoCCBusiness;
    @Autowired
    private IGosLuceneBusiness gosLuceneBusiness;

    @Autowired
    private ContextApp contextApp;
    @Autowired
    private ILogCCBusiness logCCBusiness;
    @Autowired
    private transient IUtilsMessages utilsMessages;

    @Override
    public void cambiarAbonoCliente(AbonadosCCDTO dto) throws BusinessException, RuleException, ApiException {

        validarDatosObligatorios(dto);

        AbonadosCCDTO original = getOriginalSubscriber(dto.getId())
                .orElseThrow(() -> new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_RECURSO_NO_ENCONTRADO)));
        if (original.getCodAbonadoPadre() != null) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CHANGE_CUSTOMER_SUBSCRIBER_REQUIRED_FATHER));
        }

        ClienteCCDTO clienteDestino = clienteCCBusiness.clienteBasicoPorID(new ClienteCCDTO(dto.getCliente().getId()));
        if (clienteDestino == null) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_RECURSO_NO_ENCONTRADO));
        }

        // si el abonado está bloqueado lock_status = 3, no dejamos realizar el cambio de cliente
        // previamente lo recuperamos de BBDD ya que en el DTO del JSON, no enviamos el lock_status
        AbonadosCCDTO orginialSuscriber = abonadosCCBusiness.findById(dto);
        if (orginialSuscriber != null && orginialSuscriber.getLockStatus() != null
                && orginialSuscriber.getLockStatus().equals(AbonadoLockStatus.MIGRATING.ordinal())) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGES_ABONADO_ESTADO_BLOQUEADO));
        }

        Long codClienteDestino = dto.getCliente().getId();

        Long codClienteOrigen = original.getCliente().getId();

        Long codCiclo = null;
        if (dto.getCiclo() != null && dto.getCiclo().getId() != null) {
            codCiclo = dto.getCiclo().getId();
        } else {
            codCiclo = clienteDestino.getCiclo().getId();
        }

        cambiarAbonadoClienteConHijos(original, codClienteOrigen, codClienteDestino, codCiclo);

        gosLuceneBusiness.indexarClienteModificado(new ClienteCCDTO(codClienteOrigen));
        gosLuceneBusiness.indexarClienteModificado(new ClienteCCDTO(codClienteDestino));
    }

    private void cambiarAbonadoClienteConHijos(AbonadosCCDTO original, Long codClienteOrigen, Long codClienteDestino, Long codCiclo)
            throws BusinessException, RuleException, ApiException {

        if (AbonadoCCUtils.debePasarBI(original)) {
            AbonadosBIDTO ab = new AbonadosBIDTO();
            ab.setId(original.getId());
            ab.setCodCliente(codClienteDestino);
            ab.setFecDesde(original.getFecInstalacion());
            ab.setCodCiclo(codCiclo);
            abonadosBIBusiness.cambiarAbonoCliente(ab);
        }

        CargosBIDTO cargos = new CargosBIDTO();
        cargos.setCodAbonado(original.getId());
        cargos.setCodCliente(codClienteDestino);
        cargosBIBusiness.cambiarAbonoCliente(cargos);
        cargos = null;

        try {
            AbonadosCCDTO cambioCC = new AbonadosCCDTO(original.getId());
            cambioCC.setCliente(new ClienteCCDTO(codClienteDestino));
            dao.cambiarAbonoCliente(cambioCC);
            // vemos si usa la dirección del cliente
            Long total = dao.consultaDireccionAbonado(new AbonadosCCDTO(original.getId()));
            if (total != null && total.longValue() > 0) {
                // usa la direcciondel cliente --> actualizar con la dirección del cliente del cambio
                dao.acutalizarDireccionCambioCliente(cambioCC);
            }
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }

        // las llamadas antes xq filtramos por los registros que moveremos de ra acumulado.
        LlamadaRADTO llamada = new LlamadaRADTO();
        llamada.setCodAbonado(original.getId());
        llamada.setCodCliente(codClienteDestino);
        llamadaRABusiness.cambiarAbonoCliente(llamada);
        llamada = null;

        AcumuladoRADTO acum = new AcumuladoRADTO();
        acum.setCodAbonado(original.getId());
        acum.setCodCliente(codClienteDestino);
        acumuladoRABusiness.cambiarAbonoCliente(acum);
        acum = null;

        IncidenciasSPDTO incidencia = new IncidenciasSPDTO();
        incidencia.setAbonado(new AbonadosCCDTO(original.getId()));
        incidencia.setCliente(new ClienteCCDTO(codClienteDestino));
        incidenciasSPBusiness.cambiarAbonoCliente(incidencia);
        incidencia = null;

        AbonadoConsumoMinimoCCDTO consumoMinimo = new AbonadoConsumoMinimoCCDTO();
        consumoMinimo.setCodAbonado(original.getId());
        consumoMinimo.setCodCliente(codClienteDestino);
        abonadoConsumoMinimoCCBusiness.cambiarAbonadoCliente(consumoMinimo);
        consumoMinimo = null;

        LogCCDTO entrada = LogCCBusiness.getAbonadoASLogCCBusiness(original);
        entrada.setTxtOperacion(LogCCBusiness.OPERACION.CAMBIAR_ABONADO_CLIENTE.name());
        entrada.setTxtDetalle("Cliente viejo:" + String.valueOf(codClienteOrigen) + " -> Cliente Nuevo: " + String.valueOf(codClienteDestino));
        entrada.setClass(AbonadosCCBusiness.class);
        try {
            logCCBusiness.create(entrada);
        } catch (RuleException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }

        changeChilds(original, codClienteOrigen, codClienteDestino, codCiclo);
    }

    private void validarDatosObligatorios(AbonadosCCDTO dto) throws RuleException, ApiException {
        if (dto == null) {
            throw new ApiException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_FALTAN_PARAMETROS));
        }
        if (dto.getId() == null) {
            throw new ApiException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "id"));
        }
        if (dto.getCliente() == null || dto.getCliente().getId() == null) {
            throw new ApiException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "cliente.id"));
        }
    }

    private Optional<AbonadosCCDTO> getOriginalSubscriber(Long subscriberId) throws BusinessException, RuleException {
        AbonadosCCDTO getOriginal = new AbonadosCCDTO(subscriberId);
        getOriginal.setCliente(new ClienteCCDTO());

        GosUserDTO user = contextApp.getUser();
        if (user.getDominios() != null && !user.getDominios().isEmpty()) {
            getOriginal.getCliente().setListadoDominio(user.getDominios());
        }

        try {
            return Optional.ofNullable(dao.getById(getOriginal));
        } catch (SQLException | GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    private void changeChilds(AbonadosCCDTO original, Long codClienteOrigen, Long codClienteDestino, Long codCiclo)
            throws BusinessException, RuleException, ApiException {
        try {
            List<AbonadosCCDTO> childs = dao.getChilds(new AbonadosCCDTO(original.getId()));
            if (childs != null && !childs.isEmpty()) {
                for (AbonadosCCDTO item : childs) {
                    cambiarAbonadoClienteConHijos(item, codClienteOrigen, codClienteDestino, codCiclo);
                }
            }
        } catch (SQLException | GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    @Override
    public void cambiarAbonadoCliente(List<AbonadosCCDTO> listaCambios) throws BusinessException, RuleException, ApiException {

        // volvemos a comprobar
        if (listaCambios != null && !listaCambios.isEmpty()) {
            boolean abonadoBloqueado = false;
            StringBuilder lockedSuscribersList = new StringBuilder();
            // primero miramos que no haya ningún abonado bloqueado (lock_status = 3)
            for (AbonadosCCDTO dto : listaCambios) {
                AbonadosCCDTO orginialSuscriber = abonadosCCBusiness.findById(dto);
                if (orginialSuscriber != null && orginialSuscriber.getLockStatus() != null
                        && orginialSuscriber.getLockStatus().equals(AbonadoLockStatus.MIGRATING.ordinal())) {
                    abonadoBloqueado = true;
                    lockedSuscribersList.append(dto.getId() + ",");
                }
            }

            if (abonadoBloqueado) {

                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGES_ABONADOS_ESTADO_BLOQUEADO,
                        lockedSuscribersList.toString().substring(0, lockedSuscribersList.length() - 1)));

            } else {

                for (AbonadosCCDTO dto : listaCambios) {
                    cambiarAbonoCliente(dto);
                }
            }

        }

    }

}
