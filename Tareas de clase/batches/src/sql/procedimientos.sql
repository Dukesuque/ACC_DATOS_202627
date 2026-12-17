-- Selecciona la misma base de datos que usarás en la URL JDBC.
-- Ejecuta este script una vez antes de arrancar la aplicación Java.
CREATE PROCEDURE tarea5_calcular_iva(IN importe DECIMAL(12,2))
    SELECT ROUND(importe * 0.21, 2) AS iva;

CREATE PROCEDURE tarea5_total_con_iva(IN importe DECIMAL(12,2), OUT total DECIMAL(13,2))
    SET total = importe + ROUND(importe * 0.21, 2);
