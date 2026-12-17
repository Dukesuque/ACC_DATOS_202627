package main;

import dao.ProductoDAO;
import java.io.File;
import java.io.IOException;

public class Main {

    public static void main(String[] args) throws Exception {
        ProductoDAO dao = ProductoDAO.getInstance();

        // Ejercicio 1
        System.out.println("Productos para reponer: " + dao.crearTablaReposicion());

        // Ejercicio 2
        File fichero = new File("ficheros/productos.csv");
        System.out.println("Productos importados: " + dao.importarProductos(fichero));

        try {
            dao.importarProductos(new File("pom.xml"));
        } catch (IOException e) {
            System.out.println(e.getMessage());
        }

        // Ejercicio 3
        System.out.println(dao.exportarCategoria("Componentes", true));
        File dat = dao.exportarCategoria("Componentes", false);
        System.out.println(dat);

        // Ejercicio 4
        System.out.println("Productos copiados del DAT: " + dao.importarProductosBin(dat));
    }
}
