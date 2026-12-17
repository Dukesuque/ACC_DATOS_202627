package main;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import utils.ProcedimientosUtils;

public class Main {

    public static void main(String[] args) {
        if (args.length != 3 || System.getenv("MYSQL_PASSWORD") == null) {
            System.out.println("Uso: main.Main <url JDBC> <usuario MySQL> <importe sin IVA>");
            System.out.println("Ejemplo de URL: jdbc:mysql://localhost:3306/bd_neptuno2");
            System.out.println("Configura MYSQL_PASSWORD e importa src/sql/procedimientos.sql en la base indicada.");
            return;
        }

        BigDecimal importe;
        try {
            importe = new BigDecimal(args[2]);
        } catch (NumberFormatException e) {
            System.err.println("Introduce un importe numérico, por ejemplo 100.00.");
            return;
        }

        try (Connection conexion = DriverManager.getConnection(args[0], args[1], System.getenv("MYSQL_PASSWORD"))) {
            BigDecimal iva = ProcedimientosUtils.consultarIva(conexion, importe);
            BigDecimal total = ProcedimientosUtils.consultarTotal(conexion, importe);
            System.out.println("IVA (21 %): " + iva);
            System.out.println("Total con IVA: " + total);
        } catch (SQLException e) {
            System.err.println("Error al llamar a los procedimientos: " + e.getMessage());
        }
    }
}
