package es.gossan.be.config;

import javax.sql.DataSource;

import org.apache.ibatis.session.SqlSessionFactory;
import org.mybatis.spring.SqlSessionTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.ImportResource;
import org.springframework.context.annotation.Scope;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.web.context.ContextLoader;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.common.utils.Constantes;
import es.gossan.common.utils.conn.ConnectionProfileEnum;
import es.gossan.kernel.app.bi.facturacion.mapper.AbonadosBIMapper;
import es.gossan.kernel.app.bi.facturacion.mapper.AbonadosServicioBIMapper;
import es.gossan.kernel.app.bi.facturacion.mapper.CargosBIMapper;
import es.gossan.kernel.app.bi.facturacion.mapper.CatImpositivaBIMapper;
import es.gossan.kernel.app.bi.facturacion.mapper.CiclosBIMapper;
import es.gossan.kernel.app.bi.facturacion.mapper.ClienteDescuentoTotalBIMapper;
import es.gossan.kernel.app.bi.facturacion.mapper.ClientesBIMapper;
import es.gossan.kernel.app.bi.facturacion.mapper.ClientesDescuentosBIMapper;
import es.gossan.kernel.app.bi.facturacion.mapper.ConceptosBIMapper;
import es.gossan.kernel.app.bi.facturacion.mapper.DatosGeneralesBIMapper;
import es.gossan.kernel.app.bi.facturacion.mapper.EmpresaBIMapper;
import es.gossan.kernel.app.bi.facturacion.mapper.FacturaAbonadoBIMapper;
import es.gossan.kernel.app.bi.facturacion.mapper.FacturaBIMapper;
import es.gossan.kernel.app.bi.facturacion.mapper.FacturaConceptoBIMapper;
import es.gossan.kernel.app.bi.facturacion.mapper.ImpuestoBIMapper;
import es.gossan.kernel.app.bi.facturacion.mapper.NumFacturaBIMapper;
import es.gossan.kernel.app.bi.facturacion.mapper.NumSerieBIMapper;
import es.gossan.kernel.app.bi.facturacion.mapper.NumSerieFormatoBIMapper;
import es.gossan.kernel.app.bi.facturacion.mapper.PeriodosBIMapper;
import es.gossan.kernel.app.bi.facturacion.mapper.ViewFacturaBIMapper;
import es.gossan.kernel.app.bi.facturacion.mapper.ZonaImpositivaBIMapper;
import es.gossan.kernel.app.bi.facturacion.mapper.ZonaImpositivaProvinciaBIMapper;
import es.gossan.kernel.app.bi.facturacion.simulacion.mapper.FacturaSimulacionAbonadoBIMapper;
import es.gossan.kernel.app.bi.facturacion.simulacion.mapper.FacturaSimulacionBIMapper;
import es.gossan.kernel.app.bi.facturacion.simulacion.mapper.FacturaSimulacionConceptoBIMapper;
import es.gossan.kernel.app.cc.abonados.mapper.AbonadoArticuloCCMapper;
import es.gossan.kernel.app.cc.abonados.mapper.AbonadoAtributoCCMapper;
import es.gossan.kernel.app.cc.abonados.mapper.AbonadoConsumoMinimoCCMapper;
import es.gossan.kernel.app.cc.abonados.mapper.AbonadoGolixCCMapper;
import es.gossan.kernel.app.cc.abonados.mapper.AbonadoGolixVoipCCMapper;
import es.gossan.kernel.app.cc.abonados.mapper.AbonadoObsCCMapper;
import es.gossan.kernel.app.cc.abonados.mapper.AbonadoServicioCCMapper;
import es.gossan.kernel.app.cc.abonados.mapper.AbonadosCCMapper;
import es.gossan.kernel.app.cc.abonados.mapper.AbonadosDescTarifCCMapper;
import es.gossan.kernel.app.cc.abonados.mapper.PenalizacionAbonadoCCMapper;
import es.gossan.kernel.app.cc.abonados.mapper.PenalizacionCCMapper;
import es.gossan.kernel.app.cc.almacen.mapper.IVAlmacenCCMapper;
import es.gossan.kernel.app.cc.almacen.mapper.IVArticulosCCMapper;
import es.gossan.kernel.app.cc.almacen.mapper.IVCATArticulosCCMapper;
import es.gossan.kernel.app.cc.almacen.mapper.IVCTOAbonadoCCMapper;
import es.gossan.kernel.app.cc.almacen.mapper.IVCTOCCMapper;
import es.gossan.kernel.app.cc.almacen.mapper.IVCTOModeloCCMapper;
import es.gossan.kernel.app.cc.almacen.mapper.IVCTOTipoInstalacionCCMapper;
import es.gossan.kernel.app.cc.almacen.mapper.IVOrdenListaCCMapper;
import es.gossan.kernel.app.cc.almacen.mapper.IVOrdenesCCMapper;
import es.gossan.kernel.app.cc.almacen.mapper.IVProveedorCCMapper;
import es.gossan.kernel.app.cc.almacen.mapper.IVStocksAtributosCCMapper;
import es.gossan.kernel.app.cc.almacen.mapper.IVStocksCCMapper;
import es.gossan.kernel.app.cc.atributos.mapper.AtributosMapper;
import es.gossan.kernel.app.cc.atributos.mapper.CATClienteMapper;
import es.gossan.kernel.app.cc.atributos.mapper.GRPImpresionMapper;
import es.gossan.kernel.app.cc.clientes.mapper.ClienteAtributoCCMapper;
import es.gossan.kernel.app.cc.clientes.mapper.ClienteBloqueoCCMapper;
import es.gossan.kernel.app.cc.clientes.mapper.ClienteCCMapper;
import es.gossan.kernel.app.cc.clientes.mapper.ClienteFacturasCCMapper;
import es.gossan.kernel.app.cc.clientes.mapper.DireccionClienteCCMapper;
import es.gossan.kernel.app.cc.clientes.mapper.GestionDocumentalCCMapper;
import es.gossan.kernel.app.cc.clientes.mapper.TipoIdentificadorCCMapper;
import es.gossan.kernel.app.cc.log.mapper.LogCCMapper;
import es.gossan.kernel.app.cc.log.mapper.LogNotificacionCCMapper;
import es.gossan.kernel.app.cl.mapper.AccionAsignacionesCLMapper;
import es.gossan.kernel.app.cl.mapper.AccionCLMapper;
import es.gossan.kernel.app.cl.mapper.AsistenteAsignacionesCLMapper;
import es.gossan.kernel.app.cl.mapper.AsistenteCLMapper;
import es.gossan.kernel.app.cl.mapper.BlackListCLMapper;
import es.gossan.kernel.app.cl.mapper.PantallaCLMapper;
import es.gossan.kernel.app.co.cajas.mapper.ArqueosCOMapper;
import es.gossan.kernel.app.co.cajas.mapper.CabecerasCajaCOMapper;
import es.gossan.kernel.app.co.cajas.mapper.CajasCOMapper;
import es.gossan.kernel.app.co.cajas.mapper.CajasUsuariosCOMapper;
import es.gossan.kernel.app.co.cajas.mapper.ConceptosCajaCOMapper;
import es.gossan.kernel.app.co.cajas.mapper.MonedasCOMapper;
import es.gossan.kernel.app.co.cajas.mapper.OperacionesCajaCOMapper;
import es.gossan.kernel.app.co.cobros.mapper.CanceladoCOMapper;
import es.gossan.kernel.app.co.cobros.mapper.CarteraCOMapper;
import es.gossan.kernel.app.co.cobros.mapper.ConceptosCOMapper;
import es.gossan.kernel.app.co.cobros.mapper.CtasPagosCOMapper;
import es.gossan.kernel.app.co.cobros.mapper.DatosGeneralesCOMapper;
import es.gossan.kernel.app.co.cobros.mapper.FormasPagoCOMapper;
import es.gossan.kernel.app.co.cobros.mapper.IntroCarteraCOMapper;
import es.gossan.kernel.app.co.cobros.mapper.MotivosDevCOMapper;
import es.gossan.kernel.app.co.cobros.mapper.PayLogCOMapper;
import es.gossan.kernel.app.co.cobros.mapper.ReferenciasRemesaCOMapper;
import es.gossan.kernel.app.co.cobros.mapper.RemesaCOMapper;
import es.gossan.kernel.app.ge.data.mapper.BancosGEMapper;
import es.gossan.kernel.app.ge.data.mapper.MotivosOperGEMapper;
import es.gossan.kernel.app.ge.data.mapper.OperacionesLogGEMapper;
import es.gossan.kernel.app.ge.data.mapper.ProductoGEMapper;
import es.gossan.kernel.app.ge.data.mapper.TecnologiaAtributoGEMapper;
import es.gossan.kernel.app.ge.data.mapper.TecnologiaGEMapper;
import es.gossan.kernel.app.ge.data.mapper.TipoImpresionGEMapper;
import es.gossan.kernel.app.ge.direccion.mapper.CallCallesCCMapper;
import es.gossan.kernel.app.ge.direccion.mapper.CallejeroCCMapper;
import es.gossan.kernel.app.ge.direccion.mapper.CodigoPostalGEMapper;
import es.gossan.kernel.app.ge.direccion.mapper.DireccionCCMapper;
import es.gossan.kernel.app.ge.direccion.mapper.LocalidadGEMapper;
import es.gossan.kernel.app.ge.direccion.mapper.PaisGEMapper;
import es.gossan.kernel.app.ge.direccion.mapper.ProvinciaGEMapper;
import es.gossan.kernel.app.ge.direccion.mapper.TipoCalleCCMapper;
import es.gossan.kernel.app.ge.direccion.mapper.TipoDireccionCCMapper;
import es.gossan.kernel.app.ge.query.mapper.ActionsGEMapper;
import es.gossan.kernel.app.ge.query.mapper.QueryActionsGEMapper;
import es.gossan.kernel.app.ge.query.mapper.QueryGEMapper;
import es.gossan.kernel.app.ge.query.mapper.QueryProcessGEMapper;
import es.gossan.kernel.app.ge.query.mapper.TipoQueryGEMapper;
import es.gossan.kernel.app.it.seafile.mapper.ServicioSeafileMapper;
import es.gossan.kernel.app.it.verifactu.mapper.ComunicacionesVFMapper;
import es.gossan.kernel.app.it.verifactu.mapper.EventosVFMapper;
import es.gossan.kernel.app.it.verifactu.mapper.ExcepcionesVFMapper;
import es.gossan.kernel.app.it.verifactu.mapper.ModosTrabajoVFMapper;
import es.gossan.kernel.app.it.verifactu.mapper.RegistrosVFMapper;
import es.gossan.kernel.app.mk.mapper.AgrupacionesDescuentosMKMapper;
import es.gossan.kernel.app.mk.mapper.AgrupacionesMKMapper;
import es.gossan.kernel.app.mk.mapper.ComercialMKMapper;
import es.gossan.kernel.app.mk.mapper.CuadrantesDescuentoMKMapper;
import es.gossan.kernel.app.mk.mapper.GRPServicioBIMapper;
import es.gossan.kernel.app.mk.mapper.GRPServicioConceptoMapper;
import es.gossan.kernel.app.mk.mapper.PaqueteAgrupacionesMKMapper;
import es.gossan.kernel.app.mk.mapper.PaqueteCategoriaClienteMKMapper;
import es.gossan.kernel.app.mk.mapper.PaqueteDominioMKMapper;
import es.gossan.kernel.app.mk.mapper.PaqueteGRPImpresionMKMapper;
import es.gossan.kernel.app.mk.mapper.PaqueteIncidenciaMKMapper;
import es.gossan.kernel.app.mk.mapper.PaqueteRelacionMKMapper;
import es.gossan.kernel.app.mk.mapper.PaqueteServicioMKMapper;
import es.gossan.kernel.app.mk.mapper.PaquetesMKMapper;
import es.gossan.kernel.app.mk.mapper.PlanComisionesMKMapper;
import es.gossan.kernel.app.mk.mapper.RangoComisionesMKMapper;
import es.gossan.kernel.app.mk.mapper.RegCuadranteDescuentoMKMapper;
import es.gossan.kernel.app.mk.mapper.ServicioProvisionMKMapper;
import es.gossan.kernel.app.mk.mapper.ServiciosMKMapper;
import es.gossan.kernel.app.pr.mapper.AccionesProgramadasPRMapper;
import es.gossan.kernel.app.pr.mapper.CalixPRMapper;
import es.gossan.kernel.app.pr.mapper.ConceptosAteneaPRMapper;
import es.gossan.kernel.app.pr.mapper.EjecucionesPRMapper;
import es.gossan.kernel.app.pr.mapper.FelixPRMapper;
import es.gossan.kernel.app.pr.mapper.FelixTemplatePRMapper;
import es.gossan.kernel.app.pr.mapper.IPDLogPRMapper;
import es.gossan.kernel.app.pr.mapper.IPTVPRMapper;
import es.gossan.kernel.app.pr.mapper.Libro340PRMapper;
import es.gossan.kernel.app.pr.mapper.MikrokitConnPRMapper;
import es.gossan.kernel.app.pr.mapper.ProvisionPRMapper;
import es.gossan.kernel.app.pr.mapper.SIILogManualPRMapper;
import es.gossan.kernel.app.pr.mapper.ServicioFinetworkPRMapper;
import es.gossan.kernel.app.pr.mapper.ServicioGolixPRMapper;
import es.gossan.kernel.app.pr.mapper.ServicioMasMovilPRMapper;
import es.gossan.kernel.app.pr.mapper.ServicioMasmovilExternalClientPRMapper;
import es.gossan.kernel.app.pr.mapper.ServicioOpencablePRMapper;
import es.gossan.kernel.app.pr.mapper.ServicioPTVFijoPRMapper;
import es.gossan.kernel.app.pr.mapper.ServicioPTVFtthPRMapper;
import es.gossan.kernel.app.pr.mapper.ServicioPTVMovilPRMapper;
import es.gossan.kernel.app.pr.mapper.ServicioPTVZapiPRMapper;
import es.gossan.kernel.app.pr.mapper.ServiciosAteneaPRMapper;
import es.gossan.kernel.app.pr.mapper.SistemasProvisionPRMapper;
import es.gossan.kernel.app.ra.alarmas.mapper.AlarmasRAMapper;
import es.gossan.kernel.app.ra.alarmas.mapper.ProvisionRAMapper;
import es.gossan.kernel.app.ra.llamadas.mapper.AcumuladoRAMapper;
import es.gossan.kernel.app.ra.llamadas.mapper.AnomaliaRAMapper;
import es.gossan.kernel.app.ra.llamadas.mapper.BolsasMinutosRAMapper;
import es.gossan.kernel.app.ra.llamadas.mapper.CDRClaseRAMapper;
import es.gossan.kernel.app.ra.llamadas.mapper.CarrierRAMapper;
import es.gossan.kernel.app.ra.llamadas.mapper.DesFranHorAsocRAMapper;
import es.gossan.kernel.app.ra.llamadas.mapper.LlamadaCableMovilRAMapper;
import es.gossan.kernel.app.ra.llamadas.mapper.LlamadaRAMapper;
import es.gossan.kernel.app.ra.llamadas.mapper.TipLlamadaRAMapper;
import es.gossan.kernel.app.ra.tarificacion.mapper.AsigImportesRAMapper;
import es.gossan.kernel.app.ra.tarificacion.mapper.BolsasMKRAMapper;
import es.gossan.kernel.app.ra.tarificacion.mapper.ClasTariOperRAMapper;
import es.gossan.kernel.app.ra.tarificacion.mapper.DescuLlamadaMKRAMapper;
import es.gossan.kernel.app.ra.tarificacion.mapper.FracSegundoRAMapper;
import es.gossan.kernel.app.ra.tarificacion.mapper.PTarifDTarifServiciosRAMapper;
import es.gossan.kernel.app.ra.tarificacion.mapper.PatDescuLlamMKRAMapper;
import es.gossan.kernel.app.ra.tarificacion.mapper.PlanTarifRAMapper;
import es.gossan.kernel.app.ra.tarificacion.mapper.RedondeoRAMapper;
import es.gossan.kernel.app.ra.tarificacion.mapper.TipPlanTarifRAMapper;
import es.gossan.kernel.app.ra.tarificacion.mapper.TipValorMKRAMapper;
import es.gossan.kernel.app.ra.tarificacion.mapper.VigenciaImportesRAMapper;
import es.gossan.kernel.app.re.informes.mapper.BKInformesREMapper;
import es.gossan.kernel.app.re.informes.mapper.InformesREMapper;
import es.gossan.kernel.app.re.informes.mapper.LogReportingMapper;
import es.gossan.kernel.app.re.informes.mapper.TipoInformeREMapper;
import es.gossan.kernel.app.sp.data.mapper.AsignacionesSPMapper;
import es.gossan.kernel.app.sp.data.mapper.AsignacionesUsuariosSPMapper;
import es.gossan.kernel.app.sp.data.mapper.EstadosSPMapper;
import es.gossan.kernel.app.sp.data.mapper.MensajesSPMapper;
import es.gossan.kernel.app.sp.data.mapper.NotificacionesSPMapper;
import es.gossan.kernel.app.sp.data.mapper.PrioridadesSPMapper;
import es.gossan.kernel.app.sp.data.mapper.RelTipoResultadoSPMapper;
import es.gossan.kernel.app.sp.data.mapper.RelTipoTrabajoSPMapper;
import es.gossan.kernel.app.sp.data.mapper.TiposSPMapper;
import es.gossan.kernel.app.sp.data.mapper.TrabajosSPMapper;
import es.gossan.kernel.app.sp.incidencias.mapper.IncidenciasAsignacionesSPMapper;
import es.gossan.kernel.app.sp.incidencias.mapper.IncidenciasAtributosMastSPMapper;
import es.gossan.kernel.app.sp.incidencias.mapper.IncidenciasAtributosSPMapper;
import es.gossan.kernel.app.sp.incidencias.mapper.IncidenciasFirmasSPMapper;
import es.gossan.kernel.app.sp.incidencias.mapper.IncidenciasPasosSPMapper;
import es.gossan.kernel.app.sp.incidencias.mapper.IncidenciasSPMapper;
import es.gossan.kernel.app.sp.incidencias.mapper.PDARertornoSPMapper;
import es.gossan.kernel.app.sp.incidencias.mapper.PlanIncAsignacionesSPMapper;
import es.gossan.kernel.app.sp.incidencias.mapper.PlantillaIncidenciaSPMapper;
import es.gossan.kernel.app.sp.incidencias.mapper.PlantillaSPMapper;
import es.gossan.kernel.app.sp.incidencias.mapper.ResultadoFinalSPMapper;
import es.gossan.kernel.app.sp.incidencias.mapper.SubIncidenciaSPMapper;
import es.gossan.kernel.app.sp.pda.mapper.GeoPositionPDASPMapper;
import es.gossan.kernel.clients.parlem.mapper.ParlemCatalogPRMapper;
import es.gossan.kernel.clients.parlem.mapper.ParlemPimServiciosPRMapper;
import es.gossan.kernel.mq.mapper.ListenerMQMapper;
import es.gossan.kernel.mq.mapper.MessageMQMapper;
import es.gossan.kernel.mq.mapper.QueueMQMapper;
import es.gossan.kernel.system.lucene.mapper.LuceneClientMapper;
import es.gossan.kernel.system.param.mapper.ParamGSMapper;
import es.gossan.kernel.versiones.mapper.VersionesMapper;

@Configuration
@ImportResource(value = "config/app-db-config.xml", reader = GossanXmlBeanDefinitionReader.class)
public class SpringJDBCConfig {

    @Autowired
    private ContextApp contextApp;

    public SpringJDBCConfig() {
        System.out.println("------------------ SpringJDBCConfig ------------------");
        for (int i = 0; i < 3; i++)
            System.out.println("------------------");
    }

    /**
     * Conexiones a la bases de datos.
     */
    @Bean(name = "dataSource")
    @Scope("prototype")
    public DataSource getDataSource() {
        return createTXManger().getDataSource();
    }

    /**
     * Genera un DataSourceTransactionManager para gestionar las transacciones con la BD.
     */
    @Bean(name = "txManager")
    @Scope("prototype")
    public DataSourceTransactionManager createTXManger() {
        ConnectionProfileEnum profile = contextApp.getProfile();
        String beanName = Constantes.ContextObjectName.TRANSACTION + String.valueOf(profile.id());
        WebApplicationContext webApplicationContext = ContextLoader.getCurrentWebApplicationContext();

        if (webApplicationContext != null && webApplicationContext.containsBean(beanName)) {
            return (DataSourceTransactionManager) webApplicationContext.getBean(beanName);
        } else {
            return null;
        }
    }

    @Bean(name = "jdbcTemplate")
    @Scope("prototype")
    public JdbcTemplate getJDBCTemplate() {
        DataSourceTransactionManager dataSourceTransactionManager = createTXManger();

        if (dataSourceTransactionManager == null || dataSourceTransactionManager.getDataSource() == null) {
            return null;
        } else {
            return new JdbcTemplate(dataSourceTransactionManager.getDataSource());
        }
    }

    /**
     * Genera un SqlSessionFactory necesaria por MyBatis para operar con la BD.
     */
    private SqlSessionFactory getSSFactoryByProfile() {
        ConnectionProfileEnum profile = contextApp.getProfile();
        String beanName = Constantes.ContextObjectName.MYBATIS_SSFACTORY + String.valueOf(profile.id());
        WebApplicationContext webApplicationContext = ContextLoader.getCurrentWebApplicationContext();

        if (webApplicationContext != null && webApplicationContext.containsBean(beanName)) {
            return (SqlSessionFactory) webApplicationContext.getBean(beanName);
        } else {
            return null;
        }
    }

    private <M> M getMapper(final Class<M> classMapper) {
        SqlSessionTemplate sessionTemplate = new SqlSessionTemplate(getSSFactoryByProfile());
        return sessionTemplate.getMapper(classMapper);
    }

    @Bean(name = "abonadoArticuloCCDAO")
    @RequestScope
    public AbonadoArticuloCCMapper createAbonadoArticuloCCDAO() {
        return getMapper(AbonadoArticuloCCMapper.class);
    }

    @Bean(name = "abonadoAtributoCCDAO")
    @RequestScope
    public AbonadoAtributoCCMapper createAbonadoAtributoCCDAO() {
        return getMapper(AbonadoAtributoCCMapper.class);
    }

    @Bean(name = "abonadosCCDAO")
    @RequestScope
    public AbonadosCCMapper createAbonadosCCDAO() {
        return getMapper(AbonadosCCMapper.class);
    }

    @Bean(name = "abonadoGolixCCDAO")
    @RequestScope
    public AbonadoGolixCCMapper createAbonadoGolixCCDAO() {
        return getMapper(AbonadoGolixCCMapper.class);
    }

    @Bean(name = "abonadoGolixVoipCCDAO")
    @RequestScope
    public AbonadoGolixVoipCCMapper createAbonadoGolixVoipCCDAO() {
        return getMapper(AbonadoGolixVoipCCMapper.class);
    }

    @Bean(name = "abonadoConsumoMinimoCCDAO")
    @RequestScope
    public AbonadoConsumoMinimoCCMapper createAbonadoConsumoMinimoCCDAO() {
        return getMapper(AbonadoConsumoMinimoCCMapper.class);
    }

    @Bean(name = "abonadosDescTarifCCDAO")
    @RequestScope
    public AbonadosDescTarifCCMapper createAbonadosDescTarifCCDAO() {
        return getMapper(AbonadosDescTarifCCMapper.class);
    }

    @Bean(name = "abonadoObsCCDAO")
    @RequestScope
    public AbonadoObsCCMapper createAbonadoObsCCDAO() {
        return getMapper(AbonadoObsCCMapper.class);
    }

    @Bean(name = "abonadoServicioCCDAO")
    @RequestScope
    public AbonadoServicioCCMapper createAbonadoServicioCCDAO() {
        return getMapper(AbonadoServicioCCMapper.class);
    }

    @Bean(name = "penalizacionAbonadoCCDAO")
    @RequestScope
    public PenalizacionAbonadoCCMapper createPenalizacionAbonadoCCDAO() {
        return getMapper(PenalizacionAbonadoCCMapper.class);
    }

    @Bean(name = "penalizacionCCDAO")
    @RequestScope
    public PenalizacionCCMapper createPenalizacionCCDAO() {
        return getMapper(PenalizacionCCMapper.class);
    }

    @Bean(name = "alarmasRADAO")
    @RequestScope
    public AlarmasRAMapper createAlarmasRADAO() {
        return getMapper(AlarmasRAMapper.class);
    }

    @Bean(name = "provisionRADAO")
    @RequestScope
    public ProvisionRAMapper createProvisionRADAO() {
        return getMapper(ProvisionRAMapper.class);
    }

    @Bean(name = "ivAlmacenCCDAO")
    @RequestScope
    public IVAlmacenCCMapper createIVAlmacenCCDAO() {
        return getMapper(IVAlmacenCCMapper.class);
    }

    @Bean(name = "ivArticulosCCDAO")
    @RequestScope
    public IVArticulosCCMapper createIVArticulosCCDAO() {
        return getMapper(IVArticulosCCMapper.class);
    }

    @Bean(name = "ivCATArticulosCCDAO")
    @RequestScope
    public IVCATArticulosCCMapper createIVCATArticulosCCDAO() {
        return getMapper(IVCATArticulosCCMapper.class);
    }

    @Bean(name = "ivCTOAbonadoCCDAO")
    @RequestScope
    public IVCTOAbonadoCCMapper createIVCTOAbonadoCCDAO() {
        return getMapper(IVCTOAbonadoCCMapper.class);
    }

    @Bean(name = "ivCTOCCDAO")
    @RequestScope
    public IVCTOCCMapper createIVCTOCCDAO() {
        return getMapper(IVCTOCCMapper.class);
    }

    @Bean(name = "ivCTOModeloCCDAO")
    @RequestScope
    public IVCTOModeloCCMapper createIVCTOModeloCCDAO() {
        return getMapper(IVCTOModeloCCMapper.class);
    }

    @Bean(name = "ivCTOTipoInstalacionCCDAO")
    @RequestScope
    public IVCTOTipoInstalacionCCMapper createIVCTOTipoInstalacionCCDAO() {
        return getMapper(IVCTOTipoInstalacionCCMapper.class);
    }

    @Bean(name = "ivOrdenesCCDAO")
    @RequestScope
    public IVOrdenesCCMapper createIVOrdenesCCDAO() {
        return getMapper(IVOrdenesCCMapper.class);
    }

    @Bean(name = "ivOrdenListaCCDAO")
    @RequestScope
    public IVOrdenListaCCMapper createIVOrdenListaCCDAO() {
        return getMapper(IVOrdenListaCCMapper.class);
    }

    @Bean(name = "ivProveedorCCDAO")
    @RequestScope
    public IVProveedorCCMapper createIVProveedorCCDAO() {
        return getMapper(IVProveedorCCMapper.class);
    }

    @Bean(name = "ivStocksAtributosCCDAO")
    @RequestScope
    public IVStocksAtributosCCMapper createIVStocksAtributosCCDAO() {
        return getMapper(IVStocksAtributosCCMapper.class);
    }

    @Bean(name = "ivStocksCCDAO")
    @RequestScope
    public IVStocksCCMapper createIVStocksCCDAO() {
        return getMapper(IVStocksCCMapper.class);
    }

    @Bean(name = "conceptosBIDAO")
    @RequestScope
    public ConceptosBIMapper createConceptosBIDAO() {
        return getMapper(ConceptosBIMapper.class);
    }

    @Bean(name = "impuestoBIDAO")
    @RequestScope
    public ImpuestoBIMapper createImpuestoBIDAO() {
        return getMapper(ImpuestoBIMapper.class);
    }

    @Bean(name = "arqueosCODAO")
    @RequestScope
    public ArqueosCOMapper createArqueosCODAO() {
        return getMapper(ArqueosCOMapper.class);
    }

    @Bean(name = "cabecerasCajaCODAO")
    @RequestScope
    public CabecerasCajaCOMapper createCabecerasCajaCODAO() {
        return getMapper(CabecerasCajaCOMapper.class);
    }

    @Bean(name = "cajasCODAO")
    @RequestScope
    public CajasCOMapper createCajasCODAO() {
        return getMapper(CajasCOMapper.class);
    }

    @Bean(name = "cajasUsuariosCODAO")
    @RequestScope
    public CajasUsuariosCOMapper createCajasUsuariosCODAO() {
        return getMapper(CajasUsuariosCOMapper.class);
    }

    @Bean(name = "conceptosCajaCODAO")
    @RequestScope
    public ConceptosCajaCOMapper createConceptosCajaCODAO() {
        return getMapper(ConceptosCajaCOMapper.class);
    }

    @Bean(name = "operacionesCajaCODAO")
    @RequestScope
    public OperacionesCajaCOMapper createOperacionesCajaCODAO() {
        return getMapper(OperacionesCajaCOMapper.class);
    }

    @Bean(name = "accionAsignacionesCLDAO")
    @RequestScope
    public AccionAsignacionesCLMapper createAccionAsignacionesCLDAO() {
        return getMapper(AccionAsignacionesCLMapper.class);
    }

    @Bean(name = "accionCLDAO")
    @RequestScope
    public AccionCLMapper createAccionCLDAO() {
        return getMapper(AccionCLMapper.class);
    }

    @Bean(name = "asistenteAsignacionesCLDAO")
    @RequestScope
    public AsistenteAsignacionesCLMapper createAsistenteAsignacionesCLDAO() {
        return getMapper(AsistenteAsignacionesCLMapper.class);
    }

    @Bean(name = "asistenteCLDAO")
    @RequestScope
    public AsistenteCLMapper createAsistenteCLDAO() {
        return getMapper(AsistenteCLMapper.class);
    }

    @Bean(name = "blackListCLDAO")
    @RequestScope
    public BlackListCLMapper createBlackListCLDAO() {
        return getMapper(BlackListCLMapper.class);
    }

    @Bean(name = "pantallaCLDAO")
    @RequestScope
    public PantallaCLMapper createPantallaCLDAO() {
        return getMapper(PantallaCLMapper.class);
    }

    @Bean(name = "clienteAtributoCCDAO")
    @RequestScope
    public ClienteAtributoCCMapper createClienteAtributoCCDAO() {
        return getMapper(ClienteAtributoCCMapper.class);
    }

    @Bean(name = "clienteBloqueoCCDAO")
    @RequestScope
    public ClienteBloqueoCCMapper createClienteBloqueoCCDAO() {
        return getMapper(ClienteBloqueoCCMapper.class);
    }

    @Bean(name = "clienteFacturasCCDAO")
    @RequestScope
    public ClienteFacturasCCMapper createClienteFacturasCCDAO() {
        return getMapper(ClienteFacturasCCMapper.class);
    }

    @Bean(name = "clienteCCDAO")
    @RequestScope
    public ClienteCCMapper createClienteCCDAO() {
        return getMapper(ClienteCCMapper.class);
    }

    @Bean(name = "direccionClienteCCDAO")
    @RequestScope
    public DireccionClienteCCMapper createDireccionClienteCCDAO() {
        return getMapper(DireccionClienteCCMapper.class);
    }

    @Bean(name = "gestionDocumentalCCDAO")
    @RequestScope
    public GestionDocumentalCCMapper createGestionDocumentalCCDAO() {
        return getMapper(GestionDocumentalCCMapper.class);
    }

    @Bean(name = "luceneClientDAO")
    @RequestScope
    public LuceneClientMapper createLuceneClientDAO() {
        return getMapper(LuceneClientMapper.class);
    }

    @Bean(name = "tipoIdentificadorCCDAO")
    @RequestScope
    public TipoIdentificadorCCMapper createTipoIdentificadorCCDAO() {
        return getMapper(TipoIdentificadorCCMapper.class);
    }

    @Bean(name = "canceladoCODAO")
    @RequestScope
    public CanceladoCOMapper createCanceladoCODAO() {
        return getMapper(CanceladoCOMapper.class);
    }

    @Bean(name = "carteraCODAO")
    @RequestScope
    public CarteraCOMapper createCarteraCODAO() {
        return getMapper(CarteraCOMapper.class);
    }

    @Bean(name = "conceptosCODAO")
    @RequestScope
    public ConceptosCOMapper createConceptosCODAO() {
        return getMapper(ConceptosCOMapper.class);
    }

    @Bean(name = "ctasPagosCODAO")
    @RequestScope
    public CtasPagosCOMapper createCtasPagosCODAO() {
        return getMapper(CtasPagosCOMapper.class);
    }

    @Bean(name = "datosGeneralesCODAO")
    @RequestScope
    public DatosGeneralesCOMapper createDatosGeneralesCODAO() {
        return getMapper(DatosGeneralesCOMapper.class);
    }

    @Bean(name = "formasPagoCODAO")
    @RequestScope
    public FormasPagoCOMapper createFormaPagoCODAO() {
        return getMapper(FormasPagoCOMapper.class);
    }

    @Bean(name = "introCarteraCODAO")
    @RequestScope
    public IntroCarteraCOMapper createIntroCarteraCODAO() {
        return getMapper(IntroCarteraCOMapper.class);
    }

    @Bean(name = "motivosDevCODAO")
    @RequestScope
    public MotivosDevCOMapper createMotivosDevCODAO() {
        return getMapper(MotivosDevCOMapper.class);
    }

    @Bean(name = "payLogCODAO")
    @RequestScope
    public PayLogCOMapper createPayLogCODAO() {
        return getMapper(PayLogCOMapper.class);
    }

    @Bean(name = "referenciasRemesaCODAO")
    @RequestScope
    public ReferenciasRemesaCOMapper createReferenciasRemesaCODAO() {
        return getMapper(ReferenciasRemesaCOMapper.class);
    }

    @Bean(name = "remesaCODAO")
    @RequestScope
    public RemesaCOMapper createRemesaCODAO() {
        return getMapper(RemesaCOMapper.class);
    }

    @Bean(name = "agrupacionesDescuentosMKDAO")
    @RequestScope
    public AgrupacionesDescuentosMKMapper createAgrupacionesDescuentosMKDAO() {
        return getMapper(AgrupacionesDescuentosMKMapper.class);
    }

    @Bean(name = "agrupacionesMKDAO")
    @RequestScope
    public AgrupacionesMKMapper createAgrupacionesMKDAO() {
        return getMapper(AgrupacionesMKMapper.class);
    }

    @Bean(name = "comercialMKDAO")
    @RequestScope
    public ComercialMKMapper createComercialMKDAO() {
        return getMapper(ComercialMKMapper.class);
    }

    @Bean(name = "paqueteCategoriaClienteMKDAO")
    @RequestScope
    public PaqueteCategoriaClienteMKMapper createPaqueteCategoriaClienteMKDAO() {
        return getMapper(PaqueteCategoriaClienteMKMapper.class);
    }

    @Bean(name = "paqueteDominioMKDAO")
    @RequestScope
    public PaqueteDominioMKMapper createPaqueteDominioMKDAO() {
        return getMapper(PaqueteDominioMKMapper.class);
    }

    @Bean(name = "paqueteRelacionMKDAO")
    @RequestScope
    public PaqueteRelacionMKMapper createPaqueteRelacionMKDAO() {
        return getMapper(PaqueteRelacionMKMapper.class);
    }

    @Bean(name = "cuadrantesDescuentoMKDAO")
    @RequestScope
    public CuadrantesDescuentoMKMapper createCuadrantesDescuentoMKDAO() {
        return getMapper(CuadrantesDescuentoMKMapper.class);
    }

    @Bean(name = "grpServicioConceptoDAO")
    @RequestScope
    public GRPServicioConceptoMapper createGRPServicioConceptoDAO() {
        return getMapper(GRPServicioConceptoMapper.class);
    }

    @Bean(name = "grpServicioBIDAO")
    @RequestScope
    public GRPServicioBIMapper createGRPServicioBIDAO() {
        return getMapper(GRPServicioBIMapper.class);
    }

    @Bean(name = "paqueteAgrupacionesMKDAO")
    @RequestScope
    public PaqueteAgrupacionesMKMapper createPaqueteAgrupacionesMKDAO() {
        return getMapper(PaqueteAgrupacionesMKMapper.class);
    }

    @Bean(name = "paqueteGRPImpresionMKDAO")
    @RequestScope
    public PaqueteGRPImpresionMKMapper createPaqueteGRPImpresionMKDAO() {
        return getMapper(PaqueteGRPImpresionMKMapper.class);
    }

    @Bean(name = "paqueteIncidenciaMKDAO")
    @RequestScope
    public PaqueteIncidenciaMKMapper createPaqueteIncidenciaMKDAO() {
        return getMapper(PaqueteIncidenciaMKMapper.class);
    }

    @Bean(name = "paquetesMKDAO")
    @RequestScope
    public PaquetesMKMapper createPaquetesMKDAO() {
        return getMapper(PaquetesMKMapper.class);
    }

    @Bean(name = "paqueteServicioMKDAO")
    @RequestScope
    public PaqueteServicioMKMapper createPaqueteServicioMKDAO() {
        return getMapper(PaqueteServicioMKMapper.class);
    }

    @Bean(name = "servicioGolixPRDAO")
    @RequestScope
    public ServicioGolixPRMapper createServicioGolixPRDAO() {
        return getMapper(ServicioGolixPRMapper.class);
    }

    @Bean(name = "planComisionesMKDAO")
    @RequestScope
    public PlanComisionesMKMapper createPlanComisionesMKDAO() {
        return getMapper(PlanComisionesMKMapper.class);
    }

    @Bean(name = "rangoComisionesMKDAO")
    @RequestScope
    public RangoComisionesMKMapper createRangoComisionesMKDAO() {
        return getMapper(RangoComisionesMKMapper.class);
    }

    @Bean(name = "regCuadranteDescuentoMKDAO")
    @RequestScope
    public RegCuadranteDescuentoMKMapper createRegCuadranteDescuentoMKDAO() {
        return getMapper(RegCuadranteDescuentoMKMapper.class);
    }

    @Bean(name = "serviciosMKDAO")
    @RequestScope
    public ServiciosMKMapper createServiciosMKDAO() {
        return getMapper(ServiciosMKMapper.class);
    }

    @Bean(name = "abonadosBIDAO")
    @RequestScope
    public AbonadosBIMapper createAbonadosBIDAO() {
        return getMapper(AbonadosBIMapper.class);
    }

    @Bean(name = "abonadosServicioBIDAO")
    @RequestScope
    public AbonadosServicioBIMapper createAbonadosServicioBIDAO() {
        return getMapper(AbonadosServicioBIMapper.class);
    }

    @Bean(name = "cargosBIDAO")
    @RequestScope
    public CargosBIMapper createCargosBIDAO() {
        return getMapper(CargosBIMapper.class);
    }

    @Bean(name = "catImpositivaBIDAO")
    @RequestScope
    public CatImpositivaBIMapper createCatImpositivaBIDAO() {
        return getMapper(CatImpositivaBIMapper.class);
    }

    @Bean(name = "ciclosBIDAO")
    @RequestScope
    public CiclosBIMapper createCiclosBIDAO() {
        return getMapper(CiclosBIMapper.class);
    }

    @Bean(name = "clientesBIDAO")
    @RequestScope
    public ClientesBIMapper createClientesBIDAO() {
        return getMapper(ClientesBIMapper.class);
    }

    @Bean(name = "clienteDescuentoTotalBIDAO")
    @RequestScope
    public ClienteDescuentoTotalBIMapper createClienteDescuentoTotalBIDAO() {
        return getMapper(ClienteDescuentoTotalBIMapper.class);
    }

    @Bean(name = "datosGeneralesBIDAO")
    @RequestScope
    public DatosGeneralesBIMapper createDatosGeneralesBIDAO() {
        return getMapper(DatosGeneralesBIMapper.class);
    }

    @Bean(name = "facturaAbonadoBIDAO")
    @RequestScope
    public FacturaAbonadoBIMapper createFacturaAbonadoBIDAO() {
        return getMapper(FacturaAbonadoBIMapper.class);
    }

    @Bean(name = "facturaBIDAO")
    @RequestScope
    public FacturaBIMapper createFacturaBIDAO() {
        return getMapper(FacturaBIMapper.class);
    }

    @Bean(name = "numSerieBIDAO")
    @RequestScope
    public NumSerieBIMapper createNumSerieBIDAO() {
        return getMapper(NumSerieBIMapper.class);
    }

    @Bean(name = "numSerieFormatoBIDAO")
    @RequestScope
    public NumSerieFormatoBIMapper createNumSerieFacturacionBIDAO() {
        return getMapper(NumSerieFormatoBIMapper.class);
    }

    @Bean(name = "numFacturaBIDAO")
    @RequestScope
    public NumFacturaBIMapper createNumFacturaBIDAO() {
        return getMapper(NumFacturaBIMapper.class);
    }

    @Bean(name = "empresaBIDAO")
    @RequestScope
    public EmpresaBIMapper createEmpresaBIDAO() {
        return getMapper(EmpresaBIMapper.class);
    }

    @Bean(name = "facturaConceptoBIDAO")
    @RequestScope
    public FacturaConceptoBIMapper createFacturaConceptoBIDAO() {
        return getMapper(FacturaConceptoBIMapper.class);
    }

    @Bean(name = "periodosBIDAO")
    @RequestScope
    public PeriodosBIMapper createPeriodosBIDAO() {
        return getMapper(PeriodosBIMapper.class);
    }

    @Bean(name = "viewFacturaBIDAO")
    @RequestScope
    public ViewFacturaBIMapper createViewFacturaBIDAO() {
        return getMapper(ViewFacturaBIMapper.class);
    }

    @Bean(name = "zonaImpositivaBIDAO")
    @RequestScope
    public ZonaImpositivaBIMapper createZonaImpositivaBIDAO() {
        return getMapper(ZonaImpositivaBIMapper.class);
    }

    @Bean(name = "zonaImpositivaProvinciaBIDAO")
    @RequestScope
    public ZonaImpositivaProvinciaBIMapper createZonaImpositivaProvinciaBIDAO() {
        return getMapper(ZonaImpositivaProvinciaBIMapper.class);
    }

    @Bean(name = "bancosGEDAO")
    @RequestScope
    public BancosGEMapper createBancosGEDAO() {
        return getMapper(BancosGEMapper.class);
    }

    @Bean(name = "motivosOperGEDAO")
    @RequestScope
    public MotivosOperGEMapper createMotivosOperGEDAO() {
        return getMapper(MotivosOperGEMapper.class);
    }

    @Bean(name = "operacionesLogGEDAO")
    @RequestScope
    public OperacionesLogGEMapper createOperacionesLogGEDAO() {
        return getMapper(OperacionesLogGEMapper.class);
    }

    @Bean(name = "productoGEDAO")
    @RequestScope
    public ProductoGEMapper createProductoGEDAO() {
        return getMapper(ProductoGEMapper.class);
    }

    @Bean(name = "queryGEDAO")
    @RequestScope
    public QueryGEMapper createQueryGEDAO() {
        return getMapper(QueryGEMapper.class);
    }

    @Bean(name = "queryActionsGEDAO")
    @RequestScope
    public QueryActionsGEMapper createQueryActionsGEDAO() {
        return getMapper(QueryActionsGEMapper.class);
    }

    @Bean(name = "actionsGEDAO")
    @RequestScope
    public ActionsGEMapper createActionsGEDAO() {
        return getMapper(ActionsGEMapper.class);
    }

    @Bean(name = "queryProcessGEDAO")
    @RequestScope
    public QueryProcessGEMapper createQueryProcessGEDAO() {
        return getMapper(QueryProcessGEMapper.class);
    }

    @Bean(name = "tecnologiaAtributoGEDAO")
    @RequestScope
    public TecnologiaAtributoGEMapper createTecnologiaAtributoGEDAO() {
        return getMapper(TecnologiaAtributoGEMapper.class);
    }

    @Bean(name = "tecnologiaGEDAO")
    @RequestScope
    public TecnologiaGEMapper createTecnologiaGEDAO() {
        return getMapper(TecnologiaGEMapper.class);
    }

    @Bean(name = "tipoImpresionGEDAO")
    @RequestScope
    public TipoImpresionGEMapper createTipoImpresionGEDAO() {
        return getMapper(TipoImpresionGEMapper.class);
    }

    @Bean(name = "tipoQueryGEDAO")
    @RequestScope
    public TipoQueryGEMapper createTipoQueryGEDAO() {
        return getMapper(TipoQueryGEMapper.class);
    }

    @Bean(name = "paramGSDAO")
    @RequestScope
    public ParamGSMapper createParamGSDAO() {
        return getMapper(ParamGSMapper.class);
    }

    @Bean(name = "acumuladoRADAO")
    @RequestScope
    public AcumuladoRAMapper createAcumuladoRADAO() {
        return getMapper(AcumuladoRAMapper.class);
    }

    @Bean(name = "anomaliaRADAO")
    @RequestScope
    public AnomaliaRAMapper createAnomaliaRADAO() {
        return getMapper(AnomaliaRAMapper.class);
    }

    @Bean(name = "bolsasMinutosRADAO")
    @RequestScope
    public BolsasMinutosRAMapper createBolsasMinutosRADAO() {
        return getMapper(BolsasMinutosRAMapper.class);
    }

    @Bean(name = "carrierRADAO")
    @RequestScope
    public CarrierRAMapper createCarrierRADAO() {
        return getMapper(CarrierRAMapper.class);
    }

    @Bean(name = "cdrClaseRADAO")
    @RequestScope
    public CDRClaseRAMapper createCDRClaseRADAO() {
        return getMapper(CDRClaseRAMapper.class);
    }

    @Bean(name = "desFranHorAsocRADAO")
    @RequestScope
    public DesFranHorAsocRAMapper createDesFranHorAsocRADAO() {
        return getMapper(DesFranHorAsocRAMapper.class);
    }

    @Bean(name = "llamadaCableMovilRADAO")
    @RequestScope
    public LlamadaCableMovilRAMapper createLlamadaCableMovilRADAO() {
        return getMapper(LlamadaCableMovilRAMapper.class);
    }

    @Bean(name = "llamadaRADAO")
    @RequestScope
    public LlamadaRAMapper createLlamadaRADAO() {
        return getMapper(LlamadaRAMapper.class);
    }

    @Bean(name = "tipLlamadaRADAO")
    @RequestScope
    public TipLlamadaRAMapper createTipLlamadaRADAO() {
        return getMapper(TipLlamadaRAMapper.class);
    }

    @Bean(name = "callCallesCCDAO")
    @RequestScope
    public CallCallesCCMapper createCallCallesCCDAO() {
        return getMapper(CallCallesCCMapper.class);
    }

    @Bean(name = "callejeroCCDAO")
    @RequestScope
    public CallejeroCCMapper createCallejeroCCDAO() {
        return getMapper(CallejeroCCMapper.class);
    }

    @Bean(name = "direccionCCDAO")
    @RequestScope
    public DireccionCCMapper createDireccionCCDAO() {
        return getMapper(DireccionCCMapper.class);
    }

    @Bean(name = "localidadGEDAO")
    @RequestScope
    public LocalidadGEMapper createLocalidadGEDAO() {
        return getMapper(LocalidadGEMapper.class);
    }

    @Bean(name = "paisGEDAO")
    @RequestScope
    public PaisGEMapper createPaisGEDAO() {
        return getMapper(PaisGEMapper.class);
    }

    @Bean(name = "provinciaGEDAO")
    @RequestScope
    public ProvinciaGEMapper createProvinciaGEDAO() {
        return getMapper(ProvinciaGEMapper.class);
    }

    @Bean(name = "tipoCalleCCDAO")
    @RequestScope
    public TipoCalleCCMapper createTipoCalleCCDAO() {
        return getMapper(TipoCalleCCMapper.class);
    }

    @Bean(name = "tipoDireccionCCDAO")
    @RequestScope
    public TipoDireccionCCMapper createTipoDireccionCCDAO() {
        return getMapper(TipoDireccionCCMapper.class);
    }

    @Bean(name = "logCCDAO")
    @RequestScope
    public LogCCMapper createLogCCDAO() {
        return getMapper(LogCCMapper.class);
    }

    @Bean(name = "asignacionesSPDAO")
    @RequestScope
    public AsignacionesSPMapper createAsignacionesSPDAO() {
        return getMapper(AsignacionesSPMapper.class);
    }

    @Bean(name = "asignacionesUsuariosSPDAO")
    @RequestScope
    public AsignacionesUsuariosSPMapper createAsignacionesUsuariosSPDAO() {
        return getMapper(AsignacionesUsuariosSPMapper.class);
    }

    @Bean(name = "atributosCCDAO")
    @RequestScope
    public AtributosMapper createAtributosDAO() {
        return getMapper(AtributosMapper.class);
    }

    @Bean(name = "bkInformesREDAO")
    @RequestScope
    public BKInformesREMapper createBKInformesREDAO() {
        return getMapper(BKInformesREMapper.class);
    }

    @Bean(name = "catClienteDAO")
    @RequestScope
    public CATClienteMapper createCATClienteDAO() {
        return getMapper(CATClienteMapper.class);
    }

    @Bean(name = "estadosSPDAO")
    @RequestScope
    public EstadosSPMapper createEstadosSPDAO() {
        return getMapper(EstadosSPMapper.class);
    }

    @Bean(name = "grpImpresionDAO")
    @RequestScope
    public GRPImpresionMapper createGRPImpresionDAO() {
        return getMapper(GRPImpresionMapper.class);
    }

    @Bean(name = "informesREDAO")
    @RequestScope
    public InformesREMapper createInformesREDAO() {
        return getMapper(InformesREMapper.class);
    }

    @Bean(name = "mensajesSPDAO")
    @RequestScope
    public MensajesSPMapper createMensajesSPDAO() {
        return getMapper(MensajesSPMapper.class);
    }

    @Bean(name = "notificacionesSPDAO")
    @RequestScope
    public NotificacionesSPMapper createNotificacionesSPDAO() {
        return getMapper(NotificacionesSPMapper.class);
    }

    @Bean(name = "prioridadesSPDAO")
    @RequestScope
    public PrioridadesSPMapper createPrioridadesSPDAO() {
        return getMapper(PrioridadesSPMapper.class);
    }

    @Bean(name = "tipoInformeREDAO")
    @RequestScope
    public TipoInformeREMapper createTipoInformeREDAO() {
        return getMapper(TipoInformeREMapper.class);
    }

    @Bean(name = "tiposSPDAO")
    @RequestScope
    public TiposSPMapper createTiposSPDAO() {
        return getMapper(TiposSPMapper.class);
    }

    @Bean(name = "trabajosSPDAO")
    @RequestScope
    public TrabajosSPMapper createTrabajosSPDAO() {
        return getMapper(TrabajosSPMapper.class);
    }

    @Bean(name = "geoPositionPDASPDAO")
    @RequestScope
    public GeoPositionPDASPMapper createGeoPositionPDASPDAO() {
        return getMapper(GeoPositionPDASPMapper.class);
    }

    @Bean(name = "accionesProgramadasPRDAO")
    @RequestScope
    public AccionesProgramadasPRMapper createAccionesProgramadasPRDAO() {
        return getMapper(AccionesProgramadasPRMapper.class);
    }

    @Bean(name = "calixPRDAO")
    @RequestScope
    public CalixPRMapper createCalixPRDAO() {
        return getMapper(CalixPRMapper.class);
    }

    @Bean(name = "felixTemplatePRDAO")
    @RequestScope
    public FelixTemplatePRMapper createFelixTemplatePRDAO() {
        return getMapper(FelixTemplatePRMapper.class);
    }

    @Bean(name = "ejecucionesPRDAO")
    @RequestScope
    public EjecucionesPRMapper createEjecucionesPRDAO() {
        return getMapper(EjecucionesPRMapper.class);
    }

    @Bean(name = "servicioMasMovilPRDAO")
    @RequestScope
    public ServicioMasMovilPRMapper createServicioMasMovilPRDAO() {
        return getMapper(ServicioMasMovilPRMapper.class);
    }

    @Bean(name = "servicioMasmovilExternalClientPRDAO")
    @RequestScope
    public ServicioMasmovilExternalClientPRMapper createServicioMasmovilExternalClientPRDAO() {
        return getMapper(ServicioMasmovilExternalClientPRMapper.class);
    }

    @Bean(name = "servicioPTVMovilPRDAO")
    @RequestScope
    public ServicioPTVMovilPRMapper createServicioPTVMovilPRDAO() {
        return getMapper(ServicioPTVMovilPRMapper.class);
    }

    @Bean(name = "servicioPTVFijoPRDAO")
    @RequestScope
    public ServicioPTVFijoPRMapper createServicioPTVFijoPRDAO() {
        return getMapper(ServicioPTVFijoPRMapper.class);
    }

    @Bean(name = "servicioPTVFtthPRDAO")
    @RequestScope
    public ServicioPTVFtthPRMapper createServicioPTVFtthPRDAO() {
        return getMapper(ServicioPTVFtthPRMapper.class);
    }

    @Bean(name = "iptvPRDAO")
    @RequestScope
    public IPTVPRMapper createIPTVPRDAO() {
        return getMapper(IPTVPRMapper.class);
    }

    @Bean(name = "libro340PRDAO")
    @RequestScope
    public Libro340PRMapper createLibro340PRDAO() {
        return getMapper(Libro340PRMapper.class);
    }

    @Bean(name = "mikrokitConnPRDAO")
    @RequestScope
    public MikrokitConnPRMapper createMikrokitConnPRDAO() {
        return getMapper(MikrokitConnPRMapper.class);
    }

    @Bean(name = "provisionPRDAO")
    @RequestScope
    public ProvisionPRMapper createProvisionPRDAO() {
        return getMapper(ProvisionPRMapper.class);
    }

    @Bean(name = "siiLogManualPRDAO")
    @RequestScope
    public SIILogManualPRMapper createSIILogManualPRDAO() {
        return getMapper(SIILogManualPRMapper.class);
    }

    @Bean(name = "sistemasProvisionPRDAO")
    @RequestScope
    public SistemasProvisionPRMapper createSistemasProvisionPRDAO() {
        return getMapper(SistemasProvisionPRMapper.class);
    }

    @Bean(name = "conceptosAteneaPRDAO")
    @RequestScope
    public ConceptosAteneaPRMapper createConceptosAteneaPRDAO() {
        return getMapper(ConceptosAteneaPRMapper.class);
    }

    @Bean(name = "serviciosAteneaPRDAO")
    @RequestScope
    public ServiciosAteneaPRMapper createServiciosAteneaPRDAO() {
        return getMapper(ServiciosAteneaPRMapper.class);
    }

    @Bean(name = "logReportingDAO")
    @RequestScope
    public LogReportingMapper createLogReportingDAO() {
        return getMapper(LogReportingMapper.class);
    }

    @Bean(name = "servicioSeafileDAO")
    @RequestScope
    public ServicioSeafileMapper createServicioSeafileDAO() {
        return getMapper(ServicioSeafileMapper.class);
    }

    @Bean(name = "facturaSimulacionAbonadoBIDAO")
    @RequestScope
    public FacturaSimulacionAbonadoBIMapper createFacturaSimulacionAbonadoBIDAO() {
        return getMapper(FacturaSimulacionAbonadoBIMapper.class);
    }

    @Bean(name = "facturaSimulacionBIDAO")
    @RequestScope
    public FacturaSimulacionBIMapper createFacturaSimulacionBIDAO() {
        return getMapper(FacturaSimulacionBIMapper.class);
    }

    @Bean(name = "facturaSimulacionConceptoBIDAO")
    @RequestScope
    public FacturaSimulacionConceptoBIMapper createFacturaSimulacionConceptoBIDAO() {
        return getMapper(FacturaSimulacionConceptoBIMapper.class);
    }

    @Bean(name = "incidenciasAsignacionesSPDAO")
    @RequestScope
    public IncidenciasAsignacionesSPMapper createIncidenciasAsignacionesSPDAO() {
        return getMapper(IncidenciasAsignacionesSPMapper.class);
    }

    @Bean(name = "incidenciasAtributosMastSPDAO")
    @RequestScope
    public IncidenciasAtributosMastSPMapper createIncidenciasAtributosMastSPDAO() {
        return getMapper(IncidenciasAtributosMastSPMapper.class);
    }

    @Bean(name = "incidenciasAtributosSPDAO")
    @RequestScope
    public IncidenciasAtributosSPMapper createIncidenciasAtributosSPDAO() {
        return getMapper(IncidenciasAtributosSPMapper.class);
    }

    @Bean(name = "incidenciasFirmasSPDAO")
    @RequestScope
    public IncidenciasFirmasSPMapper createIncidenciasFirmasSPDAO() {
        return getMapper(IncidenciasFirmasSPMapper.class);
    }

    @Bean(name = "incidenciasPasosSPDAO")
    @RequestScope
    public IncidenciasPasosSPMapper createIncidenciasPasosSPDAO() {
        return getMapper(IncidenciasPasosSPMapper.class);
    }

    @Bean(name = "incidenciasSPDAO")
    @RequestScope
    public IncidenciasSPMapper createIncidenciasSPDAO() {
        return getMapper(IncidenciasSPMapper.class);
    }

    @Bean(name = "pdaRertornoSPDAO")
    @RequestScope
    public PDARertornoSPMapper createPDARertornoSPDAO() {
        return getMapper(PDARertornoSPMapper.class);
    }

    @Bean(name = "planIncAsignacionesSPDAO")
    @RequestScope
    public PlanIncAsignacionesSPMapper createPlanIncAsignacionesSPDAO() {
        return getMapper(PlanIncAsignacionesSPMapper.class);
    }

    @Bean(name = "plantillaIncidenciaSPDAO")
    @RequestScope
    public PlantillaIncidenciaSPMapper createPlantillaIncidenciaSPDAO() {
        return getMapper(PlantillaIncidenciaSPMapper.class);
    }

    @Bean(name = "plantillaSPDAO")
    @RequestScope
    public PlantillaSPMapper createPlantillaSPDAO() {
        return getMapper(PlantillaSPMapper.class);
    }

    @Bean(name = "resultadoFinalSPDAO")
    @RequestScope
    public ResultadoFinalSPMapper createResultadoFinalSPDAO() {
        return getMapper(ResultadoFinalSPMapper.class);
    }

    @Bean(name = "subIncidenciaSPDAO")
    @RequestScope
    public SubIncidenciaSPMapper createSubIncidenciaSPDAO() {
        return getMapper(SubIncidenciaSPMapper.class);
    }

    @Bean(name = "asigImportesRADAO")
    @RequestScope
    public AsigImportesRAMapper createAsigImportesRADAO() {
        return getMapper(AsigImportesRAMapper.class);
    }

    @Bean(name = "bolsasMKRADAO")
    @RequestScope
    public BolsasMKRAMapper createBolsasMKRADAO() {
        return getMapper(BolsasMKRAMapper.class);
    }

    @Bean(name = "clasTariOperRADAO")
    @RequestScope
    public ClasTariOperRAMapper createClasTariOperRADAO() {
        return getMapper(ClasTariOperRAMapper.class);
    }

    @Bean(name = "descuLlamadaMKRADAO")
    @RequestScope
    public DescuLlamadaMKRAMapper createDescuLlamadaMKRADAO() {
        return getMapper(DescuLlamadaMKRAMapper.class);
    }

    @Bean(name = "fracSegundoRADAO")
    @RequestScope
    public FracSegundoRAMapper createFracSegundoRADAO() {
        return getMapper(FracSegundoRAMapper.class);
    }

    @Bean(name = "patDescuLlamMKRADAO")
    @RequestScope
    public PatDescuLlamMKRAMapper createPatDescuLlamMKRADAO() {
        return getMapper(PatDescuLlamMKRAMapper.class);
    }

    @Bean(name = "planTarifRADAO")
    @RequestScope
    public PlanTarifRAMapper createPlanTarifRADAO() {
        return getMapper(PlanTarifRAMapper.class);
    }

    @Bean(name = "pTarifDTarifServiciosRADAO")
    @RequestScope
    public PTarifDTarifServiciosRAMapper createPTarifDTarifServiciosRADAO() {
        return getMapper(PTarifDTarifServiciosRAMapper.class);
    }

    @Bean(name = "redondeoRADAO")
    @RequestScope
    public RedondeoRAMapper createRedondeoRADAO() {
        return getMapper(RedondeoRAMapper.class);
    }

    @Bean(name = "tipPlanTarifRADAO")
    @RequestScope
    public TipPlanTarifRAMapper createTipPlanTarifRADAO() {
        return getMapper(TipPlanTarifRAMapper.class);
    }

    @Bean(name = "tipValorMKRADAO")
    @RequestScope
    public TipValorMKRAMapper createTipValorMKRADAO() {
        return getMapper(TipValorMKRAMapper.class);
    }

    @Bean(name = "vigenciaImportesRADAO")
    @RequestScope
    public VigenciaImportesRAMapper createVigenciaImportesRADAO() {
        return getMapper(VigenciaImportesRAMapper.class);
    }

    @Bean(name = "relTipoResultadoSPDAO")
    @RequestScope
    public RelTipoResultadoSPMapper createRelTipoResultadoSPDAO() {
        return getMapper(RelTipoResultadoSPMapper.class);
    }

    @Bean(name = "relTipoTrabajoSPDAO")
    @RequestScope
    public RelTipoTrabajoSPMapper createRelTipoTrabajoSPDAO() {
        return getMapper(RelTipoTrabajoSPMapper.class);
    }

    @Bean(name = "codigoPostalGEDAO")
    @RequestScope
    public CodigoPostalGEMapper createCodigoPostalGEDAO() {
        return getMapper(CodigoPostalGEMapper.class);
    }

    @Bean(name = "felixPRDAO")
    @RequestScope
    public FelixPRMapper createFelixPRDAO() {
        return getMapper(FelixPRMapper.class);
    }

    @Bean(name = "messageMQDAO")
    @RequestScope
    public MessageMQMapper createMessageMQDAO() {
        return getMapper(MessageMQMapper.class);
    }

    @Bean(name = "listenerMQDAO")
    @RequestScope
    public ListenerMQMapper createListenerMQDAO() {
        return getMapper(ListenerMQMapper.class);
    }

    @Bean(name = "queueMQDAO")
    @RequestScope
    public QueueMQMapper createQueueMQDAO() {
        return getMapper(QueueMQMapper.class);
    }

    @Bean(name = "monedasCODAO")
    @RequestScope
    public MonedasCOMapper createMonedasCODAO() {
        return getMapper(MonedasCOMapper.class);
    }

    // ================================
    // Exclusivos be-gossan
    // ================================
    @Bean(name = "logNotificacionCCDAO")
    @RequestScope
    public LogNotificacionCCMapper createLogNotificacionCCDAO() {
        return getMapper(LogNotificacionCCMapper.class);
    }

    @Bean(name = "servicioPTVZapiPRDAO")
    @RequestScope
    public ServicioPTVZapiPRMapper createServicioPTVZapiPRDAO() {
        return getMapper(ServicioPTVZapiPRMapper.class);
    }

    @Bean(name = "servicioFinetworkPRDAO")
    @RequestScope
    public ServicioFinetworkPRMapper createServicioFinetworkPRDAO() {
        return getMapper(ServicioFinetworkPRMapper.class);
    }

    @Bean(name = "servicioOpenmovilPRDAO")
    @RequestScope
    public ServicioOpencablePRMapper createServicioOpenmovilPRDAO() {
        return getMapper(ServicioOpencablePRMapper.class);
    }

    @Bean(name = "ipdLogPRDAO")
    @RequestScope
    public IPDLogPRMapper createIPDLogPRDAO() {
        return getMapper(IPDLogPRMapper.class);
    }

    @Bean(name = "servicioProvisionMKDAO")
    @RequestScope
    public ServicioProvisionMKMapper createServiciosProvisionMKDAO() {
        return getMapper(ServicioProvisionMKMapper.class);
    }

    @Bean(name = "versionesDAO")
    @RequestScope
    public VersionesMapper createVersionesDAO() {
        return getMapper(VersionesMapper.class);
    }

    @Bean(name = "modosTrabajoVFDAO")
    @RequestScope
    public ModosTrabajoVFMapper createModosTrabajoVFDAO() {
        return getMapper(ModosTrabajoVFMapper.class);
    }

    @Bean(name = "registrosVFDAO")
    @RequestScope
    public RegistrosVFMapper createRegistrosVFDAO() {
        return getMapper(RegistrosVFMapper.class);
    }

    @Bean(name = "comunicacionesVFDAO")
    @RequestScope
    public ComunicacionesVFMapper createComunicacionesVFDAO() {
        return getMapper(ComunicacionesVFMapper.class);
    }

    @Bean(name = "eventosVFDAO")
    @RequestScope
    public EventosVFMapper createEventosVFDAO() {
        return getMapper(EventosVFMapper.class);
    }

    @Bean(name = "excepcionesVFDAO")
    @RequestScope
    public ExcepcionesVFMapper createExcepcionessVFDAO() {
        return getMapper(ExcepcionesVFMapper.class);
    }

    @Bean(name = "clientesDescuentosBIDAO")
    @RequestScope
    public ClientesDescuentosBIMapper createClientesDescuentosBIDAO() {
        return getMapper(ClientesDescuentosBIMapper.class);
    }

    // ================================
    // Clientes
    // ================================

    @Bean(name = "parlemPimServiciosPRDAO")
    @RequestScope
    public ParlemPimServiciosPRMapper createParlemPimServiciosPRDAO() {
        return getMapper(ParlemPimServiciosPRMapper.class);
    }

    @Bean(name = "parlemCatalogPRDAO")
    @RequestScope
    public ParlemCatalogPRMapper createParlemCatalogPRDAO() {
        return getMapper(ParlemCatalogPRMapper.class);
    }
}
