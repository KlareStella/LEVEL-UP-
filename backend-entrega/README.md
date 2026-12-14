# Backend — Sistema de Ventas

## Descripción

API REST desarrollada con Java, Spring Boot y MySQL para administrar usuarios, categorías, productos y boletas de un sistema de ventas.

El backend permite registrar productos, consultar existencias, gestionar usuarios y procesar ventas con descuentos, validación de stock y estados de boleta.

Este módulo forma parte de un proyecto grupal de desarrollo fullstack.

## Tecnologías utilizadas

- Java 21 (versión de compilación)
- Spring Boot 4.2.0
- Spring Data JPA / Hibernate
- MySQL 8.4
- Maven
- Spring Security y BCrypt
- Springdoc OpenAPI / Swagger
- JUnit y Mockito
- Visual Studio Code

## Estructura del proyecto

```text
backend/
├── src/
│   ├── main/
│   │   ├── java/tienda_backend/
│   │   │   ├── config/
│   │   │   ├── controller/
│   │   │   ├── dto/
│   │   │   ├── entidades/
│   │   │   ├── exception/
│   │   │   ├── repository/
│   │   │   ├── service/
│   │   │   └── BackendApplication.java
│   │   └── resources/
│   │       └── application.properties
│   └── test/
│       └── java/tienda_backend/
├── pom.xml
├── mvnw
├── mvnw.cmd
└── README.md
```

## Modelo de datos

El sistema utiliza cinco entidades:

| Entidad | Descripción |
|---|---|
| usuario | Almacena usuarios y roles |
| categoria | Organiza los productos |
| producto | Registra precios y stock |
| boleta | Registra ventas, totales y estados |
| detalleBoleta | Almacena los productos de cada boleta |

Relaciones:

- Una categoría tiene muchos productos.
- Un usuario puede tener varias boletas.
- Una boleta contiene varios detalles.
- Un producto puede aparecer en múltiples detalles.

## Configuración de MySQL

Crear la base de datos:

```sql
CREATE DATABASE IF NOT EXISTS tienda_db
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;
```

Configurar la conexión en `application.properties`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/tienda_db
spring.datasource.username=${DB_USER:root}
spring.datasource.password=${DB_PASSWORD}
spring.jpa.hibernate.ddl-auto=update
server.port=8081
```

El proyecto requiere configurar `DB_PASSWORD` como variable de entorno. No se deben guardar contraseñas directamente en el repositorio.

En PowerShell:

```powershell
$env:DB_PASSWORD = "CONTRASEÑA_LOCAL"
```

## Ejecutar el backend

Desde la carpeta que contiene `pom.xml`:

```powershell
.\mvnw.cmd clean compile
.\mvnw.cmd spring-boot:run
```

El servidor se ejecuta en:

`http://localhost:8081`

Se requiere MySQL en funcionamiento antes de iniciar Spring Boot.

## Documentación Swagger

Con la aplicación iniciada:

- Swagger UI: `http://localhost:8081/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8081/v3/api-docs`

## Endpoints principales

| Método | Endpoint | Función |
|---|---|---|
| GET | `/api/v1/categorias` | Listar categorías |
| POST | `/api/v1/categorias` | Crear categoría |
| GET | `/api/v1/productos` | Listar productos |
| POST | `/api/v1/productos` | Registrar producto |
| PUT | `/api/v1/productos/{id}` | Actualizar producto |
| DELETE | `/api/v1/productos/{id}` | Eliminar producto |
| POST | `/api/v1/usuarios/registro` | Registrar usuario |
| GET | `/api/v1/usuarios` | Consultar usuarios |
| PUT | `/api/v1/usuarios/{id}` | Actualizar usuario |
| DELETE | `/api/v1/usuarios/{id}` | Eliminar usuario |
| GET | `/api/v1/boletas` | Consultar boletas |
| POST | `/api/v1/boletas` | Crear boleta pendiente |
| PATCH | `/api/v1/boletas/{id}/confirmar` | Confirmar venta |
| PATCH | `/api/v1/boletas/{id}/rechazar` | Rechazar venta |

Consultar Swagger para ver todos los endpoints, parámetros y modelos disponibles.

## Lógica de ventas

El sistema permite:

- Calcular subtotales por producto.
- Calcular el total de la boleta.
- Aplicar descuentos porcentuales.
- Comprobar la disponibilidad de stock.
- Descontar unidades al confirmar una venta.
- Registrar boletas pagadas o rechazadas.
- Impedir confirmar nuevamente una boleta procesada.

La confirmación se realiza mediante transacciones de base de datos.

El estado `PAGADA` representa una confirmación interna; no implica integración con un proveedor de pagos externo.

## Seguridad

Se utiliza Spring Security con autenticación HTTP Basic y contraseñas almacenadas mediante BCrypt.

Roles disponibles:

- `ADMIN`: administración de usuarios, productos, categorías y boletas.
- `VENDEDOR`: gestión de boletas y consulta pública de productos.
- `CLIENTE`: registro y consulta de los recursos públicos.

Las operaciones protegidas requieren autenticación. Los permisos deben verificarse antes de integrar nuevas pantallas.

HTTP Basic está configurado para pruebas locales; cualquier despliegue externo debe utilizar HTTPS y revisar la autenticación.

## Datos iniciales

Existe un cargador de datos para desarrollo (`dataLoader.java`), activado mediante el perfil `dev`.

Para crear usuarios de prueba deben proporcionarse las variables `SEED_ADMIN_PASSWORD` y `SEED_VENDEDOR_PASSWORD`.

Ejecutar con el perfil de desarrollo:

```powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=dev"
```

No incluir las contraseñas de prueba en el repositorio.

## Pruebas automatizadas

El proyecto incluye pruebas JUnit y Mockito para:

- Validación de productos.
- Validación de precios y stock.
- Cálculo de totales de boletas.
- Control de stock insuficiente.
- Aplicación de descuentos.
- Prevención de confirmaciones duplicadas.

Ejecutar todas las pruebas:

```powershell
.\mvnw.cmd test
```

Las pruebas unitarias de productos y boletas también pueden ejecutarse por separado:

```powershell
.\mvnw.cmd "-Dtest=productoServiceTest,boletaServiceTest" test
```

## Integración con frontend

URL base local:

`http://localhost:8081/api/v1`

CORS está configurado para los orígenes locales:

- `http://localhost:3000`
- `http://localhost:5173`
- `http://localhost:4200`

Los endpoints protegidos requieren autenticación.


## Cambios de la EP3
Ver `CAMBIOS_EP3.md` en la raíz del proyecto (modelos completos, CORS en Spring Security, refresh token rotativo, `/auth/me` y Swagger documentado).

## Variables de entorno para ejecutar en local

| Variable | Para qué sirve |
|---|---|
| `JWT_SECRET` | Clave de firma de los tokens (mínimo 32 caracteres). **Obligatoria.** |
| `DB_PASSWORD` | Contraseña de MySQL/MariaDB (vacía por defecto en XAMPP). |
| `SPRING_PROFILES_ACTIVE=dev` | Activa el perfil `dev`, que crea usuarios y datos de demostración. |
| `SEED_ADMIN_PASSWORD`, `SEED_VENDEDOR_PASSWORD` | Contraseñas de `admin@duoc.cl` y `vendedor@duoc.cl` (solo con el perfil `dev`). |
| `CORS_ORIGINS` | Orígenes permitidos por CORS en producción (por defecto, `localhost`). |

La base `tienda_db` debe existir antes de arrancar: `CREATE DATABASE tienda_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;`
