package utils;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;

import models.Pelicula;

public class PeliculasUtils {

	// calidades validas: el nombre de la carpeta tiene que ser una de estas
	private static final String[] CALIDADES = { "HDRip", "MicroHD", "BDRip", "UHD" };

	/*
	 * METODO crear_CSV_Peliculas
	 * - Recorremos la carpeta de peliculas y sus subcarpetas
	 * - Creamos un CSV con una linea por pelicula: titulo;año;calidad;formato
	 * Flujo: buscamos peliculas --> escribimos el csv
	 * */
	public static void crear_CSV_Peliculas(String carpeta, String salida) {

		try {

			File directorio = new File(carpeta);

			if (!directorio.isDirectory()) {
				System.out.println("Error: " + carpeta + " no es una carpeta");
				return;
			}

			ArrayList<Pelicula> lista = new ArrayList<>();

			buscarPeliculas(directorio, lista);

			escribirCsv(lista, salida);

			System.out.println("Creado " + salida + " con " + lista.size() + " peliculas");

		} catch (IOException e) {
			System.out.println("Error: " + e.getMessage());
		}
	}


	/*
	 * METODO buscarPeliculas
	 * - Listamos el contenido de la carpeta con listFiles()
	 * - Si es una carpeta, volvemos a llamar al metodo para mirar dentro (recursividad)
	 * - Si es un .mkv o .mp4, creamos la Pelicula y la añadimos a la lista
	 * */
	private static void buscarPeliculas(File carpeta, ArrayList<Pelicula> lista) {

		File[] archivos = carpeta.listFiles();

		// ordenamos por nombre para que el csv salga siempre en el mismo orden
		Arrays.sort(archivos);

		for (File archivo : archivos) {

			if (archivo.isDirectory()) {

				buscarPeliculas(archivo, lista);

			} else {

				String nombre = archivo.getName().toLowerCase();

				if (nombre.endsWith(".mkv") || nombre.endsWith(".mp4")) {
					lista.add(crearPelicula(archivo));
				}
			}
		}
	}


	/*
	 * METODO crearPelicula
	 * - Sacamos los 4 datos de la pelicula a partir del archivo
	 * - "Tenet (2020).mkv" dentro de BDRip  -->  Tenet ; 2020 ; BDRip ; mkv
	 * */
	private static Pelicula crearPelicula(File archivo) {

		String nombre = archivo.getName();

		// formato: lo que va despues del ultimo punto
		int punto = nombre.lastIndexOf('.');
		String formato = nombre.substring(punto + 1).toLowerCase();

		// nombre sin la extension: "Tenet (2020)"
		String sinExtension = nombre.substring(0, punto);

		// titulo y año: si hay un "(", el titulo es lo de antes y el año lo de dentro
		String titulo = sinExtension.trim();
		String anio = "";

		int abre = sinExtension.indexOf('(');
		int cierra = sinExtension.indexOf(')');

		if (abre != -1 && cierra > abre) {
			titulo = sinExtension.substring(0, abre).trim();
			anio = sinExtension.substring(abre + 1, cierra).trim();
		}

		// calidad: el nombre de la carpeta donde esta la pelicula
		String calidad = "Desconocida";
		String carpeta = archivo.getParentFile().getName();

		for (String c : CALIDADES) {
			if (c.equalsIgnoreCase(carpeta)) {
				calidad = c;
			}
		}

		return new Pelicula(titulo, anio, calidad, formato);
	}


	/*
	 * METODO escribirCsv
	 * - Escribimos una linea por pelicula separando los datos con ";"
	 * */
	private static void escribirCsv(ArrayList<Pelicula> lista, String archivo) throws IOException {

		BufferedWriter escritor = new BufferedWriter(new FileWriter(archivo));

		for (Pelicula p : lista) {

			String linea = p.getTitulo() + ";";
			linea += p.getAnio() + ";";
			linea += p.getCalidad() + ";";
			linea += p.getFormato();

			escritor.write(linea);
			escritor.newLine();
		}

		escritor.close();
	}
}
