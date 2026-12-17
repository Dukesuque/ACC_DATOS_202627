package dao;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.Locale;

import conexion.DataBaseConnection;
import models.Producto;

public class DaoImplement implements dao {

	// 1. Crear la tabla y copiar los productos descatalogados
	@Override
	public void crearTablaProductoNoVentas() throws SQLException {
		String sqlCrear = "CREATE TABLE ProductosNoVenta LIKE productos";
		String sqlRellenar = "INSERT INTO ProductosNoVenta " + "SELECT * FROM productos WHERE suspendido = ?";

		try (Connection conn = DataBaseConnection.connect()) {
			if (conn == null) {
				throw new SQLException("Could not connect to the database.");
			}

			try (PreparedStatement ptCrear = conn.prepareStatement(sqlCrear)) {
				ptCrear.executeUpdate();
			}

			try (PreparedStatement ptRellenar = conn.prepareStatement(sqlRellenar)) {
				ptRellenar.setInt(1, 1);
				int filasCopiadas = ptRellenar.executeUpdate();
				System.out.println("Rows copied: " + filasCopiadas);
			}
		}
	}

	// 2. Cargar productos desde CSV
	@Override
	public void cargarProductos(String archivo) throws IOException, SQLException {
		if (!archivo.endsWith(".csv")) {
			throw new IOException("Expected a .csv file.");
		}

		ArrayList<Producto> lista = leerCsv(archivo);
		String sql = "INSERT INTO productos " + "(Nombre, IdProveedor, Categoria, PrecioUnidad) VALUES (?, ?, ?, ?)";

		insertarLotes(lista, sql);
	}

	// 3. Exportar productos activos de una categoria
	@Override
	public void productosToFichero(String categoria, boolean texto) throws SQLException, IOException {

		String sql = "SELECT p.Nombre, p.IdProveedor, p.Categoria, p.PrecioUnidad "
				+ "FROM productos p JOIN categorias c ON p.Categoria = c.id "
				+ "WHERE c.categoria = ? AND p.suspendido = 0";

		ArrayList<Producto> lista = new ArrayList<>();

		try (Connection conn = DataBaseConnection.connect()) {
			if (conn == null) {
				throw new SQLException("Could not connect to the database.");
			}

			try (PreparedStatement st = conn.prepareStatement(sql)) {
				st.setString(1, categoria);

				try (ResultSet rs = st.executeQuery()) {
					while (rs.next()) {
						Producto producto = new Producto();

						producto.setNombre(rs.getString("Nombre"));
						producto.setIdProveedor(rs.getObject("IdProveedor", Integer.class));
						producto.setIdCategoria(rs.getObject("Categoria", Integer.class));
						producto.setPrecioUnidad(rs.getBigDecimal("PrecioUnidad"));

						lista.add(producto);
					}
				}
			}
		}

		String nombreBase = "productos_cat_" + categoria.trim().toLowerCase(Locale.ROOT).replaceAll("\\s+", "_");

		if (texto) {
			escribirProductosCsv(lista, nombreBase + ".csv");
		} else {
			escribirProductosBinario(lista, nombreBase + ".dat");
		}
	}

	// 4. Cargar el DAT en ProductosNoVenta
	@Override
	public void cargarProductosBin(String archivo) throws IOException, ClassNotFoundException, SQLException {

		if (!archivo.endsWith(".dat")) {
			throw new IOException("Expected a .dat file.");
		}

		ArrayList<Producto> lista = leerBinario(archivo);
		String sql = "INSERT INTO ProductosNoVenta "
				+ "(Nombre, IdProveedor, Categoria, PrecioUnidad) VALUES (?, ?, ?, ?)";

		insertarLotes(lista, sql);
	}

	// Metodos de apoyo

	private static ArrayList<Producto> leerCsv(String archivo) throws IOException {
		ArrayList<Producto> lista = new ArrayList<>();

		try (BufferedReader lector = new BufferedReader(new FileReader(archivo))) {
			lector.readLine(); // Skip header
			String linea;

			while ((linea = lector.readLine()) != null) {
				String[] campos = linea.split(";", -1);

				Producto producto = new Producto();
				producto.setNombre(campos[0]);
				producto.setIdProveedor(Integer.parseInt(campos[1]));
				producto.setIdCategoria(Integer.parseInt(campos[2]));
				producto.setPrecioUnidad(new BigDecimal(campos[3]));

				lista.add(producto);
			}
		}

		return lista;
	}

	private static void escribirProductosCsv(ArrayList<Producto> lista, String archivo) throws IOException {

		try (BufferedWriter escritor = new BufferedWriter(new FileWriter(archivo))) {
			escritor.write("nombre;idProveedor;idCategoria;precioUnidad");
			escritor.newLine();

			for (Producto producto : lista) {
				String linea = producto.getNombre() + ";" + producto.getIdProveedor() + ";" + producto.getIdCategoria()
						+ ";" + producto.getPrecioUnidad();

				escritor.write(linea);
				escritor.newLine();
			}
		}
	}

	private static void escribirProductosBinario(ArrayList<Producto> lista, String archivo) throws IOException {

		try (ObjectOutputStream escritor = new ObjectOutputStream(new FileOutputStream(archivo))) {
			escritor.writeObject(lista);
		}
	}

	@SuppressWarnings("unchecked")
	private static ArrayList<Producto> leerBinario(String archivo) throws IOException, ClassNotFoundException {

		try (ObjectInputStream lector = new ObjectInputStream(new FileInputStream(archivo))) {
			return (ArrayList<Producto>) lector.readObject();
		}
	}

	private static void insertarLotes(ArrayList<Producto> lista, String sql) throws SQLException {

		try (Connection conn = DataBaseConnection.connect()) {
			if (conn == null) {
				throw new SQLException("Could not connect to the database.");
			}

			conn.setAutoCommit(false);

			try {
				try (PreparedStatement st = conn.prepareStatement(sql)) {
					int pendientes = 0;

					for (Producto producto : lista) {
						st.setString(1, producto.getNombre());
						st.setObject(2, producto.getIdProveedor(), Types.INTEGER);
						st.setObject(3, producto.getIdCategoria(), Types.INTEGER);
						st.setBigDecimal(4, producto.getPrecioUnidad());

						st.addBatch();
						pendientes++;

						if (pendientes == 10) {
							st.executeBatch();
							pendientes = 0;
						}
					}

					if (pendientes > 0) {
						st.executeBatch();
					}
				}

				conn.commit();
			} catch (SQLException | RuntimeException e) {
				try {
					conn.rollback();
				} catch (SQLException errorRollback) {
					e.addSuppressed(errorRollback);
				}
				throw e;
			}
		}
	}
}