package mainApp;

import javax.swing.SwingUtilities;

public class Main {

	public static void main(String[] args) {

		// las ventanas de Swing se crean en su hilo especial
		SwingUtilities.invokeLater(() -> {
			new VentanaPeliculas().setVisible(true);
		});
	}
}
