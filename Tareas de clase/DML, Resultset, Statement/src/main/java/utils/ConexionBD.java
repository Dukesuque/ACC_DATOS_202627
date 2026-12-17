package utils;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionBD {

	// datos de la conexion: CAMBIAR si tu MySQL tiene otro usuario o contrasenia
	private static final String URL = "jdbc:mysql://localhost:3306/sakila";
	private static final String USUARIO = "root";
	private static final String CLAVE = "3777";

	// usamos una sola conexion para toda la aplicacion
	private static Connection conexion = null;

	/*
	 * METODO getConexion
	 * - Si todavia no hay conexion (o se cerro), la abrimos
	 * - Si ya hay una abierta, devolvemos esa misma
	 * */
	public static Connection getConexion() throws SQLException {

		if (conexion == null || conexion.isClosed()) {
			conexion = DriverManager.getConnection(URL, USUARIO, CLAVE);
		}

		return conexion;
	}

	/*
	 * METODO cerrar
	 * - Se llama al cerrar la ventana
	 * */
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
