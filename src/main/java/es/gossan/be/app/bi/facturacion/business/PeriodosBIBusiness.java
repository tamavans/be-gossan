package es.gossan.be.app.bi.facturacion.business;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.bi.facturacion.mapper.PeriodosBIMapper;
import es.gossan.be.core.AdapterBasicBusiness;
import es.gossan.be.core.exceptions.BusinessErrorCode;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.BusinessInternalException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.common.dto.app.bi.facturacion.GenPeriodoDTO;
import es.gossan.common.dto.app.bi.facturacion.PeriodosBIDTO;
import es.gossan.common.dto.app.bi.facturacion.TiposCicloEnum;
import es.gossan.common.utils.UtilsEnum;

@Component("periodosBIBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class PeriodosBIBusiness extends AdapterBasicBusiness<PeriodosBIDTO, PeriodosBIMapper> implements IPeriodosBIBusiness {
    /**
     * serial uid
     */
    private static final long serialVersionUID = -7872514684271916932L;

    @Override
    @Autowired(required = true)
    public void setDao(PeriodosBIMapper periodosBIDAO) {
        super.setDao(periodosBIDAO);
    }

    @Override
    public void init() {
    }

    @Override
    public Long findPeriodoCliente(PeriodosBIDTO dto) throws BusinessException {
        Long codPeriodo = null;
        try {
            codPeriodo = this.getDao().findPeriodoCliente(dto);
        } catch (Exception e) {
            throw new BusinessException(e.getMessage(), e);
        }
        return codPeriodo;
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public PeriodosBIDTO obtenerPrimerPeriodoNoFacturado(PeriodosBIDTO dto) throws BusinessException {
        if (dto == null || dto.getCodIntroCartera() == null) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), "Faltan Parametros");
        }
        try {
            Long id = getDao().obtenerPrimerPeriodoNoFacturado(dto);
            return new PeriodosBIDTO(id);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public Date obtenerFechaMaximaPeriodo(PeriodosBIDTO dto) throws BusinessException {
        Date date = null;
        if (dto == null || dto.getCodCiclo() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Falta parámetros");
        }
        try {
            date = getDao().obtenerFechaMaximaPeriodo(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
        return date;
    }

    private Long generarCodPeriodo(Long codCiclo, Date fecha) {
        // codigo de ciclo, seguido del mes 01-12, años
        String id = String.valueOf(codCiclo);
        SimpleDateFormat sdf = new SimpleDateFormat("MMyy");
        id += sdf.format(fecha);
        return Long.parseLong(id);
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void generarPeriodos(GenPeriodoDTO dto) throws BusinessException, RuleException {
        if (dto == null || dto.getCiclo() == null) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), "Faltan parametros");
        }
        PeriodosBIDTO periodo = null;
        GregorianCalendar gc = new GregorianCalendar();
        TiposCicloEnum tipoCiclo = TiposCicloEnum.inverse(dto.getCiclo().getPeriodicidad());

        int operador = 0;
        int cantidad = 1;
        switch (tipoCiclo) {
            case SEMANAL:
                operador = GregorianCalendar.DAY_OF_YEAR;
                cantidad = 7;
                break;
            case QUINCENAL:
                operador = GregorianCalendar.DAY_OF_YEAR;
                cantidad = 15;
                break;
            case MENSUAL:
                operador = GregorianCalendar.MONTH;
                cantidad = 1;
                break;
            case BIMESTRAL:
                operador = GregorianCalendar.MONTH;
                cantidad = 2;
                break;
            case TRIMESTRAL:
                operador = GregorianCalendar.MONTH;
                cantidad = 3;
                break;
            case SEMESTRAL:
                operador = GregorianCalendar.MONTH;
                cantidad = 6;
                break;
            case ANUAL:
                operador = GregorianCalendar.YEAR;
                cantidad = 1;
                break;
        }

        Date fechaDesde = UtilsEnum.instance.limpiarFecha(dto.getFechaDesde());
        Date fechaDesdeFacturacion = UtilsEnum.instance.limpiarFecha(dto.getFechaDesdeFacturacion());
        Date fechaDesdeMovil = UtilsEnum.instance.limpiarFecha(dto.getFechaDesdeMovil());
        Date fechaDesdeTrafico = UtilsEnum.instance.limpiarFecha(dto.getFechaDesdeTrafico());

        if (dto.isLimite()) { // por fecha

            while (UtilsEnum.instance.compararFechas(fechaDesde, dto.getFechaHasta()) < 0) {
                periodo = new PeriodosBIDTO();
                periodo.setCodCiclo(dto.getCiclo().getId());
                periodo.setId(this.generarCodPeriodo(dto.getCiclo().getId(), fechaDesde));
                periodo.setIndMostrar(1);

                gc.setTime(fechaDesdeFacturacion);
                gc.set(GregorianCalendar.HOUR_OF_DAY, 0);
                gc.set(GregorianCalendar.MINUTE, 0);
                gc.set(GregorianCalendar.SECOND, 0);
                gc.add(GregorianCalendar.DAY_OF_YEAR, dto.getDiasVencimiento());
                periodo.setFecVencimiento(gc.getTime());

                // Fecha periodo
                periodo.setFecDesde(fechaDesde);

                gc.setTime(fechaDesde);
                gc.add(operador, cantidad);
                gc.set(GregorianCalendar.HOUR_OF_DAY, 23);
                gc.set(GregorianCalendar.MINUTE, 59);
                gc.set(GregorianCalendar.SECOND, 59);

                if (operador != GregorianCalendar.DAY_OF_YEAR) {
                    // evita generar periodos del 1/1/2000 al 1/2/2000; en su lugar sería 1/1/2000 al 31/01/2000
                    gc.add(GregorianCalendar.DAY_OF_YEAR, -1);
                }

                periodo.setFecHasta(gc.getTime());

                // Fecha facturación
                periodo.setFecDesdeFact(fechaDesdeFacturacion);

                gc.setTime(fechaDesdeFacturacion);
                gc.add(operador, cantidad);
                gc.set(GregorianCalendar.HOUR_OF_DAY, 23);
                gc.set(GregorianCalendar.MINUTE, 59);
                gc.set(GregorianCalendar.SECOND, 59);

                if (operador != GregorianCalendar.DAY_OF_YEAR) {
                    // evita generar periodos del 1/1/2000 al 1/2/2000; en su lugar sería 1/1/2000 al 31/01/2000
                    gc.add(GregorianCalendar.DAY_OF_YEAR, -1);
                }

                periodo.setFecHastaFact(gc.getTime());

                // Fecha móvil
                periodo.setFecDesdeMovil(fechaDesdeMovil);

                gc.setTime(fechaDesdeMovil);
                gc.add(operador, cantidad);
                gc.set(GregorianCalendar.HOUR_OF_DAY, 23);
                gc.set(GregorianCalendar.MINUTE, 59);
                gc.set(GregorianCalendar.SECOND, 59);

                if (operador != GregorianCalendar.DAY_OF_YEAR) {
                    // evita generar periodos del 1/1/2000 al 1/2/2000; en su lugar sería 1/1/2000 al 31/01/2000
                    gc.add(GregorianCalendar.DAY_OF_YEAR, -1);
                }

                periodo.setFecHastaMovil(gc.getTime());

                // Fecha tráfico
                periodo.setFecDesdeTrafico(fechaDesdeTrafico);

                gc.setTime(fechaDesdeTrafico);
                gc.add(operador, cantidad);
                gc.set(GregorianCalendar.HOUR_OF_DAY, 23);
                gc.set(GregorianCalendar.MINUTE, 59);
                gc.set(GregorianCalendar.SECOND, 59);

                if (operador != GregorianCalendar.DAY_OF_YEAR) {
                    // evita generar periodos del 1/1/2000 al 1/2/2000; en su lugar sería 1/1/2000 al 31/01/2000
                    gc.add(GregorianCalendar.DAY_OF_YEAR, -1);
                }

                periodo.setFecHastaTrafico(gc.getTime());

                try {
                    super.doCreate(periodo);
                } catch (BusinessInternalException e) {
                    throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
                }

                gc.setTime(periodo.getFecHasta());
                gc.add(GregorianCalendar.DAY_OF_YEAR, 1);
                fechaDesde = UtilsEnum.instance.limpiarFecha(gc.getTime());

                gc.setTime(periodo.getFecHastaFact());
                gc.add(GregorianCalendar.DAY_OF_YEAR, 1);
                fechaDesdeFacturacion = UtilsEnum.instance.limpiarFecha(gc.getTime());

                gc.setTime(periodo.getFecHastaMovil());
                gc.add(GregorianCalendar.DAY_OF_YEAR, 1);
                fechaDesdeMovil = UtilsEnum.instance.limpiarFecha(gc.getTime());

                gc.setTime(periodo.getFecHastaTrafico());
                gc.add(GregorianCalendar.DAY_OF_YEAR, 1);
                fechaDesdeTrafico = UtilsEnum.instance.limpiarFecha(gc.getTime());
            }
        } else { // por intervalos

            for (int i = 0, max = dto.getIntervalos().intValue(); i < max; i++) {
                periodo = new PeriodosBIDTO();
                periodo.setCodCiclo(dto.getCiclo().getId());
                periodo.setId(this.generarCodPeriodo(dto.getCiclo().getId(), fechaDesde));
                periodo.setIndMostrar(1);

                gc.setTime(fechaDesdeFacturacion);
                gc.set(GregorianCalendar.HOUR_OF_DAY, 0);
                gc.set(GregorianCalendar.MINUTE, 0);
                gc.set(GregorianCalendar.SECOND, 0);
                gc.add(GregorianCalendar.DAY_OF_YEAR, dto.getDiasVencimiento());
                periodo.setFecVencimiento(gc.getTime());

                // Fecha periodo
                periodo.setFecDesde(fechaDesde);

                gc.setTime(fechaDesde);
                gc.add(operador, cantidad);
                gc.set(GregorianCalendar.HOUR_OF_DAY, 23);
                gc.set(GregorianCalendar.MINUTE, 59);
                gc.set(GregorianCalendar.SECOND, 59);

                if (operador != GregorianCalendar.DAY_OF_YEAR) {
                    // evita generar periodos del 1/1/2000 al 1/2/2000; en su lugar sería 1/1/2000 al 31/01/2000
                    gc.add(GregorianCalendar.DAY_OF_YEAR, -1);
                }

                periodo.setFecHasta(gc.getTime());

                // Fecha facturación
                periodo.setFecDesdeFact(fechaDesdeFacturacion);

                gc.setTime(fechaDesdeFacturacion);
                gc.add(operador, cantidad);
                gc.set(GregorianCalendar.HOUR_OF_DAY, 23);
                gc.set(GregorianCalendar.MINUTE, 59);
                gc.set(GregorianCalendar.SECOND, 59);

                if (operador != GregorianCalendar.DAY_OF_YEAR) {
                    // evita generar periodos del 1/1/2000 al 1/2/2000; en su lugar sería 1/1/2000 al 31/01/2000
                    gc.add(GregorianCalendar.DAY_OF_YEAR, -1);
                }

                periodo.setFecHastaFact(gc.getTime());

                // Fecha móvil
                periodo.setFecDesdeMovil(fechaDesdeMovil);

                gc.setTime(fechaDesdeMovil);
                gc.add(operador, cantidad);
                gc.set(GregorianCalendar.HOUR_OF_DAY, 23);
                gc.set(GregorianCalendar.MINUTE, 59);
                gc.set(GregorianCalendar.SECOND, 59);

                if (operador != GregorianCalendar.DAY_OF_YEAR) {
                    // evita generar periodos del 1/1/2000 al 1/2/2000; en su lugar sería 1/1/2000 al 31/01/2000
                    gc.add(GregorianCalendar.DAY_OF_YEAR, -1);
                }

                periodo.setFecHastaMovil(gc.getTime());

                // Fecha tráfico
                periodo.setFecDesdeTrafico(fechaDesdeTrafico);

                gc.setTime(fechaDesdeTrafico);
                gc.add(operador, cantidad);
                gc.set(GregorianCalendar.HOUR_OF_DAY, 23);
                gc.set(GregorianCalendar.MINUTE, 59);
                gc.set(GregorianCalendar.SECOND, 59);

                if (operador != GregorianCalendar.DAY_OF_YEAR) {
                    // evita generar periodos del 1/1/2000 al 1/2/2000; en su lugar sería 1/1/2000 al 31/01/2000
                    gc.add(GregorianCalendar.DAY_OF_YEAR, -1);
                }

                periodo.setFecHastaTrafico(gc.getTime());

                try {
                    super.doCreate(periodo);
                } catch (BusinessInternalException e) {
                    throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
                }

                gc.setTime(periodo.getFecHasta());
                gc.add(GregorianCalendar.DAY_OF_YEAR, 1);
                fechaDesde = UtilsEnum.instance.limpiarFecha(gc.getTime());

                gc.setTime(periodo.getFecHastaFact());
                gc.add(GregorianCalendar.DAY_OF_YEAR, 1);
                fechaDesdeFacturacion = UtilsEnum.instance.limpiarFecha(gc.getTime());

                gc.setTime(periodo.getFecHastaMovil());
                gc.add(GregorianCalendar.DAY_OF_YEAR, 1);
                fechaDesdeMovil = UtilsEnum.instance.limpiarFecha(gc.getTime());

                gc.setTime(periodo.getFecHastaTrafico());
                gc.add(GregorianCalendar.DAY_OF_YEAR, 1);
                fechaDesdeTrafico = UtilsEnum.instance.limpiarFecha(gc.getTime());
            }
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public PeriodosBIDTO obtenerPeriodoAlarma(PeriodosBIDTO dto) throws BusinessException {
        if (dto == null || dto.getCodCliente() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan Parámetros");
        }
        try {
            return getDao().obtenerPeriodoAlarma(dto);
        } catch (Exception ex) {
            throw new BusinessException(ex.getMessage(), ex);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public List<PeriodosBIDTO> obtenerPeriodosEnRAPorClientes(PeriodosBIDTO dto) throws BusinessException {
        if (dto == null || dto.getCodCliente() == null || dto.getCodAbonado() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan Parámetros");
        }
        try {
            return getDao().obtenerPeriodosEnRAPorClientes(dto);
        } catch (Exception ex) {
            throw new BusinessException(ex.getMessage(), ex);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public List<PeriodosBIDTO> obtenerPeriodosPendienteCliente(PeriodosBIDTO dto) throws BusinessException {
        if (dto == null || dto.getCodCliente() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan Parámetros");
        }
        try {
            return getDao().obtenerPeriodosPendienteCliente(dto);
        } catch (Exception ex) {
            throw new BusinessException(ex.getMessage(), ex);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public PeriodosBIDTO obtenerSiguientePeriodoCliente(PeriodosBIDTO dto) throws BusinessException {
        if (dto == null || dto.getCodCliente() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan Parámetros");
        }
        try {
            return getDao().obtenerSiguientePeriodoCliente(dto);
        } catch (Exception ex) {
            throw new BusinessException(ex.getMessage(), ex);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public PeriodosBIDTO obtenerSiguientePeriodoAFacturarCliente(PeriodosBIDTO dto) throws BusinessException {
        if (dto == null || dto.getCodCliente() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan Parámetros");
        }
        try {
            return getDao().obtenerSiguientePeriodoAFacturarCliente(dto);
        } catch (Exception ex) {
            throw new BusinessException(ex.getMessage(), ex);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public List<PeriodosBIDTO> obtenerPeriodosClienteFecDesde(PeriodosBIDTO dto) throws BusinessException {
        if (dto == null || dto.getCodCiclo() == null || dto.getCodCliente() == null || dto.getFecDesde() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parmetros: cliente, ciclo, fecdesde");
        }
        try {
            return getDao().obtenerPeriodosClienteFecDesde(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public List<PeriodosBIDTO> obtenerPeriodoActualCiclo(PeriodosBIDTO dto) throws BusinessException {
        if (dto == null || dto.getCodCiclo() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parmetros: ciclo");
        }
        try {
            return getDao().obtenerPeriodoActualCiclo(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public List<PeriodosBIDTO> obtenerPeriodoActual(PeriodosBIDTO dto) throws BusinessException {
        try {
            return getDao().obtenerPeriodoActual(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public List<PeriodosBIDTO> obtenerPeriodoFechaCliente(PeriodosBIDTO dto) throws BusinessException {
        if (dto == null || dto.getFecDesde() == null || dto.getCodCliente() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parmetros: ciclo");
        }
        try {
            return getDao().obtenerPeriodoFechaCliente(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public List<PeriodosBIDTO> obtenerPeriodoMes(PeriodosBIDTO dto) throws BusinessException {
        if (dto == null || dto.getFecDesde() == null || dto.getCodCiclo() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parmetros: ciclo");
        }
        try {
            return getDao().obtenerPeriodoMes(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public List<Long> obtenerPeriodosFecha(PeriodosBIDTO dto) throws BusinessException {
        if (dto != null && dto.getFecDesde() != null) {
            try {
                return getDao().obtenerPeriodosFecha(dto);
            } catch (Exception ex) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
            }
        }
        return null;
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public List<Long> obtenerPeriodosRangoFechas(PeriodosBIDTO dto) throws BusinessException {
        if (dto != null && dto.getFecDesde() != null && dto.getFecHasta() != null) {
            try {
                return getDao().obtenerPeriodosRangoFechas(dto);
            } catch (Exception ex) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
            }
        }
        return null;
    }

}