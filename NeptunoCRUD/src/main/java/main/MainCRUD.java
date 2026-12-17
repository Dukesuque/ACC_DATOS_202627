package main;

import dao.*;
import modelo.Producto;
import java.math.BigDecimal;
import java.util.UUID;

/** Prueba independiente del CRUD de productos. Trabaja sobre un producto temporal. */
public class MainCRUD {
    public static void main(String[] args) throws Exception {
        ProductoDAO dao = ProductoDAO.getInstance();
        System.out.println("Categorías: " + CategoriaDAO.getInstance().listar());
        System.out.println("Productos iniciales: " + dao.listar().size());

        Producto p = new Producto(null, "Prueba CRUD " + UUID.randomUUID().toString().substring(0, 8),
                1, 1, "1 caja", new BigDecimal("12.50"), 20, 0, 5, false);
        int id = dao.insertar(p);
        try {
            System.out.println("Insertado: " + dao.buscarPorId(id));
            p.setPrecioUnidad(new BigDecimal("13.75"));
            dao.actualizar(p);
            System.out.println("Actualizado: " + dao.buscarPorId(id));
        } finally {
            dao.eliminar(id);
        }
        System.out.println("Eliminado: " + (dao.buscarPorId(id) == null));
    }
}
