-- Esquema independiente de repaso. No ejecutar sobre la base de clase.
CREATE DATABASE techmarket_practica CHARACTER SET utf8mb4;
USE techmarket_practica;

CREATE TABLE categoria (
    id_categoria INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(80) NOT NULL UNIQUE
);

CREATE TABLE producto (
    id_producto INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(120) NOT NULL,
    precio DECIMAL(10,2) NOT NULL CHECK (precio >= 0),
    stock INT NOT NULL DEFAULT 0 CHECK (stock >= 0),
    id_categoria INT NOT NULL,
    FOREIGN KEY (id_categoria) REFERENCES categoria(id_categoria)
);

INSERT INTO categoria (nombre) VALUES ('Componentes'), ('Perifericos');

INSERT INTO producto (nombre, precio, stock, id_categoria) VALUES
('Monitor 24', 149.99, 3, 2),
('SSD 1 TB', 72.50, 15, 1),
('Raton USB', 14.90, 0, 2),
('Memoria RAM 16 GB', 43.00, 9, 1);
