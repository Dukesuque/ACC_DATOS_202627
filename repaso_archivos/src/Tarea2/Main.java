package Tarea2;

public class Main {

	public static void main(String[] args) {
		String csvOriginal = "src/Tarea2/empleados.csv";
		String binario = "src/Tarea2/empleados.dat";
		String csvRecuperado = "src/Tarea2/empleados_recuperados.csv";
		String csvOrdenado = "src/Tarea2/empleados_ord.csv";
		String binarioOrdenado = "src/Tarea2/empleados_ord.dat";

		UtilsTxt.fichero_Csv_To_Binario(csvOriginal, binario);
		UtilsTxt.binario_to_csv(binario, csvRecuperado);
		UtilsTxt.sortArchivoCSV(csvOriginal, csvOrdenado);
		UtilsTxt.ordenar_archivo_binario(binario, binarioOrdenado);
		UtilsTxt.fichero_Binario_To_CSV_Ordenado(binario, "src/Tarea2/empleados_desde_dat_ord.csv");
	}
}