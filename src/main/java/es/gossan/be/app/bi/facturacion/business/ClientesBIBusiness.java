package es.gossan.be.app.bi.facturacion.business;

import java.sql.SQLException;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.bi.facturacion.mapper.ClientesBIMapper;
import es.gossan.be.core.AdapterBasicBusiness;
import es.gossan.be.core.exceptions.BusinessErrorCode;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.BusinessInternalException;
import es.gossan.be.core.exceptions.GossanMapperException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.system.util.FSync;
import es.gossan.common.dto.app.bi.facturacion.ClientesBIDTO;
import es.gossan.common.dto.app.bi.facturacion.PeriodosBIDTO;
import es.gossan.common.lang.FinalKeyPropertiesEnum;
import es.gossan.common.utils.UtilsEnum;

@Component("clientesBIBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class ClientesBIBusiness extends AdapterBasicBusiness<ClientesBIDTO, ClientesBIMapper> implements IClientesBIBusiness {
    /**
     * serial uid
     */
    private static final long serialVersionUID = 2992740012753125913L;
    private static final FSync<Long, ClientesBIDTO, ClientesBIDTO> generaPeriodoClienteSync = new FSync<>();

    @Autowired
    private IPeriodosBIBusiness periodosBIBusiness;

    @Override
    @Autowired(required = true)
    public void setDao(ClientesBIMapper clientesBIDAO) {
        super.setDao(clientesBIDAO);
    }

    @Override
    public void init() {
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void marcarClienteNoFacturado(ClientesBIDTO dto) throws BusinessException {
        if (dto == null || dto.getId() == null || dto.getFecDesde() == null || dto.getCiclo() == null || dto.getCiclo().getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parámetros");
        }

        try {
            getDao().actualizarPeriodoANoFacturado(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    @Override
    protected void beforeModify(ClientesBIDTO dto) throws RuleException, BusinessException {
        super.beforeModify(dto);

        validarObligatoriosCreateModify(dto);

        try {
            Long numP = getDao().contarPeriodosNofacturados(dto);
            // si no hay versiones sin facturar del cliente en bi se crean.
            if (numP == null || numP.longValue() == 0) {
                PeriodosBIDTO periodo = new PeriodosBIDTO();
                periodo.setCodCliente(dto.getId());
                periodo = periodosBIBusiness.obtenerSiguientePeriodoCliente(periodo);

                if (periodo != null) {
                    dto.setCodPeriodo(periodo.getId());
                    dto.setFecDesde(periodo.getFecDesde());
                    dto.setFecHasta(periodo.getFecHasta());
                    dto.setIndFacturado(0l);

                    validarObligatoriosCreate(dto);

                    getDao().duplicarCliente(dto);
                }
            }
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void updateDir(ClientesBIDTO dto) throws BusinessException {
        if (dto == null || StringUtils.isBlank(dto.getTxtCalle()) || StringUtils.isBlank(dto.getCodPostal()) || dto.getLocalidad() == null
                || dto.getLocalidad().getId() == null || dto.getLocalidad().getProvinciaGEDTO() == null
                || dto.getLocalidad().getProvinciaGEDTO().getId() == null || dto.getLocalidad().getPaisGEDTO() == null
                || dto.getLocalidad().getPaisGEDTO().getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.name(), "Faltan Parametros");
        }
        try {
            getDao().updateDir(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void bajaCliente(ClientesBIDTO dto) throws BusinessException {
        if (dto == null || dto.getId() == null || dto.getFecBaja() == null || dto.getFecDesde() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parámetros");
        }
        try {
            Long codPeriodo = getDao().obtenerPeriodoCliente(dto);
            if (codPeriodo != null) {
                dto.setCodPeriodo(codPeriodo);
                getDao().actualizarActuacionEnBaja(dto);
                getDao().bajaCliente(dto);
            } else {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Falta código de periodo");
            }
        } catch (SQLException ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        } catch (GossanMapperException ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void duplicarCliente(ClientesBIDTO dto) throws BusinessException {
        if (dto == null || dto.getCodPeriodo() == null || dto.getFecDesde() == null || dto.getFecHasta() == null || dto.getCiclo() == null
                || dto.getCiclo().getId() == null || dto.getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parametros duplicar cliente");
        }
        try {
            getDao().duplicarCliente(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
    }

    /**
     * @param dto
     *            obligatorio informar codcliente, fec_desde, codciclo,
     * @throws BusinessException
     */
    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void generarPeriodosClienteAltaAbonado(ClientesBIDTO cliente) throws BusinessException {
        try {
            generaPeriodoClienteSync.execute(getId(cliente), cliente, (dto) -> {
                // duplicar cliente para el periodo de instalación
                PeriodosBIDTO filtro = new PeriodosBIDTO();
                filtro.setCodCliente(dto.getCodCliente());
                filtro.setFecDesde(dto.getFecDesde());
                filtro.setCodCiclo(dto.getCiclo().getId());
                filtro.setFecHasta(new Date());
                añadirPeriodoBICliente(dto, filtro);

                // duplicamos para dos periodos anteriores
                GregorianCalendar gc = new GregorianCalendar();
                gc.setTime(dto.getFecDesde());
                gc.add(GregorianCalendar.MONTH, -1);
                filtro = new PeriodosBIDTO();
                filtro.setCodCliente(dto.getCodCliente());
                filtro.setFecDesde(gc.getTime());
                filtro.setCodCiclo(dto.getCiclo().getId());
                filtro.setFecHasta(new Date());
                añadirPeriodoBICliente(dto, filtro);

                filtro = new PeriodosBIDTO();
                gc.setTime(dto.getFecDesde());
                gc.add(GregorianCalendar.MONTH, -2);
                filtro.setCodCliente(dto.getCodCliente());
                filtro.setFecDesde(gc.getTime());
                filtro.setCodCiclo(dto.getCiclo().getId());
                filtro.setFecHasta(new Date());
                añadirPeriodoBICliente(dto, filtro);

                // crear los periodos hasta el actual
                filtro = new PeriodosBIDTO();
                filtro.setCodCiclo(dto.getCiclo().getId());
                List<PeriodosBIDTO> periodos = periodosBIBusiness.obtenerPeriodoActualCiclo(filtro);
                if (periodos != null && periodos.size() == 1) {
                    Date maxDate = periodos.get(0).getFecHasta();

                    gc = new GregorianCalendar();
                    gc.setTime(dto.getFecDesde());
                    gc.add(GregorianCalendar.MONTH, 1);
                    while (UtilsEnum.instance.compararFechas(gc.getTime(), maxDate) <= 0) {
                        filtro = new PeriodosBIDTO();
                        filtro.setCodCliente(dto.getCodCliente());
                        filtro.setFecDesde(gc.getTime());
                        filtro.setCodCiclo(dto.getCiclo().getId());
                        añadirPeriodoBICliente(dto, filtro);
                        gc.add(GregorianCalendar.MONTH, 1);
                    }
                }
                return dto;
            });
        } catch (RuleException re) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), re);
        }
    }

    private Long getId(ClientesBIDTO cliente) {
        if (cliente == null || cliente.getId() == null)
            return 1l;
        return cliente.getId();
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void generarPeriodosClienteCambioAbonado(ClientesBIDTO dto) throws BusinessException {

        // duplicar cliente para el periodo de instalación
        PeriodosBIDTO filtro = new PeriodosBIDTO();
        filtro.setCodCliente(dto.getCodCliente());
        filtro.setFecDesde(dto.getFecDesde());
        filtro.setCodCiclo(dto.getCiclo().getId());
        filtro.setFecHasta(new Date());
        añadirPeriodoBICliente(dto, filtro);

        // crear los periodos hasta el actual
        filtro = new PeriodosBIDTO();
        filtro.setCodCiclo(dto.getCiclo().getId());
        List<PeriodosBIDTO> periodos = periodosBIBusiness.obtenerPeriodoActualCiclo(filtro);
        if (periodos != null && periodos.size() == 1) {
            Date maxDate = periodos.get(0).getFecHasta();

            GregorianCalendar gc = new GregorianCalendar();
            gc = new GregorianCalendar();
            gc.setTime(dto.getFecDesde());
            gc.add(GregorianCalendar.MONTH, 1);
            while (UtilsEnum.instance.compararFechas(gc.getTime(), maxDate) <= 0) {
                filtro = new PeriodosBIDTO();
                filtro.setCodCliente(dto.getCodCliente());
                filtro.setFecDesde(gc.getTime());
                filtro.setCodCiclo(dto.getCiclo().getId());
                añadirPeriodoBICliente(dto, filtro);
                gc.add(GregorianCalendar.MONTH, 1);
            }
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public Long comprobarClientePeriodoFacturado(ClientesBIDTO dto) throws BusinessException {
        if (dto == null || dto.getCodPeriodo() == null || dto.getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parametros consulta bi cliente");
        }
        try {
            return getDao().comprobarClientePeriodoFacturado(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public List<ClientesBIDTO> findBasic(ClientesBIDTO dto) throws BusinessException {
        if (dto == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parametros");
        }
        try {
            return getDao().findBasic(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
    }

    /**
     * @param dto
     * @param filtro
     * @throws BusinessException
     */
    private void añadirPeriodoBICliente(ClientesBIDTO dto, PeriodosBIDTO filtro) throws BusinessException {

        List<PeriodosBIDTO> periodos = periodosBIBusiness.obtenerPeriodosClienteFecDesde(filtro);
        filtro = null;

        if (periodos != null && !periodos.isEmpty()) {
            ClientesBIDTO bicli = new ClientesBIDTO();
            bicli.setId(dto.getCodCliente());
            bicli.setCiclo(dto.getCiclo());
            for (PeriodosBIDTO item : periodos) {
                bicli.setFecDesde(item.getFecDesde());
                bicli.setFecHasta(item.getFecHasta());
                bicli.setCodPeriodo(item.getId());
                this.duplicarCliente(bicli);
            }
        }
        periodos = null;
    }

    public boolean estaFacturadoElPeriodoActual(ClientesBIDTO dto) throws BusinessException {

        if (dto.getId() == null || dto.getCiclo() == null || dto.getCiclo().getId() == null)
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Es obligatorio id y ciclo");

        // obtener periodo actual para el cliente
        List<PeriodosBIDTO> list = periodosBIBusiness.obtenerPeriodoActualCiclo(new PeriodosBIDTO().setCodCicloObject(dto.getCiclo().getId()));

        if (list != null && !list.isEmpty()) {
            PeriodosBIDTO periodo = list.get(0);
            try {
                List<ClientesBIDTO> periodosClientes = getDao().find(new ClientesBIDTO(dto.getId()).setCodPeriodoObject(periodo.getId()));
                if (periodosClientes != null && !periodosClientes.isEmpty()) {
                    for (ClientesBIDTO bic : periodosClientes) {
                        if (bic.getCiclo() != null && bic.getCiclo().getId() != null && bic.getCiclo().getId().equals(dto.getCiclo().getId())) {
                            return bic.getIndFacturado() != null && bic.getIndFacturado().intValue() > 0;
                        }
                    }
                }
            } catch (GossanMapperException | SQLException e) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
            }

        }

        return false;
    }

    @Override
    protected void beforeCreate(ClientesBIDTO dto) throws RuleException, BusinessException {
        super.beforeCreate(dto);

        validarObligatoriosCreate(dto);

        validarObligatoriosCreateModify(dto);
    }

    private void validarObligatoriosCreateModify(ClientesBIDTO dto) throws RuleException, BusinessException {
        if (dto.getCodCliente() == null) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "ClientesBIDTO.codCliente"));
        }

        if (dto.getCatCliente() == null) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "ClientesBIDTO.catCliente"));
        }

        if (dto.getCatCliente().getId() == null) {
            throw new RuleException(
                    utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "ClientesBIDTO.catCliente.id"));
        }

        if (dto.getCatImpositiva() == null) {
            throw new RuleException(
                    utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "ClientesBIDTO.catImpositiva"));
        }

        if (dto.getCatImpositiva().getId() == null) {
            throw new RuleException(
                    utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "ClientesBIDTO.catImpositiva.id"));
        }

        if (dto.getGrpImpresion() == null) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "ClientesBIDTO.grpImpresion"));
        }

        if (dto.getGrpImpresion().getId() == null) {
            throw new RuleException(
                    utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "ClientesBIDTO.grpImpresion.id"));
        }

        if (dto.getLocalidad() == null) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "ClientesBIDTO.localidad"));
        }

        if (dto.getLocalidad().getId() == null) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "ClientesBIDTO.localidad.id"));
        }

        if (dto.getLocalidad().getPaisGEDTO() == null) {
            throw new RuleException(
                    utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "ClientesBIDTO.localidad.paisGEDTO"));
        }

        if (dto.getLocalidad().getPaisGEDTO().getId() == null) {
            throw new RuleException(
                    utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "ClientesBIDTO.localidad.paisGEDTO.id"));
        }

        if (StringUtils.isBlank(dto.getCodPostal())) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "ClientesBIDTO.codPostal"));
        }

        if (dto.getLocalidad().getProvinciaGEDTO() == null) {
            throw new RuleException(
                    utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "ClientesBIDTO.localidad.provinciaGEDTO"));
        }

        if (dto.getLocalidad().getProvinciaGEDTO().getId() == null) {
            throw new RuleException(
                    utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "ClientesBIDTO.localidad.provinciaGEDTO.id"));
        }

        if (dto.getCodTipcliente() == null) {
            throw new RuleException(
                    utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "ClientesBIDTO.codTipcliente"));
        }

        if (dto.getIndActuacion() == null) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "ClientesBIDTO.indActuacion"));
        }

        if (dto.getIndAlta() == null) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "ClientesBIDTO.indAlta"));
        }

        if (dto.getIndFacturable() == null) {
            throw new RuleException(
                    utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "ClientesBIDTO.indFacturable"));
        }

        if (dto.getFormapago() == null) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "ClientesBIDTO.formapago"));
        }

        if (dto.getFormapago().getId() == null) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "ClientesBIDTO.formapago.id"));
        }

        if (dto.getTipoImpresion() == null) {
            throw new RuleException(
                    utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "ClientesBIDTO.tipoImpresion"));
        }

        if (dto.getTipoImpresion().getId() == null) {
            throw new RuleException(
                    utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "ClientesBIDTO.tipoImpresion.id"));
        }

        if (dto.getNumDiasvenc() == null) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "ClientesBIDTO.numDiasvenc"));
        }

        if (StringUtils.isBlank(dto.getTxtCalle())) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "ClientesBIDTO.txtCalle"));
        }

        if (StringUtils.isBlank(dto.getTxtIndfiscal())) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "ClientesBIDTO.txtIndfiscal"));
        }

        if (StringUtils.isBlank(dto.getTxtNombre())) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "ClientesBIDTO.txtNombre"));
        }
    }

    private void validarObligatoriosCreate(ClientesBIDTO dto) throws RuleException, BusinessException {
        if (dto.getCiclo() == null) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "ClientesBIDTO.ciclo"));
        }

        if (dto.getCiclo().getId() == null) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "ClientesBIDTO.ciclo.id"));
        }

        if (dto.getCodPeriodo() == null) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "ClientesBIDTO.codPeriodo"));
        }

        if (dto.getFecDesde() == null) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "ClientesBIDTO.fecDesde"));
        }

        if (dto.getFecHasta() == null) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "ClientesBIDTO.fecHasta"));
        }

        if (dto.getIndFacturado() == null) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "ClientesBIDTO.indFacturado"));
        }
    }
}