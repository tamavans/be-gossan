package es.gossan.be.system.business;

import java.sql.Connection;

public interface ISystemConnectionBusiness {

    public enum CLIENT_INFO {
        SYSTEM_GOSSAN, INFORMES, QUERYS
    };

    // Recupera la conexión del datasources
    Connection getAppConnectionDataSource();

    // ojo crea una conexión nueva
    Connection getAppConnection(CLIENT_INFO clientInfor);

    // peligro! conexión nueva como system
    Connection getSystemConnection();
}
