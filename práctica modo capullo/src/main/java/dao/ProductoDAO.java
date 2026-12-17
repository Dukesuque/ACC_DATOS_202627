package dao;

import conexion.Conexion;
import model.Producto;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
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

    // Ejercicio 2. Importar productos desde un CSV con lotes de 10.
    public int importarProductos(File fichero) throws IOException, SQLException {
        if (fichero == null || !fichero.exists()) {
            throw new IOException("El fichero no existe");
        }
        if (!fichero.isFile() || !fichero.canRead()) {
            throw new IOException("El fichero no se puede leer");
        }
        if (!fichero.getName().toLowerCase(Locale.ROOT).endsWith(".csv")) {
            throw new IOException("La extension debe ser .csv");
        }

        String sql = "INSERT INTO producto (nombre, precio, stock, id_categoria) VALUES (?, ?, ?, ?)";
        int contador = 0;

        try (Connection conn = Conexion.getConexion()) {
            conn.setAutoCommit(false);

            try {
                try (BufferedReader lector = new BufferedReader(new FileReader(fichero, StandardCharsets.UTF_8));
                     PreparedStatement st = conn.prepareStatement(sql)) {
                    if (lector.readLine() == null) {
                        throw new IOException("El CSV no tiene cabecera");
                    }
                    String linea;

                    while ((linea = lector.readLine()) != null) {
                        String[] campos = linea.split(";", -1);
                        if (campos.length != 4) {
                            throw new IOException("Se esperan cuatro campos");
                        }

                        if (campos[0].trim().isEmpty()) {
                            throw new IOException("El nombre es obligatorio");
                        }

                        st.setString(1, campos[0].trim());
                        st.setBigDecimal(2, new BigDecimal(campos[1].trim()));
                        st.setInt(3, Integer.parseInt(campos[2].trim()));
                        st.setInt(4, Integer.parseInt(campos[3].trim()));

                        st.addBatch();
                        contador++;

                        if (contador % 10 == 0) {
                            st.executeBatch();
                            st.clearBatch();
                        }
                    }

                    // Ejecutar el ultimo lote si no tiene diez productos.
                    if (contador % 10 != 0) {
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
    // Ejercicio 3. Exportar productos con existencias de una categoria.
    public File exportarCategoria(String categoria, boolean texto) throws SQLException, IOException {
        String sqlCategoria = "SELECT id_categoria FROM categoria WHERE nombre = ?";
        String sql = "SELECT p.* FROM producto p JOIN categoria c ON p.id_categoria = c.id_categoria "
                + "WHERE c.nombre = ? AND p.stock > 0 ORDER BY p.id_producto";

        ArrayList<Producto> lista = new ArrayList<>();

        try (Connection conn = Conexion.getConexion()) {
            try (PreparedStatement st = conn.prepareStatement(sqlCategoria)) {
                st.setString(1, categoria);
                try (ResultSet rs = st.executeQuery()) {
                    if (!rs.next()) {
                        throw new SQLException("La categoria no existe");
                    }
                }
            }

            try (PreparedStatement st = conn.prepareStatement(sql)) {
                st.setString(1, categoria);

                try (ResultSet rs = st.executeQuery()) {
                    while (rs.next()) {
                        lista.add(leerProducto(rs));
                    }
                }
            }
        }

        String nombre = categoria.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9_-]+", "_");
        File carpeta = new File("ficheros");
        Files.createDirectories(carpeta.toPath());
        File fichero = new File(carpeta, "catalogo_" + nombre + (texto ? ".csv" : ".dat"));

        if (texto) {
            try (BufferedWriter escritor = Files.newBufferedWriter(fichero.toPath(), StandardCharsets.UTF_8)) {
                escritor.write("id;nombre;precio;stock;id_categoria");
                escritor.newLine();

                for (Producto p : lista) {
                    // Escapar comillas, separadores y saltos de linea del nombre.
                    String campo = "\"" + p.getNombre().replace("\"", "\"\"") + "\"";
                    escritor.write(p.getId() + ";" + campo + ";" + p.getPrecio()
                            + ";" + p.getStock() + ";" + p.getIdCategoria());
                    escritor.newLine();
                }
            }
        } else {
            try (ObjectOutputStream escritor = new ObjectOutputStream(new FileOutputStream(fichero))) {
                escritor.writeInt(lista.size());
                for (Producto p : lista) {
                    escritor.writeObject(p);
                }
            }
        }

        return fichero;
    }

    // Ejercicio 4. Importar el DAT a una tabla de copia, manteniendo el id.
    public int importarProductosBin(File fichero) throws IOException, ClassNotFoundException, SQLException {
        if (fichero == null || !fichero.isFile() || !fichero.canRead()
                || !fichero.getName().toLowerCase(Locale.ROOT).endsWith(".dat")) {
            throw new IOException("El fichero tiene que ser un DAT legible");
        }

        String sqlCrear = "CREATE TABLE IF NOT EXISTS producto_importado LIKE producto";
        String sql = "INSERT INTO producto_importado (id_producto, nombre, precio, stock, id_categoria) "
                + "VALUES (?, ?, ?, ?, ?)";
        int contador = 0;

        try (Connection conn = Conexion.getConexion()) {
            // Crear la tabla antes de la transaccion (MySQL confirma las sentencias DDL).
            try (Statement st = conn.createStatement()) {
                st.executeUpdate(sqlCrear);
            }

            conn.setAutoCommit(false);

            try {
                try (ObjectInputStream lector = new ObjectInputStream(new FileInputStream(fichero));
                     PreparedStatement st = conn.prepareStatement(sql)) {
                    int cantidad = lector.readInt();

                    if (cantidad < 0) {
                        throw new IOException("Numero de productos incorrecto");
                    }

                    for (int i = 0; i < cantidad; i++) {
                        Producto p = (Producto) lector.readObject();

                        st.setInt(1, p.getId());
                        st.setString(2, p.getNombre());
                        st.setBigDecimal(3, p.getPrecio());
                        st.setInt(4, p.getStock());
                        st.setInt(5, p.getIdCategoria());

                        st.addBatch();
                        contador++;

                        if (contador % 10 == 0) {
                            st.executeBatch();
                            st.clearBatch();
                        }
                    }

                    if (contador % 10 != 0) {
                        st.executeBatch();
                    }
                }

                conn.commit();
            } catch (IOException | ClassNotFoundException | SQLException | RuntimeException e) {
                conn.rollback();
                throw e;
            }
        }

        return contador;
    }
}
