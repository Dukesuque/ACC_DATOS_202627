package main;

import dao.ProductoDAO;
import java.io.File;

public class Main {

    public static void main(String[] args) throws Exception {
        ProductoDAO dao = ProductoDAO.getInstance();

        // Ejercicio 1
        System.out.println("Productos para reponer: " + dao.crearTablaReposicion());

        // Ejercicio 2
        System.out.println("Productos importados: "
                + dao.importarProductos(new File("ficheros/productos.csv")));

        // Ejercicios 3 y 4
        System.out.println(dao.buscarPorId(1));
        System.out.println("Total de productos: " + dao.listar().size());
    }
}
