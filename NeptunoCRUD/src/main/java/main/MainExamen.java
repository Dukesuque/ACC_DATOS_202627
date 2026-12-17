package main;

import dao.ProductoDAO;
import java.io.File;
import java.sql.SQLException;

public class MainExamen {

    public static void main(String[] args) throws Exception {
        ProductoDAO dao = ProductoDAO.getInstance();

        // 1. Crear la tabla de productos suspendidos.
        System.out.println("Productos suspendidos: " + dao.crearTablaProductosNoVenta());

        // 2. Cargar el CSV con error y comprobar el rollback.
        System.out.println("Productos antes: " + dao.listar().size());
        try {
            dao.cargarProductos(new File("ficheros/productosError.csv"));
        } catch (SQLException e) {
            System.out.println("Error esperado: " + e.getMessage());
        }
        System.out.println("Productos despues del error: " + dao.listar().size());

        // Cargar el CSV correcto.
        System.out.println("Productos insertados: "
                + dao.cargarProductos(new File("ficheros/productosNuevos.csv")));
        System.out.println("Productos suspendidos ahora: " + dao.crearTablaProductosNoVenta());
    }
}
