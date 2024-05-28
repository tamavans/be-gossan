package es.gossan.be.app.ra.tarificacion.business;

import java.io.ByteArrayOutputStream;
import java.io.PrintWriter;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.ra.llamadas.business.ICarrierRABusiness;
import es.gossan.be.app.ra.tarificacion.mapper.PlanTarifRAMapper;
import es.gossan.be.core.AdapterBasicBusiness;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessErrorCode;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.BusinessInternalException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.common.dto.app.ra.llamadas.CarrierRADTO;
import es.gossan.common.dto.app.ra.tarificacion.AsigImportesRADTO;
import es.gossan.common.dto.app.ra.tarificacion.PlanTarifRADTO;
import es.gossan.common.dto.app.ra.tarificacion.VigenciaImportesRADTO;
import es.gossan.common.dto.app.re.informes.PlanTarifExportDTO;
import es.gossan.common.dto.app.re.informes.TipoReportingEnum;
import es.gossan.common.dto.core.StreamDTO;
import es.gossan.common.lang.FinalKeyPropertiesEnum;
import es.gossan.common.utils.Constantes;

@Component("planTarifRABusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class PlanTarifRABusiness extends AdapterBasicBusiness<PlanTarifRADTO, PlanTarifRAMapper> implements IPlanTarifRABusiness {
    /**
     * serial uid
     */
    private static final long serialVersionUID = -4651888488893899951L;

    @Autowired
    private ICarrierRABusiness carrierRABusiness;
    @Autowired
    private IAsigImportesRABusiness asigImportesRABusiness;
    @Autowired
    private IVigenciaImportesRABusiness vigenciaImportesRABusiness;

    @Override
    @Autowired(required = true)
    public void setDao(PlanTarifRAMapper planTarifRADAO) {
        super.setDao(planTarifRADAO);
    }

    @Override
    public void init() {
    }

    @Override
    protected void beforeFindById(PlanTarifRADTO dto) throws RuleException, BusinessException {
        if (dto.getCodPlantarif() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                    "No se informado el id en la consulta al dao: " + getDao().getClass().getName());
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public StreamDTO exportarPlanTarifarioCSV(PlanTarifRADTO dto) throws BusinessException, ApiException {
        String[] listCodigos = null;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintWriter pwriter = new PrintWriter(baos);
        StreamDTO stdto = null;
        SimpleDateFormat sdf = new SimpleDateFormat(Constantes.DateFormat.SHORT);
        DecimalFormat df = new DecimalFormat("#,###,##0.0000");
        // TODO: Pendiente verificar si sCodTipTarifa realmente es indTarificacion???

        if (dto == null || StringUtils.isBlank(dto.getCodPlantarif())) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), new Exception("Faltan parámetros"));
        }
        Long tipo = null;
        if (dto.getIndTarificacion() != null) {
            tipo = dto.getIndTarificacion().longValue();
        }

        if (tipo == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), new Exception("Faltan parámetros"));
        }

        if (dto.getIndTarificacion() == null) {
            try {
                dto = getDao().getById(dto);
            } catch (Exception e) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
            }
        }

        if (dto.getIndTarificacion() != null && dto.getIndTarificacion().intValue() == 3 && tipo.intValue() != 0) {
            // Venta sobre carrier
            List<CarrierRADTO> list;
            try {
                list = carrierRABusiness.findAll(null);
            } catch (RuleException e) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
            }
            if (list != null && !list.isEmpty()) {
                listCodigos = new String[list.size()];
                for (int x = 0, max = listCodigos.length; x < max; x++) {
                    listCodigos[x] = String.valueOf(list.get(x).getId());
                }
            }
        } else {
            listCodigos = new String[] { dto.getCodPlantarif() };
        }

        if (listCodigos != null) {
            AsigImportesRADTO asignacion = new AsigImportesRADTO();
            try {
                asignacion.setCodTipImporte(tipo);
            } catch (Exception ex) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
            }
            VigenciaImportesRADTO vigencia = new VigenciaImportesRADTO();

            for (String codigo : listCodigos) {
                List<AsigImportesRADTO> list = null;
                Date fecha = null;

                asignacion.setPlantarif(new PlanTarifRADTO(codigo));
                asignacion.setFiltrarTipoLlamada(false);
                list = asigImportesRABusiness.findExportar(asignacion);
                if (list != null && !list.isEmpty()) {
                    for (AsigImportesRADTO item : list) {
                        vigencia.setCodPlanTarif(item.getPlantarif().getCodPlantarif());
                        vigencia.setCodTipLlamada(item.getTipollamada().getId());
                        vigencia.setCodVigencia(item.getCodVigencia());
                        fecha = vigenciaImportesRABusiness.findExportar(vigencia);
                        volcarDatos(pwriter, codigo, item, fecha, sdf, df);
                    }
                }

                asignacion.setFiltrarTipoLlamada(true);
                list = asigImportesRABusiness.findExportar(asignacion);
                if (list != null && !list.isEmpty()) {
                    for (AsigImportesRADTO item : list) {
                        vigencia.setCodPlanTarif(item.getPlantarif().getCodPlantarif());
                        vigencia.setCodTipLlamada(item.getTipollamada().getId());
                        vigencia.setCodVigencia(item.getCodVigencia());
                        fecha = vigenciaImportesRABusiness.findExportar(vigencia);
                        volcarDatos(pwriter, codigo, item, fecha, sdf, df);
                    }
                }
            }

            // transformamos en inputstream, todo lo escrito con pwriter
            if (baos != null) {
                stdto = new StreamDTO(baos.toByteArray(), TipoReportingEnum.CSV.getContentType(),
                        utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_PLAN_TARIFARIO_NAME));
            }
        }

        return stdto;
    }

    private void volcarDatos(PrintWriter pwriter, String codigo, AsigImportesRADTO importe, Date vigencia, SimpleDateFormat sdf, DecimalFormat df) {
        // salida.println(sCodigos[i]+";"+rs.getString("COD_TIPLLAMADA")+";"+rs.getString("COD_TARIFA")+";"+sTXTDesc[i]+"
        // "+rs.getString("DES_TARIFA")+";"+rs.getString("COD_FRANHORASOC")+";"+rs.getString("DES_FRANHORASOC")+";"+sFecha+";"+cDec.format(rs.getDouble("IMP_FRACCION"))+";"+cDec.format(rs.getDouble("NUM_PORCENT_VENTA"))+";"+";"+";"+";"+rs.getInt("COD_VIGENCIA")+";"+
        // rs.getInt("COD_TIP_IMPORTE")+";");
        pwriter.println(codigo + ";" + String.valueOf(importe.getTipollamada().getId()) + ";" + importe.getPlantarif().getCodPlantarif() + "; ;"
                + String.valueOf(importe.getFranHorariaAsociada().getId()) + ";" + importe.getFranHorariaAsociada().getName() + ";"
                + (vigencia != null ? sdf.format(vigencia) : "") + ";" + (importe.getImpFraccion() != null ? df.format(importe.getImpFraccion()) : "")
                + ";" + (importe.getNumPorcentVenta() != null ? df.format(importe.getNumPorcentVenta()) : "") + ";" + ";" + ";" + ";"
                + String.valueOf(importe.getCodVigencia()) + ";" + String.valueOf(importe.getCodTipImporte()) + ";");
    }

    // @Transactional(rollbackFor = BusinessInternalException.class)
    // public StreamDTO exportarPlanTarifarioEXCEL(PlanTarifRADTO dto) throws BusinessException {
    // String[] listCodigos = null;
    // RequestPlanTarifario request = new RequestPlanTarifario();
    // request.setList(new ArrayList<RequestPlanTarifario.PlanTarifExcel>());
    //
    // if (dto == null || StringUtils.isBlank(dto.getCodPlantarif())) {
    // throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), new Exception("Faltan parámetros"));
    // }
    // Long tipo = null;
    // if (dto.getIndTarificacion() != null) {
    // tipo = dto.getIndTarificacion().longValue();
    // }
    //
    // if (tipo == null) {
    // throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), new Exception("Faltan parámetros"));
    // }
    //
    // if (dto.getIndTarificacion() == null) {
    // try {
    // dto = getDao().getById(dto);
    // } catch (Exception e) {
    // throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
    // }
    // }
    //
    // if (dto.getIndTarificacion() != null && dto.getIndTarificacion().intValue() == 3 && tipo.intValue() != 0) {
    // // Venta sobre carrier
    // List<CarrierRADTO> list;
    // try {
    // list = carrierRABusiness.findAll(null);
    // } catch (RuleException e) {
    // throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
    // }
    // if (list != null && !list.isEmpty()) {
    // listCodigos = new String[list.size()];
    // for (int x = 0, max = listCodigos.length; x < max; x++) {
    // listCodigos[x] = String.valueOf(list.get(x).getId());
    // }
    // }
    // } else {
    // listCodigos = new String[] { dto.getCodPlantarif() };
    // }
    //
    // if (listCodigos != null) {
    // AsigImportesRADTO asignacion = new AsigImportesRADTO();
    // try {
    // asignacion.setCodTipImporte(tipo);
    // } catch (Exception ex) {
    // throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
    // }
    // VigenciaImportesRADTO vigencia = new VigenciaImportesRADTO();
    //
    // for (String codigo : listCodigos) {
    // List<AsigImportesRADTO> list = null;
    // Date fecha = null;
    //
    // asignacion.setPlantarif(new PlanTarifRADTO(codigo));
    // asignacion.setFiltrarTipoLlamada(false);
    // list = asigImportesRABusiness.findExportar(asignacion);
    // if (list != null && !list.isEmpty()) {
    // for (AsigImportesRADTO item : list) {
    // vigencia.setCodPlanTarif(item.getPlantarif().getCodPlantarif());
    // vigencia.setCodTipLlamada(item.getTipollamada().getId());
    // vigencia.setCodVigencia(item.getCodVigencia());
    // fecha = vigenciaImportesRABusiness.findExportar(vigencia);
    // request.getList().add(request.crearItem(codigo, item, fecha));
    // }
    // }
    //
    // asignacion.setFiltrarTipoLlamada(true);
    // list = asigImportesRABusiness.findExportar(asignacion);
    // if (list != null && !list.isEmpty()) {
    // for (AsigImportesRADTO item : list) {
    // vigencia.setCodPlanTarif(item.getPlantarif().getCodPlantarif());
    // vigencia.setCodTipLlamada(item.getTipollamada().getId());
    // vigencia.setCodVigencia(item.getCodVigencia());
    // fecha = vigenciaImportesRABusiness.findExportar(vigencia);
    // request.getList().add(request.crearItem(codigo, item, fecha));
    // }
    // }
    // }
    //
    // }
    //
    // // pasar a excel...
    // try {
    // request.setTipo(TipoParser.EXPORTAR_PLAN_TARIFARIO);
    // return excelFacade.exportarExcel(request);
    // } catch (ExcelException e) {
    // throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
    // }
    // }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public List<PlanTarifExportDTO> exportarPlanTarifario(PlanTarifRADTO dto) throws BusinessException, ApiException {
        String[] listCodigos = null;
        List<PlanTarifExportDTO> response = new ArrayList<>();

        if (dto == null || StringUtils.isBlank(dto.getCodPlantarif())) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), new Exception("Faltan parámetros"));
        }
        Long tipo = null;
        if (dto.getIndTarificacion() != null) {
            tipo = dto.getIndTarificacion().longValue();
        }

        if (tipo == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), new Exception("Faltan parámetros"));
        }

        if (dto.getIndTarificacion() == null) {
            try {
                dto = getDao().getById(dto);
            } catch (Exception e) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
            }
        }

        if (dto.getIndTarificacion() != null && dto.getIndTarificacion().intValue() == 3 && tipo.intValue() != 0) {
            // Venta sobre carrier
            List<CarrierRADTO> list;
            try {
                list = carrierRABusiness.findAll(null);
            } catch (RuleException e) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
            }
            if (list != null && !list.isEmpty()) {
                listCodigos = new String[list.size()];
                for (int x = 0, max = listCodigos.length; x < max; x++) {
                    listCodigos[x] = String.valueOf(list.get(x).getId());
                }
            }
        } else {
            listCodigos = new String[] { dto.getCodPlantarif() };
        }

        if (listCodigos != null) {
            AsigImportesRADTO asignacion = new AsigImportesRADTO();
            try {
                asignacion.setCodTipImporte(tipo);
            } catch (Exception ex) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
            }
            VigenciaImportesRADTO vigencia = new VigenciaImportesRADTO();

            for (String codigo : listCodigos) {
                List<AsigImportesRADTO> list = null;
                Date fecha = null;

                asignacion.setPlantarif(new PlanTarifRADTO(codigo));
                asignacion.setFiltrarTipoLlamada(false);
                list = asigImportesRABusiness.findExportar(asignacion);
                if (list != null && !list.isEmpty()) {

                    for (AsigImportesRADTO item : list) {
                        vigencia.setCodPlanTarif(item.getPlantarif().getCodPlantarif());
                        vigencia.setCodTipLlamada(item.getTipollamada().getId());
                        vigencia.setCodVigencia(item.getCodVigencia());
                        fecha = vigenciaImportesRABusiness.findExportar(vigencia);
                        response.add(PlanTarifExportDTO.crearItem(codigo, item, fecha));
                    }
                }

                asignacion.setFiltrarTipoLlamada(true);
                list = asigImportesRABusiness.findExportar(asignacion);
                if (list != null && !list.isEmpty()) {
                    for (AsigImportesRADTO item : list) {
                        vigencia.setCodPlanTarif(item.getPlantarif().getCodPlantarif());
                        vigencia.setCodTipLlamada(item.getTipollamada().getId());
                        vigencia.setCodVigencia(item.getCodVigencia());
                        fecha = vigenciaImportesRABusiness.findExportar(vigencia);
                        response.add(PlanTarifExportDTO.crearItem(codigo, item, fecha));
                    }
                }
            }

        }

        return response;
    }

}