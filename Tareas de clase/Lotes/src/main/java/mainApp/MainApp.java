package mainApp;

import java.sql.SQLException;

import utils.ConexionBD;
import utils.LotesUtils;

public class MainApp {

	public static void main(String[] args) {

		try {

			for (String mensaje : LotesUtils.ejecutarLotes(LotesUtils.crearSentencias(), 7)) {
				System.out.println(mensaje);
			}

		} catch (SQLException e) {
			System.out.println("Error: " + e.getMessage());
		}

		ConexionBD.cerrar();
	}
}