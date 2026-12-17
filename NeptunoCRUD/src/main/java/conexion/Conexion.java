package conexion;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/** Una conexión nueva por operación. Quien la obtiene debe cerrarla. */
public final class Conexion {
    private Conexion() {}

    public static Connection getConexion() throws SQLException {
        Properties p = new Properties();
        try (InputStream in = Conexion.class.getResourceAsStream("/bd.properties")) {
            if (in == null) throw new SQLException("Falta bd.properties en src/main/resources.");
            p.load(in);
        } catch (IOException e) {
            throw new SQLException("No se pudo leer bd.properties.", e);
        }
        // El driver JDBC se registra automáticamente al estar en el classpath.
        return DriverManager.getConnection(p.getProperty("url"),
                p.getProperty("usuario"), p.getProperty("password"));
    }
}
