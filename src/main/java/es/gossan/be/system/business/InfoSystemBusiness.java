package es.gossan.be.system.business;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import javax.sql.DataSource;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.bi.facturacion.business.IPeriodosBIBusiness;
import es.gossan.be.app.ge.query.business.IQueryGEBusiness;
import es.gossan.be.app.ge.query.business.QueryExecute;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.be.system.ssh.ISSHBusiness;
import es.gossan.common.dto.app.bi.facturacion.PeriodosBIDTO;
import es.gossan.common.dto.app.ge.query.QueryGEDTO;
import es.gossan.common.dto.app.ge.query.QueryInfoDTO;
import es.gossan.common.dto.app.ge.query.ResultadosQuery;
import es.gossan.common.dto.system.ColumnModel;
import es.gossan.common.dto.system.DiskDTO;
import es.gossan.common.dto.system.DiskStatusEnum;
import es.gossan.common.dto.system.SystemInfoDTO;
import es.gossan.common.utils.IUtilsMessages;
import es.gossan.common.utils.formatters.GosFormatter;
import es.gossan.common.utils.formatters.PeriodosFormatter;

@Component("infoSystemBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class InfoSystemBusiness implements IInfoSystemBusiness {

    private static final String VIEW_TABLESPACES = "SELECT Total.name \"Tablespace_Name\", nvl(Free_space, 0) Free_space, nvl(total_space-Free_space, 0) Used_space,  total_space FROM (select tablespace_name, sum(bytes/1024/1024) Free_Space from sys.dba_free_space group by tablespace_name ) Free, (select b.name, sum(bytes/1024/1024) TOTAL_SPACE from sys.v_$datafile a, sys.v_$tablespace B where a.ts# = b.ts# group by b.name ) Total WHERE Free.Tablespace_name(+) = Total.name ORDER BY Total.name";

    private static final Logger logger = Logger.getLogger(InfoSystemBusiness.class);

    @Autowired
    private ISSHBusiness sshBusiness;
    @Autowired
    private IQueryGEBusiness queryGEBusiness;
    @Autowired
    private IPeriodosBIBusiness periodosBIBusiness;
    @Autowired
    private ISystemConnectionBusiness systemConnectionBusiness;
    @Autowired
    private IUtilsMessages utilsMessages;
    @Autowired
    private DataSource dataSource;

    @Override
    public SystemInfoDTO obtenerInformacionSistema() {
        SystemInfoDTO dto = new SystemInfoDTO();
        dto.setDiscos(new ArrayList<>());
        dto.setTablespaces(new ArrayList<>());
        dto.setDatosLlamadas(new ArrayList<>());

        loadDiskData(dto.getDiscos());
        loadTableSpaceData(systemConnectionBusiness, dto.getTablespaces());
        llamadas(dto.getDatosLlamadas());
        return dto;
    }

    private void loadDiskData(List<DiskDTO> discos) {
        ByteArrayOutputStream baos = null;
        BufferedReader breader = null;
        try {
            baos = new ByteArrayOutputStream();
            sshBusiness.createConexionSSH("df -Ph", baos);
            breader = new BufferedReader(new InputStreamReader(new ByteArrayInputStream(baos.toByteArray())));

            String salida = "";
            boolean lineaUno = false;
            String[] contenido = null;
            DiskDTO item = null;
            Double porcentaje = null;
            DecimalFormat dfmt = new DecimalFormat(GosFormatter.Numerics.DEF_DECIMAL_FORMATO);

            while ((salida = breader.readLine()) != null) {

                logger.info(salida);
                if (lineaUno) {
                    // 0 1 2 3 4 5
                    // /dev/xvde1 20G 8.4G 11G 45% /
                    contenido = StringUtils.split(salida, " ");
                    if (contenido != null && contenido.length > 5) {
                        item = new DiskDTO(contenido[5], contenido[1], contenido[2], contenido[3]);
                        try {
                            porcentaje = Double.parseDouble(contenido[4].substring(0, contenido[4].length() - 1));
                            setEstatus(item, porcentaje);
                            item.setPorcentaje(dfmt.format(porcentaje));
                        } catch (Exception e) {
                            logger.error(e.getMessage(), e);
                            item.setSatus(DiskStatusEnum.RIESGO_EXTREMO.valor());
                        }
                        discos.add(item);
                    }

                } else {
                    lineaUno = true;
                }
            }
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        } finally {
            try {
                breader.close();
            } catch (IOException e) {
                logger.error(e.getMessage(), e);
            }
            try {
                baos.close();
            } catch (IOException e) {
                logger.error(e.getMessage(), e);
            }
        }
    }

    private static void setEstatus(DiskDTO item, Double porcentaje) {
        if (porcentaje < 70) {
            item.setSatus(DiskStatusEnum.SIN_RIESGO.valor());
        } else {
            if (porcentaje < 80) {
                item.setSatus(DiskStatusEnum.RIESGO.valor());
            } else {
                if (porcentaje < 90) {
                    item.setSatus(DiskStatusEnum.RIESGO_IMPORTANTE.valor());
                } else {
                    item.setSatus(DiskStatusEnum.RIESGO_EXTREMO.valor());
                }
            }
        }
    }

    private synchronized static void loadTableSpaceData(ISystemConnectionBusiness systemConnectionBusiness, List<DiskDTO> tablespaces) {
        Statement st = null;
        ResultSet rs = null;
        Connection conn = null;
        try {
            conn = systemConnectionBusiness.getAppConnectionDataSource();
            st = conn.createStatement();
            rs = st.executeQuery(VIEW_TABLESPACES);
            DiskDTO item = null;
            DecimalFormat dfmt = new DecimalFormat(GosFormatter.Numerics.DEF_DECIMAL_FORMATO);
            double total = 0d;
            double ocupado = 0d;

            double p = 0d;
            while (rs.next()) {

                total = rs.getDouble("total_space");
                ocupado = rs.getDouble("Used_space");
                item = new DiskDTO(rs.getString("Tablespace_Name"), dfmt.format(total), dfmt.format(ocupado),
                        dfmt.format(rs.getDouble("Free_space")));
                p = (double) 100 * ocupado / total;
                setEstatus(item, p);
                item.setPorcentaje(dfmt.format(p));
                tablespaces.add(item);
            }
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        } finally {

            try {
                if (rs != null)
                    rs.close();
            } catch (SQLException e) {
                logger.error(e.getMessage(), e);
            }

            try {
                if (st != null)
                    st.close();
            } catch (SQLException e) {
                logger.error(e.getMessage(), e);
            }

            try {
                if (conn != null)
                    conn.close();
            } catch (SQLException e) {
                logger.error(e.getMessage(), e);
            }
        }
    }

    public void llamadas(List<ResultadosQuery> datosLlamadas) {

        try {
            QueryGEDTO filtro = new QueryGEDTO();
            filtro.setMostrarInfoSystem(Boolean.TRUE);
            List<QueryGEDTO> list = queryGEBusiness.find(filtro);
            if (list != null && !list.isEmpty()) {

                List<PeriodosBIDTO> periodos = periodosBIBusiness.obtenerPeriodoActual(null);
                if (periodos != null && !periodos.isEmpty()) {
                    for (PeriodosBIDTO p : periodos) {
                        HashMap<String, Object> map = new HashMap<String, Object>();
                        map.put("COD_PERIODO", p.getId());
                        QueryExecute qth = new QueryExecute(dataSource, list, map, utilsMessages);
                        map = null;
                        qth.run((info, dto, estado) -> {
                            InfoSystemBusiness.this.proceso(datosLlamadas, info, dto, estado, p);
                        });

                    }
                }
            }
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        }

    }

    private void proceso(List<ResultadosQuery> datosLlamadas, QueryGEDTO info, QueryInfoDTO datos, int estado, PeriodosBIDTO p) {

        if (datos != null) {
            ResultadosQuery rsQuery = new ResultadosQuery();
            rsQuery.setTitulo(StringUtils.trim(info.getName()) + " # " + new PeriodosFormatter().asString(p));
            rsQuery.setDescription(StringUtils.trim(info.getDescription()));
            if (datos.getError() == 0) {
                if (datos.getDatos() != null) {
                    List<ColumnModel> columns = new ArrayList<ColumnModel>();

                    for (String key : info.getTxtField().split(",")) {
                        columns.add(new ColumnModel(key.trim(), key.trim()));
                    }

                    rsQuery.setValue(datos.getDatos());
                    rsQuery.setColumn(columns);
                    rsQuery.setTexto(null);
                } else {
                    rsQuery.setTexto(datos.getMsg());
                }
            } else {
                rsQuery.setTexto(datos.getMsg());
            }

            datosLlamadas.add(0, rsQuery);
        }
    }

}
