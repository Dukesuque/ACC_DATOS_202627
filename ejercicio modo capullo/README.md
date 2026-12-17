# Ejercicio modo capullo — TechMarket

Práctica de repaso creada el 17/12/2026, después de la práctica de Neptuno.
Trabaja con un esquema propio simplificado de TechMarket; no es el SQL original de clase.

## Enunciado

Implementa un DAO para la tabla `producto` (ID autoincremental, nombre, precio, stock e identificador de categoría). Incluye insertar, buscar por id, listar, actualizar y borrar.

1. Crea una tabla `producto_reposicion` con la estructura de `producto` y copia los productos con menos de cinco unidades. Si existe la tabla de reposición, vuelve a crearla. Devuelve las filas copiadas.
2. Lee un fichero CSV recibido como `File`, omite la cabecera e importa los productos. Los campos van separados por punto y coma. Inserta por lotes de cinco y confirma la transacción completa al final; si falla un dato, revierte toda la importación.
3. Busca el producto con ID 1 y muéstralo.
4. Lista los productos y muestra cuántos hay.

## Ejecutar

1. Importa `sql/techmarket_practica.sql` en MySQL sobre un esquema nuevo.
2. Configura las variables de entorno `DB_URL`, `DB_USER` y `DB_PASSWORD` si no coinciden con la configuración local de ejemplo. No guardes contraseñas en el repositorio.
3. Abre como proyecto Maven con Java 17 y ejecuta `main.Main` desde la carpeta del proyecto.
4. En una base recién creada se esperan 2 productos para reponer, 7 nuevos productos importados (5 + 2) y 11 productos totales. No repitas la importación sobre los mismos datos, ya que añadiría duplicados.

La carpeta SQL y el fichero CSV son datos de ejemplo creados para esta práctica, no materiales originales del centro.
