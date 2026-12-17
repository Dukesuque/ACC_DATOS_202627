package dao;

import conexion.Conexion;
import model.Producto;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.sql.*;
import java.util.ArrayList;
import java.util.Locale;

public class ProductoDAO {

    private static final ProductoDAO instance = new ProductoDAO();

    private ProductoDAO() {
    }

    public static ProductoDAO getInstance() {
        return instance;
    }

    public int insertar(Producto producto) throws SQLException {
        String sql = "INSERT INTO producto (nombre, precio, stock, id_categoria) VALUES (?, ?, ?, ?)";
        try (Connection conn = Conexion.getConexion();
             PreparedStatement st = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            st.setString(1, producto.getNombre());
            st.setBigDecimal(2, producto.getPrecio());
            st.setInt(3, producto.getStock());
            st.setInt(4, producto.getIdCategoria());
            st.executeUpdate();

            try (ResultSet rs = st.getGeneratedKeys()) {
                if (rs.next()) {
                    producto.setId(rs.getInt(1));
                    return producto.getId();
                }
            }
            throw new SQLException("No se obtuvo el id del producto");
        }
    }

    public boolean actualizar(Producto producto) throws SQLException {
        String sql = "UPDATE producto SET nombre = ?, precio = ?, stock = ?, id_categoria = ? WHERE id_producto = ?";
        try (Connection conn = Conexion.getConexion();
             PreparedStatement st = conn.prepareStatement(sql)) {
            st.setString(1, producto.getNombre());
            st.setBigDecimal(2, producto.getPrecio());
            st.setInt(3, producto.getStock());
            st.setInt(4, producto.getIdCategoria());
            st.setInt(5, producto.getId());
            return st.executeUpdate() == 1;
        }
    }

    public boolean eliminar(int id) throws SQLException {
        String sql = "DELETE FROM producto WHERE id_producto = ?";
        try (Connection conn = Conexion.getConexion();
             PreparedStatement st = conn.prepareStatement(sql)) {
            st.setInt(1, id);
            return st.executeUpdate() == 1;
        }
    }

    public Producto buscarPorId(int id) throws SQLException {
        String sql = "SELECT * FROM producto WHERE id_producto = ?";
        try (Connection conn = Conexion.getConexion();
             PreparedStatement st = conn.prepareStatement(sql)) {
            st.setInt(1, id);

            try (ResultSet rs = st.executeQuery()) {
                if (rs.next()) {
                    return leerProducto(rs);
                }
            }
        }
        return null;
    }

    public ArrayList<Producto> listar() throws SQLException {
        ArrayList<Producto> lista = new ArrayList<>();
        String sql = "SELECT * FROM producto ORDER BY id_producto";

        try (Connection conn = Conexion.getConexion();
             PreparedStatement st = conn.prepareStatement(sql);
             ResultSet rs = st.executeQuery()) {
            while (rs.next()) {
                lista.add(leerProducto(rs));
            }
        }

        return lista;
    }

    private Producto leerProducto(ResultSet rs) throws SQLException {
        return new Producto(rs.getInt("id_producto"), rs.getString("nombre"),
                rs.getBigDecimal("precio"), rs.getInt("stock"), rs.getInt("id_categoria"));
    }

    // Ejercicio 1. Guardar una copia de los productos que necesitan reposicion.
    public int crearTablaReposicion() throws SQLException {
        String borrar = "DROP TABLE IF EXISTS producto_reposicion";
        String crear = "CREATE TABLE producto_reposicion LIKE producto";
        String copiar = "INSERT INTO producto_reposicion SELECT * FROM producto WHERE stock < 5";

        try (Connection conn = Conexion.getConexion();
             Statement st = conn.createStatement()) {
            st.executeUpdate(borrar);
            st.executeUpdate(crear);
            return st.executeUpdate(copiar);
        }
    }

    // Ejercicio 2. Importar productos desde un CSV con lotes de 5.
    public int importarProductos(File fichero) throws IOException, SQLException {
        if (fichero == null || !fichero.isFile() || !fichero.canRead()
                || !fichero.getName().toLowerCase(Locale.ROOT).endsWith(".csv")) {
            throw new IOException("El fichero tiene que ser un CSV legible");
        }

        String sql = "INSERT INTO producto (nombre, precio, stock, id_categoria) VALUES (?, ?, ?, ?)";
        int contador = 0;

        try (Connection conn = Conexion.getConexion()) {
            conn.setAutoCommit(false);

            try {
                try (BufferedReader lector = new BufferedReader(new FileReader(fichero, StandardCharsets.UTF_8));
                     PreparedStatement st = conn.prepareStatement(sql)) {
                    lector.readLine(); // Saltar cabecera.
                    String linea;

                    while ((linea = lector.readLine()) != null) {
                        String[] campos = linea.split(";", -1);
                        if (campos.length != 4) {
                            throw new IOException("Se esperan cuatro campos");
                        }

                        st.setString(1, campos[0].trim());
                        st.setBigDecimal(2, new BigDecimal(campos[1].trim()));
                        st.setInt(3, Integer.parseInt(campos[2].trim()));
                        st.setInt(4, Integer.parseInt(campos[3].trim()));

                        st.addBatch();
                        contador++;

                        if (contador % 5 == 0) {
                            st.executeBatch();
                            st.clearBatch();
                        }
                    }

                    // Ejecutar el ultimo lote si no tiene cinco productos.
                    if (contador % 5 != 0) {
                        st.executeBatch();
                    }
                }

                conn.commit();
            } catch (NumberFormatException e) {
                conn.rollback();
                throw new IOException("Dato numerico incorrecto", e);
            } catch (SQLException | IOException | RuntimeException e) {
                conn.rollback();
                throw e;
            }
        }

        return contador;
    }
}
