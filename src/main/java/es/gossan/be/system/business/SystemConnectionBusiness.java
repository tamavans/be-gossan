package es.gossan.be.system.business;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

import javax.sql.DataSource;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import com.mchange.v2.c3p0.ComboPooledDataSource;

import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.system.param.business.IParamGSBusiness;
import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.app.gs.param.ParamGSDTO;
import es.gossan.common.dto.system.PoolStateDTO;

@Component("systemConnectionBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class SystemConnectionBusiness implements ISystemConnectionBusiness {

    private static final Logger logger = LoggerFactory.getLogger(SystemConnectionBusiness.class);

    @Autowired
    private IParamGSBusiness paramGSBusiness;
    @Autowired
    @Qualifier("dataSource")
    private DataSource dataSoruce;

    @Override
    public Connection getAppConnectionDataSource() {
        try {
            return dataSoruce.getConnection();
        } catch (SQLException e) {
            logger.error(e.getMessage(), e);
        }
        return null;
    }

    @Override
    public Connection getAppConnection(CLIENT_INFO o) {
        ParamGSDTO param = null;
        Connection conn = null;
        try {
            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.URL_CONN_APP);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                conn = DriverManager.getConnection(param.getValor());

                Statement statement = null;
                try {
                    statement = conn.createStatement();
                    statement.addBatch("alter session set nls_comp=linguistic");
                    statement.addBatch("alter session set nls_sort=binary_ai");
                    statement.addBatch("ALTER SESSION SET CURRENT_SCHEMA=" + conn.getMetaData().getUserName());
                    statement.addBatch("call DBMS_APPLICATION_INFO.SET_CLIENT_INFO('" + o.name() + "')");
                    statement.executeBatch();
                } catch (SQLException e) {
                    logger.error("###########> Alter session failed!!! <###########", e);
                } finally {
                    if (statement != null) {
                        try {
                            statement.close();
                        } catch (SQLException e) {
                            logger.error("###########> Alter session failed in CLOSE !!! <###########", e);
                        }

                    }
                }
            }
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }
        return conn;
    }

    @Override
    public Connection getSystemConnection() {
        ParamGSDTO param = null;
        Connection conn = null;
        try {
            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.URL_CONN_SYSTEM);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                conn = DriverManager.getConnection(param.getValor());

                if (conn != null) {
                    Statement statement = null;
                    try {
                        statement = conn.createStatement();
                        statement.addBatch("alter session set nls_comp=linguistic");
                        statement.addBatch("alter session set nls_sort=binary_ai");
                        statement.addBatch("ALTER SESSION SET CURRENT_SCHEMA=" + conn.getMetaData().getUserName());
                        statement.addBatch("call DBMS_APPLICATION_INFO.SET_CLIENT_INFO('" + CLIENT_INFO.SYSTEM_GOSSAN.name() + "')");
                        statement.executeBatch();
                    } catch (SQLException e) {
                        logger.error("###########> Alter session failed!!! <###########", e);
                    } finally {
                        if (statement != null) {
                            try {
                                statement.close();
                            } catch (SQLException e) {
                                logger.error("###########> Alter session failed in CLOSE !!! <###########", e);
                            }

                        }
                    }
                }
            }
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }
        return conn;
    }

    public PoolStateDTO getPoolSate() {
        ComboPooledDataSource pool = (ComboPooledDataSource) dataSoruce;
        try {
            return new PoolStateDTO(pool.getDataSourceName(),

                    pool.getDriverClass(),

                    pool.getDescription(),

                    pool.getInitialPoolSize(),

                    pool.getMaxPoolSize(),

                    pool.getNumConnectionsAllUsers(),

                    pool.getNumBusyConnectionsAllUsers(),

                    pool.getNumUnclosedOrphanedConnectionsAllUsers(),

                    pool.getNumIdleConnectionsAllUsers(),

                    pool.getNumThreadsAwaitingCheckoutDefaultUser(),

                    pool.getThreadPoolSize(),

                    pool.getThreadPoolNumActiveThreads(),

                    pool.getThreadPoolNumIdleThreads(),

                    pool.getThreadPoolNumTasksPending());
        } catch (SQLException e) {
            logger.error(e.getMessage(), e);
        }

        return null;

    }

}
