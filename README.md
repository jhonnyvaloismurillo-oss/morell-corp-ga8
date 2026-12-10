# Morell Corp S.A.S.

Sistema integrado de gestión empresarial para una empresa
dedicada a la comercialización de persianas y cortinas.

## Información académica

- Aprendiz: Jhonny Alejandro Bernal Valois.
- Programa: Tecnólogo en Análisis y Desarrollo de Software.
- Ficha: 3336208.
- Institución: SENA.
- Evidencia: GA8-220501096-AA1-EV02.
- Nombre: Módulos integrados.
- Modalidad: Individual.
- Año: 2026.

## Alcance

Integración de los módulos de proveedores, clientes y
autenticación de usuarios mediante una aplicación web
con arquitectura por capas y una base de datos compartida.

Esta versión amplía la evidencia GA8-AA1-EV01.

## Tecnologías

- Java 17.
- Spring Boot.
- Spring Security.
- BCrypt.
- Maven 3.9.12.
- React JS.
- React Router.
- Vite.
- Node.js 24.23.0.
- npm 11.21.3.
- MySQL 8.4.13.
- JPA e Hibernate.
- Git y GitHub.
- Ubuntu Linux de 64 bits.

## Arquitectura

Navegador web
    -> React JS
    -> API REST HTTP/JSON
    -> Spring Security
    -> Controladores
    -> Servicios
    -> Repositorios JPA
    -> MySQL

## Módulos implementados

### Proveedores

- Registro de proveedores.
- Consulta y listado.
- Búsqueda por NIT o razón social.
- Actualización de información.
- Eliminación de proveedores.
- Validación de datos.
- Control de NIT duplicados.

### Clientes

- Registro de clientes.
- Consulta y listado.
- Búsqueda por nombre, documento o correo.
- Actualización de información.
- Desactivación lógica.
- Validación de campos.
- Control de documentos duplicados.
- Integración con la entidad persona.

### Autenticación y autorización

- Inicio y cierre de sesión.
- Contraseñas protegidas mediante BCrypt.
- Sesiones HTTP.
- Protección CSRF.
- Persistencia de sesión al recargar la interfaz.
- Control de acceso mediante roles.
- Restricción de operaciones desde el backend.
- Navegación adaptada a los permisos del usuario.

## Roles y permisos

| Operación | Administrador | Empleado | Cliente |
|-----------|---------------|----------|---------|
| Iniciar sesión | Sí | Sí | Sí |
| Consultar proveedores | Sí | Sí | No |
| Crear proveedores | Sí | No | No |
| Editar proveedores | Sí | No | No |
| Eliminar proveedores | Sí | No | No |
| Consultar clientes | Sí | Sí | No |
| Registrar clientes | Sí | Sí | No |
| Editar datos de clientes | Sí | Sí | No |
| Cambiar estado de clientes | Sí | No | No |

El rol cliente dispone de autenticación, pero no tiene
acceso a los módulos administrativos.

## Base de datos

Nombre: morell_corp_integrado.

Tablas implementadas:

- persona
- cliente
- proveedor
- usuario
- rol

Relaciones:

- cliente.id_persona -> persona.id_persona
- usuario.id_persona -> persona.id_persona
- usuario.id_rol -> rol.id_rol

El esquema integrado se encuentra en:

    database/morell_integrado.sql

El archivo proveedor.sql se conserva como antecedente
de la evidencia EV01.

## Instalación y ejecución

### 1. Base de datos

Revisar el script antes de ejecutarlo.

Desde la raíz del repositorio:

    sudo mysql < database/morell_integrado.sql

Crear un usuario de aplicación con permisos limitados:

    sudo mysql

Ejecutar en MySQL:

    CREATE USER IF NOT EXISTS
    'morell_integrado_app'@'localhost'
    IDENTIFIED BY RANDOM PASSWORD;

    GRANT SELECT, INSERT, UPDATE, DELETE
    ON morell_corp_integrado.*
    TO 'morell_integrado_app'@'localhost';

Guardar la contraseña generada de forma privada.

### 2. Configuración del backend

Desde una terminal Bash:

    cd backend

    export DB_USER=morell_integrado_app

    read -rsp "Contraseña MySQL: " DB_PASSWORD
    echo
    export DB_PASSWORD

La URL de conexión predeterminada es:

    jdbc:mysql://localhost:3306/morell_corp_integrado

Puede personalizarse mediante DB_URL.

### 3. Usuarios de demostración

Para una instalación nueva, configurar las siguientes
variables de entorno:

    read -rsp "Clave administrador: " DEMO_ADMIN_PASSWORD
    echo
    export DEMO_ADMIN_PASSWORD

    read -rsp "Clave empleado: " DEMO_EMPLEADO_PASSWORD
    echo
    export DEMO_EMPLEADO_PASSWORD

    read -rsp "Clave cliente: " DEMO_CLIENTE_PASSWORD
    echo
    export DEMO_CLIENTE_PASSWORD

Las claves deben tener al menos 12 caracteres
y no superar 72 bytes en UTF-8.

Iniciar el backend con el perfil demo:

    mvn spring-boot:run -Dspring-boot.run.profiles=demo

Usuarios creados:

- admin_demo: ADMINISTRADOR.
- empleado_demo: EMPLEADO.
- cliente_demo: CLIENTE.

Las contraseñas corresponden a los valores configurados
por quien realiza la instalación.

La inicialización no reemplaza las contraseñas
de usuarios que ya existen.

Backend disponible en:

    http://localhost:8080

### 4. Ejecución del frontend

Abrir otra terminal desde la raíz del repositorio:

    cd frontend
    npm ci
    npm run dev

Abrir en el navegador:

    http://127.0.0.1:5173

## API REST

### Autenticación

- GET /api/auth/csrf
- POST /api/auth/login
- GET /api/auth/me
- POST /api/auth/logout

### Proveedores

- GET /api/proveedores
- GET /api/proveedores/{id}
- POST /api/proveedores
- PUT /api/proveedores/{id}
- DELETE /api/proveedores/{id}

### Clientes

- GET /api/clientes
- GET /api/clientes/{id}
- POST /api/clientes
- PUT /api/clientes/{id}
- DELETE /api/clientes/{id}

Las operaciones protegidas requieren una sesión válida.
Las solicitudes de modificación requieren protección CSRF
y los permisos correspondientes al rol autenticado.

## Pruebas del software

Backend:

    cd backend
    mvn clean test

Frontend:

    cd frontend
    npm test
    npm run lint
    npm run build

Resultados registrados durante el desarrollo:

| Componente | Pruebas exitosas |
|------------|------------------|
| Servicio de proveedores | 9 |
| Servicio de clientes | 16 |
| Autenticación y roles | 8 |
| Validaciones frontend | 9 |
| Total | 42 |

También se realizaron verificaciones funcionales mediante
curl, consultas SQL y navegación en el navegador.

## Seguridad

- Las credenciales no deben almacenarse en el repositorio.
- Las contraseñas de usuarios se almacenan mediante hash.
- Se aplican permisos limitados al usuario de MySQL.
- Se utilizan sesiones HTTP y protección CSRF.
- El backend se ejecuta en la interfaz local.
- Se excluyen archivos de credenciales, cookies y temporales.

El sistema está destinado a demostraciones académicas
en un entorno local. Un despliegue en producción requiere
configuraciones adicionales de seguridad, HTTPS,
infraestructura y operación.

## Control de versiones

- EV01: etiqueta v1.0.0-ga8.
- EV02: rama ga8-aa1-ev02.

Se conserva la versión anterior como antecedente
del proceso de desarrollo incremental.

## Alcance pendiente del proyecto formativo

La versión actual no representa la totalidad del sistema
empresarial proyectado.

La incorporación de funcionalidades adicionales dependerá
de los requerimientos y diseños del proyecto formativo.

## Autor

Jhonny Alejandro Bernal Valois.

SENA - Colombia - 2026.
