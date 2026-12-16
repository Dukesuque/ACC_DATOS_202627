package utils;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.EOFException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;

import models.Empleado;

import java.io.FileOutputStream;
import java.io.ObjectOutputStream;
import java.io.FileInputStream;
import java.io.ObjectInputStream;

public class FicherosUtils {

	public static ArrayList<Empleado> leerEmpleados(String archivo) throws IOException {
		ArrayList<Empleado> lista = new ArrayList<>();

		try (BufferedReader lector = new BufferedReader(new FileReader(archivo))) {

			/*
			 * We skip header using a simple read cause we dont need it for later used.
			 */
			lector.readLine();
			String linea;

			while ((linea = lector.readLine()) != null) {
				/*
				 * need clean for the line that comes in
				 */
				String limpio = linea.replace("\"", "");
				String[] campos = limpio.split(",");

				/*
				 * we create every different space and we create and object and add it to list
				 */
				String empresa = campos[0];
				int edad = Integer.parseInt(campos[1]);
				int num_empleado = Integer.parseInt(campos[2]);

				Empleado empleado = new Empleado(empresa, edad, num_empleado);
				lista.add(empleado);
			}

		}

		return lista;
	}

	public static void toArchivoTexto(ArrayList<Empleado> empleados, String archivo) throws IOException {

		try (BufferedWriter escritor = new BufferedWriter(new FileWriter(archivo))) {

			/*
			 * We write header
			 */
			escritor.write("EMPRESA,EDAD,NUM_EMPLEADOS");
			escritor.newLine();
			for (Empleado empleado : empleados) {

				String linea = "\"" + empleado.getEmpresa() + "\",\"" + empleado.getEdad() + "\",\""
						+ empleado.getNum_empleados() + "\"";

				escritor.write(linea);
				escritor.newLine();

			}

		}

	}

	public static void ImprimirEmpleados(String archivo) throws IOException {

		ArrayList<Empleado> empleados = leerEmpleados(archivo);

		for (Empleado empleado : empleados) {
			System.out.println(empleado);
		}

	}

	public static void toArchivoBinario(ArrayList<Empleado> empleados, String archivo) throws IOException {

		try (ObjectOutputStream escritor = new ObjectOutputStream(new FileOutputStream(archivo))) {

			for (Empleado empleado : empleados) {
				escritor.writeObject(empleado);
			}
		}
	}

	public static void leer_binario(String archivo) throws IOException, ClassNotFoundException {

	    try (ObjectInputStream lector = new ObjectInputStream(new FileInputStream(archivo))) {
	        boolean terminar = false;

	        while (!terminar) {
	            try {
	                Empleado empleado = (Empleado) lector.readObject();
	                System.out.println(empleado);
	            } catch (EOFException e) {
	                terminar = true;
	            }
	        }
	    }
	}
	
	public static void toArchivoBinarioInverso(ArrayList<Empleado> empleados, String archivo) throws IOException {

		try (ObjectOutputStream escritor = new ObjectOutputStream(new FileOutputStream(archivo))) {

			for (int i = empleados.size() - 1; i>= 0; i--) {
				Empleado empleado = empleados.get(i);
				escritor.writeObject(empleado);
			}
		}
	}
	
	
	
	
	
}
