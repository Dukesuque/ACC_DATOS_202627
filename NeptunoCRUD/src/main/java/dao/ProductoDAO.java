package dao;

import conexion.Conexion;
import modelo.Producto;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectOutputStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.sql.*;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ProductoDAO {
    private static final ProductoDAO INSTANCE = new ProductoDAO();
    private ProductoDAO() {}

    public static ProductoDAO getInstance() { return INSTANCE; }

    // Convierte la fila actual de un ResultSet en un objeto del modelo.
    private Producto mapear(ResultSet rs) throws SQLException {
        return new Producto(
                rs.getObject("id", Integer.class),
                rs.getString("producto"),
                rs.getObject("proveedor_id", Integer.class),
                rs.getObject("categoria_id", Integer.class),
                rs.getString("cantidad_por_unidad"),
                rs.getBigDecimal("precio_unidad"),
                rs.getObject("unidades_existencia", Integer.class),
                rs.getObject("unidades_pedido", Integer.class),
                rs.getObject("nivel_nuevo_pedido", Integer.class),
                rs.getBoolean("suspendido"));
    }

    public int insertar(Producto obj) throws SQLException {
        String sql = "INSERT INTO productos (producto, proveedor_id, categoria_id, cantidad_por_unidad, precio_unidad, unidades_existencia, unidades_pedido, nivel_nuevo_pedido, suspendido) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, obj.getProducto());
            ps.setObject(2, obj.getProveedorId(), Types.INTEGER);
            ps.setObject(3, obj.getCategoriaId(), Types.INTEGER);
            ps.setString(4, obj.getCantidadPorUnidad());
            ps.setBigDecimal(5, obj.getPrecioUnidad());
            ps.setObject(6, obj.getUnidadesExistencia(), Types.SMALLINT);
            ps.setObject(7, obj.getUnidadesPedido(), Types.SMALLINT);
            ps.setObject(8, obj.getNivelNuevoPedido(), Types.INTEGER);
            ps.setBoolean(9, obj.isSuspendido());
            ps.executeUpdate();
            try (ResultSet claves = ps.getGeneratedKeys()) {
                if (!claves.next()) throw new SQLException("No se obtuvo el identificador generado.");
                int id = claves.getInt(1);
                obj.setId(id);
                return id;
            }
        }
    }

    public boolean actualizar(Producto obj) throws SQLException {
        String sql = "UPDATE productos SET producto = ?, proveedor_id = ?, categoria_id = ?, cantidad_por_unidad = ?, precio_unidad = ?, unidades_existencia = ?, unidades_pedido = ?, nivel_nuevo_pedido = ?, suspendido = ? WHERE id = ?";
        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, obj.getProducto());
            ps.setObject(2, obj.getProveedorId(), Types.INTEGER);
            ps.setObject(3, obj.getCategoriaId(), Types.INTEGER);
            ps.setString(4, obj.getCantidadPorUnidad());
            ps.setBigDecimal(5, obj.getPrecioUnidad());
            ps.setObject(6, obj.getUnidadesExistencia(), Types.SMALLINT);
            ps.setObject(7, obj.getUnidadesPedido(), Types.SMALLINT);
            ps.setObject(8, obj.getNivelNuevoPedido(), Types.INTEGER);
            ps.setBoolean(9, obj.isSuspendido());
            ps.setObject(10, obj.getId(), Types.INTEGER);
            return ps.executeUpdate() == 1;
        }
    }

    public Producto buscarPorId(int id) throws SQLException {
        String sql = "SELECT id, producto, proveedor_id, categoria_id, cantidad_por_unidad, precio_unidad, unidades_existencia, unidades_pedido, nivel_nuevo_pedido, suspendido FROM productos WHERE id = ?";
        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    public List<Producto> listar() throws SQLException {
        String sql = "SELECT id, producto, proveedor_id, categoria_id, cantidad_por_unidad, precio_unidad, unidades_existencia, unidades_pedido, nivel_nuevo_pedido, suspendido FROM productos ORDER BY id";
        List<Producto> lista = new ArrayList<>();
        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(mapear(rs));
        }
        return lista;
    }

    public boolean eliminar(int id) throws SQLException {
        String sql = "DELETE FROM productos WHERE id = ?";
        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() == 1;
        }
    }

    // 1. Crear la tabla con la misma estructura y copiar los suspendidos.
    public int crearTablaProductosNoVenta() throws SQLException {
        String sqlBorrar = "DROP TABLE IF EXISTS ProductosNoVenta";
        String sqlCrear = "CREATE TABLE ProductosNoVenta LIKE productos";
        String sqlRellenar = "INSERT INTO ProductosNoVenta SELECT * FROM productos WHERE suspendido <> 0";

        try (Connection conn = Conexion.getConexion();
             Statement st = conn.createStatement()) {
            st.executeUpdate(sqlBorrar);
            st.executeUpdate(sqlCrear);
            return st.executeUpdate(sqlRellenar);
        }
    }

    // 2. Cargar los productos desde CSV en lotes de 10.
    public int cargarProductos(String ruta) throws IOException, SQLException {
        File fichero = ruta == null ? null : new File(ruta);
        if (fichero == null || !fichero.isFile() || !fichero.canRead()
                || !fichero.getName().toLowerCase(Locale.ROOT).endsWith(".csv")) {
            throw new IOException("Debe indicar un fichero CSV existente y legible.");
        }

        String sql = "INSERT INTO productos (producto, proveedor_id, categoria_id, cantidad_por_unidad, "
                + "precio_unidad, unidades_existencia, unidades_pedido, nivel_nuevo_pedido, suspendido) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = Conexion.getConexion()) {
            conn.setAutoCommit(false);
            int pendientes = 0;
            int insertados = 0;
            int numeroLinea = 1;

            // Una unica transaccion para todo el fichero, incluidos los lotes anteriores.
            try {
                try (BufferedReader lector = Files.newBufferedReader(fichero.toPath(), StandardCharsets.UTF_8);
                     PreparedStatement st = conn.prepareStatement(sql)) {

                    if (lector.readLine() == null) {
                        throw new IOException("El CSV no tiene cabecera.");
                    }

                    String linea;
                    while ((linea = lector.readLine()) != null) {
                        numeroLinea++;
                        String[] campos = linea.split(",", -1);
                        if (campos.length != 9) {
                            throw new IOException("Numero de campos incorrecto en la linea " + numeroLinea);
                        }

                        for (int i = 0; i < campos.length; i++) {
                            campos[i] = limpiarCampo(campos[i]);
                        }

                        if (campos[0].isEmpty()) {
                            throw new IOException("Falta el nombre en la linea " + numeroLinea);
                        }

                        try {
                            int suspendido = Integer.parseInt(campos[8]);
                            if (suspendido != 0 && suspendido != 1 && suspendido != -1) {
                                throw new IOException("Suspendido incorrecto en la linea " + numeroLinea);
                            }

                            st.setString(1, campos[0]);
                            st.setObject(2, enteroONull(campos[1]), Types.INTEGER);
                            st.setObject(3, enteroONull(campos[2]), Types.INTEGER);
                            st.setString(4, campos[3].isEmpty() ? null : campos[3]);
                            st.setBigDecimal(5, campos[4].isEmpty() ? null : new BigDecimal(campos[4]));
                            st.setObject(6, enteroONull(campos[5]), Types.SMALLINT);
                            st.setObject(7, enteroONull(campos[6]), Types.SMALLINT);
                            st.setObject(8, enteroONull(campos[7]), Types.INTEGER);
                            st.setInt(9, suspendido);
                        } catch (NumberFormatException e) {
                            throw new IOException("Dato numerico incorrecto en la linea " + numeroLinea, e);
                        }

                        st.addBatch();
                        pendientes++;

                        if (pendientes == 10) {
                            insertados += ejecutarLote(st);
                            pendientes = 0;
                        }
                    }

                    // Ejecutar el ultimo lote aunque tenga menos de 10 productos.
                    if (pendientes > 0) {
                        insertados += ejecutarLote(st);
                    }
                }

                conn.commit();
                return insertados;

            } catch (SQLException | IOException | RuntimeException e) {
                try {
                    conn.rollback();
                } catch (SQLException errorRollback) {
                    e.addSuppressed(errorRollback);
                }
                throw e;
            }
        }
    }

    // Quitar las comillas exteriores y respetar los campos vacios.
    private String limpiarCampo(String campo) {
        campo = campo.trim();
        if (campo.length() >= 2 && campo.startsWith("\"") && campo.endsWith("\"")) {
            return campo.substring(1, campo.length() - 1);
        }
        return campo;
    }

    private Integer enteroONull(String campo) {
        return campo.isEmpty() ? null : Integer.valueOf(campo);
    }

    private int ejecutarLote(PreparedStatement st) throws SQLException {
        int filas = 0;

        for (int resultado : st.executeBatch()) {
            if (resultado == Statement.EXECUTE_FAILED) {
                throw new SQLException("No se pudo completar el lote.");
            }
            filas += resultado == Statement.SUCCESS_NO_INFO ? 1 : resultado;
        }

        st.clearBatch();
        return filas;
    }

    // 3. Exportar productos activos de una categoria a texto o binario.
    public File productosToFichero(String categoria, boolean texto) throws SQLException, IOException {
        String sqlCategoria = "SELECT id FROM categorias WHERE categoria = ?";
        String sql = "SELECT p.* FROM productos p JOIN categorias c ON p.categoria_id = c.id "
                + "WHERE c.categoria = ? AND p.suspendido = 0 ORDER BY p.id";

        ArrayList<Producto> lista = new ArrayList<>();

        try (Connection conn = Conexion.getConexion()) {

            // Comprobar si la categoria existe antes de crear ningun fichero.
            try (PreparedStatement st = conn.prepareStatement(sqlCategoria)) {
                st.setString(1, categoria);
                try (ResultSet rs = st.executeQuery()) {
                    if (!rs.next()) {
                        throw new SQLException("No existe la categoria: " + categoria);
                    }
                }
            }

            try (PreparedStatement st = conn.prepareStatement(sql)) {
                st.setString(1, categoria);
                try (ResultSet rs = st.executeQuery()) {
                    while (rs.next()) {
                        lista.add(mapear(rs));
                    }
                }
            }
        }

        // Normalizar el nombre (por ejemplo Lácteos -> lacteos).
        String nombre = Normalizer.normalize(categoria.trim().toLowerCase(Locale.ROOT), Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "")
                .replaceAll("[/\\\\\\s]", "_");

        File carpeta = new File("ficheros");
        Files.createDirectories(carpeta.toPath());
        File fichero = new File(carpeta, "productos_cat_" + nombre + (texto ? ".csv" : ".dat"));

        if (texto) {
            escribirProductosCsv(lista, fichero);
        } else {
            escribirProductosBinario(lista, fichero);
        }

        return fichero;
    }

    // Escribir todos los campos en el mismo orden que la tabla productos.
    private void escribirProductosCsv(ArrayList<Producto> lista, File fichero) throws IOException {
        try (BufferedWriter escritor = Files.newBufferedWriter(fichero.toPath(), StandardCharsets.UTF_8)) {
            escritor.write("id;producto;proveedor_id;categoria_id;cantidad_por_unidad;precio_unidad;"
                    + "unidades_existencia;unidades_pedido;nivel_nuevo_pedido;suspendido");
            escritor.newLine();

            for (Producto p : lista) {
                String linea = campoCsv(p.getId()) + ";" + campoCsv(p.getProducto()) + ";"
                        + campoCsv(p.getProveedorId()) + ";" + campoCsv(p.getCategoriaId()) + ";"
                        + campoCsv(p.getCantidadPorUnidad()) + ";" + campoCsv(p.getPrecioUnidad()) + ";"
                        + campoCsv(p.getUnidadesExistencia()) + ";" + campoCsv(p.getUnidadesPedido()) + ";"
                        + campoCsv(p.getNivelNuevoPedido()) + ";" + (p.isSuspendido() ? 1 : 0);

                escritor.write(linea);
                escritor.newLine();
            }
        }
    }

    // Escapar los campos que contienen caracteres especiales y dejar NULL vacio.
    private String campoCsv(Object valor) {
        if (valor == null) {
            return "";
        }

        String campo = valor.toString();
        if (campo.contains(";") || campo.contains("\"") || campo.contains("\n") || campo.contains("\r")) {
            return "\"" + campo.replace("\"", "\"\"") + "\"";
        }

        return campo;
    }

    // Primero guardar el numero de productos y despues cada objeto por separado.
    private void escribirProductosBinario(ArrayList<Producto> lista, File fichero) throws IOException {
        try (ObjectOutputStream escritor = new ObjectOutputStream(new FileOutputStream(fichero))) {
            escritor.writeInt(lista.size());

            for (Producto p : lista) {
                escritor.writeObject(p);
            }
        }
    }
}
