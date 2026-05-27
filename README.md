# Sistema de Gestión de Reservas - Trattoria Da Noi 🍝
> *"L’arte di mangiare bene" — Una mezcla digital premium de tradición, nostalgia familiar y optimización gastronómica en Barrio Italia.*

Este es el repositorio oficial del Sistema de Gestión de Reservas omnicanal diseñado a medida para **Trattoria Da Noi** (Santiago, Chile), un restobar e histórico emporio gastronómico. El sistema unifica la operación física de sus comedores tradicionales, introduce reglas de negocio inteligentes para eventos de alta demanda como el **"Día del Gnocchi"** (cada 29 de mes) y provee un panel administrativo para el costeo financiero de recetas del emporio.

---

## 🚀 Características Clave

*   **Gestión Inteligente de Mesas por Zonas:**
    *   **Comedor de la Nonna (Zona Histórica):** Reservas de alta fidelización emocional que requieren confirmación del recepcionista para asegurar un trato premium personalizado.
    *   **Salón Principal (Zona de Arte):** Flujo dinámico y reservación 100% automatizada rodeada de obras de Santos Guerra.
    *   **Terraza y Emporio (Zona Casual):** Mesas exteriores y control de clientes de paso (Take Away).
*   **Regla Especial del 29 (Día del Gnocchi):**
    *   Sugerencia y pre-selección digital del plato tradicional de *Gnocchi de la Fortuna* en la vista del cliente.
    *   Alertas visuales en el Dashboard de administración advirtiendo sobre la necesidad de alta rotación de mesas (máx. 90 minutos de estadía sugerida) y optimización en la fábrica de pastas.
*   **Módulo Administrativo de Costeo (Food Cost):**
    *   Calculadora financiera basada en la fórmula de margen de la trattoria:
        $$P_v = \frac{C_i}{1 - \mu}$$
        Donde el factor de margen bruto objetivo $\mu = 0.70$ (asegurando que el costo de ingredientes sea $\le 30\%$). Permite simular de forma sencilla el precio de venta recomendado ($P_v$) de nuevos lanzamientos del Emporio (ej. *Agnolotti de Alcachofas*).
*   **Captura CRM para Fidelización Directa:**
    *   Formulario de reservas con opción de suscripción al **Club Da Noi**, capturando perfiles de contacto (email, teléfono, preferencias de salón) directamente del cliente final para reducir la dependencia de agregadores externos (Rappi, Uber Eats).
*   **Seguridad y Autenticación Basada en Roles:**
    *   Integración de **Spring Security** y tokens **JWT** sin estado para roles `ADMIN` y `RECEPCIONISTA`.

---

## 🛠️ Stack Tecnológico (Edición 2026)

### Backend (API REST)
*   **Core:** Java 21 LTS / Spring Boot 3.4+
*   **Seguridad:** Spring Security, JWT (JSON Web Tokens), BCrypt
*   **Persistencia:** Spring Data JPA, Hibernate, PostgreSQL Driver (PostgreSQL 16+)
*   **Documentación:** OpenAPI 3 / Swagger UI, Springdoc OpenAPI
*   **Utilidades:** Project Lombok, Validation (JSR 380)

### Frontend (SPA Client)
*   **Core:** Angular 21 (Signals Core Reactivo, Signal Forms) / TypeScript 5.x
*   **Estilos:** Vanilla CSS (Diseño Premium personalizado: paleta terracota, blanco hueso, verde olivo y tipografías Serif elegantes como Playfair Display)
*   **Cliente HTTP:** Angular HttpClient con interceptores JWT automáticos

### Infraestructura y Despliegue
*   **Contenedores:** Docker, Docker Compose
*   **Base de Datos Relacional:** PostgreSQL 16+
*   **Opciones Cloud (Pruebas/Staging):** Supabase/Neon (DB), Render/Railway (Backend), Vercel (Frontend)

---

## 💎 Decisiones Técnicas y de Diseño Destacadas

Este proyecto demuestra un enfoque pragmático y de nivel senior al resolver desafíos técnicos complejos utilizando estándares modernos:

*   **Reactividad de Grano Fino con Angular Signals**: Sustituimos el motor de detección de cambios tradicional de Angular (basado en Zone.js que verifica todo el árbol ante cualquier evento) por el nuevo paradigma de **Signals**. El uso de `signal`, `computed` y `effect` garantiza que solo los nodos del DOM que dependen de datos mutados se actualicen en tiempo real, optimizando el rendimiento general del Dashboard y el simulador de costeo.
*   **Formularios con Signal Forms**: Implementación de la nueva API reactiva `@angular/forms/signals` para gestionar validaciones dinámicas instantáneas y estados semánticos directos desde CSS sin recurrir a costosos frameworks UI.
*   **Branding con CSS Custom Properties e Identidad HSL**: El diseño visual premium está hecho 100% en Vanilla CSS (sin Tailwind) para maximizar el control estético y reducir la carga de recursos CSS innecesarios. Se utiliza un sistema basado en variables HSL para gestionar la paleta italiana (terracota, hueso, oliva) con transiciones dinámicas y paneles glassmorphic elegantes (`backdrop-filter`).
*   **Manejo Elegante de Seguridad sin Estado**:
    *   **JWT HMAC-SHA384**: El backend valida y firma los tokens con firmas criptográficas de alta entropía.
    *   **Filtros no intrusivos**: Integración de un filtro `JwtAuthTokenFilter` personalizado en Spring Security que intercepta solicitudes entrantes y reestablece el contexto sin mantener memoria de sesión en el servidor.
    *   **Excepciones Controladas**: Configuración de un interceptor de excepciones globales que traduce de manera consistente errores como `BadCredentialsException` en estados HTTP `401 Unauthorized` estructurados, evitando fugas de información interna.
*   **Arquitectura Orientada al Dominio**: Backend segmentado en paquetes de contexto delimitado (`auth`, `mesa`, `reserva`, `costeo`), aislando las dependencias mediante inyección por constructor y promoviendo la inmutabilidad de los servicios.

---

## 🗺️ Arquitectura de la Aplicación

El proyecto se organiza bajo una estructura desacoplada monorrepocitorio, aislando claramente las responsabilidades del servidor REST y del cliente web.

### Estructura de Carpetas del Proyecto

```text
reservas-trattoria/
├── backend/                        # API REST en Spring Boot (Maven)
│   ├── src/main/java/cl/danoi/
│   │   └── reservas/
│   │       ├── auth/               # Gestión de usuarios, login y JWT
│   │       ├── mesa/               # Entidades de Mesas y Zonas (Nonna, Salón, Terraza)
│   │       ├── reserva/            # Lógica core de reservas y asignación
│   │       ├── costeo/             # Algoritmos de costeo de platos
│   │       └── common/             # Global exception handlers y DTOs transversales
│   └── src/main/resources/
│       └── application.yml         # Configuración del servidor (perfiles dev/prod)
├── frontend/                       # Cliente Angular SPA (Angular 21)
│   ├── src/app/
│   │   ├── core/                   # Interceptores, guards y servicios auth singletons
│   │   ├── shared/                 # Componentes genéricos y hoja de estilos global
│   │   └── features/               # Módulos: login, reservas-cliente, dashboard, costeo
│   └── package.json                # Configuración npm y scripts Angular
├── docker/
│   └── init.sql                    # Scripts de inicio de base de datos (semilla de zonas y mesas)
└── docker-compose.yml              # Orquestación de infraestructura local
```

---

## 🔌 API Endpoints (Swagger)

Cuando el backend se encuentra en ejecución local, se puede acceder a la interfaz interactiva de Swagger UI en:
👉 `http://localhost:8080/swagger-ui/index.html`

### Endpoints Principales

| HTTP Método | Ruta | Descripción | Acceso | Carga Útil (Payload) / Respuesta |
| :--- | :--- | :--- | :--- | :--- |
| **POST** | `/api/auth/login` | Inicia sesión del personal administrativo. Retorna token JWT. | Público | `{"email": "staff@danoi.cl", "password": "..."}` |
| **POST** | `/api/auth/register` | Registra a un nuevo recepcionista o administrador en el sistema. | Solo `ADMIN` | `{"nombre": "...", "email": "...", "password": "...", "rol": "RECEPCIONISTA"}` |
| **GET** | `/api/mesas` | Obtiene la lista completa de mesas del local, su capacidad y zona. | Público / Staff | Retorna lista de `MesaResponseDTO` |
| **POST** | `/api/mesas` | Agrega una mesa física al mapa digital de un salón. | Solo `ADMIN` | `{"numeroMesa": 12, "capacidad": 4, "zona": "COMEDOR_NONNA"}` |
| **GET** | `/api/reservas` | Lista las reservas registradas (filtrable por fecha y zona). | Staff | Retorna lista de `ReservaResponseDTO` |
| **POST** | `/api/reservas` | Crea una reserva pública. Si es el día 29, alerta sobre el Día del Gnocchi. | Público / Staff | `{"clienteNombre": "...", "clienteTelefono": "...", "fechaHora": "2026-05-29T20:30:00", "mesaId": 3, "unirseClub": true}` |
| **PUT** | `/api/reservas/{id}/estado` | Actualiza el estado de una reserva (CONFIRMADA, CANCELADA, ASISTIDA). | Staff | `{"estado": "CONFIRMADA"}` |
| **POST** | `/api/costeo/simular` | Calcula el precio sugerido al Emporio ingresando el costo de insumos. | Staff | `{"ingredienteCosto": 4500}` -> Retorna `{"precioVentaSugerido": 15000}` |

---

## ⚙️ Variables de Entorno (`.env`)

Para la configuración del sistema en local y entornos de staging, cree un archivo `.env` en la raíz del proyecto para suministrar las credenciales del orquestador:

```env
# Configuración Base de Datos PostgreSQL
DB_HOST=postgres-danoi
DB_PORT=5432
DB_NAME=reservas_danoi
DB_USER=postgres
DB_PASSWORD=danoi_secure_pass

# Configuración Seguridad JWT
JWT_SECRET=TrattoriaDaNoiSuperSecretKeyMustBeExtremelyLongAndSecure2026!
JWT_EXPIRATION_MS=86400000 # 24 Horas
```

---

## 📦 Instrucciones de Ejecución

### Método A: Levantamiento Integral con Docker Compose (Recomendado)

Requisitos previos: Tener **Docker Desktop** instalado y activo.

1.  Clone el repositorio y sitúese en la raíz del proyecto.
2.  Levante el orquestador:
    ```bash
    docker-compose up --build -d
    ```
3.  Este comando creará y levantará tres servicios:
    *   **`postgres-danoi`**: Servidor de base de datos con las tablas e inserts de semillas iniciales.
    *   **`backend-danoi`**: API en Spring Boot escuchando en `http://localhost:8080`.
    *   **`frontend-danoi`**: Servidor web con la SPA de Angular en `http://localhost:4200`.

Para detener la ejecución de forma limpia:
```bash
docker-compose down -v
```

---

### Método B: Ejecución para Desarrollo (Paso a Paso)

#### 1. Iniciar Base de Datos Local
Ejecute una instancia rápida de PostgreSQL aislada en un puerto expuesto:
```bash
docker run --name postgres-danoi -e POSTGRES_DB=reservas_danoi -e POSTGRES_USER=postgres -e POSTGRES_PASSWORD=danoi_secure_pass -p 5432:5432 -d postgres:16
```

#### 2. Levantar el Backend (Spring Boot)
1.  Vaya al directorio del servidor:
    ```bash
    cd backend
    ```
2.  Configure las credenciales de conexión en `src/main/resources/application-dev.yml` (por defecto usa `localhost:5432` con usuario `postgres` y contraseña `danoi_secure_pass`).
3.  Inicie el backend:
    ```bash
    ./mvnw spring-boot:run
    ```
4.  Compruebe que se levante correctamente y acceda a la API en `http://localhost:8080/api/mesas`.

#### 3. Levantar el Frontend (Angular)
1.  Abra otra terminal e ingrese al directorio del cliente:
    ```bash
    cd frontend
    ```
2.  Instale las dependencias de Node.js:
    ```bash
    npm install
    ```
3.  Inicie el servidor de desarrollo local de Angular:
    ```bash
    npm run start
    # o bien
    ng serve
    ```
4.  Visite la interfaz en `http://localhost:4200`. El sistema recargará automáticamente ante cualquier modificación en el código.

---

## 🧪 Pruebas Automatizadas (Local Testing)

Para ejecutar la batería de pruebas en local y asegurar que ninguna regla de negocio o cálculo de margen financiero se haya roto:

*   **Correr Tests del Backend:**
    ```bash
    cd backend
    ./mvnw test
    ```
*   **Correr Tests del Frontend:**
    ```bash
    cd frontend
    npm run test
    ```

> [!NOTE]
> **Estado de Compilación:** El frontend de Angular 21 y todos sus componentes reactivos basados en Signals y Signal Forms han sido compilados exitosamente mediante `npm run build` en el entorno local (marzo de 2026) libre de advertencias y errores de tipos.

---

## ☁️ Despliegue en la Nube (Pruebas de Test)

Para demostraciones no productivas del sistema, el entorno se encuentra preconfigurado para desplegarse de manera 100% gratuita utilizando el siguiente ecosistema:

1.  **Base de Datos en la Nube:** Hospedada en **Supabase** o **Neon.tech** (PostgreSQL Serverless), aportando una URL JDBC segura.
2.  **API REST Backend:** Alojada en **Render.com** (Web Service). *(Nota: Tras 15 minutos de inactividad, la instancia gratuita se suspenderá temporalmente, demorando ~45 segundos en responder en el primer acceso).*
3.  **Frontend Angular:** Hospedado en **Vercel** o **Netlify**, conectado mediante despliegue continuo (CI/CD) directo desde la rama `main` de GitHub.

---

## 📸 Capturas de Pantalla y Mockups
*(Se agregarán capturas del mapa de mesas dinámico, el panel del Comedor de la Nonna y el simulador de precios del Emporio una vez desplegado el entorno visual de la marcha blanca).*
