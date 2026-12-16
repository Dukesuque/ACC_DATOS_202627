package mainApp;

import java.io.IOException;
import java.util.ArrayList;

import models.Empleado;
import utils.FicherosUtils;

public class Main {

	public static void main(String[] args) throws IOException, ClassNotFoundException {

		ArrayList<Empleado> empleados = FicherosUtils.leerEmpleados("empleados.txt");

		System.out.println("PRIMER EJERCICIO");
		System.out.println("---------------------------------------------------------------");	
		System.out.println("Total employees: " + empleados.size());
		FicherosUtils.toArchivoTexto(empleados, "empleados_salida.txt");
		
		System.out.println("ARCHIVO TXT ORIGINAL POR PANTALLA");
		FicherosUtils.ImprimirEmpleados("empleados_salida.txt");
		System.out.println("");
		
		System.out.println("TRANSFORMAMOS A BINARIO:");
		
		FicherosUtils.toArchivoBinario(empleados, "empleados.dat");
		FicherosUtils.leer_binario("empleados.dat");
		System.out.println("");
		
		System.out.println("LE DAMOS LA VUELTA");
		FicherosUtils.toArchivoBinarioInverso(empleados, "empleados inverso");
		FicherosUtils.leer_binario("empleados inverso");
	
		
		System.out.println("SEGUNDO EJERCICIO");
		System.out.println("---------------------------------------------------------------");	
	}
	
	
	
}