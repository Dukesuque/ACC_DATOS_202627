# NeptunoCRUD — Prueba 26-27

Proyecto Maven de partida ampliado en los paquetes originales `conexion`, `modelo`, `dao` y `main`.

## Ejecutar

1. Importa `sql/bd_neptuno2.sql` del material facilitado en una base de pruebas nueva.
2. Copia `productosError.csv` y `productosNuevos.csv` originales a `ficheros/`.
3. Configura `src/main/resources/bd.properties` con los datos de tu MySQL local (la contraseña está vacía de ejemplo).
4. Abre como proyecto Maven con Java 17 o posterior y ejecuta `main.MainExamen` desde la raíz de este proyecto.
5. Tras ejecutar correctamente, se generan o sobrescriben `ficheros/productos_cat_bebidas.csv` y `ficheros/productos_cat_carnes.dat`.

Para repetir las comprobaciones, vuelve a preparar un esquema de pruebas nuevo. La importación correcta modifica los datos de la copia de pruebas.

## Cambios

- `dao/ProductoDAO.java`: crear tabla de suspendidos, cargar CSV por lotes y exportar CSV/DAT por categoría.
- `modelo/Producto.java`: Serializable para permitir la exportación binaria.
- `main/MainExamen.java`: demostración en el orden del enunciado.

La conexión y el CRUD de partida se conservan.

Los adjuntos originales de Moodle (SQL y CSV de entrada) no están publicados aquí. Los ficheros de salida se deben generar ejecutando MainExamen. La comprobación local ejecutó el Java sobre una base SQLite de pruebas mediante un adaptador JDBC temporal; en MySQL los identificadores autoincrementales pueden ser distintos.
