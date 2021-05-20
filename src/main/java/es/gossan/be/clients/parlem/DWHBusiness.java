package es.gossan.be.clients.parlem;

import java.io.Serializable;
import java.sql.ResultSet;
import java.util.List;

import javax.sql.DataSource;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.cc.abonados.business.IAbonadoServicioCCBusiness;
import es.gossan.be.app.cc.abonados.business.IAbonadosCCBusiness;
import es.gossan.be.core.exceptions.BusinessErrorCode;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.common.dto.app.cc.abonados.AbonadoServicioCCDTO;
import es.gossan.common.dto.app.cc.abonados.AbonadosCCDTO;

@Component("dwhBusiness")
@RequestScope
public class DWHBusiness implements Serializable {

    /**
     * 
     */
    private static final long serialVersionUID = 7527636310901529651L;

    private static final Logger logger = Logger.getLogger(DWHBusiness.class);

    private static final String SQL_DWH_BAJAS_NO_FUNCIONARON = "SELECT   ID_SUBSCRIPCION,    MSISDN,  INSTALL_DATE, INIT_DATE,   END_DATE, to_Date(INIT_DATE,'DD-MM-YYYY HH24:MI:SS') as fiabonado"

            + " FROM DWH_SUBSCRIPTION " + " Where " + " INIT_DATE IS not NULL   and to_date(init_date,'DD/MM/YYYY HH24:MI:SS') > sysdate-50 ";

    private static final String SQL_DWH_DESINSTALACION = "SELECT    ID_SUBSCRIPCION,    MSISDN,  INSTALL_DATE, INIT_DATE,    END_DATE "
            + " FROM DWH_SUBSCRIPTION " + " Where  INIT_DATE IS NULL  AND END_DATE IS NOT NULL "
            + " and to_date(end_date,'DD/MM/YYYY HH24:MI:SS') > sysdate-50";

    private static final String SQL_DWH_COUNT = "SELECT  count(1)  FROM DWH_SUBSCRIPTION  Where  END_DATE IS  NULL  AND MSISDN = ?";

    private static final String SQL_DWH_INSERT_PERSISTENCIA = "INSERT INTO DWH_SUBSCRIPTION_PERSISTENCIA ( "

            + " ID_SUBSCRIPCION, MSISDN, INSTALL_DATE, INIT_DATE, END_DATE) "
            + " VALUES ( ?, ?, to_date(?,'DD/MM/YYYY HH24:MI:SS'), to_date(?,'DD/MM/YYYY HH24:MI:SS'), to_date(?,'DD/MM/YYYY HH24:MI:SS') )";

    private static final String SQL_DWH_CHECK_INSERT = "select count(1) as total from DWH_SUBSCRIPTION_PERSISTENCIA where ID_SUBSCRIPCION=? and  MSISDN =?";

    @Autowired
    private IAbonadosCCBusiness abonadosCCBusiness;
    @Autowired
    private IAbonadoServicioCCBusiness abonadoServicioCCBusiness;

    // DATAsources.
    @Autowired
    private DataSource dataSource;

    public void fechaInstalacion() throws BusinessException {
        try {

            JdbcTemplate conn = new JdbcTemplate(dataSource);

            List<DWHDTO> listBajas = conn.query(SQL_DWH_BAJAS_NO_FUNCIONARON, (ResultSet rs, int rowNum) -> {
                // ID_SUBSCRIPCION, " + " MSISDN, INSTALL_DATE, INIT_DATE, "+ " END_DATE, to_Date(INIT_DATE,'DD-MM-YYYY HH24:MI:SS')"

                DWHDTO dto = new DWHDTO();
                dto.setIdSucripcion(rs.getString("ID_SUBSCRIPCION"));
                dto.setMsisdn(rs.getString("MSISDN"));
                dto.setDateInstall(rs.getString("INSTALL_DATE"));
                dto.setEndDate(rs.getString("END_DATE"));
                dto.setFecIntstallAbonado(rs.getDate("fiabonado"));
                return dto;

                // return DWHDTO.builder().idSucripcion(rs.getString("ID_SUBSCRIPCION"))
                // .msisdn(rs.getString("MSISDN"))
                // .dateInstall(rs.getString("INSTALL_DATE"))
                // .endDate(rs.getString("END_DATE"))
                // .fecIntstallAbonado(rs.getDate("fiabonado"))
                // .build();
            });

            if (listBajas != null && !listBajas.isEmpty()) {
                for (DWHDTO item : listBajas) {
                    AbonadosCCDTO oAbo = new AbonadosCCDTO();
                    oAbo.setTxtTerminal(item.getMsisdn());
                    oAbo.setFiltroFechaInstall(1);

                    List<AbonadosCCDTO> lAbo = abonadosCCBusiness.find(oAbo);
                    logger.info(oAbo.getTxtTerminal());
                    for (AbonadosCCDTO ab1 : lAbo) {
                        try {
                            if (ab1.getId() != null) {
                                if (ab1.getFecInstalacion() == null && ab1.getFecBaja() == null) {
                                    logger.info(ab1.getTxtTerminal());

                                    Integer total = conn.queryForObject(SQL_DWH_CHECK_INSERT,
                                            new Object[] { item.getIdSucripcion(), item.getMsisdn() }, Integer.class);

                                    if (total == null || total.intValue() == 0) {
                                        ab1 = abonadosCCBusiness.findById(ab1);
                                        ab1.setFecInstalacion(item.getFecIntstallAbonado());
                                        ab1.setNoIndex(Boolean.TRUE);
                                        ab1.setServicios(abonadoServicioCCBusiness.obtenerTodosPorAbonado(new AbonadoServicioCCDTO(ab1)));
                                        abonadosCCBusiness.modify(ab1);
                                        logger.info(ab1.getTxtTerminal() + " " + ab1.getFecInstalacion().toString());

                                        conn.update(SQL_DWH_INSERT_PERSISTENCIA, new Object[] { item.getIdSucripcion(), item.getMsisdn(),
                                                item.getDateInstall(), item.getInitDate(), item.getEndDate() });
                                        logger.info("Insert DWH: IDSUSCRIPTION" + String.valueOf(item.getIdSucripcion()) + " MSISDN: "
                                                + String.valueOf(item.getMsisdn()));
                                    } else {
                                        logger.error("Ya existe pk: IDSUSCRIPTION" + String.valueOf(item.getIdSucripcion()) + " MSISDN: "
                                                + String.valueOf(item.getMsisdn()));
                                    }

                                }
                            }

                        } catch (Exception ex) { // evitamos que se lance una transacción y genere rollback
                            logger.error("ERROR ABONADO: " + String.valueOf(ab1.getTxtTerminal()));
                            logger.error(ex.getMessage(), ex);
                        }
                    }
                }
            }

        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex.getCause());
        }

    }

    /**
     * Pdte de modificar
     * 
     * @throws BusinessException
     */
    public void fechaDesintalacion() throws BusinessException {
        try {

            JdbcTemplate conn = new JdbcTemplate(dataSource);

            List<DWHDTO> list = conn.query(SQL_DWH_DESINSTALACION, (ResultSet rs, int rowNum) -> {
                // ID_SUBSCRIPCION, " + " MSISDN, INSTALL_DATE, INIT_DATE, "+ " END_DATE, to_Date(INIT_DATE,'DD-MM-YYYY HH24:MI:SS')"

                DWHDTO dto = new DWHDTO();
                dto.setIdSucripcion(rs.getString("ID_SUBSCRIPCION"));
                dto.setMsisdn(rs.getString("MSISDN"));
                dto.setDateInstall(rs.getString("INSTALL_DATE"));
                dto.setEndDate(rs.getString("END_DATE"));
                return dto;

                // return DWHDTO.builder().idSucripcion(rs.getString("ID_SUBSCRIPCION")).msisdn(rs.getString("MSISDN"))
                // .dateInstall(rs.getString("INSTALL_DATE")).endDate(rs.getString("END_DATE")).build();
            });

            // query se recorre DWN subscriptores donde los subscriptores fecha ultimos 30 dias
            // query se vuelve a recorrer subscriptores donde fecha alta null y fecha end ultimos 30 dias
            // si se da, comunicar con API... y persistencia DWHpersis

            if (list != null && !list.isEmpty()) {
                Integer iNumReg = null;
                for (DWHDTO item : list) {
                    iNumReg = conn.queryForObject(SQL_DWH_COUNT, Integer.class, item.getMsisdn());
                    if (iNumReg != null && iNumReg.intValue() == 0) { // Hay mas registros pendientes de instalar o ya instalados
                        // Si no falla esta sin tratar

                        // Recuperar codigo de abonado
                        // Anular la fecha de instalacion
                        AbonadosCCDTO oAbo = new AbonadosCCDTO();
                        oAbo.setTxtTerminal(item.getMsisdn());
                        oAbo.setFiltroFechaInstall(1);

                        List<AbonadosCCDTO> lAbo = abonadosCCBusiness.find(oAbo);
                        for (AbonadosCCDTO ab1 : lAbo) {
                            if (ab1.getId() != null) {
                                conn.update(SQL_DWH_INSERT_PERSISTENCIA, new Object[] { item.getIdSucripcion(), item.getMsisdn(),
                                        item.getDateInstall(), item.getInitDate(), item.getEndDate() });

                                abonadosCCBusiness.desinstalar(ab1);
                            }
                        }
                    }
                }
            }

        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex.getCause());
        }

    }
}
