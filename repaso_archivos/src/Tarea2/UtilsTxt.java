package Tarea2;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

public class UtilsTxt {

    public static void fichero_Csv_To_Binario(String archivo, String archivosalida) {
        try {
            ArrayList<String> lectura = leerCsv(archivo);
            escribirBinario(lectura, archivosalida);
            log("Fichero Csv a Binario", archivo, archivosalida);
        } catch (IOException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    public static void binario_to_csv(String archivo, String archivosalida) {
        try {
            ArrayList<String> lectura = leerBinario(archivo);
            escribirCsv(lectura, archivosalida);
            log("Fichero Binario a Csv", archivo, archivosalida);
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    public static void sortArchivoCSV(String archivo, String salida) {
        try {
            ArrayList<String> lectura = leerCsv(archivo);
            ordenar(lectura);
            escribirCsv(lectura, salida);
            log("Ordenar archivoCSV", archivo, salida);
        } catch (IOException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    public static void fichero_Binario_To_CSV_Ordenado(String archivo, String salida) {
        try {
            ArrayList<String> lectura = leerBinario(archivo);
            ordenar(lectura);
            escribirCsv(lectura, salida);
            log("Fichero Binario a csv ordenado", archivo, salida);
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    public static void ordenar_archivo_binario(String archivo, String salida) {
        try {
            ArrayList<String> lectura = leerBinario(archivo);
            ordenar(lectura);
            escribirBinario(lectura, salida);
            log("Fichero Binario ordenado", archivo, salida);
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    // -----------------------------------------------------------------------------
    // METODOS DE APOYO
    // -----------------------------------------------------------------------------

    private static ArrayList<String> leerCsv(String archivo) throws IOException {
        ArrayList<String> lineas = new ArrayList<>();

        try (BufferedReader lector = new BufferedReader(new FileReader(archivo))) {
            String linea;

            while ((linea = lector.readLine()) != null) {
                lineas.add(linea);
            }
        }

        return lineas;
    }

    private static ArrayList<String> leerBinario(String archivo)
            throws IOException, ClassNotFoundException {

        try (ObjectInputStream lector = new ObjectInputStream(new FileInputStream(archivo))) {
            Object objetoLeido = lector.readObject();
            ArrayList<String> lineas = (ArrayList<String>) objetoLeido;

            return lineas;
        }
    }

    private static void escribirCsv(ArrayList<String> lineas, String archivo)
            throws IOException {

        try (BufferedWriter escritor = new BufferedWriter(new FileWriter(archivo))) {
            for (String linea : lineas) {
                escritor.write(linea);
                escritor.newLine();
            }
        }
    }

    private static void escribirBinario(ArrayList<String> lineas, String archivo)
            throws IOException {

        try (ObjectOutputStream escritor = new ObjectOutputStream(new FileOutputStream(archivo))) {
            escritor.writeObject(lineas);
        }
    }

    private static void ordenar(ArrayList<String> lineas) {
        if (lineas.size() > 1) {
            lineas.subList(1, lineas.size()).sort(String.CASE_INSENSITIVE_ORDER);
        }
    }

    private static void log(String metodo, String archivo, String salida) throws IOException {
        String fecha = LocalDateTime.now().format(
                DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

        String log = fecha + " Método: " + metodo;
        log += " Fichero entrada: " + archivo;
        log += " Fichero salida: " + salida;

        System.out.println(log);

        BufferedWriter escritorLog = new BufferedWriter(
                new FileWriter("src/Tarea2/log_csv.txt", true));

        escritorLog.write(log);
        escritorLog.newLine();
        escritorLog.close();
    }
}