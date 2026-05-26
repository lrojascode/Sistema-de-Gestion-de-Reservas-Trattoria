# Plan de Desarrollo e Implementación: Sistema de Gestión de Reservas - Trattoria Da Noi

Este documento detalla el plan estratégico, arquitectónico y operativo para la construcción y despliegue del Sistema de Gestión de Reservas de **Trattoria Da Noi**, un restobar y emporio gastronómico premium tradicional ubicado en Barrio Italia (Ñuñoa, Chile). 

El diseño de este plan integra de forma nativa la identidad de la marca ("L’arte di mangiare bene", nostalgia familiar, y valor histórico), junto con las necesidades operativas de su fábrica y restaurante, basándose rigurosamente en el diagnóstico corporativo de [infonegocio.md](file:///Users/luisr/Proyectos/Reservastrattoria/infonegocio.md).

---

## 1. Visión del Negocio e Integración Operativa (Da Noi Spec)

El sistema no es un simple gestor de mesas genérico. Se ha diseñado a la medida de la Trattoria Da Noi, incorporando tres lógicas de negocio diferenciadoras extraídas de su perfil corporativo:

### A. Diferenciación de Zonas y Valor Emocional
El mapa de mesas digitalizado en la aplicación se divide en tres zonas físicas reales con capacidades y propósitos distintos:
1.  **Comedor de la Nonna (Zona Histórica):** Capacidad reducida (6 mesas de madera noble). Alta fidelización emocional y decoración de época. Requiere confirmación manual por parte del recepcionista para asegurar una experiencia premium libre de sobre-reservas.
2.  **Salón Principal (Zona de Arte):** Capacidad media (12 mesas). Rodeado de obras artísticas (ej. Santos Guerra). Flujo dinámico y reservas automatizadas.
3.  **Terraza y Emporio (Zona Casual/Take Away):** Capacidad media (8 mesas en el exterior). Conectado directamente con la venta al detalle de pastas frescas de la fábrica y clientes casuales.

### B. Hito Comercial: "Día del Gnocchi" (Regla del 29)
Cada **29 de mes** es un hito de alta afluencia para Da Noi. El sistema incorporará las siguientes reglas automáticas para esta fecha:
*   **Frontend Clientes:** El flujo de reserva destaca visualmente el "Día del Gnocchi de la Fortuna", invitando al cliente a pre-seleccionar su plato de Gnocchi tradicional para asegurar disponibilidad y agilizar el servicio en cocina.
*   **Backend & Admin:** Alertas de color dorado/naranja en el Dashboard para reservas del día 29, advirtiendo al personal sobre la necesidad de alta rotación de mesas (máx. 90 minutos de estadía sugerida) y optimización en las comandas.

### C. Módulo de Costeo Culinario (Margen del 70% - Food Cost)
En cumplimiento de la fórmula financiera del negocio:
$$P_v = \frac{C_i}{1 - \mu}$$
Donde el factor de margen bruto objetivo $\mu = 0.70$ (garantizando un costo de alimentos $\le 30\%$).
*   El backend y frontend contendrán un módulo administrativo donde el chef o el gerente de proyectos culinarios podrá simular el precio de venta sugerido ($P_v$) de nuevos lanzamientos de pastas frescas del Emporio (ej. *Agnolotti de Alcachofas*) simplemente ingresando el costo primo de los ingredientes ($C_i$).

### D. Captura de Perfiles CRM (Omnicanalidad)
Para disminuir la dependencia de agregadores externos (Rappi, Uber Eats) y robustecer el marketing directo, el formulario de reservas capturará perfiles enriquecidos de clientes. Al registrarse, se presentará un checkbox opcional pero incentivado para unirse al **Club Da Noi**, habilitando la sincronización de contactos para futuras campañas de e-mail marketing e historial de visitas.

---

## 1.1. Directrices de Calidad y Skills del Agente (Obligatorios)

Durante todo el ciclo de desarrollo del proyecto, el agente de IA se regirá estrictamente por las instrucciones, patrones y filosofías de los siguientes componentes del espacio de trabajo:

1.  **[Java Spring Boot SKILL](file:///Users/luisr/Proyectos/Reservastrattoria/.agents/skills/java-springboot/SKILL.md):**
    *   Arquitectura robusta basada en inyección de dependencias por constructor e inmutabilidad (`private final`).
    *   Uso estricto de **DTOs** (Data Transfer Objects) con validación mediante JSR 380 (`@Valid`, `@NotNull`) para aislar completamente las entidades JPA del cliente.
    *   Manejo de transaccionalidad declarativa (`@Transactional`) y control centralizado de excepciones con `@ControllerAdvice`.
2.  **[Angular Developer SKILL](file:///Users/luisr/Proyectos/Reservastrattoria/.agents/skills/angular-developer/SKILL.md):**
    *   Implementación de **Angular 21** haciendo uso del paradigma 100% reactivo basado en **Signals** (`signal`, `computed`, `linkedSignal`, `resource`, `effect`).
    *   Uso obligatorio del nuevo sistema **Signal Forms** para la gestión y validación de formularios reactivos del lado del cliente, garantizando la modernidad del stack en 2026.
    *   Uso de directivas de flujo de plantillas modernas (`@if`, `@for`, `@switch`) y View Transitions API para animaciones fluidas en la navegación.
3.  **[Frontend Design SKILL](file:///Users/luisr/Proyectos/Reservastrattoria/.agents/skills/frontend-design/SKILL.md):**
    *   Compromiso absoluto con una **estética de diseño premium** para Trattoria Da Noi, evitando activamente el "AI slop" (estéticas genéricas, degradados clichés o tipografías aburridas como Arial/Inter).
    *   Uso de tipografías Serif elegantes e históricas (ej. *Playfair Display*) en conjunto con Sans-Serif refinadas, paleta cálida basada en terracota, blanco crudo/hueso y verde oliva, espacios negativos generosos y micro-animaciones CSS sutiles en la interacción con las mesas.

---

## 2. Requerimientos del Sistema y Entorno (Edición 2026)

Para garantizar la estabilidad del software en local y entornos de prueba usando el stack más moderno para el 2026, se definen los siguientes requerimientos mínimos:

### Requerimientos de Software (Desarrollo y Ejecución)
*   **Sistema Operativo:** macOS, Linux o Windows 11.
*   **Java Development Kit (JDK):** Versión 21 LTS para el Backend.
*   **Node.js:** Versión 22.x LTS (o superior) con `npm` v10+.
*   **Angular CLI & Core:** Versión 21.0.x o superior.
*   **Docker & Docker Compose:** Necesario para contenerizar la base de datos PostgreSQL localmente y facilitar la portabilidad.
*   **Git:** Versión 2.30+ para control de versiones limpio.
*   **Cliente de Base de Datos (Opcional):** DBeaver, pgAdmin 4 o IntelliJ Database Tools.

---

## 3. Plan de Pruebas en Local (Testing Strategy)

El aseguramiento de la calidad de la aplicación se dividirá en tres niveles complementarios de testing:

### A. Pruebas Unitarias (Backend & Frontend)
*   **Backend (JUnit 5 & Mockito):**
    *   **Servicios (`@ExtendWith(MockitoExtension.class)`):** Testeo exhaustivo de las reglas de negocio (ej. validación de que no se puedan agendar más reservas en una mesa si coincide la fecha y hora; verificación matemática del cálculo de Food Cost).
    *   **Controladores (`@WebMvcTest`):** Pruebas de los puntos de acceso HTTP, validación de inputs JSR 380 y respuestas DTO con mock de seguridad JWT.
*   **Frontend (Karma & Jasmine):**
    *   Pruebas unitarias de servicios de Angular (ej. llamadas http, decodificación de JWT).
    *   Pruebas de componentes clave (formulario de reservas, cálculo de costeo).

### B. Pruebas de Integración (Backend)
*   **Pruebas de Integración (`@SpringBootTest`):**
    *   Uso de una base de datos PostgreSQL real levantada mediante Docker, o una base de datos en memoria H2 con perfil de test (`@ActiveProfiles("test")`), para comprobar que los repositorios de Spring Data JPA realicen correctamente los inserts, updates y consultas relacionales complejas de reservas.

### C. Pruebas Manuales y Documentadas
*   **Swagger UI / OpenAPI 3.0:** Configurado en `http://localhost:8080/swagger-ui.html`. Permite probar manualmente cada endpoint sin frontend.
*   **Colección de Postman / Bruno:** Archivo JSON exportable en el repositorio para que los desarrolladores puedan importar y disparar peticiones simulando los roles de `ADMIN` y `RECEPCIONISTA`.

---

## 4. Estrategia de GitHub Limpio (Git Best Practices)

El desarrollo del proyecto mantendrá un repositorio sumamente prolijo, estandarizado y profesional bajo las siguientes reglas:

### A. Estructura de Directorios del Repositorio (Mono-repo)
```text
reservas-trattoria/
├── backend/                # Proyecto Spring Boot (Maven)
├── frontend/               # Proyecto Angular
├── docker/                 # Archivos de configuración de Docker y scripts SQL de inicio
│   └── init.sql            # Semillas para inicialización de la DB (Zonas y Mesas por defecto)
├── docker-compose.yml      # Orquestador local de servicios (PostgreSQL + App opcional)
├── README.md               # Documentación principal de cara al usuario/desarrollador
└── plan.md                 # Plan de desarrollo vigente (este archivo)
```

### B. Archivo `.gitignore` Robusto
Se implementarán archivos `.gitignore` específicos para evitar subir archivos basura al control de versiones:
*   **Raíz/Backend:** Ignorar `/target`, `.idea`, `.vscode`, `*.iml`, variables de entorno secretas (`.env`, `application-prod.yml`).
*   **Frontend:** Ignorar `/node_modules`, `/dist`, `.angular`, `.env`.

### C. Modelo de Ramas (GitFlow Simplificado)
*   `main`: Contiene el código de producción completamente estable.
*   `develop`: Rama de integración para desarrollo diario. Todas las nuevas características se fusionan aquí primero.
*   `feature/*`: Ramas temporales creadas a partir de `develop` para desarrollar una característica específica (ej. `feature/modulo-costeo`, `feature/auth-jwt`). Se eliminan tras el merge.
*   `bugfix/*`: Para corregir errores detectados en desarrollo.

### D. Convención de Commits Semánticos (En Español)
Se exige el uso de **Conventional Commits** adaptados al idioma español para facilitar la lectura del historial de Git. El formato es: `<tipo>(<alcance>): <descripción corta en minúsculas>`.

**Tipos válidos:**
*   `feat`: Nueva funcionalidad.
*   `fix`: Corrección de un error.
*   `docs`: Cambios en la documentación.
*   `style`: Cambios estéticos en código que no afectan la lógica (formateo, punto y coma).
*   `refactor`: Reestructuración de código que no corrige errores ni añade características.
*   `test`: Añadir o modificar pruebas.
*   `chore`: Tareas de mantenimiento, dependencias o builds.

#### Historial Planificado de Commits Reales (Secuencia de Implementación)
Para mantener el historial realista y trazable, el agente realizará la siguiente secuencia de commits exactos:
1.  `docs: inicializar plan de desarrollo y documentacion de arquitectura`
2.  `chore: configurar docker-compose con PostgreSQL y scripts de inicializacion`
3.  `feat(backend): inicializar estructura del proyecto Spring Boot con OpenAPI/Swagger`
4.  `feat(backend): implementar esquema de base de datos JPA para Mesas, Zonas y Usuarios`
5.  `feat(backend): configurar Spring Security con autenticacion y autorizacion mediante JWT`
6.  `feat(backend): desarrollar endpoints REST para la gestion de Mesas y Zonas`
7.  `feat(backend): implementar logica de reservas con validacion JSR 380 y manejo global de errores`
8.  `feat(backend): agregar modulo de costeo culinario basado en formula de margen Da Noi`
9.  `feat(frontend): inicializar aplicacion Angular con estructura de modulos y core`
10. `feat(frontend): implementar modulo de autenticacion con login interceptor JWT`
11. `feat(frontend): disenar interfaz de reserva para clientes con branding premium y selector de zonas`
12. `feat(frontend): construir dashboard de administracion con vista de calendario y mapa de mesas`
13. `feat(frontend): desarrollar modulo administrativo de costeo de recetas y alerta del Dia del Gnocchi`
14. `test: implementar pruebas unitarias y de integracion en backend y frontend`
15. `docs: finalizar documentacion README.md con endpoints y docker setup`

---

## 5. Opciones de Despliegue en la Nube (Gratis para Test)

Para que el cliente u otros desarrolladores puedan probar la aplicación en la nube sin costo alguno, se proponen las siguientes plataformas y configuraciones de infraestructura cloud:

```mermaid
graph TD
    subgraph Frontend Cloud
        A[Angular SPA] -->|Desplegado en| B(Vercel / Netlify / GH Pages)
    end
    subgraph Backend Cloud
        C[Spring Boot REST API] -->|Desplegado en| D(Render.com / Fly.io / Railway)
    end
    subgraph Database Cloud
        E[PostgreSQL Managed] -->|Hospedado en| F(Supabase / Neon.tech)
    end
    A -->|Peticiones HTTPS con JWT| C
    C -->|Conexión JDBC Segura| E
```

### A. Base de Datos PostgreSQL
*   **Neon.tech (PostgreSQL Serverless):**
    *   *Ventajas:* Tier gratuito generoso. Ideal para bases de datos de prueba relacionales rápidas. Cuenta con auto-suspensión del motor computacional tras inactividad para ahorrar recursos del tier gratuito sin borrar los datos.
*   **Supabase:**
    *   *Ventajas:* Ofrece una base de datos PostgreSQL dedicada en AWS de hasta 500MB en su tier gratuito, completamente gestionada y compatible con JDBC de Spring.

### B. Backend REST API (Java Spring Boot)
*   **Render.com (Web Services - Free Tier):**
    *   *Especificaciones:* Hospeda contenedores Docker o builds nativos de Java.
    *   *Detalle importante:* La instancia gratuita entra en "suspensión" tras 15 minutos de inactividad. La primera petición HTTP después de esto tardará entre 40 y 50 segundos en despertar (arranque en frío de la JVM). Es perfecto para demos no comerciales.
*   **Railway.app / Fly.io:**
    *   Alternativas viables que ofrecen créditos iniciales o micro VMs gratuitas respectivamente, idóneas para levantar contenedores Docker rápidos.

### C. Frontend SPA (Angular)
*   **Vercel / Netlify:**
    *   *Ventajas:* Integración nativa con GitHub. Cada `git push` a `main` desencadena un despliegue automático (CI/CD). Completamente gratuito para el hospedaje de archivos estáticos HTML/JS de Angular con CDN global ultra rápido y HTTPS automático.

---

## 6. Arquitectura Básica Ordenada

Se implementará una arquitectura robusta, modular y desacoplada que respete los estándares de ingeniería de software modernos.

### A. Backend (Spring Boot Layered & Domain-Driven Structure)
El backend se organiza en paquetes funcionales (Dominios de Negocio) en lugar de capas técnicas crudas, encapsulando la lógica correspondiente a cada área y promoviendo la cohesión.

```text
backend/src/main/java/cl/danoi/reservas/
├── auth/                         # Modulo de Seguridad y Autenticación JWT
│   ├── controller/               # AuthController (Login/Registro)
│   ├── config/                   # WebSecurityConfig, JWTUtils, JwtEntryPoint
│   ├── service/                  # UserDetailsServiceImpl
│   └── model/                    # LoginRequestDTO, JwtResponseDTO
├── mesa/                         # Dominio de Mesas y Zonas
│   ├── controller/               # MesaController
│   ├── service/                  # MesaService, MesaServiceImpl
│   ├── repository/               # MesaRepository, ZonaRepository
│   └── domain/                   # Mesa (Entity), Zona (Entity), ZonaEnum (SALON, NONNA, TERRAZA)
├── reserva/                      # Dominio de Reservas (Core)
│   ├── controller/               # ReservaController
│   ├── service/                  # ReservaService, ReservaServiceImpl
│   ├── repository/               # ReservaRepository
│   ├── domain/                   # Reserva (Entity), EstadoReservaEnum
│   └── dto/                      # ReservaRequestDTO, ReservaResponseDTO
├── costeo/                       # Módulo de Costeo (Negocio Da Noi)
│   ├── controller/               # CosteoController
│   ├── service/                  # CosteoService
│   └── dto/                      # CosteoSimulacionDTO
└── common/                       # Utilidades transversales y Manejo de Errores Global
    ├── exception/                # ResourceNotFoundException, BusinessException
    └── handler/                  # GlobalExceptionHandler (@ControllerAdvice)
```

### B. Frontend (Angular Clean & Feature-Oriented Structure - Angular 21)
El cliente frontend de Angular estructurará sus componentes en módulos lógicos basados en el flujo de usuario, manteniendo un desacoplamiento limpio mediante servicios dedicados y guards.

```text
frontend/src/app/
├── core/                         # Singletons y configuraciones globales
│   ├── guards/                   # AuthGuard, AdminGuard
│   ├── interceptors/             # JwtInterceptor (adjunta token Bearer), ErrorInterceptor
│   └── services/                 # AuthService (comunicación con /api/auth)
├── shared/                       # Elementos compartidos e Identidad de Marca CSS
│   ├── components/               # Navbar, Footer, ModalConfirmacion
│   ├── directives/               # Directivas estéticas personalizadas
│   └── styles/                   # Variables de diseño (terracota, hueso, tipografías)
├── features/                     # Módulos y vistas principales (Uso de Signals & Signal Forms)
│   ├── auth/                     # Pantalla de Login (staff)
│   ├── cliente/                  # Formulario de Reserva público con branding Da Noi
│   ├── dashboard/                # Panel del Recepcionista (Calendario y Mapa de Mesas)
│   └── costeo/                   # Simulador de Food Cost para el Emporio/Chef
└── app-routing.module.ts         # Enrutamiento de la aplicación SPA
```

---

## 7. Diseño del README.md Oficial

A continuación, se detalla y aprueba el contenido exacto y estructurado del `README.md` principal que se creará en el repositorio, proporcionando una guía sumamente profesional y clara para cualquier persona que requiera instalar y auditar el sistema.

*(Ver diseño completo a continuación)*

### [Borrador Completo] README.md

```markdown
# Sistema de Gestión de Reservas - Trattoria Da Noi 🍝
> *"L’arte di mangiare bene" — Una mezcla digital premium de tradición, nostalgia familiar y optimización gastronómica en Barrio Italia.*

Este es un sistema omnicanal diseñado a medida para **Trattoria Da Noi** (Santiago, Chile). Permite gestionar las reservas del restaurante físico estructurado por zonas históricas, optimizar el flujo durante hitos comerciales de alta demanda como el **"Día del Gnocchi"** (cada 29 de mes), y simular de forma administrativa la viabilidad financiera de nuevos productos de su emporio a través de un módulo de **Food Costing** integrado.

---

## 🚀 Características Clave
*   **Gestión Inteligente de Reservas:** Asignación automática o manual de mesas divididas por zonas identitarias del local: *Comedor de la Nonna*, *Salón Principal* y *Terraza/Emporio*.
*   **Regla Especial del 29 (Día del Gnocchi):** Notificaciones preventivas para alta rotación de mesas, control de mermas de pastas y pre-selección digital de platos por parte del cliente para asegurar un servicio rápido.
*   **Autenticación y Seguridad JWT:** Roles diferenciados para la administración y recepción del restaurante (`ADMIN`, `RECEPCIONISTA`).
*   **Simulador Financiero de Recetas:** Herramienta administrativa para costeo de pastas del emporio basada en la fórmula de margen de la trattoria ($P_v = C_i / (1 - 0.70)$).
*   **Branding & Diseño Premium:** Interfaz de usuario que evoca la tradición familiar italiana con una paleta cálida (terracotas, verdes olivos oscuros, blancos crudos) y tipografía serif elegante.

---

## 🛠️ Stack Tecnológico (Edición 2026)
*   **Backend:** Java 21 LTS, Spring Boot 3.4+, Spring Security (JWT), Spring Data JPA (Hibernate), OpenAPI / Swagger UI.
*   **Base de Datos:** PostgreSQL 16+ (Relacional).
*   **Frontend:** Angular 21, TypeScript 5.x, HTML5 Semántico, CSS3 Vanilla con diseño premium y animaciones sutiles.
*   **Containerización:** Docker & Docker Compose.

---

## 🗺️ Arquitectura del Sistema
El sistema sigue un enfoque de arquitectura limpia multicapa en el backend, y una estructura modular orientada a funcionalidades en el frontend, garantizando mantenibilidad e independencia tecnológica.

*(Ver diagramas y carpetas en `/plan.md`)*

---

## 🔌 API Endpoints (Documentación de Swagger)

La API cuenta con documentación interactiva integrada de OpenAPI. Una vez que la aplicación esté corriendo, puede acceder en:
👉 `http://localhost:8080/swagger-ui/index.html`

### Endpoints Principales

| HTTP Método | Ruta | Descripción | Acceso |
| :--- | :--- | :--- | :--- |
| **POST** | `/api/auth/login` | Inicia sesión de staff y retorna token JWT | Público |
| **POST** | `/api/auth/register` | Registra nuevos usuarios de staff | Solo `ADMIN` |
| **GET** | `/api/mesas` | Lista todas las mesas con su estado y zona | Público / Staff |
| **POST** | `/api/mesas` | Crea una nueva mesa en una zona determinada | Solo `ADMIN` |
| **GET** | `/api/reservas` | Lista todas las reservas del día (filtrable por fecha) | `ADMIN`, `RECEPCIONISTA` |
| **POST** | `/api/reservas` | Registra una nueva reserva (aplica validación de horarios y alerta del 29) | Público / Staff |
| **PUT** | `/api/reservas/{id}/estado` | Cambia estado de reserva (CONFIRMADA, CANCELADA, etc.) | `RECEPCIONISTA` / `ADMIN` |
| **POST** | `/api/costeo/simular` | Calcula precio sugerido con base al costo de ingredientes | `ADMIN`, `RECEPCIONISTA` |

---

## ⚙️ Variables de Entorno (`.env`)
Para configurar la conexión a la base de datos y la clave de seguridad del token JWT en producción, cree un archivo `.env` en la raíz del proyecto:

```env
# Configuración Base de Datos PostgreSQL
DB_HOST=localhost
DB_PORT=5432
DB_NAME=reservas_danoi
DB_USER=postgres
DB_PASSWORD=danoi_secure_pass

# Configuración Seguridad JWT
JWT_SECRET=TrattoriaDaNoiSuperSecretKeyMustBeExtremelyLongAndSecure2026!
JWT_EXPIRATION_MS=86400000 # 24 Horas
```

---

## 📦 Instrucciones para Correr la Aplicación Localmente

### Método 1: Orquestado Completo mediante Docker Compose (Recomendado)
Para levantar todo el entorno (Base de Datos PostgreSQL + Backend de Spring Boot + Frontend de Angular) de manera automática y aislada:

1.  Asegúrese de tener **Docker** levantado en su máquina.
2.  Sitúese en la raíz del proyecto y ejecute:
    ```bash
    docker-compose up --build -d
    ```
3.  La aplicación estará disponible en:
    *   **Frontend Angular:** `http://localhost:4200`
    *   **Backend Spring Boot API:** `http://localhost:8080`
    *   **Swagger API Docs:** `http://localhost:8080/swagger-ui/index.html`

---

### Método 2: Ejecución para Desarrollo (Modo Local Separado)

#### Paso 1: Levantar PostgreSQL con Docker
Para levantar únicamente el contenedor de la base de datos relacional:
```bash
docker run --name postgres-danoi -e POSTGRES_DB=reservas_danoi -e POSTGRES_USER=postgres -e POSTGRES_PASSWORD=danoi_secure_pass -p 5432:5432 -d postgres:15
```

#### Paso 2: Ejecutar el Backend (Spring Boot)
1.  Navegue al directorio de backend:
    ```bash
    cd backend
    ```
2.  Compile y ejecute el servidor:
    ```bash
    ./mvnw spring-boot:run
    ```
3.  El servidor REST se iniciará en el puerto `8080`.

#### Paso 3: Ejecutar el Frontend (Angular)
1.  Abra otra terminal y navegue al directorio de frontend:
    ```bash
    cd frontend
    ```
2.  Instale las dependencias de node:
    ```bash
    npm install
    ```
3.  Corra el servidor de desarrollo:
    ```bash
    ng serve
    ```
4.  Acceda a la interfaz premium en `http://localhost:4200`.

---

## 📸 Capturas de Pantalla (Visuals Mockups)
*(Se incorporarán capturas detalladas del Dashboard Interactivo, el mapa de mesas por color de zonas y el Formulario de Reserva Móvil en Barrio Italia una vez finalizada la marcha blanca).*
```

---

## 8. Revisión General del Plan e Identificación de Faltantes

Al contrastar el borrador original con los requerimientos operativos reales de la Trattoria y los lineamientos del usuario, se diagnosticaron los siguientes puntos faltantes que han sido plenamente resueltos e incorporados en esta versión del plan:

1.  **Omisión de Reglas de Negocio Clave (Resuelto):** El plan original no mencionaba la tradición comercial crítica del "Día del Gnocchi" (cada 29 del mes) ni el cálculo de costeo de recetas (Food Cost) que rigen la operación financiera de la Trattoria y el Emporio. Se añadieron al Core del negocio y a la arquitectura.
2.  **Arquitectura Indefinida (Resuelto):** Se especificó la estructura exacta de paquetes orientados a Dominios funcionales (DDD) para evitar el desorden clásico de código espagueti.
3.  **Falta de Estrategia de Git y Pruebas en el Plan (Resuelto):** Se estructuró un plan de pruebas unitarias y de integración riguroso, junto a la secuencia completa y exacta de commits semánticos en español que guiará el desarrollo.
4.  **Estrategia de Despliegue en la Nube (Resuelto):** Se incorporaron las opciones gratuitas actuales (Render, Neon, Vercel) mapeando visualmente su flujo e interconexiones de manera viable y clara para demostraciones de test.
