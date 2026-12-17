package utils;

import java.math.BigDecimal;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;

public class ProcedimientosUtils {

    public static BigDecimal consultarIva(Connection conexion, BigDecimal importe) throws SQLException {
        try (CallableStatement llamada = conexion.prepareCall("{call tarea5_calcular_iva(?)}")) {
            llamada.setBigDecimal(1, importe);
            try (ResultSet resultado = llamada.executeQuery()) {
                if (resultado.next()) {
                    return resultado.getBigDecimal("iva");
                }
                throw new SQLException("El procedimiento no devolvió el IVA.");
            }
        }
    }

    public static BigDecimal consultarTotal(Connection conexion, BigDecimal importe) throws SQLException {
        try (CallableStatement llamada = conexion.prepareCall("{call tarea5_total_con_iva(?, ?)}")) {
            llamada.setBigDecimal(1, importe);
            llamada.registerOutParameter(2, Types.DECIMAL);
            llamada.execute();
            return llamada.getBigDecimal(2);
        }
    }
}
