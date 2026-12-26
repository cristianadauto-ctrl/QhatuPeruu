package pe.qhatu.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** Abre conexiones con los datos que vienen de las variables de entorno. */
public final class ConexionDB {

    private static final String URL = "jdbc:mysql://" + entorno("DB_HOST", "localhost")
            + ":" + entorno("DB_PUERTO", "3306")
            + "/" + entorno("DB_NOMBRE", "QhatuPERU")
            + "?useSSL=" + entorno("DB_SSL", "false")
            + "&allowPublicKeyRetrieval=true&characterEncoding=UTF-8";

    private static final String USUARIO = entorno("DB_USUARIO", "qhatu");
    private static final String CLAVE = entorno("DB_CLAVE", "");

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    private ConexionDB() {
    }

    public static Connection obtenerConexion() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CLAVE);
    }

    private static String entorno(String nombre, String porDefecto) {
        String valor = System.getenv(nombre);
        return valor == null || valor.isBlank() ? porDefecto : valor;
    }
}
