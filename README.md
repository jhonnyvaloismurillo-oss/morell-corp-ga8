# Morell Corp S.A.S.

Aplicacion web para la gestion de proveedores.

## Informacion academica

- Aprendiz: Jhonny Alejandro Bernal Valois.
- Programa: Tecnologo en Analisis y Desarrollo de Software.
- Ficha: 3336208.
- Institucion: SENA.
- Evidencia: GA8-220501096-AA1-EV01.
- Modalidad: Individual.
- Anio: 2026.

## Alcance

Integracion funcional del modulo de proveedores mediante
React JS, Spring Boot, API REST y MySQL.

## Tecnologias

- Java 17.
- Spring Boot 3.5.8.
- Maven.
- React JS y Vite.
- Node.js y npm.
- MySQL 8.4.
- Git y GitHub.
- Visual Studio Code.

## Arquitectura

- Presentacion: React JS.
- Comunicacion: API REST con HTTP y JSON.
- Logica de negocio: Spring Boot.
- Persistencia: JPA, Hibernate y MySQL.

## Funcionalidades

- Registrar proveedores.
- Listar proveedores.
- Consultar proveedores.
- Actualizar proveedores.
- Eliminar proveedores.
- Validar datos del formulario.
- Controlar NIT duplicados.

## Resultados verificados

- Backend: 9 pruebas unitarias exitosas.
- Frontend: 9 pruebas unitarias exitosas.
- Pruebas funcionales: 6 verificaciones exitosas.
- Integracion: 5 verificaciones exitosas.
- Analisis estatico: 0 errores y 0 advertencias.

## Compilacion del backend

Desde la carpeta backend:

    mvn clean package

## Compilacion del frontend

Desde la carpeta frontend:

    npm ci
    npm test
    npm run lint
    npm run build

## Base de datos

Consultar database/proveedor.sql para conocer el esquema.

Revisar el script antes de ejecutarlo sobre una base existente.
Configurar un usuario MySQL con permisos limitados.

## Seguridad

Las credenciales de MySQL se suministran mediante
variables de entorno.

El backend se ejecuta en localhost:8080.
El frontend utiliza localhost:5173.

La version actual esta destinada a demostraciones academicas
locales. No incorpora autenticacion de usuarios ni autorizacion
por roles para un despliegue en produccion.

## Estado

Modulo de proveedores integrado y probado en ambiente local.

SENA - Colombia - 2026.
