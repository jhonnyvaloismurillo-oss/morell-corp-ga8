CREATE DATABASE IF NOT EXISTS morell_proveedor_demo
CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
USE morell_proveedor_demo;
CREATE TABLE IF NOT EXISTS proveedor (
    id_proveedor INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    nit VARCHAR(20) NOT NULL UNIQUE,
    razon_social VARCHAR(120) NOT NULL,
    contacto VARCHAR(100),
    telefono VARCHAR(20),
    correo VARCHAR(120),
    direccion VARCHAR(180),
    estado BOOLEAN NOT NULL DEFAULT TRUE,
    CHECK (estado IN (0,1))
) ENGINE=InnoDB;
