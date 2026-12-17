# Chuleta de código · Simulacro JDBC y ficheros con Neptuno

## Localiza la pieza que necesitas

| Si el enunciado pide… | Bloque |
|---|---|
| Conectar, preparar el DAO y ejecutar pruebas | [1. Proyecto y clases](#1-proyecto-y-clases) |
| Crear una tabla como otra y copiar filas | [2. Crear y copiar](#2-crear-y-copiar) |
| Importar CSV en batch de 10 y una transacción | [3. CSV a MySQL](#3-csv-a-mysql) |
| Consultar por categoría y exportar CSV o DAT | [4. MySQL a CSV o DAT](#4-mysql-a-csv-o-dat) |
| Importar un DAT a otra tabla | [5. DAT a MySQL](#5-dat-a-mysql) |
| Reutilizar CRUD y conversiones de clase | [7. Bloques de prácticas anteriores](#7-bloques-de-prácticas-anteriores) |
| Encontrar un método de apoyo de TXT, CSV, DAT, rutas o directorios | [9. Buscador de métodos de apoyo para ficheros](#9-buscador-de-métodos-de-apoyo-para-ficheros) |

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

### 3.1 Variante del DAO si el parámetro es `File`

*Ampliación de repaso añadida el 17/12/2026, después de la práctica.*

Si el enunciado recibe un `File` en lugar de la ruta como `String`, el `main` construye el fichero y el DAO valida que exista y sea legible. No hace falta cambiar la conexión ni el modelo.

```java
import java.io.File;

// En el main:
File fichero = new File("ficheros/productosNuevos.csv");
int insertados = dao.cargarProductos(fichero);
System.out.println("Productos insertados: " + insertados);
```

#### Adaptar el ejemplo de cuatro columnas del apartado 3

Esta variante reutiliza `leerCsv(String archivo)` del apartado 3 y `insertarLotes(...)` del apartado 6. Si empleas la interfaz `dao`, declara `int cargarProductos(File fichero) throws IOException, SQLException;` y utiliza la firma que corresponda a tu ejercicio.

```java
public int cargarProductos(File fichero) throws IOException, SQLException {
    if (fichero == null || !fichero.isFile() || !fichero.canRead()
            || !fichero.getName().toLowerCase(Locale.ROOT).endsWith(".csv")) {
        throw new IOException("El fichero CSV no es valido");
    }

    ArrayList<Producto> lista = leerCsv(fichero.getPath());

    String sql = "INSERT INTO productos "
            + "(Nombre, IdProveedor, Categoria, PrecioUnidad) VALUES (?, ?, ?, ?)";

    insertarLotes(lista, sql, false);
    return lista.size(); // Solo se devuelve si toda la transaccion ha terminado bien.
}
```

Si prefieres que el método de lectura también reciba `File`, puedes abrirlo directamente:

```java
// Imports adicionales: java.io.FileReader y java.nio.charset.StandardCharsets
try (BufferedReader lector = new BufferedReader(
        new FileReader(fichero, StandardCharsets.UTF_8))) {
    lector.readLine(); // Saltar la cabecera.
    String linea;
    while ((linea = lector.readLine()) != null) {
        String[] campos = linea.split(";", -1);
        // Cambia ";" por "," si el fichero usa comas.
        // Convertir cada campo según su tipo.
    }
}
```

#### Recordatorio para adaptar los campos

- Consulta la cabecera y el SQL antes de preparar el `INSERT`: el orden de los `?` debe coincidir con `setString`, `setObject`, `setBigDecimal`, etc. No incluyas el ID cuando es autoincremental.
- Para formatos sencillos con textos entrecomillados, elimina únicamente las comillas exteriores. `split(",", -1)` conserva los campos vacíos, pero no interpreta comas dentro de comillas.
- Si un entero opcional está vacío, puedes utilizar `st.setObject(posicion, campo.isEmpty() ? null : Integer.valueOf(campo), Types.INTEGER);`. Para un decimal opcional, `st.setBigDecimal(posicion, campo.isEmpty() ? null : new BigDecimal(campo));`.
- Usa `addBatch()` por cada fila, `executeBatch()` cuando se alcancen 10 filas y vuelve a ejecutarlo al final si quedan pendientes. No hagas `commit()` por lote: confirma al final y haz `rollback()` si falla una fila.
- Para comprobarlo, imprime cuántos registros había antes, prueba un fichero erróneo y comprueba que el recuento no ha cambiado; después ejecuta uno correcto.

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

## 9. Buscador de métodos de apoyo para ficheros

Usa **Ctrl+F** con el nombre de la derecha. Los métodos de **9.1 a 9.8** se pueden reunir debajo de los imports de una clase `FicherosApoyo`. Para copiar una operación aislada, copia también el auxiliar que se indica en su explicación.

| Si necesitas… | Busca este método |
|---|---|
| Saber dónde busca Java el archivo | `rutaAbsoluta` |
| Validar si existe y termina en una extensión | `comprobarEntrada` |
| Cambiar extensión o colocar `_ord` | `rutaSalida` |
| Crear la carpeta de salida | `crearCarpetaPadre` |
| Leer TXT entero, leer en Windows-1252 o saltar cabecera | `leerLineas` |
| Leer el TXT quitando un BOM UTF-8 | `leerLineasSinBom` |
| Guardar TXT, reemplazarlo o añadir al final | `escribirLineas` |
| Copiar un archivo byte a byte o moverlo | `copiarArchivo` / `moverArchivo` |
| Separar CSV simple, TSV o delimitador `\|` | `separarSimple` |
| Leer CSV con campos entrecomillados | `separarCsv` |
| Escapar comillas, separadores y saltos al exportar | `formarFilaCsv` |
| Cambiar separador y orden de columnas | `cambiarSeparadorYColumnas` |
| Archivo de productos → objetos, con validación | `leerProductosCsv` |
| Ordenar alfabéticamente conservando la cabecera | `ordenarSinCabecera` |
| Filtrar, invertir o cambiar filas de texto | `filtrarSinCabecera` / `invertirSinCabecera` / `cambiarFila` |
| Añadir al log con fecha y rutas | `anadirLog` |
| Conservar el contenido exacto de un CSV dentro de un DAT | `textoToBinarioExacto` / `binarioToTextoExacto` |
| Escribir y leer una lista en un solo objeto | `escribirListaObjetos` / `leerListaProductos` |
| Escribir objetos uno a uno y parar al final | `escribirProductosUnoAUno` / `leerProductosHastaEof` |
| Elegir los campos y guardar binario sin serializar | `escribirRegistrosBinarios` / `leerRegistrosBinarios` |
| Leer o modificar un entero directamente por posición | `leerEnteroEn` / `cambiarEnteroEn` |
| Listar un nivel o recorrer subdirectorios | `listarPorExtension` |
| Sacar el título, año, calidad y formato de un archivo | `filaPelicula` |

### 9.1 Imports y rutas

Guarda esta cabecera como `ficheros/FicherosApoyo.java` si quieres reunir todos los bloques. Pega los métodos de 9.1 a 9.8 dentro de la clase y añade la llave final. Si tu modelo usa otro paquete, cambia `models.Producto`.

<!-- FILE_SUPPORT -->
```java
package ficheros;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.EOFException;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.RandomAccessFile;
import java.math.BigDecimal;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.function.Predicate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import models.Producto;

public class FicherosApoyo {
```

`Path.of("productos.csv")` se resuelve desde la carpeta de trabajo. Si Eclipse no lo encuentra, imprime `rutaAbsoluta(Path.of("productos.csv"))`. Para una ruta de Windows en el código puedes escribir `Path.of("C:/Practicas/productos.csv")`. Para manejar un `File` que ya tienes, usa `archivo.toPath()`. Si la ruta llega desde `Main`, verifica `args.length` antes de usar `Path.of(args[0])`.

<!-- FILE_SUPPORT -->
```java
    public static Path rutaAbsoluta(Path ruta) {
        return ruta.toAbsolutePath().normalize();
    }

    public static void comprobarEntrada(Path ruta, String extension) throws IOException {
        String nombre = ruta.getFileName().toString().toLowerCase(Locale.ROOT);
        if (!nombre.endsWith(extension.toLowerCase(Locale.ROOT))) {
            throw new IOException("Expected extension " + extension + ": " + ruta);
        }
        if (!Files.isRegularFile(ruta)) {
            throw new IOException("File not found: " + rutaAbsoluta(ruta));
        }
    }

    public static Path rutaSalida(Path entrada, String sufijo, String extension) {
        String nombre = entrada.getFileName().toString();
        int ultimoPunto = nombre.lastIndexOf('.');
        String base = ultimoPunto > 0 ? nombre.substring(0, ultimoPunto) : nombre;
        return entrada.resolveSibling(base + sufijo + extension);
    }

    public static void crearCarpetaPadre(Path salida) throws IOException {
        Path padre = salida.getParent();
        if (padre != null) {
            Files.createDirectories(padre);
        }
    }

    public static void copiarArchivo(Path entrada, Path salida) throws IOException {
        crearCarpetaPadre(salida);
        Files.copy(entrada, salida);
    }

    public static void moverArchivo(Path entrada, Path salida) throws IOException {
        crearCarpetaPadre(salida);
        Files.move(entrada, salida);
    }
```

Ejemplo: `rutaSalida(Path.of("datos/productos.v1.csv"), "_ord", ".dat")` produce `datos/productos.v1_ord.dat`. `copiarArchivo` y `moverArchivo` fallan si el destino existe. Añade `StandardCopyOption.REPLACE_EXISTING` como tercer argumento solo si el ejercicio pide reemplazarlo. Para consultar el tamaño, usa `Files.size(ruta)`. Para borrar un archivo de prueba si existe, usa `Files.deleteIfExists(ruta)`.

### 9.2 Leer TXT y escribir, reemplazar o añadir

`leerLineas` permite conservar o saltar la primera línea y elegir la codificación. Usa `StandardCharsets.UTF_8` normalmente. Para un archivo de clase guardado expresamente en Windows-1252, usa `Charset.forName("windows-1252")`. `leerLineasSinBom` elimina la marca UTF-8 si aparece al principio de la primera línea.

<!-- FILE_SUPPORT -->
```java
    public static ArrayList<String> leerLineas(Path ruta, boolean saltarCabecera,
                                              Charset codificacion) throws IOException {
        ArrayList<String> lineas = new ArrayList<>();

        try (BufferedReader lector = Files.newBufferedReader(ruta, codificacion)) {
            if (saltarCabecera) {
                lector.readLine();
            }

            String linea;
            while ((linea = lector.readLine()) != null) {
                lineas.add(linea);
            }
        }

        return lineas;
    }

    public static ArrayList<String> leerLineasSinBom(Path ruta) throws IOException {
        ArrayList<String> lineas = leerLineas(ruta, false, StandardCharsets.UTF_8);
        if (!lineas.isEmpty() && lineas.get(0).startsWith("\uFEFF")) {
            lineas.set(0, lineas.get(0).substring(1));
        }
        return lineas;
    }

    public static void escribirLineas(Path ruta, List<String> lineas, boolean anadir)
            throws IOException {
        crearCarpetaPadre(ruta);
        StandardOpenOption modo = anadir
                ? StandardOpenOption.APPEND : StandardOpenOption.TRUNCATE_EXISTING;

        try (BufferedWriter escritor = Files.newBufferedWriter(
                ruta, StandardCharsets.UTF_8, StandardOpenOption.CREATE,
                StandardOpenOption.WRITE, modo)) {
            for (String linea : lineas) {
                escritor.write(linea);
                escritor.newLine();
            }
        }
    }
```

| Quieres | Llamada |
|---|---|
| Cargar todas las líneas | `leerLineas(ruta, false, StandardCharsets.UTF_8)` |
| Leer las filas sin cabecera | `leerLineas(ruta, true, StandardCharsets.UTF_8)` |
| Guardar un fichero nuevo o reescribirlo | `escribirLineas(salida, lineas, false)` |
| Añadir una línea a un log | `escribirLineas(log, List.of(mensaje), true)` |
| Leer TODO el texto en un solo `String` | `Files.readString(ruta, StandardCharsets.UTF_8)` |
| Escribir TODO el texto en una sola llamada | `Files.writeString(salida, texto, StandardCharsets.UTF_8)` |

Al añadir al final, el ejemplo de log funciona porque cada escritura del programa termina en salto de línea. Si el fichero ya existe y alguien dejó la última línea sin salto, añade el salto antes del primer registro nuevo. Si necesitas preservar los saltos de línea y la presencia o ausencia de salto final exactamente, usa los métodos de bytes de 9.6.

### 9.3 CSV, TSV, cabecera y cambio de columnas

Para campos simples, `split(Pattern.quote(separador), -1)` interpreta el separador literalmente, incluso `|`. El `-1` conserva las celdas vacías al final. Para filas con comillas usa `separarCsv`, que acepta un delimitador dentro de comillas y las comillas escapadas como `""`. Este lector recibe **una fila física completa**. Si la entrada permite saltos dentro de comillas, necesitarás leer registros completos con un lector CSV que los admita. El escritor sí sabe entrecomillar esos valores.

<!-- FILE_SUPPORT -->
```java
    public static String[] separarSimple(String linea, String separador) {
        return linea.split(Pattern.quote(separador), -1);
    }

    public static ArrayList<String> separarCsv(String linea, char separador)
            throws IOException {
        ArrayList<String> campos = new ArrayList<>();
        StringBuilder campo = new StringBuilder();
        boolean enComillas = false;
        boolean comillasCerradas = false;

        for (int i = 0; i < linea.length(); i++) {
            char actual = linea.charAt(i);

            if (enComillas) {
                if (actual == '"') {
                    if (i + 1 < linea.length() && linea.charAt(i + 1) == '"') {
                        campo.append('"');
                        i++;
                    } else {
                        enComillas = false;
                        comillasCerradas = true;
                    }
                } else {
                    campo.append(actual);
                }
            } else if (actual == separador) {
                campos.add(campo.toString());
                campo.setLength(0);
                comillasCerradas = false;
            } else if (actual == '"' && campo.length() == 0 && !comillasCerradas) {
                enComillas = true;
            } else if (comillasCerradas || actual == '"') {
                throw new IOException("Invalid CSV field: " + linea);
            } else {
                campo.append(actual);
            }
        }

        if (enComillas) {
            throw new IOException("Unclosed CSV quotes: " + linea);
        }

        campos.add(campo.toString());
        return campos;
    }

    public static String formarFilaCsv(char separador, Object... valores) {
        ArrayList<String> campos = new ArrayList<>();

        for (Object valor : valores) {
            String campo = valor == null ? "" : valor.toString();
            if (campo.indexOf(separador) >= 0 || campo.indexOf('"') >= 0
                    || campo.indexOf('\n') >= 0 || campo.indexOf('\r') >= 0) {
                campo = "\"" + campo.replace("\"", "\"\"") + "\"";
            }

            campos.add(campo);
        }

        return String.join(String.valueOf(separador), campos);
    }

    public static void cambiarSeparadorYColumnas(Path entrada, Path salida,
            char separadorEntrada, char separadorSalida, int... orden) throws IOException {

        ArrayList<String> modificadas = new ArrayList<>();

        for (String linea : leerLineasSinBom(entrada)) {
            ArrayList<String> campos = separarCsv(linea, separadorEntrada);
            String[] elegidos = new String[orden.length];

            for (int i = 0; i < orden.length; i++) {
                if (orden[i] < 0 || orden[i] >= campos.size()) {
                    throw new IOException("Column missing: " + orden[i]);
                }
                elegidos[i] = campos.get(orden[i]);
            }

            modificadas.add(formarFilaCsv(separadorSalida, (Object[]) elegidos));
        }

        escribirLineas(salida, modificadas, false);
    }
```

Ejemplo para pasar `EMPRESA,EDAD,NUM_EMPLEADOS` a un TSV con orden `EDAD,EMPRESA,NUM_EMPLEADOS`. Usa `cambiarSeparadorYColumnas(entrada, salida, ',', '\t', 1, 0, 2)`. La primera iteración aplica el mismo cambio a la cabecera. Para conservar el orden, pasa los índices originales, por ejemplo `0, 1, 2`.

### 9.4 De CSV a objetos y de objetos a TXT

Esta variante lee las cuatro columnas del CSV de entrada de Neptuno. Puedes pegarla como alternativa al `leerCsv` del DAO. Depende de `separarCsv` y `leerLineasSinBom`, de modo que soporta comillas en una fila física y elimina el BOM si aparece.

<!-- FILE_SUPPORT -->
```java
    public static ArrayList<Producto> leerProductosCsv(Path archivo, char separador)
            throws IOException {

        ArrayList<String> lineas = leerLineasSinBom(archivo);
        ArrayList<Producto> productos = new ArrayList<>();

        for (int i = 1; i < lineas.size(); i++) {
            String linea = lineas.get(i);
            if (linea.isBlank()) {
                continue;
            }

            ArrayList<String> campos = separarCsv(linea, separador);
            if (campos.size() != 4) {
                throw new IOException("Expected four fields on line " + (i + 1));
            }

            try {
                Producto producto = new Producto();
                producto.setNombre(campos.get(0));
                producto.setIdProveedor(Integer.parseInt(campos.get(1).trim()));
                producto.setIdCategoria(Integer.parseInt(campos.get(2).trim()));
                producto.setPrecioUnidad(new BigDecimal(campos.get(3).trim()));
                productos.add(producto);
            } catch (NumberFormatException e) {
                throw new IOException("Invalid numeric value on line " + (i + 1), e);
            }
        }

        return productos;
    }

    public static void escribirProductosDetalle(Path archivo, List<Producto> productos)
            throws IOException {
        crearCarpetaPadre(archivo);

        try (BufferedWriter escritor = Files.newBufferedWriter(archivo)) {
            for (Producto producto : productos) {
                escritor.write("Nombre: " + producto.getNombre());
                escritor.newLine();
                escritor.write("Precio: " + producto.getPrecioUnidad());
                escritor.newLine();
                escritor.newLine();
            }
        }
    }

    public static void escribirProductosCuatroCampos(Path archivo, List<Producto> productos,
                                                     char separador) throws IOException {
        ArrayList<String> lineas = new ArrayList<>();
        lineas.add(formarFilaCsv(separador, "nombre", "idProveedor", "idCategoria", "precioUnidad"));

        for (Producto producto : productos) {
            lineas.add(formarFilaCsv(separador, producto.getNombre(),
                    producto.getIdProveedor(), producto.getIdCategoria(), producto.getPrecioUnidad()));
        }

        escribirLineas(archivo, lineas, false);
    }
```

Para la versión de Empleado, sustituye el modelo y convierte empresa, edad y número de empleados. El patrón es **fila → campos → objeto → `lista.add(...)`**. Para escribir, el recorrido va al revés: **objeto → getters → línea**.

### 9.5 Ordenar, filtrar, invertir, modificar y registrar

`subList(1, lineas.size())` es una vista de las filas de datos. Ordenarla o invertirla modifica la lista original desde la posición 1. Para un filtrado, el auxiliar devuelve una lista nueva y copia primero la cabecera. Pásale un criterio como `linea -> linea.startsWith("Zumo")`.

<!-- FILE_SUPPORT -->
```java
    public static void ordenarSinCabecera(List<String> lineas) {
        if (lineas.size() > 1) {
            lineas.subList(1, lineas.size()).sort(String.CASE_INSENSITIVE_ORDER);
        }
    }

    public static void invertirSinCabecera(List<String> lineas) {
        if (lineas.size() > 1) {
            Collections.reverse(lineas.subList(1, lineas.size()));
        }
    }

    public static ArrayList<String> filtrarSinCabecera(List<String> lineas,
                                                        Predicate<String> criterio) {
        ArrayList<String> resultado = new ArrayList<>();
        if (!lineas.isEmpty()) {
            resultado.add(lineas.get(0));
        }

        for (int i = 1; i < lineas.size(); i++) {
            if (criterio.test(lineas.get(i))) {
                resultado.add(lineas.get(i));
            }
        }

        return resultado;
    }

    public static void cambiarFila(Path origen, Path destino, int indice,
                                   String nuevaLinea) throws IOException {
        ArrayList<String> lineas = leerLineas(origen, false, StandardCharsets.UTF_8);
        if (indice < 0 || indice >= lineas.size()) {
            throw new IOException("Row index out of range: " + indice);
        }

        lineas.set(indice, nuevaLinea);
        escribirLineas(destino, lineas, false);
    }

    public static void anadirLog(Path log, String metodo, Path entrada, Path salida)
            throws IOException {
        String fecha = LocalDateTime.now().format(
                DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        String registro = fecha + " Metodo: " + metodo
                + " Fichero entrada: " + entrada + " Fichero salida: " + salida;

        escribirLineas(log, List.of(registro), true);
    }
```

Para ordenar por **un campo numérico**, transforma primero las filas en objetos y usa `productos.sort(java.util.Comparator.comparing(Producto::getPrecioUnidad, java.util.Comparator.nullsLast(java.util.Comparator.naturalOrder())))`. Eso ordena por precio y deja al final los valores nulos. Llama al log después de que termine la escritura de salida.

### 9.6 Binarios · Escoge el lector según el escritor

| Qué guardó el escritor | Qué hace el lector |
|---|---|
| La lista en un solo `writeObject(lista)` | Llama una vez a `readObject()` y recupera la lista. |
| Un producto en cada `writeObject(producto)` | Repite `readObject()` y termina al leer el EOF del fichero de práctica. |
| Tipos primitivos en un orden fijo | Usa los `readXxx` correspondientes en el mismo orden. |
| Los bytes del fichero en un único `byte[]` serializado | Recupera el array y escribe esos bytes tal cual. |

Para código de objetos, usa el DAT que has generado tú con el mismo formato y modelo.

<!-- FILE_SUPPORT -->
```java
    public static void escribirListaObjetos(Path archivo, ArrayList<Producto> lista)
            throws IOException {
        crearCarpetaPadre(archivo);
        try (ObjectOutputStream salida = new ObjectOutputStream(Files.newOutputStream(archivo))) {
            salida.writeObject(lista);
        }
    }

    public static ArrayList<Producto> leerListaProductos(Path archivo)
            throws IOException, ClassNotFoundException {
        try (ObjectInputStream entrada = new ObjectInputStream(Files.newInputStream(archivo))) {
            Object objeto = entrada.readObject();
            if (!(objeto instanceof List<?>)) {
                throw new IOException("Expected a product list.");
            }

            ArrayList<Producto> productos = new ArrayList<>();
            for (Object elemento : (List<?>) objeto) {
                if (!(elemento instanceof Producto)) {
                    throw new IOException("Expected a Producto.");
                }

                productos.add((Producto) elemento);
            }
            return productos;
        }
    }

    public static void escribirProductosUnoAUno(Path archivo, List<Producto> lista,
                                                boolean inverso) throws IOException {
        crearCarpetaPadre(archivo);
        try (ObjectOutputStream salida = new ObjectOutputStream(Files.newOutputStream(archivo))) {
            for (int i = 0; i < lista.size(); i++) {
                int posicion = inverso ? lista.size() - 1 - i : i;
                salida.writeObject(lista.get(posicion));
            }
        }
    }

    public static ArrayList<Producto> leerProductosHastaEof(Path archivo)
            throws IOException, ClassNotFoundException {
        ArrayList<Producto> productos = new ArrayList<>();

        try (ObjectInputStream entrada = new ObjectInputStream(Files.newInputStream(archivo))) {
            boolean fin = false;
            while (!fin) {
                try {
                    Object objeto = entrada.readObject();
                    if (!(objeto instanceof Producto)) {
                        throw new IOException("Expected a Producto.");
                    }
                    productos.add((Producto) objeto);
                } catch (EOFException e) {
                    fin = true;
                }
            }
        }

        return productos;
    }

    public static void textoToBinarioExacto(Path entrada, Path salida) throws IOException {
        byte[] datos = Files.readAllBytes(entrada);
        crearCarpetaPadre(salida);

        try (ObjectOutputStream escritor = new ObjectOutputStream(Files.newOutputStream(salida))) {
            escritor.writeObject(datos);
        }
    }

    public static void binarioToTextoExacto(Path entrada, Path salida)
            throws IOException, ClassNotFoundException {
        byte[] datos;

        try (ObjectInputStream lector = new ObjectInputStream(Files.newInputStream(entrada))) {
            Object objeto = lector.readObject();
            if (!(objeto instanceof byte[])) {
                throw new IOException("Expected serialized bytes.");
            }
            datos = (byte[]) objeto;
        }

        crearCarpetaPadre(salida);
        Files.write(salida, datos);
    }
```

El par `textoToBinarioExacto` y `binarioToTextoExacto` conserva la codificación original, las comillas y los saltos exactamente. Como carga el contenido entero, úsalo con ficheros pequeños. Si necesitas **ordenar filas**, trabaja con la lista de líneas de la Tarea 2. Para copiar directamente un archivo grande, usa `copiarArchivo`.

### 9.7 Binario de primitivos y acceso por posición

Este ejemplo escribe un contador y, por registro, **nombre con `writeUTF`, proveedor con `writeInt`, categoría con `writeInt` y precio decimal como texto con `writeUTF`**. El precio viaja como texto para conservar el valor de `BigDecimal`. La plantilla supone que esos cuatro campos tienen valor. Si el formato recibido ya está definido, ajusta los tipos al formato pedido.

<!-- FILE_SUPPORT -->
```java
    public static void escribirRegistrosBinarios(Path archivo, List<Producto> productos)
            throws IOException {
        crearCarpetaPadre(archivo);
        try (DataOutputStream salida = new DataOutputStream(Files.newOutputStream(archivo))) {
            salida.writeInt(productos.size());

            for (Producto producto : productos) {
                salida.writeUTF(producto.getNombre());
                salida.writeInt(producto.getIdProveedor());
                salida.writeInt(producto.getIdCategoria());
                salida.writeUTF(producto.getPrecioUnidad().toPlainString());
            }
        }
    }

    public static ArrayList<Producto> leerRegistrosBinarios(Path archivo) throws IOException {
        ArrayList<Producto> productos = new ArrayList<>();

        try (DataInputStream entrada = new DataInputStream(Files.newInputStream(archivo))) {
            int cantidad = entrada.readInt();
            if (cantidad < 0) {
                throw new IOException("Invalid record count: " + cantidad);
            }

            for (int i = 0; i < cantidad; i++) {
                Producto producto = new Producto();
                producto.setNombre(entrada.readUTF());
                producto.setIdProveedor(entrada.readInt());
                producto.setIdCategoria(entrada.readInt());
                producto.setPrecioUnidad(new BigDecimal(entrada.readUTF()));
                productos.add(producto);
            }
        }

        return productos;
    }

    public static int leerEnteroEn(Path archivo, int indice) throws IOException {
        try (RandomAccessFile fichero = new RandomAccessFile(archivo.toFile(), "r")) {
            fichero.seek(posicionEntero(fichero, indice));
            return fichero.readInt();
        }
    }

    public static void cambiarEnteroEn(Path archivo, int indice, int valor)
            throws IOException {
        comprobarArchivoExistente(archivo);
        try (RandomAccessFile fichero = new RandomAccessFile(archivo.toFile(), "rw")) {
            fichero.seek(posicionEntero(fichero, indice));
            fichero.writeInt(valor);
        }
    }

    private static long posicionEntero(RandomAccessFile fichero, int indice)
            throws IOException {
        long posicion = (long) indice * Integer.BYTES;
        if (indice < 0 || posicion + Integer.BYTES > fichero.length()) {
            throw new IOException("Integer index out of range: " + indice);
        }
        return posicion;
    }

    private static void comprobarArchivoExistente(Path archivo) throws IOException {
        if (!Files.isRegularFile(archivo)) {
            throw new IOException("File not found: " + archivo);
        }
    }
```

`leerEnteroEn` y `cambiarEnteroEn` son para un archivo que contiene **solo enteros consecutivos, sin cabecera**. Cada `int` ocupa cuatro bytes. Para registros de tamaño fijo, la idea es `offset = cabeceraEnBytes + indice * bytesPorRegistro`. Con `writeUTF` el tamaño del campo varía con su contenido, así que necesitas recorrer el fichero o disponer de las posiciones.

### 9.8 Directorios y nombres de películas

Con `recursivo = false` miras solo la carpeta indicada. Con `true` incluyes subdirectorios. Esta variante acepta `.mp4` y `.mkv` cuando los pasas como filtros y toma la calidad de la carpeta padre. Si el nombre contiene `(2020)` lo usa como año. Si el nombre termina en una etiqueta de calidad igual a la carpeta, también la quita del título.

<!-- FILE_SUPPORT -->
```java
    public static List<Path> listarPorExtension(Path carpeta, boolean recursivo,
                                                String... extensiones) throws IOException {
        try (Stream<Path> rutas = recursivo ? Files.walk(carpeta) : Files.list(carpeta)) {
            return rutas.filter(Files::isRegularFile)
                    .filter(ruta -> coincideExtension(ruta, extensiones))
                    .sorted()
                    .collect(Collectors.toList());
        }
    }

    private static boolean coincideExtension(Path archivo, String[] extensiones) {
        String nombre = archivo.getFileName().toString().toLowerCase(Locale.ROOT);

        for (String extension : extensiones) {
            if (nombre.endsWith(extension.toLowerCase(Locale.ROOT))) {
                return true;
            }
        }

        return false;
    }

    public static String filaPelicula(Path ruta) {
        String nombre = ruta.getFileName().toString();
        int punto = nombre.lastIndexOf('.');
        String formato = punto < 0 ? "" : nombre.substring(punto + 1).toLowerCase(Locale.ROOT);
        String titulo = punto < 0 ? nombre : nombre.substring(0, punto);
        Path padre = ruta.getParent();
        Path carpeta = padre == null ? null : padre.getFileName();
        String calidad = carpeta == null ? "" : carpeta.toString();

        Matcher matcher = Pattern.compile("\\((\\d{4})\\)").matcher(titulo);
        String anio = "";
        if (matcher.find()) {
            anio = matcher.group(1);
            titulo = (titulo.substring(0, matcher.start())
                    + " " + titulo.substring(matcher.end())).trim();
        }

        if (!calidad.isEmpty()) {
            titulo = titulo.replaceFirst("\\s+" + Pattern.quote(calidad) + "$", "").trim();
        }

        return formarFilaCsv(';', titulo, anio, calidad, formato);
    }

    public static void exportarPeliculas(Path carpeta, Path csv) throws IOException {
        ArrayList<String> filas = new ArrayList<>();

        for (Path pelicula : listarPorExtension(carpeta, true, ".mkv", ".mp4")) {
            filas.add(filaPelicula(pelicula));
        }

        escribirLineas(csv, filas, false);
    }

}
```

Ajusta en `exportarPeliculas` si el enunciado exige cabecera o un `;` final. Ejemplo: `BDRip/Mi pelicula (2020) BDRip.mkv` se convierte en `Mi pelicula;2020;BDRip;mkv`.

### 9.9 Errores que puedes reconocer por el mensaje

| Error o síntoma | Qué revisar |
|---|---|
| `FileNotFoundException` o `NoSuchFileException` | Imprime la ruta absoluta. Comprueba carpeta, extensión y directorio de trabajo de Eclipse. |
| `invalid stream header: 454D5052` | `454D5052` es `EMPR`. Estás leyendo texto que empieza por `EMPRESA` con un lector de objetos. |
| `ClassCastException` al leer el DAT | Comprueba si guardaste una lista, un objeto suelto o una lista de otro tipo. |
| `NotSerializableException` | Revisa que el modelo y los objetos que contiene admitan serialización. |
| `InvalidClassException` o `ClassNotFoundException` | Comprueba la clase, paquete y versión que se usaron al escribir el DAT. |
| `NumberFormatException` con `18.50` | Usa `BigDecimal` para el precio. Comprueba si el ejercicio usa punto o coma decimal. |
| Todo el CSV queda pegado en una línea | Coloca `newLine()` dentro del `for`. |
| Desaparece la última columna vacía | Usa `split(..., -1)` en el formato de campos simples. |
| La cabecera aparece en medio del fichero | Ordena solo las posiciones a partir de la 1. |
| El log anterior desaparece | Usa apertura en modo `APPEND` o `new FileWriter(ruta, true)`. |
