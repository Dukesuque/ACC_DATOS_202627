package mainApp;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

import utils.PeliculasUtils;

public class Main {

	public static void main(String[] args) {

		// la carpeta se puede pasar como parametro; si no, se usa src/Peliculas
		String carpeta = (args.length > 0) ? args[0] : "src/Peliculas";
		String salida = "src/mispeliculas.csv";

		PeliculasUtils.crear_CSV_Peliculas(carpeta, salida);

		System.out.println("\n===== CONTENIDO DE " + salida + " =====");
		mostrarCsv(salida);
	}

	// muestra por consola el contenido de un csv
	private static void mostrarCsv(String archivo) {

		try {

			BufferedReader lector = new BufferedReader(new FileReader(archivo));

			String linea;
			while ((linea = lector.readLine()) != null) {
				System.out.println("   " + linea);
			}
			lector.close();

		} catch (IOException e) {
			System.out.println("Error: " + e.getMessage());
		}
	}
}
