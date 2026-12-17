# Práctica modo capullo — TechMarket

Práctica de repaso creada el 17/12/2026, después de la práctica de Neptuno.
Trabaja con un esquema propio simplificado de TechMarket; no es el SQL original de clase.

## Enunciado

Implementa un DAO para la tabla `producto` (ID autoincremental, nombre, precio, stock e identificador de categoría). Como apoyo, incluye insertar, buscar por id, listar, actualizar y borrar.

### 1. Tabla de reposición

Crea una tabla `producto_reposicion` con la estructura de `producto` y copia los productos con menos de cinco unidades. Si existe la tabla de reposición, vuelve a crearla. No modifiques la tabla original. Devuelve las filas copiadas.

### 2. Importación de CSV

Implementa `int importarProductos(File fichero)`. Comprueba que el fichero existe, es un fichero legible y su extensión es CSV. Omite la cabecera y procesa los cuatro campos separados por punto y coma. Inserta por lotes de diez, incluido el último lote incompleto. Confirma la transacción completa al final; si falla un dato, revierte toda la importación. Devuelve los productos insertados. No proporciones el id autoincremental.

### 3. Exportación de catálogo

Implementa `File exportarCategoria(String categoria, boolean texto)`. Comprueba que exista la categoría y selecciona sus productos con stock positivo mediante una consulta parametrizada, ordenados por id. Si texto es true, genera un CSV con cabecera y todos los campos; si es false, genera un DAT con el número de productos y los objetos serializados. Devuelve el fichero generado. Si no existen productos disponibles, genera un fichero vacío de registros.

### 4. Importación de catálogo binario

Implementa `int importarProductosBin(File fichero)`. Comprueba que sea un DAT legible, lee el contador y los objetos del apartado anterior. Inserta en la tabla de copia `producto_importado` usando los identificadores originales y una sola transacción. Usa lotes de diez y devuelve los productos copiados. Si un registro falla, deshaz las inserciones del fichero.

## Ejecutar

1. Importa `sql/techmarket_practica.sql` en MySQL sobre un esquema nuevo.
2. Configura `DB_URL`, `DB_USER` y `DB_PASSWORD` si la configuración local de ejemplo no coincide. No guardes contraseñas en GitHub.
3. Abre como proyecto Maven con Java 17 y ejecuta `main.Main` desde la carpeta del proyecto.
4. En una base nueva se esperan 2 productos para reponer, 12 nuevos productos importados (10 + 2), 7 productos de Componentes con existencias y 7 copiados del DAT. Se rechaza `pom.xml` como CSV.
5. Prepara otra base nueva para repetir la prueba: importar de nuevo añadiría productos duplicados y la tabla de copia conserva los IDs.

Los ficheros SQL y CSV de entrada son datos de ejemplo creados para esta práctica, no materiales originales del centro.
