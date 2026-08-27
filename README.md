# Trattoria Da Noi — Restaurant Operations Platform

Sistema de gestión de reservas y operaciones para **Trattoria Da Noi**, un restobar y emporio gastronómico de Barrio Italia, Santiago de Chile.

> Repositorio: `Sistema-de-Gestion-de-Reservas-Trattoria`<br>
> Producto: `restaurant-operations-platform`

## Problema que resuelve

La operación de reservas de un restaurante con distintos salones no se limita a guardar nombres y horarios. El equipo necesita saber qué mesas están disponibles, aplicar reglas distintas por zona, evitar traslapes, confirmar reservas especiales y anticipar fechas de alta demanda. Además, el emporio necesita una forma simple de estimar precios de venta sin separar el costeo del resto de la operación.

Esta plataforma centraliza esos procesos en una experiencia pública de reserva y un portal interno para el personal. El alcance actual es un **MVP demostrable**: implementa las reglas principales y una interfaz completa, pero todavía requiere trabajo de integración y despliegue antes de operar en producción.

## Usuarios y permisos

| Usuario | Necesidad principal | Acceso actual |
| --- | --- | --- |
| Cliente | Elegir fecha, hora, zona y mesa; registrar sus datos; adherirse al Club Da Noi y preseleccionar gnocchi el día 29 | Reserva pública y consulta pública de mesas |
| Recepcionista | Revisar la agenda diaria y confirmar, cancelar o marcar asistencia | Dashboard, reservas y simulador de costeo mediante JWT |
| Administrador | Gestionar al personal y la configuración operativa | Todo lo anterior, además de registro de usuarios y creación de mesas |

La API aplica autorización por rol con Spring Security. Las rutas internas aceptan `ADMIN` o `RECEPCIONISTA`; la administración de usuarios y mesas queda reservada a `ADMIN`.

## Funcionalidades

- Reservas por fecha, hora, zona y mesa.
- Prevención de reservas superpuestas dentro de una ventana de dos horas.
- Confirmación automática en Salón Principal y Terraza/Emporio.
- Estado `PENDIENTE` para reservas del Comedor de la Nonna, que requieren revisión humana.
- Regla del día 29 con preselección de “Gnocchi de la Fortuna”.
- Captura de email, teléfono y consentimiento para el Club Da Noi.
- Dashboard diario con estados `PENDIENTE`, `CONFIRMADA`, `ASISTIDA` y `CANCELADA`.
- Simulador de food cost con margen bruto objetivo de 70%:

  ```text
  precio de venta = costo de ingredientes / (1 - 0,70)
  ```

- Autenticación sin sesión mediante JWT y contraseñas BCrypt.
- Contrato REST navegable mediante OpenAPI/Swagger UI.

## Capturas

Las capturas corresponden a la aplicación Angular incluida en este repositorio y utilizan datos con la misma forma que la semilla local.

### Reserva pública y selección de mesa

![Flujo público de reservas de Trattoria Da Noi](docs/screenshots/reservation-flow.png)

### Acceso del personal

![Inicio de sesión del portal de personal](docs/screenshots/staff-login.png)

## Arquitectura

```mermaid
flowchart LR
    C[Cliente] --> SPA[Angular 21 SPA]
    S[Recepcionista / Admin] --> SPA
    SPA -->|HTTP + JSON| API[Spring Boot 3.4 REST API]
    SPA -->|Bearer JWT| API
    API --> AUTH[Spring Security + JWT]
    API --> DOM[Reservas · Mesas · Costeo]
    AUTH --> DB[(PostgreSQL 16)]
    DOM --> DB
    API --> DOCS[OpenAPI / Swagger UI]
```

El monorepositorio separa el cliente y el servidor:

```text
.
├── backend/
│   ├── src/main/java/cl/danoi/reservas/
│   │   ├── auth/       # Login, usuarios, roles y JWT
│   │   ├── mesa/       # Mesas y zonas del restaurante
│   │   ├── reserva/    # Reglas de disponibilidad y estados
│   │   ├── costeo/     # Simulación de precio de venta
│   │   └── common/     # Configuración, errores y semilla
│   └── src/test/       # Pruebas unitarias de reglas de negocio
├── frontend/
│   └── src/app/
│       ├── core/       # Guards, interceptor JWT, modelos y servicios
│       └── features/   # Reserva, login, dashboard y costeo
├── docker/init.sql     # Esquema y semilla inicial de PostgreSQL
├── docs/screenshots/   # Evidencia visual del producto
└── docker-compose.yml  # PostgreSQL + backend
```

### Stack

| Capa | Tecnología |
| --- | --- |
| Frontend | Angular 21, TypeScript 5.9, Signals, Signal Forms, RxJS, CSS propio |
| Backend | Java 21, Spring Boot 3.4, Spring Web, Spring Data JPA, Spring Security |
| Datos | PostgreSQL 16; H2 para pruebas |
| Seguridad | JWT HMAC-SHA384, BCrypt y autorización por roles |
| API | OpenAPI 3 y Swagger UI |
| Infraestructura local | Docker y Docker Compose |

## Demo local

### Requisitos

- Docker Desktop activo.
- Java 21 y Maven para ejecutar o probar el backend sin Docker.
- Node.js y npm para ejecutar el frontend.

### 1. Configuración opcional

El proyecto incluye valores predeterminados exclusivos para la demo local. Para cambiarlos, copie el archivo de ejemplo y edite su copia; `.env` no se versiona.

```bash
cp .env.example .env
```

### 2. Base de datos y API

Desde la raíz:

```bash
docker compose up --build -d
docker compose ps
```

Compose levanta actualmente dos servicios:

- PostgreSQL: `localhost:5432`
- API Spring Boot: `http://localhost:8080`

Comprobación rápida:

```bash
curl http://localhost:8080/api/mesas
```

Swagger UI queda disponible en [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html).

### 3. Frontend

En otra terminal:

```bash
cd frontend
npm ci
npm start
```

Abra [http://localhost:4200](http://localhost:4200). El frontend todavía no está incluido como servicio de Compose.

### Semilla incluida

En una base nueva se crean:

- 3 zonas: Comedor de la Nonna, Salón Principal y Terraza/Emporio.
- 26 mesas con capacidades de 2, 4 o 6 personas.
- 3 usuarios internos de demostración.

| Rol | Email | Contraseña de demo |
| --- | --- | --- |
| Administrador | `admin@danoi.cl` | `admin123` |
| Recepcionista | `recepcion@danoi.cl` | `recepcion123` |
| Administrador secundario | `admin1@danoi.cl` | `admin1234` |

> Estas credenciales se regeneran al iniciar el backend y son únicamente para desarrollo local. Deben eliminarse o reemplazarse antes de cualquier despliegue compartido.

Para recrear por completo la base de demo:

```bash
docker compose down -v  # elimina el volumen local y sus datos
docker compose up --build -d
```

## Recorrido de demostración

1. En `/`, elija el Salón Principal y cree una reserva: su estado inicial será `CONFIRMADA`.
2. Repita el flujo en el Comedor de la Nonna: la reserva quedará `PENDIENTE`.
3. Ingrese en `/login` como recepcionista y cambie la reserva pendiente a `CONFIRMADA`.
4. Desde el dashboard, marque una reserva como `ASISTIDA` o `CANCELADA`.
5. Seleccione un día 29 para visualizar la experiencia especial de gnocchi.
6. Abra `/costeo`, ingrese una receta y un costo de ingredientes para obtener el precio sugerido.

## Flujos cubiertos por pruebas

La suite backend versionada contiene cuatro pruebas unitarias:

| Flujo | Resultado esperado | Archivo |
| --- | --- | --- |
| Reserva en Comedor de la Nonna | Se crea como `PENDIENTE` | `ReservaServiceTest` |
| Reserva en Salón Principal | Se crea como `CONFIRMADA` | `ReservaServiceTest` |
| Mesa con reserva en la ventana horaria | Se rechaza con una excepción de negocio | `ReservaServiceTest` |
| Receta con costo de $3.000 y margen de 70% | Sugiere precio de $10.000 y food cost de 30% | `CosteoServiceTest` |

Ejecución local:

```bash
cd backend
mvn test
```

```bash
cd frontend
npm test -- --watch=false
```

El frontend cuenta por ahora con una prueba básica del shell de la aplicación. Aún faltan pruebas de componentes, integración HTTP y recorridos end-to-end.

## API principal

| Método | Ruta | Acceso | Propósito |
| --- | --- | --- | --- |
| `POST` | `/api/auth/login` | Público | Obtener un JWT de personal |
| `POST` | `/api/auth/register` | Admin | Crear un usuario interno |
| `GET` | `/api/mesas` | Público | Listar o filtrar mesas por zona |
| `POST` | `/api/mesas` | Admin | Crear una mesa |
| `POST` | `/api/reservas` | Público | Crear una reserva |
| `GET` | `/api/reservas?fecha=YYYY-MM-DD` | Staff | Consultar la agenda del día |
| `PUT` | `/api/reservas/{id}/estado` | Staff | Cambiar el estado de una reserva |
| `POST` | `/api/costeo/simular` | Staff | Calcular el precio sugerido de una receta |

## Estado de despliegue

| Entorno | Estado |
| --- | --- |
| PostgreSQL local | Configurado mediante Docker Compose |
| Backend local | Dockerfile y servicio Compose disponibles |
| Frontend local | Disponible mediante Angular CLI; fuera de Compose |
| CI/CD | No configurado |
| Hosting público | No desplegado; no existe una URL de demo verificada |
| Producción | No listo |

Antes de desplegar se deben externalizar todos los secretos, retirar las cuentas de demostración, parametrizar la URL de la API del frontend, restringir CORS, agregar health checks, automatizar pruebas y crear una imagen de producción para el frontend.

### Limitaciones conocidas

- La pantalla pública intenta consultar la agenda protegida para calcular ocupación. Debe reemplazarse por un endpoint público que exponga solo disponibilidad, sin datos personales.
- Los servicios Angular utilizan `http://localhost:8080` como URL fija.
- Compose no incluye health checks ni espera activa de PostgreSQL.
- No hay pruebas end-to-end ni evidencia de carga, accesibilidad o seguridad.
- El historial del simulador de costeo vive únicamente en memoria del navegador.

## Limpieza del repositorio

Los artefactos de Maven y Angular, dependencias instaladas, archivos del sistema, configuraciones locales del editor, secretos `.env` y cobertura están excluidos mediante `.gitignore`. El repositorio conserva únicamente código fuente, configuración reproducible, documentación y capturas del producto.
