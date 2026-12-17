package utils;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionBD {

	// CAMBIAR el usuario y la clave por los vuestros
	private static final String URL = "jdbc:mysql://localhost:3306/bd_neptuno2";
	private static final String USUARIO = "root";
	private static final String CLAVE = "3777";

	private static Connection conexion = null;

	public static Connection getConexion() throws SQLException {

		if (conexion == null || conexion.isClosed()) {
			conexion = DriverManager.getConnection(URL, USUARIO, CLAVE);
		}

		return conexion;
	}

	public static void cerrar() {

		try {
			if (conexion != null && !conexion.isClosed()) {
				conexion.close();
			}
		} catch (SQLException e) {
			System.out.println("Error al cerrar la conexion: " + e.getMessage());
		}
	}
}