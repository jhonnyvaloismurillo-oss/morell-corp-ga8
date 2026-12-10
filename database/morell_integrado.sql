CREATE DATABASE IF NOT EXISTS morell_corp_integrado
CHARACTER SET utf8mb4
COLLATE utf8mb4_0900_ai_ci;

USE morell_corp_integrado;

CREATE TABLE IF NOT EXISTS rol (
    id_rol INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(50) NOT NULL UNIQUE,
    descripcion VARCHAR(200),
    estado BOOLEAN NOT NULL DEFAULT TRUE,
    CHECK (estado IN (0,1))
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS persona (
    id_persona INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    tipo_documento VARCHAR(20) NOT NULL,
    numero_documento VARCHAR(20) NOT NULL UNIQUE,
    nombres VARCHAR(80) NOT NULL,
    apellidos VARCHAR(80) NOT NULL,
    telefono VARCHAR(20),
    correo VARCHAR(120) UNIQUE,
    direccion VARCHAR(180)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS usuario (
    id_usuario INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    id_persona INT UNSIGNED NOT NULL UNIQUE,
    id_rol INT UNSIGNED NOT NULL,
    nombre_usuario VARCHAR(60) NOT NULL UNIQUE,
    clave_hash VARCHAR(255) NOT NULL,
    estado BOOLEAN NOT NULL DEFAULT TRUE,
    ultimo_acceso DATETIME,
    fecha_creacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (id_persona) REFERENCES persona(id_persona)
        ON DELETE RESTRICT,
    FOREIGN KEY (id_rol) REFERENCES rol(id_rol)
        ON DELETE RESTRICT,
    CHECK (estado IN (0,1))
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS cliente (
    id_cliente INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    id_persona INT UNSIGNED NOT NULL UNIQUE,
    fecha_registro DATE NOT NULL,
    preferencias VARCHAR(300),
    estado BOOLEAN NOT NULL DEFAULT TRUE,
    FOREIGN KEY (id_persona) REFERENCES persona(id_persona)
        ON DELETE RESTRICT,
    CHECK (estado IN (0,1))
) ENGINE=InnoDB;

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
