package main;

import conexion.Conexion;
import dao.ProductoDAO;
import modelo.Producto;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class MainExamen {

    public static void main(String[] args) throws Exception {
        ProductoDAO dao = ProductoDAO.getInstance();

        // Ejecutar una sola vez sobre una copia recien importada de bd_neptuno2.
        int inicial = dao.listar().size();

        // 1. Crear la tabla con los productos suspendidos.
        comprobar(dao.crearTablaProductosNoVenta() == 8, "8 productos suspendidos");
        comprobar(contar("SELECT COUNT(*) FROM ProductosNoVenta") == 8
                && contar("SELECT COUNT(*) FROM ProductosNoVenta WHERE suspendido = 0") == 0,
                "Solo hay productos suspendidos en ProductosNoVenta");

        // 2. El producto 15 tiene una categoria inexistente.
        boolean error = false;
        try {
            dao.cargarProductos(new File("ficheros/productosError.csv"));
        } catch (SQLException e) {
            error = true;
            System.out.println("Error esperado en el CSV: " + e.getMessage());
        }

        comprobar(error && dao.listar().size() == inicial,
                "Rollback: no se ha insertado ningun producto");

        // Cargar el CSV correcto y volver a crear la tabla.
        comprobar(dao.cargarProductos(new File("ficheros/productosNuevos.csv")) == 29,
                "29 productos insertados");
        comprobar(dao.listar().size() == inicial + 29, "Numero total de productos correcto");

        comprobar(dao.crearTablaProductosNoVenta() == 10, "10 productos suspendidos");
        comprobar(contar("SELECT COUNT(*) FROM ProductosNoVenta") == 10
                && contar("SELECT COUNT(*) FROM ProductosNoVenta WHERE suspendido = 0") == 0,
                "ProductosNoVenta actualizada");

        // 3. Exportar las dos categorias y comprobar sus ficheros.
        File csv = dao.productosToFichero("Bebidas", true);
        comprobar(Files.readAllLines(csv.toPath(), StandardCharsets.UTF_8).size() == 15,
                "CSV de Bebidas: cabecera y 14 productos");

        File dat = dao.productosToFichero("Carnes", false);
        try (ObjectInputStream lector = new ObjectInputStream(new FileInputStream(dat))) {
            int cantidad = lector.readInt();
            comprobar(cantidad == 18, "DAT de Carnes: 18 productos");

            for (int i = 0; i < cantidad; i++) {
                Producto p = (Producto) lector.readObject();
                comprobar(!p.isSuspendido(), "Producto activo: " + p.getId());
            }
        }

        // 4. Fichero real, pero con una extension incorrecta.
        boolean extensionIncorrecta = false;
        try {
            dao.cargarProductos(new File("pom.xml"));
        } catch (IOException e) {
            extensionIncorrecta = true;
            System.out.println(e.getMessage());
        }

        comprobar(extensionIncorrecta, "Rechaza un fichero que no es CSV");
    }

    private static int contar(String sql) throws SQLException {
        try (Connection conn = Conexion.getConexion();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            rs.next();
            return rs.getInt(1);
        }
    }

    private static void comprobar(boolean correcto, String mensaje) {
        if (!correcto) {
            throw new IllegalStateException("ERROR: " + mensaje);
        }
        System.out.println("OK: " + mensaje);
    }
}
