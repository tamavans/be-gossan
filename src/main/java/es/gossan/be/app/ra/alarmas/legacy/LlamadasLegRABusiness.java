package es.gossan.be.app.ra.alarmas.legacy;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.zip.GZIPInputStream;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.ra.llamadas.business.IAcumuladoRABusiness;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.system.param.business.IParamGSBusiness;
import es.gossan.common.dto.app.cc.abonados.AbonadosCCDTO;
import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.app.gs.param.ParamGSDTO;
import es.gossan.common.dto.app.ra.llamadas.AcumuladoRADTO;
import es.gossan.common.dto.app.ra.llamadas.DesFranHorAsocRADTO;
import es.gossan.common.dto.app.ra.llamadas.LlamadaRADTO;
import es.gossan.common.dto.app.ra.llamadas.TipLlamadaRADTO;

@Component("llamadasLegRABusiness")
@RequestScope
public class LlamadasLegRABusiness {

    private static Logger logger = Logger.getLogger(LlamadasLegRABusiness.class);

    private static String SQL_CONSULTA_LLAMADAS = " SELECT             l.NUM_LLAMANTE,             l.NUM_LLAMADO,\r\n"
            + "                        l.FEC_INILLAMADA,             l.TIE_INILLAMADA,             l.DUR_LLAMADA,\r\n"
            + "                        l.DUR_LLAMADA2,             l.COD_PERIODO,             l.COD_PROVINCIAORI,\r\n"
            + "                        l.COD_DISTRITORI,             l.FEC_HASTALLAM,             l.COD_ABONADO,\r\n"
            + "                        l.COD_CLIENTE,             l.COD_TARIFA,             l.COD_PROVINCIADES,\r\n"
            + "                        l.COD_DISTRITODES,             l.DES_DESTINO,             l.IMP_VENTA,\r\n"
            + "                        l.IMP_COSTE,             l.IMP_NETO,             l.COD_CARRIER,             l.FEC_TASACION,\r\n"
            + "                        l.COD_TIPLLAMADA,             l.NUM_BLOQUE,             l.COD_FRANJAHORARIA,\r\n"
            + "                        l.IMP_TARIFA,             l.COD_NRN\r\n" + "                        FROM RA_LLAMADA l "
            + "        WHERE   l.COD_CLIENTE = ?  AND  l.COD_PERIODO = ? \r\n";

    private static final String SQL_FILTRO_ABONADO = " AND l.COD_ABONADO = ? ";
    private static final String SQL_ORDER_BY = " ORDER BY l.FEC_INILLAMADA ";

    @Autowired
    private IAcumuladoRABusiness acumuladoRABusiness;

    @Autowired
    private IParamGSBusiness paramGSBusiness;

    public LlamadasLegRABusiness() {
    }

    public synchronized List<LlamadaRADTO> obtenerLlamadas(LlamadaRADTO dto) throws BusinessException {
        List<LlamadaRADTO> list = null;

        try {
            list = obtenerLlamadasDisco(dto);

            if (list == null || list.isEmpty())
                list = obtenerLlamadasBD(dto);
        } catch (RuleException e) {
            logger.error(e.getMessage(), e);
        }

        return list;
    }

    private List<LlamadaRADTO> obtenerLlamadasDisco(LlamadaRADTO dto) throws BusinessException, RuleException {
        List<LlamadaRADTO> list = null;

        if (dto != null && dto.getCodCliente() != null && dto.getCodPeriodo() != null) {

            if (dto.getCodAbonado() == null) {

                AcumuladoRADTO acumulado = new AcumuladoRADTO();
                acumulado.setCodPeriodo(dto.getCodPeriodo());
                acumulado.setCodCliente(dto.getCodCliente());

                List<AcumuladoRADTO> listAcumulado = acumuladoRABusiness.find(acumulado);

                for (AcumuladoRADTO iAcumulado : listAcumulado) {
                    List<LlamadaRADTO> listAbonado = this.obtenerLlamadasDiscoAbonado(new AbonadosCCDTO(iAcumulado.getCodAbonado()),
                            dto.getCodPeriodo());

                    if (listAbonado != null && !listAbonado.isEmpty()) {
                        if (list == null)
                            list = new ArrayList<>();

                        list.addAll(listAbonado);
                    }
                }
            } else {
                list = this.obtenerLlamadasDiscoAbonado(new AbonadosCCDTO(dto.getCodAbonado()), dto.getCodPeriodo());
            }
        }

        if (list != null && !list.isEmpty())
            Collections.sort(list, new Comparator<LlamadaRADTO>() {
                @Override
                public int compare(LlamadaRADTO llamada1, LlamadaRADTO llamada2) {
                    return llamada1.getFecInillamada().compareTo(llamada2.getFecInillamada());
                }
            });

        return list;
    }

    private List<LlamadaRADTO> obtenerLlamadasDiscoAbonado(AbonadosCCDTO dto, long periodo) throws BusinessException {
        List<LlamadaRADTO> list = null;

        ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.LEGACY_LLAMADAS_DISCO);

        if (param != null && !StringUtils.isBlank(param.getValor())) {
            try {
                File cdrFile = getCdr(dto, periodo, param.getValor());

                list = csvToDtos(cdrFile);

                if (!cdrFile.delete()) {
                    logger.error("No se ha podido borrar el fichero " + cdrFile.getPath());
                }
            } catch (IOException | ParseException e) {
                logger.error(e.getMessage(), e);
            }
        }

        return list;
    }

    private List<LlamadaRADTO> csvToDtos(File cdrFile) throws IOException, ParseException {
        List<LlamadaRADTO> list;
        String lineCdr;
        String[] splitLineCdr;
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd hh:mm:ss");

        try (BufferedReader vBrCdr = new BufferedReader(new InputStreamReader(new FileInputStream(cdrFile), "UTF-8"))) {

            list = new ArrayList<>();

            while ((lineCdr = vBrCdr.readLine()) != null) {
                splitLineCdr = lineCdr.split(";");

                LlamadaRADTO llamada = new LlamadaRADTO();

                llamada.setNumLlamante(splitLineCdr[0]);
                llamada.setNumLlamado(splitLineCdr[1]);
                llamada.setFecInillamada(sdf.parse(splitLineCdr[2]));
                llamada.setTieInillamada(splitLineCdr[3]);
                llamada.setDurLlamada(splitLineCdr[4]);
                llamada.setCodPeriodo(Long.parseLong(splitLineCdr[5]));
                llamada.setCodProvinciaori(splitLineCdr[6].equalsIgnoreCase("null") ? null : splitLineCdr[6]);
                llamada.setCodDistritori(splitLineCdr[7].equalsIgnoreCase("null") ? null : splitLineCdr[7]);
                llamada.setFecHastallam(sdf.parse(splitLineCdr[8]));
                llamada.setCodAbonado(Long.parseLong(splitLineCdr[9]));
                llamada.setCodCliente(Long.parseLong(splitLineCdr[10]));
                llamada.setCodTarifa(splitLineCdr[11]);
                llamada.setCodProvinciades(splitLineCdr[12].equalsIgnoreCase("null") ? null : splitLineCdr[12]);
                llamada.setCodDistritodes(splitLineCdr[13].equalsIgnoreCase("null") ? null : splitLineCdr[13]);
                llamada.setDesDestino(splitLineCdr[14]);
                llamada.setImpVenta(Double.valueOf(splitLineCdr[15]));
                llamada.setImpCoste(Double.valueOf(splitLineCdr[16]));
                llamada.setImpNeto(Double.valueOf(splitLineCdr[17]));
                llamada.setCodCarrier(Long.parseLong(splitLineCdr[18]));
                llamada.setFecTasacion(sdf.parse(splitLineCdr[19]));
                llamada.setTipoLlamada(new TipLlamadaRADTO(Long.parseLong(splitLineCdr[20])));
                llamada.setNumBloque(Long.parseLong(splitLineCdr[21]));
                llamada.setFranjaHoraria(new DesFranHorAsocRADTO(Long.parseLong(splitLineCdr[22])));
                llamada.setImpTarifa(Double.valueOf(splitLineCdr[23]));
                llamada.setCodNrn(splitLineCdr[24].equalsIgnoreCase("null") ? null : splitLineCdr[24]);
                // Posición 25 txt_origen, no está en el DTO
                // Posición 26 cod_bolsa, no está en el DTO
                llamada.setDurLlamada2(Double.valueOf(splitLineCdr[27]));
                // Posición 28 num_origen, no está en el DTO

                list.add(llamada);
            }
        }
        return list;
    }

    private File getCdr(AbonadosCCDTO dto, long periodo, String path) throws IOException {
        File tempFile = File.createTempFile("temp", Long.toString(System.nanoTime()));

        File cdrFile = new File(path + "/" + String.valueOf(periodo) + "/" + dto.getId().toString() + ".gz");

        try (InputStream in = new FileInputStream(cdrFile)) {

            try (OutputStream out = new FileOutputStream(tempFile)) {

                try (InputStream inGz = new GZIPInputStream(in)) {
                    byte[] buffer = new byte[65536];
                    int noRead;
                    while ((noRead = inGz.read(buffer)) != -1) {
                        out.write(buffer, 0, noRead);
                    }
                }
            }
        }
        return tempFile;
    }

    private List<LlamadaRADTO> obtenerLlamadasBD(LlamadaRADTO dto) throws BusinessException {
        List<LlamadaRADTO> list = null;

        if (dto != null && dto.getCodCliente() != null && dto.getCodPeriodo() != null) {
            String urlConn = null;
            String driverConn = null;

            try {
                ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.LEGACY_DRIVE_CONN);
                if (param != null)
                    driverConn = param.getValor();
                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.LEGACY_URL_CONN);
                if (param != null)
                    urlConn = param.getValor();
            } catch (BusinessException e) {
                logger.error(e.getMessage(), e);
            }

            if (!StringUtils.isBlank(urlConn) && !StringUtils.isBlank(driverConn)) {
                Connection conn = null;
                PreparedStatement ps = null;
                ResultSet rs = null;

                try {
                    conn = getConnection(driverConn, urlConn);

                    if (conn != null) {
                        list = new ArrayList<>();
                        LlamadaRADTO item = null;
                        ps = conn.prepareStatement(
                                SQL_CONSULTA_LLAMADAS + (dto.getCodAbonado() == null ? SQL_ORDER_BY : SQL_FILTRO_ABONADO + SQL_ORDER_BY));
                        ps.setLong(1, dto.getCodCliente());
                        ps.setLong(2, dto.getCodPeriodo());
                        if (dto.getCodAbonado() != null)
                            ps.setLong(3, dto.getCodAbonado());
                        rs = ps.executeQuery();
                        while (rs.next()) {
                            item = new LlamadaRADTO();

                            item.setNumLlamante(rs.getString("NUM_LLAMANTE"));
                            item.setNumLlamado(rs.getString("NUM_LLAMADO"));

                            item.setFecInillamada(rs.getDate("FEC_INILLAMADA"));
                            item.setTieInillamada(rs.getString("TIE_INILLAMADA"));
                            item.setDurLlamada(rs.getString("DUR_LLAMADA"));
                            item.setDurLlamada2(rs.getDouble("DUR_LLAMADA2"));
                            if (rs.wasNull()) {
                                item.setDurLlamada2(null);
                            }
                            item.setCodPeriodo(rs.getLong("COD_PERIODO"));
                            if (rs.wasNull()) {
                                item.setCodPeriodo(null);
                            }
                            item.setCodProvinciaori(rs.getString("COD_PROVINCIAORI"));
                            item.setCodDistritori(rs.getString("COD_DISTRITORI"));
                            item.setFecHastallam(rs.getDate("FEC_HASTALLAM"));
                            item.setCodAbonado(rs.getLong("COD_ABONADO"));
                            if (rs.wasNull()) {
                                item.setCodAbonado(null);
                            }
                            item.setCodCliente(rs.getLong("COD_CLIENTE"));
                            if (rs.wasNull()) {
                                item.setCodCliente(null);
                            }
                            item.setCodTarifa(rs.getString("COD_TARIFA"));
                            item.setCodProvinciades(rs.getString("COD_PROVINCIADES"));
                            item.setCodDistritodes(rs.getString("COD_DISTRITODES"));
                            item.setDesDestino(rs.getString("DES_DESTINO"));
                            item.setImpVenta(rs.getDouble("IMP_VENTA"));
                            if (rs.wasNull()) {
                                item.setImpVenta(null);
                            }
                            item.setImpCoste(rs.getDouble("IMP_COSTE"));
                            if (rs.wasNull()) {
                                item.setImpCoste(null);
                            }
                            item.setImpNeto(rs.getDouble("IMP_NETO"));
                            if (rs.wasNull()) {
                                item.setImpNeto(null);
                            }
                            item.setCodCarrier(rs.getLong("COD_CARRIER"));
                            if (rs.wasNull()) {
                                item.setCodCarrier(null);
                            }
                            item.setFecTasacion(rs.getDate("FEC_TASACION"));
                            item.setTipoLlamada(new TipLlamadaRADTO(rs.getLong("COD_TIPLLAMADA")));
                            // if (rs.wasNull()) {
                            // item.setTipoLlamada(null);
                            // } else {
                            // item.getTipoLlamada().setName(rs.getString("DES_TIPLLAMADA"));
                            // }
                            item.setNumBloque(rs.getLong("NUM_BLOQUE"));
                            if (rs.wasNull()) {
                                item.setNumBloque(null);
                            }
                            item.setFranjaHoraria(new DesFranHorAsocRADTO());
                            item.getFranjaHoraria().setId(rs.getLong("COD_FRANJAHORARIA"));
                            // if (rs.wasNull()) {
                            // item.setFranjaHoraria(null);
                            // } else {
                            // item.getFranjaHoraria().setName(rs.getString("DES_FRANHORASOC"));
                            // }
                            item.setImpTarifa(rs.getDouble("IMP_TARIFA"));
                            if (rs.wasNull()) {
                                item.setImpTarifa(null);
                            }
                            item.setCodNrn(rs.getString("COD_NRN"));
                            list.add(item);
                        }
                    }
                } catch (Exception ex) {
                    logger.error(ex.getMessage(), ex);
                } finally {
                    if (rs != null) {
                        try {
                            if (rs.isClosed()) {
                                rs.close();
                            }
                        } catch (Exception ex) {
                            logger.error(ex.getMessage(), ex);
                        }
                    }

                    if (ps != null) {
                        try {
                            if (ps.isClosed()) {
                                ps.close();
                            }
                        } catch (Exception ex) {
                            logger.error(ex.getMessage(), ex);
                        }
                    }

                    if (conn != null) {
                        try {
                            if (conn.isClosed()) {
                                conn.close();
                            }
                        } catch (Exception ex) {
                            logger.error(ex.getMessage(), ex);
                        }
                    }
                }
            }
        }
        return list;
    }

    public Connection getConnection(String driverConn, String urlConn) {
        Connection conn = null;
        try {
            DriverManager.registerDriver((java.sql.Driver) Class.forName(driverConn).newInstance());
            conn = DriverManager.getConnection(urlConn);
            conn.setAutoCommit(false);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        }

        return conn;
    }
}
