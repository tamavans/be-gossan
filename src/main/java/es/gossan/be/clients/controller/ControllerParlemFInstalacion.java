package es.gossan.be.clients.controller;

import org.slf4j.Logger; import org.slf4j.LoggerFactory;

@Deprecated
// @RestController
// @Scope("prototype")
// @RequestMapping("/app/clients/parlem/fec-init")
public class ControllerParlemFInstalacion {

    private static Logger logger = LoggerFactory.getLogger(ControllerParlemFInstalacion.class);

    private static final String SQL_BAJAS_NO_FUNCIONARON = "SELECT " + "   ID_SUBSCRIPCION,  " + "   MSISDN,  INSTALL_DATE, INIT_DATE, "
            + "   END_DATE, to_Date(INIT_DATE,'DD-MM-YYYY HH24:MI:SS') as fiabonado" + " FROM DWH_SUBSCRIPTION " + " Where "
            + " INIT_DATE IS not NULL  " +

            " and to_date(init_date,'DD/MM/YYYY HH24:MI:SS') > to_date('20180501','YYYYMMDD')";
    private static final String SQL_INSERT_PERSISTENCIA = "INSERT INTO DWH_SUBSCRIPTION_PERSISTENCIA ( "

            + " ID_SUBSCRIPCION, MSISDN, INSTALL_DATE, INIT_DATE, END_DATE) "
            + " VALUES ( ?, ?, to_date(?,'DD/MM/YYYY HH24:MI:SS'), to_date(?,'DD/MM/YYYY HH24:MI:SS'), to_date(?,'DD/MM/YYYY HH24:MI:SS') )";

    // @Autowired
    // private IAbonadosCCBusiness abonadosCCBusiness;
    //
    // // DATAsources.
    // @Autowired
    // private DataSource dataSource;
    //
    // @RequestMapping(path = "/", method = RequestMethod.POST)
    // public void procesoParlem() {
    // try {
    //
    // JdbcTemplate conn = new JdbcTemplate(dataSource);
    //
    // List<DWHDTO> listBajas = conn.query(SQL_BAJAS_NO_FUNCIONARON, (ResultSet rs, int rowNum) -> {
    // // ID_SUBSCRIPCION, " + " MSISDN, INSTALL_DATE, INIT_DATE, "+ " END_DATE, to_Date(INIT_DATE,'DD-MM-YYYY HH24:MI:SS')"
    // return DWHDTO.builder().idSucripcion(rs.getString("ID_SUBSCRIPCION")).msisdn(rs.getString("MSISDN"))
    // .dateInstall(rs.getString("INSTALL_DATE")).endDate(rs.getString("END_DATE")).fecIntstallAbonado(rs.getDate("fiabonado"))
    // .build();
    // });
    //
    // if (listBajas != null && !listBajas.isEmpty()) {
    // for (DWHDTO item : listBajas) {
    // AbonadosCCDTO oAbo = new AbonadosCCDTO();
    // oAbo.setTxtTerminal(item.getMsisdn());
    // oAbo.setFiltroFechaInstall(1);
    //
    // List<AbonadosCCDTO> lAbo = abonadosCCBusiness.find(oAbo);
    // // System.out.println(rs.getString(2)+" 1 "+rs.getString(4));
    // for (AbonadosCCDTO ab1 : lAbo) {
    // // System.out.println(rs.getString(2)+" 2 "+rs.getString(4));
    // if (ab1.getId() != null) {
    // // System.out.println(rs.getString(2)+" 3 "+rs.getString(4));
    // if (ab1.getFecInstalacion() == null) {
    //
    // conn.update(SQL_INSERT_PERSISTENCIA, new Object[] { item.getIdSucripcion(), item.getMsisdn(), item.getDateInstall(),
    // item.getInitDate(), item.getEndDate() });
    //
    // ab1.setFecInstalacion(item.getFecIntstallAbonado());
    // abonadosCCBusiness.modify(ab1);
    // logger.info(ab1.getTxtTerminal() + " " + ab1.getFecInstalacion().toString());
    //
    // }
    // }
    // }
    // }
    // }
    //
    // } catch (Exception ex) {
    // logger.error(ex.getMessage(), ex);
    // }
    //
    // }

}
