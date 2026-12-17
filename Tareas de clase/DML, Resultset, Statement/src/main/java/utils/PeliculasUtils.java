package utils;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import javax.swing.JOptionPane;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

public class PeliculasUtils {

	// columnas de film, en el mismo orden que los campos del formulario
	private static final String[] COLUMNAS = { "film_id", "title", "description", "release_year", "language_id",
			"rental_duration", "rental_rate", "length", "replacement_cost", "rating" };

	private static ResultSet peliculas;
	private static boolean modoNuevo = false;


	/*
	 * METODO obtenerPeliculas
	 * - Devuelve UN solo ResultSet con TODAS las peliculas
	 * - SCROLL_INSENSITIVE --> nos podemos mover hacia delante y hacia atras (first, next, previous, last)
	 * - CONCUR_UPDATABLE   --> podemos modificar e insertar filas desde el propio ResultSet
	 * */
	public static ResultSet obtenerPeliculas() throws SQLException {

		String sql = "SELECT film_id, title, description, release_year, language_id, "
				+ "rental_duration, rental_rate, length, replacement_cost, rating "
				+ "FROM film ORDER BY film_id";

		Statement st = ConexionBD.getConexion().createStatement(
				ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_UPDATABLE);

		return st.executeQuery(sql);
	}


	/*
	 * METODO obtenerActores
	 * - Devuelve un ResultSet con los actores de una pelicula (id, nombre, apellidos)
	 * - Tabla actor unida con film_actor
	 * */
	public static ResultSet obtenerActores(int idPelicula) throws SQLException {

		String sql = "SELECT a.actor_id, a.first_name, a.last_name "
				+ "FROM actor a JOIN film_actor fa ON a.actor_id = fa.actor_id "
				+ "WHERE fa.film_id = ? ORDER BY a.actor_id";

		PreparedStatement ps = ConexionBD.getConexion().prepareStatement(sql);
		ps.setInt(1, idPelicula);

		return ps.executeQuery();
	}


	public static void cargarPeliculas(JTextField[] campos, DefaultTableModel actores) {

		try {
			peliculas = obtenerPeliculas();
			peliculas.first();
			mostrarPelicula(campos, actores);

		} catch (SQLException e) {
			mostrarError(e.getMessage());
			System.exit(1);
		}
	}

	public static void primero(JTextField[] campos, DefaultTableModel actores) {

		try {
			peliculas.first();
			mostrarPelicula(campos, actores);

		} catch (SQLException e) {
			mostrarError(e.getMessage());
		}
	}

	public static void anterior(JTextField[] campos, DefaultTableModel actores) {

		try {
			if (!peliculas.isFirst()) {
				peliculas.previous();
				mostrarPelicula(campos, actores);
			}
		} catch (SQLException e) {
			mostrarError(e.getMessage());
		}
	}

	public static void siguiente(JTextField[] campos, DefaultTableModel actores) {

		try {
			if (!peliculas.isLast()) {
				peliculas.next();
				mostrarPelicula(campos, actores);
			}
		} catch (SQLException e) {
			mostrarError(e.getMessage());
		}
	}

	public static void ultimo(JTextField[] campos, DefaultTableModel actores) {

		try {
			peliculas.last();
			mostrarPelicula(campos, actores);

		} catch (SQLException e) {
			mostrarError(e.getMessage());
		}
	}

	public static void nuevo(JTextField[] campos, DefaultTableModel actores) {

		for (JTextField campo : campos) {
			campo.setText("");
		}

		actores.setRowCount(0);
		modoNuevo = true;
	}

	public static void guardar(JTextField[] campos, DefaultTableModel actores) {

		try {

			if (modoNuevo) {
				peliculas.moveToInsertRow();
			}

			// desde 1: el id (campo 0) lo pone la base de datos
			for (int i = 1; i < COLUMNAS.length; i++) {

				String texto = campos[i].getText().trim();

				if (!texto.isEmpty()) {
					peliculas.updateString(COLUMNAS[i], texto);
				} else if (!modoNuevo) {
					peliculas.updateNull(COLUMNAS[i]);
				}
			}

			if (modoNuevo) {
				peliculas.insertRow();
				peliculas.getStatement().close();
				peliculas = obtenerPeliculas();
				peliculas.last();

			} else {
				peliculas.updateRow();
			}

			mostrarPelicula(campos, actores);

		} catch (SQLException e) {

			try {
				peliculas.moveToCurrentRow();
				peliculas.cancelRowUpdates();
			} catch (SQLException e2) {
			}

			mostrarError(e.getMessage());
		}
	}


	private static void mostrarPelicula(JTextField[] campos, DefaultTableModel actores) throws SQLException {

		for (int i = 0; i < COLUMNAS.length; i++) {

			String valor = peliculas.getString(COLUMNAS[i]);

			campos[i].setText(valor == null ? "" : valor);
		}

		// release_year puede llegar como "2006-01-01": nos quedamos con el anio
		String anio = campos[3].getText();

		if (anio.length() > 4) {
			campos[3].setText(anio.substring(0, 4));
		}

		actores.setRowCount(0);

		ResultSet rs = obtenerActores(peliculas.getInt("film_id"));

		while (rs.next()) {
			actores.addRow(new Object[] { rs.getInt(1), rs.getString(2), rs.getString(3) });
		}

		rs.getStatement().close();
		modoNuevo = false;
	}

	private static void mostrarError(String mensaje) {

		JOptionPane.showMessageDialog(null, mensaje, "Error", JOptionPane.ERROR_MESSAGE);
	}
}