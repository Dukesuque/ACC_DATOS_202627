package utils;

import java.sql.BatchUpdateException;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

public class LotesUtils {


	public static ArrayList<String> crearSentencias() {

		ArrayList<String> sentencias = new ArrayList<>();
		for (int i = 1; i <= 23; i++) {

			sentencias.add("INSERT INTO categorias (categoria, descripcion) " + "VALUES ('Categoria " + i
					+ "', 'Descripcion " + i + "')");

			sentencias.add("UPDATE categorias SET descripcion = 'Descripcion modificada " + i + "' "
					+ "WHERE categoria = 'Categoria " + i + "'");
		}
		return sentencias;
	}

	
	public static ArrayList<String> ejecutarLotes(ArrayList<String> sentencias, int tamanoLote) throws SQLException {

		ArrayList<String> mensajes = new ArrayList<>();
		Connection cn = ConexionBD.getConexion();
		cn.setAutoCommit(false);
		Statement st = cn.createStatement();
		int numLote = 0;

		try {
			for (int i = 0; i < sentencias.size(); i++) {
				st.addBatch(sentencias.get(i));
				
				/* CON ESTA LINEA PASAN 2 OPCIONES
				 * loteCompleto, su idea es indicar si ya toca enviar el lote a la base de datos.
				 * 
				 * Se cumple cuando pasa UNA de estas dos cosas:
				 *
				 * 1 - [ (i + 1) % tamanoLote == 0 ]
				 *    - i empieza en 0, por eso se suma 1: asi i + 1 es el numero de sentencias que llevamos añadidas.
				 *    - % (modulo) da el resto de una division. Si el resto de dividir entre 5 es 0, llevamos un multiplo de 5 (5, 10, 15, 20...), es decir, el lote esta lleno.
				 *
				 * 2 - [ i == sentencias.size() - 1 ]
				 *    - Comprueba si estamos en la  - ULTIMA -  sentencia de la lista.
				 *    - Sirve para no dejar sentencias sin enviar cuando el total no es multiplo de 5.
				 *      Por ejemplo con 22 sentencias, las 2 ultimas se enviarian en un lote de 2.
				 *
				 * Si loteCompleto es true, se hace executeBatch() (enviar todas las sentencias juntas)
				 * y commit() (confirmar la transaccion).
				 */
				
				boolean loteCompleto = (i + 1) % tamanoLote == 0 || i == sentencias.size() - 1;
				if (loteCompleto) {
					numLote++;
					try {
						int[] resultado = st.executeBatch();
						cn.commit();
						mensajes.add("Lote " + numLote + ": " + resultado.length + " sentencias ejecutadas");

					} catch (BatchUpdateException e) {
						cn.rollback();
						st.clearBatch();
						mensajes.add("Lote " + numLote + " CANCELADO: " + e.getMessage());
					}
				}
			}

		} finally {
			st.close();
			cn.setAutoCommit(true);
		}
		return mensajes;
	}
}