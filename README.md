# Chuleta de código · Simulacro JDBC y ficheros con Neptuno

## Localiza la pieza que necesitas

| Si el enunciado pide… | Bloque |
|---|---|
| Conectar, preparar el DAO y ejecutar pruebas | [1. Proyecto y clases](#1-proyecto-y-clases) |
| Crear una tabla como otra y copiar filas | [2. Crear y copiar](#2-crear-y-copiar) |
| Importar CSV en batch de 10 y una transacción | [3. CSV a MySQL](#3-csv-a-mysql) |
| Consultar por categoría y exportar CSV o DAT | [4. MySQL a CSV o DAT](#4-mysql-a-csv-o-dat) |
| Importar un DAT a otra tabla | [5. DAT a MySQL](#5-dat-a-mysql) |
| Reutilizar CRUD, conversions, ordenación, log o directorios | [7. Bloques de prácticas anteriores](#7-bloques-de-prácticas-anteriores) |

## 1. Proyecto y clases

Copia los cuatro archivos bajo `src/main/java`: `conexion/DataBaseConnection.java`, `models/Producto.java`, `dao/dao.java` y `main/Main.java`. **`dao/DaoImplement.java` se monta con la cabecera de abajo y los bloques 2 a 6**. Pega todos esos métodos dentro de la clase y añade la llave final. Usa el modelo suministrado en el simulacro si te lo dan y adapta los getters y setters.

### Comprueba el esquema antes de tocar Java

```sql
SELECT DATABASE();
SHOW TABLES;
SHOW CREATE TABLE productos;
SHOW CREATE TABLE categorias;
SHOW CREATE TABLE proveedores;
```

La plantilla usa `productos.IdProducto`, `Nombre`, `IdProveedor`, `Categoria`, `CantidadPorUnidad`, `PrecioUnidad`, `UnidadesEnExistencia`, `UnidadesEnPedido`, `NivelDeReposicion` y `suspendido`. Para categorías usa `categorias.id` y `categorias.categoria`. Son nombres de trabajo. Ajusta cada consulta a tu esquema. El caso previsto usa `suspendido = 1` para descatalogados y `0` para activos.

- **CSV de entrada** practica con cuatro columnas y un ID autogenerado. Las demás columnas de `productos` deben admitir un valor por defecto o `NULL`.
- **DAT de salida** guarda el producto completo, incluido su ID. La importación del DAT conserva ese ID en `ProductosNoVenta`.
- Rellena el nombre de la base en `DB_URL`. En Eclipse puedes configurar `DB_URL`, `DB_USER` y `DB_PASSWORD` en la pestaña **Environment** de la configuración de ejecución. Usa el POM JDBC que ya tienes con MySQL Connector/J y Java 17.
- La conexión que crea la tabla necesita permiso `CREATE` en el esquema de pruebas, además de los permisos para leer e insertar.

### conexion/DataBaseConnection.java

<!-- FILE conexion/DataBaseConnection.java -->
```java
package conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DataBaseConnection {

    public static Connection connect() throws SQLException {
        String url = System.getenv("DB_URL");
        String usuario = System.getenv("DB_USER");
        String clave = System.getenv("DB_PASSWORD");

        if (url == null || usuario == null || clave == null) {
            throw new SQLException("Set DB_URL, DB_USER and DB_PASSWORD first.");
        }

        return DriverManager.getConnection(url, usuario, clave);
    }
}
```

Ejemplo de URL `jdbc:mysql://localhost:3306/bd_neptuno2`. Esta versión de `connect()` propaga `SQLException`. Si conservas tu versión anterior que devuelve `null`, comprueba el resultado dentro del `try (Connection ...)` antes de llamar a `prepareStatement()`.

### models/Producto.java

<!-- FILE models/Producto.java -->
```java
package models;

import java.io.Serializable;
import java.math.BigDecimal;

public class Producto implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id;
    private String nombre;
    private Integer idProveedor;
    private Integer idCategoria;
    private String cantidadPorUnidad;
    private BigDecimal precioUnidad;
    private Integer unidadesEnExistencia;
    private Integer unidadesEnPedido;
    private Integer nivelDeReposicion;
    private boolean descatalogado;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public Integer getIdProveedor() { return idProveedor; }
    public void setIdProveedor(Integer idProveedor) { this.idProveedor = idProveedor; }

    public Integer getIdCategoria() { return idCategoria; }
    public void setIdCategoria(Integer idCategoria) { this.idCategoria = idCategoria; }

    public String getCantidadPorUnidad() { return cantidadPorUnidad; }
    public void setCantidadPorUnidad(String valor) { this.cantidadPorUnidad = valor; }

    public BigDecimal getPrecioUnidad() { return precioUnidad; }
    public void setPrecioUnidad(BigDecimal precioUnidad) { this.precioUnidad = precioUnidad; }

    public Integer getUnidadesEnExistencia() { return unidadesEnExistencia; }
    public void setUnidadesEnExistencia(Integer valor) { this.unidadesEnExistencia = valor; }

    public Integer getUnidadesEnPedido() { return unidadesEnPedido; }
    public void setUnidadesEnPedido(Integer valor) { this.unidadesEnPedido = valor; }

    public Integer getNivelDeReposicion() { return nivelDeReposicion; }
    public void setNivelDeReposicion(Integer valor) { this.nivelDeReposicion = valor; }

    public boolean isDescatalogado() { return descatalogado; }
    public void setDescatalogado(boolean valor) { this.descatalogado = valor; }
}
```

### dao/dao.java

<!-- FILE dao/dao.java -->
```java
package dao;

import java.io.IOException;
import java.sql.SQLException;

public interface dao {
    void crearTablaProductoNoVentas() throws SQLException;
    void cargarProductos(String archivo) throws IOException, SQLException;
    void productosToFichero(String categoria, boolean texto) throws SQLException, IOException;
    void cargarProductosBin(String archivo)
            throws IOException, ClassNotFoundException, SQLException;
}
```

### dao/DaoImplement.java · Cabecera y Singleton

<!-- DAO -->
```java
package dao;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.Locale;

import conexion.DataBaseConnection;
import models.Producto;

public class DaoImplement implements dao {

    private static final DaoImplement instance;

    static {
        instance = new DaoImplement();
    }

    private DaoImplement() {
    }

    public static DaoImplement getInstance() {
        return instance;
    }

    // Paste the methods from sections 2 to 6 here.
```

### main/Main.java · Prueba por operación

Así puedes ejecutar los pasos por separado sin volver a crear la tabla al probar el CSV. En **Program arguments**, usa por ejemplo `crear`, `importar-csv productosNuevos.csv`, `exportar-csv Bebidas`, `exportar-dat Bebidas` o `importar-dat productos_cat_bebidas.dat`. Si una categoría lleva espacios, ponla entre comillas.

<!-- FILE main/Main.java -->
```java
package main;

import dao.dao;
import dao.DaoImplement;

public class Main {

    public static void main(String[] args) throws Exception {
        if (args.length == 0) {
            System.out.println("Use: crear | importar-csv | exportar-csv | exportar-dat | importar-dat");
            return;
        }

        if (!"crear".equals(args[0]) && args.length != 2) {
            System.out.println("Pass a file path or category as the second argument.");
            return;
        }

        dao productos = DaoImplement.getInstance();

        switch (args[0]) {
            case "crear":
                productos.crearTablaProductoNoVentas();
                break;
            case "importar-csv":
                productos.cargarProductos(args[1]);
                break;
            case "exportar-csv":
                productos.productosToFichero(args[1], true);
                break;
            case "exportar-dat":
                productos.productosToFichero(args[1], false);
                break;
            case "importar-dat":
                productos.cargarProductosBin(args[1]);
                break;
            default:
                System.out.println("Unknown operation.");
        }
    }
}
```

## 2. Crear y copiar

`CREATE TABLE ... LIKE ...` crea la tabla vacía con las columnas e índices de la original. Si el enunciado también exige las claves foráneas, comprueba la definición con `SHOW CREATE TABLE` y añádelas según corresponda. `INSERT ... SELECT` hace la copia en el servidor. Usa `executeUpdate()` porque la operación principal es el `INSERT`. Trabaja con una tabla de destino nueva para esta prueba.

<!-- DAO -->
```java
    @Override
    public void crearTablaProductoNoVentas() throws SQLException {
        String sqlCrear = "CREATE TABLE ProductosNoVenta LIKE productos";
        String sqlCopiar = "INSERT INTO ProductosNoVenta "
                + "SELECT * FROM productos WHERE suspendido = ?";

        try (Connection conn = DataBaseConnection.connect()) {
            try (PreparedStatement crear = conn.prepareStatement(sqlCrear)) {
                crear.executeUpdate();
            }

            try (PreparedStatement copiar = conn.prepareStatement(sqlCopiar)) {
                copiar.setInt(1, 1);
                System.out.println("Rows copied: " + copiar.executeUpdate());
            }
        }
    }
```

## 3. CSV a MySQL

**`productosNuevos.csv` de prueba**. Ajusta ambos IDs a una categoría y un proveedor existentes.

```text
nombre;idProveedor;idCategoria;precioUnidad
Zumo de naranja;1;1;18.50
Te verde;1;1;9.75
```

Lee y convierte el fichero antes de abrir la transacción. Esta entrada tiene cuatro columnas simples separadas por `;`. Si el enunciado permite delimitadores o saltos de línea dentro de campos entrecomillados, usa un lector CSV compatible con ese formato.

<!-- DAO -->
```java
    @Override
    public void cargarProductos(String archivo) throws IOException, SQLException {
        if (!archivo.toLowerCase(Locale.ROOT).endsWith(".csv")) {
            throw new IOException("Expected a .csv file.");
        }

        ArrayList<Producto> productos = leerCsv(archivo);
        String sql = "INSERT INTO productos "
                + "(Nombre, IdProveedor, Categoria, PrecioUnidad) VALUES (?, ?, ?, ?)";

        insertarLotes(productos, sql, false);
    }

    private static ArrayList<Producto> leerCsv(String archivo) throws IOException {
        ArrayList<Producto> productos = new ArrayList<>();

        try (BufferedReader lector = Files.newBufferedReader(Path.of(archivo))) {
            lector.readLine();
            String linea;
            int numeroLinea = 1;

            while ((linea = lector.readLine()) != null) {
                numeroLinea++;
                if (linea.isBlank()) {
                    continue;
                }

                String[] campos = linea.split(";", -1);
                if (campos.length != 4) {
                    throw new IOException("Expected four fields on line " + numeroLinea);
                }

                try {
                    Producto producto = new Producto();
                    producto.setNombre(campos[0].trim());
                    producto.setIdProveedor(Integer.parseInt(campos[1].trim()));
                    producto.setIdCategoria(Integer.parseInt(campos[2].trim()));
                    producto.setPrecioUnidad(new BigDecimal(campos[3].trim()));
                    productos.add(producto);
                } catch (NumberFormatException e) {
                    throw new IOException("Invalid number on line " + numeroLinea, e);
                }
            }
        }

        return productos;
    }
```

## 4. MySQL a CSV o DAT

`p.Categoria = c.id` conecta producto y categoría. `c.categoria = ?` filtra por el **nombre** que llega al método. El ID de proveedor se conserva desde `productos`. Si el examen pide el **nombre del proveedor**, añade un `JOIN` con `proveedores` por su clave real y selecciona su columna de nombre con un alias, por ejemplo `AS NombreProveedor`. Usa `LEFT JOIN` si hay proveedores opcionales y quieres conservar esos productos.

<!-- DAO -->
```java
    @Override
    public void productosToFichero(String categoria, boolean texto)
            throws SQLException, IOException {

        String sql = "SELECT p.* FROM productos p "
                + "JOIN categorias c ON p.Categoria = c.id "
                + "WHERE c.categoria = ? AND p.suspendido = 0";

        ArrayList<Producto> productos = new ArrayList<>();

        try (Connection conn = DataBaseConnection.connect();
             PreparedStatement st = conn.prepareStatement(sql)) {

            st.setString(1, categoria);

            try (ResultSet rs = st.executeQuery()) {
                while (rs.next()) {
                    productos.add(leerProducto(rs));
                }
            }
        }

        String nombreBase = "productos_cat_"
                + categoria.trim().toLowerCase(Locale.ROOT).replaceAll("[^\\p{L}\\p{N}]+", "_");

        if (texto) {
            escribirProductosCsv(productos, nombreBase + ".csv");
        } else {
            escribirProductosBinario(productos, nombreBase + ".dat");
        }
    }

    private static Producto leerProducto(ResultSet rs) throws SQLException {
        Producto producto = new Producto();

        producto.setId(rs.getInt("IdProducto"));
        producto.setNombre(rs.getString("Nombre"));
        producto.setIdProveedor(rs.getObject("IdProveedor", Integer.class));
        producto.setIdCategoria(rs.getObject("Categoria", Integer.class));
        producto.setCantidadPorUnidad(rs.getString("CantidadPorUnidad"));
        producto.setPrecioUnidad(rs.getBigDecimal("PrecioUnidad"));
        producto.setUnidadesEnExistencia(rs.getObject("UnidadesEnExistencia", Integer.class));
        producto.setUnidadesEnPedido(rs.getObject("UnidadesEnPedido", Integer.class));
        producto.setNivelDeReposicion(rs.getObject("NivelDeReposicion", Integer.class));
        producto.setDescatalogado(rs.getBoolean("suspendido"));

        return producto;
    }
```

## 5. DAT a MySQL

El archivo contiene un `ArrayList<Producto>` escrito en **un solo** `writeObject()`. Con esta versión, las 10 columnas del `INSERT` coinciden con el mapeo de `leerProducto`. Si ya importaste ese mismo DAT y la clave existe en destino, recibirás un error de duplicado. Haz la prueba inicial en una copia de prácticas.

<!-- DAO -->
```java
    @Override
    public void cargarProductosBin(String archivo)
            throws IOException, ClassNotFoundException, SQLException {

        if (!archivo.toLowerCase(Locale.ROOT).endsWith(".dat")) {
            throw new IOException("Expected a .dat file.");
        }

        ArrayList<Producto> productos = leerBinario(archivo);
        String sql = "INSERT INTO ProductosNoVenta "
                + "(IdProducto, Nombre, IdProveedor, Categoria, CantidadPorUnidad, "
                + "PrecioUnidad, UnidadesEnExistencia, UnidadesEnPedido, NivelDeReposicion, suspendido) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        insertarLotes(productos, sql, true);
    }
```

## 6. Auxiliares del DAO

### Batch y transacción

`addBatch()` acumula una fila. `executeBatch()` envía las filas pendientes. **El `commit()` va después del último lote**. Con 23 registros se ejecutan **10 + 10 + 3** dentro de la misma transacción. Para comprobar un rollback completo, usa una tabla transaccional como InnoDB y haz que falle una fila del segundo lote.

<!-- DAO -->
```java
    private static void insertarLotes(ArrayList<Producto> productos, String sql,
                                      boolean registroCompleto) throws SQLException {

        try (Connection conn = DataBaseConnection.connect()) {
            conn.setAutoCommit(false);

            try {
                try (PreparedStatement st = conn.prepareStatement(sql)) {
                    int pendientes = 0;

                    for (Producto producto : productos) {
                        if (registroCompleto) {
                            prepararProductoCompleto(st, producto);
                        } else {
                            prepararProductoBasico(st, producto);
                        }

                        st.addBatch();
                        pendientes++;

                        if (pendientes == 10) {
                            st.executeBatch();
                            pendientes = 0;
                        }
                    }

                    if (pendientes > 0) {
                        st.executeBatch();
                    }
                }

                conn.commit();
            } catch (SQLException | RuntimeException e) {
                try {
                    conn.rollback();
                } catch (SQLException errorRollback) {
                    e.addSuppressed(errorRollback);
                }
                throw e;
            }
        }
    }

    private static void prepararProductoBasico(PreparedStatement st, Producto producto)
            throws SQLException {
        st.setString(1, producto.getNombre());
        st.setObject(2, producto.getIdProveedor(), Types.INTEGER);
        st.setObject(3, producto.getIdCategoria(), Types.INTEGER);
        st.setBigDecimal(4, producto.getPrecioUnidad());
    }

    private static void prepararProductoCompleto(PreparedStatement st, Producto producto)
            throws SQLException {
        st.setInt(1, producto.getId());
        st.setString(2, producto.getNombre());
        st.setObject(3, producto.getIdProveedor(), Types.INTEGER);
        st.setObject(4, producto.getIdCategoria(), Types.INTEGER);
        st.setString(5, producto.getCantidadPorUnidad());
        st.setBigDecimal(6, producto.getPrecioUnidad());
        st.setObject(7, producto.getUnidadesEnExistencia(), Types.INTEGER);
        st.setObject(8, producto.getUnidadesEnPedido(), Types.INTEGER);
        st.setObject(9, producto.getNivelDeReposicion(), Types.INTEGER);
        st.setBoolean(10, producto.isDescatalogado());
    }
```

### Escritores y lector binario

Estos auxiliares pueden recibir `List<Producto>` si el enunciado usa la interfaz `List`. El lector de abajo comprueba que el fichero contiene una lista de productos. Úsalo con los DAT de la práctica que tú generes.

<!-- DAO -->
```java
    private static void escribirProductosCsv(ArrayList<Producto> productos, String archivo)
            throws IOException {

        try (BufferedWriter escritor = Files.newBufferedWriter(Path.of(archivo))) {
            escritor.write("id;nombre;idProveedor;idCategoria;cantidadPorUnidad;precioUnidad;"
                    + "unidadesEnExistencia;unidadesEnPedido;nivelDeReposicion;descatalogado");
            escritor.newLine();

            for (Producto producto : productos) {
                escritor.write(String.join(";",
                        campoCsv(producto.getId()),
                        campoCsv(producto.getNombre()),
                        campoCsv(producto.getIdProveedor()),
                        campoCsv(producto.getIdCategoria()),
                        campoCsv(producto.getCantidadPorUnidad()),
                        campoCsv(producto.getPrecioUnidad()),
                        campoCsv(producto.getUnidadesEnExistencia()),
                        campoCsv(producto.getUnidadesEnPedido()),
                        campoCsv(producto.getNivelDeReposicion()),
                        producto.isDescatalogado() ? "1" : "0"));
                escritor.newLine();
            }
        }
    }

    private static String campoCsv(Object valor) {
        if (valor == null) {
            return "";
        }

        String texto = valor.toString();
        if (texto.contains(";") || texto.contains("\"")
                || texto.contains("\n") || texto.contains("\r")) {
            return "\"" + texto.replace("\"", "\"\"") + "\"";
        }

        return texto;
    }

    private static void escribirProductosBinario(ArrayList<Producto> productos, String archivo)
            throws IOException {

        try (ObjectOutputStream escritor = new ObjectOutputStream(
                Files.newOutputStream(Path.of(archivo)))) {
            escritor.writeObject(productos);
        }
    }

    private static ArrayList<Producto> leerBinario(String archivo)
            throws IOException, ClassNotFoundException {

        try (ObjectInputStream lector = new ObjectInputStream(
                Files.newInputStream(Path.of(archivo)))) {
            Object objeto = lector.readObject();

            if (!(objeto instanceof ArrayList<?>)) {
                throw new IOException("Expected a product list.");
            }

            ArrayList<Producto> productos = new ArrayList<>();
            for (Object elemento : (ArrayList<?>) objeto) {
                if (!(elemento instanceof Producto)) {
                    throw new IOException("Expected a Producto.");
                }

                productos.add((Producto) elemento);
            }

            return productos;
        }
    }

}
```

**Si el simulacro te pide solo cuatro campos también en la exportación**, deja cuatro columnas en el `SELECT`, en `leerProducto` y en la salida CSV. En el apartado 4 utiliza un `INSERT` de cuatro columnas en `ProductosNoVenta` y llama a `insertarLotes(productos, sql, false)`. En esa variante, la tabla de destino debe poder generar el ID y rellenar u omitir las otras columnas.

## 7. Bloques de prácticas anteriores

### CRUD · Buscar, listar, insertar y recuperar ID, actualizar y borrar

Estos métodos son opcionales. Puedes pegarlos en `DaoImplement` antes de la llave final. Si quieres llamarlos desde una variable de tipo `dao`, declara también sus firmas en la interfaz. `leerProducto` es el auxiliar del apartado 4. En `update` y `delete`, la clave siempre acota las filas que se modifican.

<!-- DAO_EXTRA -->
```java
    public Producto getById(int id) throws SQLException {
        String sql = "SELECT * FROM productos WHERE IdProducto = ?";

        try (Connection conn = DataBaseConnection.connect();
             PreparedStatement st = conn.prepareStatement(sql)) {
            st.setInt(1, id);

            try (ResultSet rs = st.executeQuery()) {
                return rs.next() ? leerProducto(rs) : null;
            }
        }
    }

    public ArrayList<Producto> getAll() throws SQLException {
        String sql = "SELECT * FROM productos ORDER BY IdProducto";
        ArrayList<Producto> lista = new ArrayList<>();

        try (Connection conn = DataBaseConnection.connect();
             PreparedStatement st = conn.prepareStatement(sql);
             ResultSet rs = st.executeQuery()) {
            while (rs.next()) {
                lista.add(leerProducto(rs));
            }
        }

        return lista;
    }

    public int addYRecuperarId(Producto producto) throws SQLException {
        String sql = "INSERT INTO productos "
                + "(Nombre, IdProveedor, Categoria, PrecioUnidad) VALUES (?, ?, ?, ?)";

        try (Connection conn = DataBaseConnection.connect();
             PreparedStatement st = conn.prepareStatement(
                     sql, java.sql.Statement.RETURN_GENERATED_KEYS)) {
            prepararProductoBasico(st, producto);
            st.executeUpdate();

            try (ResultSet claves = st.getGeneratedKeys()) {
                if (claves.next()) {
                    int id = claves.getInt(1);
                    producto.setId(id);
                    return id;
                }
                throw new SQLException("No generated ID.");
            }
        }
    }

    public int update(Producto producto) throws SQLException {
        String sql = "UPDATE productos SET Nombre = ?, IdProveedor = ?, "
                + "Categoria = ?, PrecioUnidad = ? WHERE IdProducto = ?";

        try (Connection conn = DataBaseConnection.connect();
             PreparedStatement st = conn.prepareStatement(sql)) {
            prepararProductoBasico(st, producto);
            st.setInt(5, producto.getId());
            return st.executeUpdate();
        }
    }

    public int delete(int id) throws SQLException {
        String sql = "DELETE FROM productos WHERE IdProducto = ?";

        try (Connection conn = DataBaseConnection.connect();
             PreparedStatement st = conn.prepareStatement(sql)) {
            st.setInt(1, id);
            return st.executeUpdate();
        }
    }
```

Si `add` tiene que devolver las **filas insertadas**, usa `return st.executeUpdate();` y quita `RETURN_GENERATED_KEYS`. Para probar `update` y `delete`, usa el ID de una fila que tú hayas creado. Si la clave es un código de texto, como `Country.Code`, cambia `int` y `setInt` por `String` y `setString`.

### Tarea 2 · Biblioteca de conversiones CSV y DAT

Esta clase trabaja con `ArrayList<String>`, como tu Tarea 2. Conserva la cabecera en la posición `0` y ordena desde la posición `1`. Los cinco métodos mantienen tu estilo de **entrada y salida por parámetro**. Si piden solo entrada, calcula la salida con `conExtension` antes de llamar a los auxiliares, por ejemplo `conExtension(entrada, "", ".dat")` o `conExtension(entrada, "_ord", ".csv")`.

<!-- FILE ficheros/UtilsTxt.java -->
```java
package ficheros;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

public class UtilsTxt {

    public static void fichero_Csv_To_Binario(String entrada, String salida)
            throws IOException {
        escribirBinario(leerCsv(entrada), salida);
        log("CSV a DAT", entrada, salida);
    }

    public static void binario_to_csv(String entrada, String salida)
            throws IOException, ClassNotFoundException {
        escribirCsv(leerBinario(entrada), salida);
        log("DAT a CSV", entrada, salida);
    }

    public static void sortArchivoCSV(String entrada, String salida)
            throws IOException {
        ArrayList<String> lineas = leerCsv(entrada);
        ordenar(lineas);
        escribirCsv(lineas, salida);
        log("Ordenar CSV", entrada, salida);
    }

    public static void ordenar_archivo_binario(String entrada, String salida)
            throws IOException, ClassNotFoundException {
        ArrayList<String> lineas = leerBinario(entrada);
        ordenar(lineas);
        escribirBinario(lineas, salida);
        log("Ordenar DAT", entrada, salida);
    }

    public static void fichero_Binario_To_CSV_Ordenado(String entrada, String salida)
            throws IOException, ClassNotFoundException {
        ArrayList<String> lineas = leerBinario(entrada);
        ordenar(lineas);
        escribirCsv(lineas, salida);
        log("DAT a CSV ordenado", entrada, salida);
    }

    public static String conExtension(String archivo, String sufijo, String extension) {
        Path ruta = Path.of(archivo);
        String nombre = ruta.getFileName().toString();
        int punto = nombre.lastIndexOf('.');
        String base = punto > 0 ? nombre.substring(0, punto) : nombre;
        return ruta.resolveSibling(base + sufijo + extension).toString();
    }

    private static ArrayList<String> leerCsv(String archivo) throws IOException {
        if (!archivo.endsWith(".csv")) {
            throw new IOException("Expected a .csv file.");
        }

        ArrayList<String> lineas = new ArrayList<>();
        try (BufferedReader lector = Files.newBufferedReader(Path.of(archivo))) {
            String linea;
            while ((linea = lector.readLine()) != null) {
                lineas.add(linea);
            }
        }

        return lineas;
    }

    private static void escribirCsv(ArrayList<String> lineas, String archivo)
            throws IOException {

        try (BufferedWriter escritor = Files.newBufferedWriter(Path.of(archivo))) {
            for (String linea : lineas) {
                escritor.write(linea);
                escritor.newLine();
            }
        }
    }

    private static void escribirBinario(ArrayList<String> lineas, String archivo)
            throws IOException {

        try (ObjectOutputStream escritor = new ObjectOutputStream(
                Files.newOutputStream(Path.of(archivo)))) {
            escritor.writeObject(lineas);
        }
    }

    @SuppressWarnings("unchecked")
    private static ArrayList<String> leerBinario(String archivo)
            throws IOException, ClassNotFoundException {

        if (!archivo.endsWith(".dat")) {
            throw new IOException("Expected a .dat file.");
        }

        try (ObjectInputStream lector = new ObjectInputStream(
                Files.newInputStream(Path.of(archivo)))) {
            return (ArrayList<String>) lector.readObject();
        }
    }

    private static void ordenar(ArrayList<String> lineas) {
        if (lineas.size() > 1) {
            lineas.subList(1, lineas.size()).sort(String.CASE_INSENSITIVE_ORDER);
        }
    }

    private static void log(String metodo, String entrada, String salida)
            throws IOException {

        String fecha = LocalDateTime.now().format(
                DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        String registro = fecha + " Metodo: " + metodo
                + " Fichero entrada: " + entrada + " Fichero salida: " + salida;

        try (BufferedWriter escritor = new BufferedWriter(new FileWriter("log_csv.txt", true))) {
            escritor.write(registro);
            escritor.newLine();
        }
    }
}
```

### Tarea 1 · Un objeto por escritura, orden inverso y lectura hasta EOF

Usa estos métodos en una clase de utilidades con imports de `java.io.EOFException`, `java.io.IOException`, `java.io.ObjectInputStream`, `java.io.ObjectOutputStream`, `java.nio.file.Files`, `java.nio.file.Path`, `java.util.ArrayList` y `models.Producto`. Puedes sustituir `Producto` por `Empleado` si esa era la clase original. Usa una pareja de lector y escritor compatible con el fichero que recibas.

```java
static void escribirUnoAUnoInverso(ArrayList<Producto> lista, Path ruta) throws IOException {
    try (ObjectOutputStream salida = new ObjectOutputStream(Files.newOutputStream(ruta))) {
        for (int i = lista.size() - 1; i >= 0; i--) {
            salida.writeObject(lista.get(i));
        }
    }
}

static ArrayList<Producto> leerUnoAUno(Path ruta)
        throws IOException, ClassNotFoundException {
    ArrayList<Producto> lista = new ArrayList<>();

    try (ObjectInputStream entrada = new ObjectInputStream(Files.newInputStream(ruta))) {
        boolean fin = false;
        while (!fin) {
            try {
                lista.add((Producto) entrada.readObject());
            } catch (EOFException e) {
                fin = true;
            }
        }
    }

    return lista;
}
```

Para escribir en orden normal usa `for (Producto producto : lista)` y `salida.writeObject(producto)`. Si el formato pide **solo tipos primitivos**, abre `DataOutputStream` y `DataInputStream`. Un esquema simple guarda primero el número de registros con `writeInt`, luego cada campo con su método. El lector lee el contador con `readInt` y repite exactamente el orden correspondiente con `readUTF`, `readInt` u otros.

### Directorios · Listado de películas

Con `Files.walk` recorres también las subcarpetas. De cada archivo obtienes la extensión, el nombre base y la carpeta de calidad. Este bloque usa `java.io.IOException`, `java.nio.file.Files`, `java.nio.file.Path`, `java.util.Locale`, `java.util.List`, `java.util.stream.Collectors` y `java.util.stream.Stream`.

```java
static List<Path> listarPeliculas(Path carpeta) throws IOException {
    try (Stream<Path> rutas = Files.walk(carpeta)) {
        return rutas.filter(Files::isRegularFile)
                .filter(ruta -> {
                    String nombre = ruta.getFileName().toString().toLowerCase(Locale.ROOT);
                    return nombre.endsWith(".mkv") || nombre.endsWith(".mp4");
                })
                .collect(Collectors.toList());
    }
}
```

Para cada ruta usa `getFileName()` para el nombre y `getParent().getFileName()` para la calidad si tu estructura usa la carpeta padre. Saca la extensión con `lastIndexOf('.')`. Si el año aparece como `(2020)`, puedes extraerlo con `Pattern.compile("\\((\\d{4})\\)")` y `matcher.find()`. Genera una fila con separador `;` siguiendo el orden pedido.

### Variantes rápidas de JDBC

| Situación | Bloque para adaptar |
|---|---|
| Leer un número que puede ser SQL NULL | `rs.getObject("IdProveedor", Integer.class)`. Usa `getBigDecimal` para un precio decimal. |
| Escribir un entero que puede ser SQL NULL | `st.setObject(2, valor, Types.INTEGER)`. |
| Ejecutar SQL de escritura | `int filas = st.executeUpdate();`. Incluye `WHERE` en la actualización o borrado por clave. |
| Consultar una fila o varias | `if (rs.next())` para una, `while (rs.next())` para varias. |
| Procedimiento con entrada y salida | `prepareCall("{call nombre(?, ?)}")`, `setInt(1, valor)`, `registerOutParameter(2, Types.INTEGER)`, `execute()`, `getInt(2)`. |
| Cursor desplazable en una consulta | Abre la sentencia con `ResultSet.TYPE_SCROLL_INSENSITIVE` y `ResultSet.CONCUR_READ_ONLY` si necesitas `first()`, `last()` o `previous()`. |
| Cambiar separador en un fichero de campos simples | Lee cada fila con su separador original y vuelve a unir los campos con `String.join(";", campos)` o `String.join("\t", campos)`. Si reordenas campos, reordena también la cabecera. |

## 8. Comprobaciones antes de correr el Main

- **Esquema y credenciales.** Comprueba la URL, los nombres de las columnas y una categoría que exista. Comprueba los IDs de proveedor y categoría con las tablas de referencia.
- **Rutas.** Un nombre como `productosNuevos.csv` se busca en el directorio de trabajo de Eclipse. Puedes pasar una ruta completa como argumento.
- **Batch.** Prueba con 2 y 12 filas. Para el rollback, fuerza un error de base de datos en el segundo lote en tu copia de prácticas.
- **Exportación.** Verifica que el CSV empieza con cabecera y que solo salen los activos de la categoría seleccionada.
- **Compatibilidad del DAT.** Un `ArrayList<String>`, un `ArrayList<Producto>` y varios objetos escritos uno a uno tienen lectores distintos. Mantén también el paquete de `Producto` si reutilizas un DAT que ya existe.
- **Destino.** Comprueba que `ProductosNoVenta` existe antes de importar el DAT. Si repetiste la importación, revisa si los IDs ya están en la tabla.
