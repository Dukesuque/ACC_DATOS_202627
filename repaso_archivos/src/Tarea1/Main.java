package Tarea1;

import java.io.IOException;
import java.util.ArrayList;

public class Main {

	public static void main(String[] args) throws IOException, ClassNotFoundException {

		ArrayList<Empleado> empleados = FicherosUtils.leerEmpleados("src/Tarea1/empleados.txt");

		System.out.println("PRIMER EJERCICIO");
		System.out.println("---------------------------------------------------------------");	
		System.out.println("Total employees: " + empleados.size());
		FicherosUtils.toArchivoTexto(empleados, "src/Tarea1/empleados_salida.txt");
		
		System.out.println("ARCHIVO TXT ORIGINAL POR PANTALLA");
		FicherosUtils.ImprimirEmpleados("src/Tarea1/empleados_salida.txt");
		System.out.println("");
		
		System.out.println("TRANSFORMAMOS A BINARIO:");
		
		FicherosUtils.toArchivoBinario(empleados, "src/Tarea1/empleados.dat");
		FicherosUtils.leer_binario("src/Tarea1/empleados.dat");
		System.out.println("");
		
		System.out.println("LE DAMOS LA VUELTA");
		FicherosUtils.toArchivoBinarioInverso(empleados, "src/Tarea1/empleados inverso");
		FicherosUtils.leer_binario("src/Tarea1/empleados inverso");
		
	}
	
}