# FiberDesk API

**REST API para la gestión integral de empresas de telecomunicaciones.**

FiberDesk API es el backend de FiberDesk, una plataforma de gestión diseñada para empresas de telecomunicaciones y proveedores de servicios de fibra óptica. Permite administrar clientes, instalaciones, técnicos, incidencias y usuarios desde una API REST segura, organizada y preparada para entornos multiempresa.

## Tecnologías utilizadas

- **Java 21**
- **Spring Boot 4**
- **Spring Security**
- **Spring Data JPA**
- **MySQL**
- **Maven**
- **JWT (JSON Web Tokens)**
- **BCrypt**
- **Jakarta Validation**

## Funcionalidades principales

### Autenticación y seguridad
- Inicio y cierre de sesión.
- Autenticación mediante JWT.
- Renovación automática de tokens (*Refresh Tokens*).
- Rotación y revocación de Refresh Tokens.
- Control de sesiones e inactividad.
- Contraseñas protegidas mediante BCrypt.
- Protección de endpoints mediante Spring Security.

### Gestión multiempresa
- Separación de datos por empresa.
- Aislamiento de consultas y operaciones.
- Usuarios asociados a empresas.
- Gestión de roles y permisos.

### Control de acceso (RBAC)
Implementación de un sistema de autorización basado en roles y permisos.

Roles principales:
- Administrador.
- Supervisor.
- Técnico.

Los permisos se comprueban tanto a nivel de endpoint como de operación.

### Módulos de gestión

| Módulo | Funcionalidades |
|---|---|
| Clientes | Listado, búsqueda, creación, edición, eliminación lógica y recuperación. |
| Instalaciones | Programación, asignación de técnicos y seguimiento de instalaciones. |
| Técnicos | Alta, edición, desactivación y reactivación. |
| Incidencias | Gestión, seguimiento, prioridades y estados. |
| Usuarios | Administración de usuarios de la plataforma. |
| Configuración | Gestión de parámetros de empresa. |
| Auditoría | Registro de actividades y operaciones. |
| Dashboard | Estadísticas y datos generales de cada módulo. |

### Auditoría
- Registro de operaciones realizadas.
- Identificación del usuario que realiza cada acción.
- Almacenamiento de información anterior y posterior a los cambios.
- Registro de actividad por empresa.

## Arquitectura

El proyecto sigue una arquitectura por capas para separar responsabilidades y facilitar el mantenimiento:

```text
src/main/java/com/fiberdesk/api/
│
├── config/
├── controller/
├── dto/
├── entity/
├── exception/
├── repository/
├── security/
└── service/
```

Responsabilidades principales:

- **Controller:** gestión de endpoints HTTP.
- **Service:** lógica de negocio.
- **Repository:** acceso a datos mediante Spring Data JPA.
- **Entity:** entidades y relaciones de base de datos.
- **DTO:** objetos de transferencia de datos.
- **Security:** autenticación, autorización y gestión de usuarios autenticados.
- **Config:** configuración general de la aplicación.

## Requisitos previos

Antes de ejecutar el proyecto necesitas:

- Java 21.
- MySQL 8 o superior.
- Maven (o utilizar el Maven Wrapper incluido).

## Instalación y ejecución

### 1. Clonar el repositorio

```bash
git clone https://github.com/ortizmoldef/fiberdeskapi.git
```

### 2. Acceder al proyecto

```bash
cd fiberdeskapi
```

### 3. Configurar la base de datos

Crea una base de datos MySQL para FiberDesk y configura las credenciales de conexión en las variables de entorno correspondientes.

### 4. Configurar variables de entorno

Configura las variables necesarias para la conexión a MySQL y la firma de los JWT.

No incluyas credenciales, claves privadas ni secretos en el repositorio.

### 5. Ejecutar la aplicación

En Windows:

```bash
mvnw.cmd spring-boot:run
```

O mediante Maven:

```bash
mvn spring-boot:run
```

La API estará disponible en:

```text
http://localhost:8080
```

La versión de la API utiliza el prefijo:

```text
/api/v1
```

## Endpoints principales

| Recurso | Endpoint |
|---|---|
| Autenticación | `/api/v1/auth` |
| Clientes | `/api/v1/clients` |
| Instalaciones | `/api/v1/installations` |
| Técnicos | `/api/v1/technicians` |
| Incidencias | `/api/v1/incidents` |
| Usuarios | `/api/v1/users` |
| Configuración | `/api/v1/configuration` |
| Auditoría | `/api/v1/audit` |

Los endpoints están protegidos según los requisitos de autenticación y permisos de cada operación.

## Proyecto relacionado

FiberDesk está compuesto por un frontend desarrollado con Angular y este backend desarrollado con Java y Spring Boot.

- **Frontend:** [FiberDesk](https://github.com/ortizmoldef/fiberdesk)
- **Backend:** FiberDesk API

## Autor

Desarrollado por **Fernando Ortiz**.

Proyecto personal orientado al desarrollo de una aplicación empresarial utilizando Java, Spring Boot, Angular y MySQL.

---

**FiberDesk API — Gestión, seguridad y control para empresas de telecomunicaciones.**
