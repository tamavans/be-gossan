package es.gossan.be.app.cc.abonados.business;

import java.sql.SQLException;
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
import es.gossan.be.core.exceptions.BusinessErrorCode;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.BusinessInternalException;
import es.gossan.be.core.exceptions.GossanMapperException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.security.dto.GosUserDTO;
import es.gossan.common.dto.app.bi.facturacion.AbonadosBIDTO;
import es.gossan.common.dto.app.bi.facturacion.CargosBIDTO;
import es.gossan.common.dto.app.cc.abonados.AbonadoCCUtils;
import es.gossan.common.dto.app.cc.abonados.AbonadoConsumoMinimoCCDTO;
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
    private IAcumuladoRABusiness acumuladoRABusiness;
    @Autowired
    private IIncidenciasSPBusiness incidenciasSPBusiness;
    @Autowired
    private IAbonadoConsumoMinimoCCBusiness abonadoConsumoMinimoCCBusiness;

    @Autowired
    private ContextApp contextApp;
    @Autowired
    private ILogCCBusiness logCCBusiness;
    @Autowired
    private transient IUtilsMessages utilsMessages;

    @Override
    public void cambiarAbonoCliente(AbonadosCCDTO dto) throws BusinessException, RuleException {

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

        dto.setOldCodCliente(original.getCliente().getId());
        if (AbonadoCCUtils.debePasarBI(original)) {
            AbonadosBIDTO ab = new AbonadosBIDTO();
            ab.setId(dto.getId());
            ab.setCodCliente(clienteDestino.getId());
            ab.setFecDesde(original.getFecInstalacion());
            if (dto.getCiclo() != null && dto.getCiclo().getId() != null) {
                ab.setCodCiclo(dto.getCiclo().getId());
            } else {
                ab.setCodCiclo(clienteDestino.getCiclo().getId());
            }
            abonadosBIBusiness.cambiarAbonoCliente(ab);
        }

        CargosBIDTO cargos = new CargosBIDTO();
        cargos.setCodAbonado(dto.getId());
        cargos.setCodCliente(clienteDestino.getId());
        cargosBIBusiness.cambiarAbonoCliente(cargos);
        cargos = null;

        try {
            dao.cambiarAbonoCliente(dto);
            // vemos si usa la dirección del cliente
            Long total = dao.consultaDireccionAbonado(dto);
            if (total != null && total.longValue() > 0) {
                // usa la direcciondel cliente --> actualizar con la dirección del cliente del cambio
                dao.acutalizarDireccionCambioCliente(dto);
            }
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }

        // las llamadas antes xq filtramos por los registros que moveremos de ra acumulado.
        LlamadaRADTO llamada = new LlamadaRADTO();
        llamada.setCodAbonado(dto.getId());
        llamada.setCodCliente(clienteDestino.getId());
        llamadaRABusiness.cambiarAbonoCliente(llamada);
        llamada = null;

        AcumuladoRADTO acum = new AcumuladoRADTO();
        acum.setCodAbonado(dto.getId());
        acum.setCodCliente(clienteDestino.getId());
        acumuladoRABusiness.cambiarAbonoCliente(acum);
        acum = null;

        IncidenciasSPDTO incidencia = new IncidenciasSPDTO();
        incidencia.setAbonado(dto);
        incidencia.setCliente(clienteDestino);
        incidenciasSPBusiness.cambiarAbonoCliente(incidencia);
        incidencia = null;

        AbonadoConsumoMinimoCCDTO consumoMinimo = new AbonadoConsumoMinimoCCDTO();
        consumoMinimo.setCodAbonado(dto.getId());
        consumoMinimo.setCodCliente(clienteDestino.getId());
        abonadoConsumoMinimoCCBusiness.cambiarAbonadoCliente(consumoMinimo);
        consumoMinimo = null;

        LogCCDTO entrada = LogCCBusiness.getAbonadoASLogCCBusiness(dto);
        entrada.setTxtOperacion(LogCCBusiness.OPERACION.CAMBIAR_ABONADO_CLIENTE.name());
        entrada.setTxtDetalle(
                "Cliente viejo:" + String.valueOf(dto.getOldCodCliente()) + " -> Cliente Nuevo: " + String.valueOf(clienteDestino.getId()));
        entrada.setClass(AbonadosCCBusiness.class);
        try {
            logCCBusiness.create(entrada);
        } catch (RuleException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    private void validarDatosObligatorios(AbonadosCCDTO dto) throws RuleException {
        if (dto == null) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_FALTAN_PARAMETROS));
        }
        if (dto.getId() == null) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "abonado.id"));
        }
        if (dto.getCliente() == null || dto.getCliente().getId() == null) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "cliente.id"));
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

}
