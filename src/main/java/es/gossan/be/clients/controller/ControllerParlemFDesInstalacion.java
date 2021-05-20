package es.gossan.be.clients.controller;

import org.apache.log4j.Logger;

@Deprecated
// @RestController
// @Scope("prototype")
// @RequestMapping("/app/clients/parlem/fec-end")
public class ControllerParlemFDesInstalacion {

    private static Logger logger = Logger.getLogger(ControllerParlemFDesInstalacion.class);
    // @Autowired
    // private IAbonadosCCBusiness abonadosCCBusiness;
    //
    // // DATAsources.
    // @Autowired
    // private DataSource dataSource;
    //
    // @RequestMapping(path = "/", method = RequestMethod.POST)
    // public void procesoParlem() {
    // Connection conn = null;
    // try {
    // conn = dataSource.getConnection();
    //
    // // Primero bajas que nunca funcionaron
    // PreparedStatement pstmt = conn.prepareStatement("SELECT " + " ID_SUBSCRIPCION, " + " MSISDN, INSTALL_DATE, INIT_DATE, "
    // + " END_DATE" + " FROM DWH_SUBSCRIPTION " + " Where " + " INIT_DATE IS NULL " + " AND END_DATE IS NOT NULL "
    // + " and to_date(end_date,'DD/MM/YYYY HH24:MI:SS') > to_date('20180401','YYYYMMDD')");
    // PreparedStatement pstmt2 = conn
    // .prepareStatement("SELECT " + " count(*) " + " FROM DWH_SUBSCRIPTION " + " Where " + " END_DATE IS NULL " + " AND MSISDN = ?");
    //
    // PreparedStatement pstmtIns = conn.prepareStatement("INSERT INTO DWH_SUBSCRIPTION_PERSISTENCIA ( "
    // + " ID_SUBSCRIPCION, MSISDN, INSTALL_DATE, " + " INIT_DATE, END_DATE) "
    // + " VALUES ( ?, ?, to_date(?,'DD/MM/YYYY HH24:MI:SS'), to_date(?,'DD/MM/YYYY HH24:MI:SS'), to_date(?,'DD/MM/YYYY HH24:MI:SS') )");
    //
    // ResultSet rs = pstmt.executeQuery();
    // while (rs.next()) {
    // try {
    // pstmt2.setString(1, rs.getString(2));
    //
    // ResultSet rs2 = pstmt2.executeQuery();
    // int iNumReg = 0;
    // if (rs2.next())
    // iNumReg = rs2.getInt(1);
    // rs2.close();
    // System.out.println(rs.getString(2) + " " + iNumReg);
    // if (iNumReg == 0) // Hay mas registros pendientes de instalar o ya instalados
    // {
    //
    // // Si no falla esta sin tratar
    //
    // // Recuperar codigo de abonado
    // // Anular la fecha de instalacion
    // AbonadosCCDTO oAbo = new AbonadosCCDTO();
    // oAbo.setTxtTerminal(rs.getString(2));
    // oAbo.setFiltroFechaInstall(1);
    //
    // List<AbonadosCCDTO> lAbo = abonadosCCBusiness.find(oAbo);
    // for (AbonadosCCDTO ab1 : lAbo) {
    // if (ab1.getId() != null) {
    // pstmtIns.setString(1, rs.getString(1));
    // pstmtIns.setString(2, rs.getString(2));
    // pstmtIns.setString(3, rs.getString(3));
    // pstmtIns.setString(4, rs.getString(4));
    // pstmtIns.setString(5, rs.getString(5));
    //
    // pstmtIns.executeUpdate();
    //
    // abonadosCCBusiness.desinstalar(ab1);
    // }
    // }
    // }
    // } catch (SQLException o) {
    // // System.out.println(o.getErrorCode());
    // // o.printStackTrace();
    // } catch (RuleException o) {
    // o.printStackTrace();
    // } catch (BusinessException ex) {
    // logger.error(ex.getMessage(), ex);
    // throw new InternalErrorException();
    // }
    //
    // }
    // rs.close();
    //
    // // aañde aquí lo que tu veas
    // // query se recorre DWN subscriptores donde los subscriptores fecha ultimos 30 dias
    // // query se vuelve a recorrer subscriptores donde fecha alta null y fecha end ultimos 30 dias
    // // si se da, comunicar con API... y persistencia DWHpersis
    //
    // } catch (Exception ex) {
    // logger.error(ex.getMessage(), ex);
    // } finally {
    // try {
    // conn.close();
    // } catch (Exception ex) {
    // logger.error(ex.getMessage(), ex);
    // }
    // }
    //
    // }

}
