package es.gossan.be.config.conn;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.mchange.v2.c3p0.AbstractConnectionCustomizer;

/**
 * Personalizamos la conexión para añadir case insensitive
 * 
 * @author jmsanchezmartagon
 * 
 */
public class PoolConfig extends AbstractConnectionCustomizer {
    private static Logger msLogger = LoggerFactory.getLogger(PoolConfig.class);

    public void onAcquire(Connection c, String pdsIdt) {
        Statement statement = null;
        try {
            statement = c.createStatement();
            statement.addBatch("alter session set nls_comp=linguistic");
            statement.addBatch("alter session set nls_sort=binary_ai");
            statement.addBatch("ALTER SESSION SET CURRENT_SCHEMA=" + c.getMetaData().getUserName());
            statement.addBatch("call DBMS_APPLICATION_INFO.SET_CLIENT_INFO('BE_GOSSAN')");
            statement.executeBatch();
        } catch (SQLException e) {
            msLogger.error("###########> Alter session failed!!! <###########", e);
        } finally {
            if (statement != null) {
                try {
                    statement.close();
                } catch (SQLException e) {
                    msLogger.error("###########> Alter session failed in CLOSE !!! <###########", e);
                }

            }
        }
    }
}
