# Task Planner — Backend

API REST del **Task Planner**, un tablero de tareas tipo Kanban con cuatro columnas: **To-do**, **In progress**, **Done** y **Blocked**. Cada usuario se registra, inicia sesión con **JWT** y solo puede ver y modificar sus propias tareas.

- **Frontend:** https://jessicamp.github.io/task_planner/
- **Repositorio:** https://github.com/JessicaMP/task_planner_backend
- **API en producción:** `https://task-planner-backend-ba468.containers.snapdeploy.app`

---

## Tecnologías

| Tecnología | Versión | Uso |
|---|---|---|
| Java | 21 | Lenguaje |
| Spring Boot | 4.1.3 | Framework principal |
| Spring Web MVC | — | API REST |
| Spring Data JPA / Hibernate | — | Persistencia y creación automática de tablas |
| Spring Security | — | Autenticación y autorización |
| JJWT | 0.12.6 | Generación y validación de tokens JWT |
| Bean Validation | — | Validación de datos de entrada |
| MySQL | 8 | Base de datos |
| Lombok | — | Menos código repetitivo (getters, builders, constructores) |
| Gradle | 9.9.2 | Build y dependencias |
| Docker | — | Imagen para el despliegue |

---

## Arquitectura

El proyecto sigue una arquitectura en capas:

```
Cliente (frontend)
   │  HTTP + JSON  (Authorization: Bearer <token>)
   ▼
JwtFilter ──► SecurityConfig     (valida el token y decide si la ruta es pública)
   │
   ▼
Controller ──► Service ──► Repository ──► MySQL
   │              │
  DTO          Entidades JPA
```

### Estructura de carpetas

```
src/main/java/com/example/task_planner_backend
├── config/
│   └── SecurityConfig.java          # Seguridad, rutas públicas, CORS y BCrypt
├── constants/                       # Mensajes de validación y error reutilizables
│   ├── AuthMessages.java
│   ├── PriorityMessages.java
│   ├── StatusMessages.java
│   ├── TaskMessages.java
│   └── UserMessages.java
├── controller/
│   ├── AuthController.java          # /auth/register, /auth/login
│   ├── TaskController.java          # /api/tasks
│   ├── StatusController.java        # /api/statuses
│   └── PriorityController.java      # /api/priorities
├── dto/
│   ├── AuthRequestDTO.java
│   ├── AuthResponseDTO.java
│   ├── RegisterRequestDTO.java
│   ├── TaskDTO.java
│   └── ChangeStatusTaskDTO.java
├── exception/
│   ├── GlobalExceptionHandler.java  # Devuelve los errores de validación por campo
│   └── ResourceNotFoundException.java
├── filter/
│   └── JwtFilter.java               # Lee y valida el token en cada petición
├── model/
│   ├── Task.java
│   ├── Status.java
│   ├── Priority.java
│   ├── User.java
│   └── Role.java                    # USER, ADMIN
├── repository/                      # Interfaces JpaRepository
├── service/
│   ├── AuthService.java / AuthServiceJpa.java
│   └── TaskService.java / TaskServiceJpa.java
├── util/
│   ├── JwtUtil.java                 # Genera, valida y lee tokens
│   └── SecurityUtil.java            # Obtiene el id del usuario autenticado
└── TaskPlannerBackendApplication.java

src/main/resources
├── application.properties
└── data.sql                         # Estados y prioridades iniciales
```

---

## Modelo de datos

```
users 1 ──── N tasks N ──── 1 statuses
                  N
                  │
                  1
              priorities
```

| Tabla | Descripción |
|---|---|
| `users` | Usuarios registrados. La contraseña se guarda encriptada con **BCrypt**. |
| `tasks` | Tareas. Cada una pertenece a un usuario (`user_id`). |
| `statuses` | Catálogo de columnas del tablero. |
| `priorities` | Catálogo de prioridades. |

### Tabla `tasks`

| Columna | Tipo | Descripción |
|---|---|---|
| `id` | BIGINT | Identificador |
| `title` | VARCHAR(150) | Título (obligatorio) |
| `description` | TEXT | Descripción |
| `start_date` / `end_date` | DATE | Fechas de inicio y fin |
| `assignee` | VARCHAR(100) | Persona responsable (texto libre) |
| `color_card` | VARCHAR(7) | Color de la tarjeta (`#RRGGBB`) |
| `position` | INT | Orden de la tarjeta dentro de su columna |
| `status_id` | FK → statuses | Columna en la que está |
| `priority_id` | FK → priorities | Prioridad |
| `user_id` | FK → users | Dueño de la tarea |
| `created_at` / `updated_at` | DATETIME | Auditoría |

### Catálogos

| Estado (`statusId`) | | Prioridad (`priorityId`) | |
|---|---|---|---|
| 1 | To-do 🔘 | 1 | Lower 🔘 |
| 2 | In progress 🟡 | 2 | Medium 🟡 |
| 3 | Done ✅ | 3 | High ✅ |
| 4 | Blocked 🚫 | | |

Hibernate crea las tablas al iniciar (`spring.jpa.hibernate.ddl-auto=update`), y los catálogos se cargan desde `data.sql`.

---

## Autenticación

La API es **stateless**: el servidor no guarda sesión, solo valida un token JWT en cada petición.

1. El usuario se registra (`POST /auth/register`) o inicia sesión (`POST /auth/login`).
2. La API devuelve un **token** firmado con HS256 y válido por **10 horas**. El token incluye `userId`, `email` y `role`.
3. El cliente envía el token en cada petición a `/api/tasks`:

   ```
   Authorization: Bearer <token>
   ```

4. `JwtFilter` valida el token y registra al usuario como autenticado. `TaskServiceJpa` usa ese `userId` para que cada usuario solo vea sus tareas.

| Ruta | Acceso |
|---|---|
| `/auth/**` | Pública |
| `GET /api/statuses/**`, `GET /api/priorities/**` | Pública |
| `/api/tasks/**` | Requiere token |
| Petición previa `OPTIONS` (CORS) | Pública |

Sin token, o con un token inválido o vencido, las rutas protegidas responden **401 Unauthorized**.

---

## Endpoints

### Auth

#### `POST /auth/register`

```json
{
  "name": "Jess",
  "email": "jess@mail.com",
  "password": "123456"
}
```

| Campo | Reglas |
|---|---|
| `name` | Obligatorio, máximo 100 caracteres |
| `email` | Obligatorio, formato de email válido, único |
| `password` | Obligatorio, mínimo 6 caracteres |

**201 Created**

```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "userId": 1,
  "name": "Jess",
  "email": "jess@mail.com",
  "role": "USER"
}
```

Si el email ya está registrado, responde **409 Conflict**.

#### `POST /auth/login`

```json
{
  "email": "jess@mail.com",
  "password": "123456"
}
```

**200 OK**: la misma respuesta que el registro. Si las credenciales son incorrectas, responde **401 Unauthorized** con el mensaje `"Invalid email or password"`.

---

### Tareas 🔒 (requieren token)

| Método | Ruta | Descripción | Respuesta |
|---|---|---|---|
| GET | `/api/tasks` | Lista las tareas del usuario, ordenadas por columna y posición | 200 |
| GET | `/api/tasks/{id}` | Obtiene una tarea | 200 / 404 |
| POST | `/api/tasks` | Crea una tarea | 201 / 400 |
| PUT | `/api/tasks/{id}` | Reemplaza todos los datos de una tarea | 200 / 400 / 404 |
| PATCH | `/api/tasks/{id}/status` | Mueve una tarea a otra columna | 200 / 400 / 404 |
| DELETE | `/api/tasks/{id}` | Elimina una tarea | 204 / 404 |

#### Crear o actualizar una tarea

```json
POST /api/tasks
{
  "title": "Diseñar login",
  "description": "Pantalla de inicio de sesión",
  "startDate": "2026-11-28",
  "endDate": "2026-12-05",
  "assignee": "Ana",
  "colorCard": "#3B82F6",
  "statusId": 1,
  "priorityId": 2
}
```

| Campo | Tipo | Reglas |
|---|---|---|
| `title` | string | Obligatorio, máximo 150 caracteres |
| `description` | string | Opcional, máximo 5000 caracteres |
| `startDate`, `endDate` | `YYYY-MM-DD` | Opcionales; `endDate` no puede ser anterior a `startDate` |
| `assignee` | string | Opcional, máximo 100 caracteres |
| `colorCard` | string | Opcional, formato `#RRGGBB` |
| `position` | number | Opcional, ≥ 0. Si no se envía, la tarjeta va al final de la columna |
| `statusId` | number | Obligatorio (1–4) |
| `priorityId` | number | Obligatorio (1–3) |

> `PUT` reemplaza todos los campos editables. Envía la tarea completa; un campo que mandes vacío queda vacío.

#### Mover una tarea de columna

```json
PATCH /api/tasks/5/status
{
  "statusId": 3,
  "position": 0
}
```

`position` es opcional. Si no se envía, la tarjeta se coloca al final de la nueva columna.

---

### Catálogos (públicos)

| Método | Ruta | Descripción |
|---|---|---|
| GET | `/api/statuses` | Lista los estados, ordenados por `sortOrder` |
| GET | `/api/statuses/{id}` | Obtiene un estado |
| GET | `/api/priorities` | Lista las prioridades |
| GET | `/api/priorities/{id}` | Obtiene una prioridad |

---

## Formato de errores

**Validación (400):** un mensaje por cada campo inválido.

```json
{
  "errors": {
    "title": "Title is required",
    "colorCard": "Color must be in #RRGGBB format"
  }
}
```

**Otros errores:**

```json
{ "error": "Task not found: 15" }
```

| Código | Cuándo |
|---|---|
| 200 OK | Consulta o actualización correcta |
| 201 Created | Usuario o tarea creados |
| 204 No Content | Tarea eliminada |
| 400 Bad Request | Datos inválidos, o estado/prioridad inexistente |
| 401 Unauthorized | Sin token, token inválido o vencido, o credenciales incorrectas |
| 404 Not Found | La tarea no existe o pertenece a otro usuario |
| 409 Conflict | El email ya está registrado |

---

## Configuración

### Variables de entorno

| Variable | Obligatoria | Descripción |
|---|---|---|
| `DB_PASSWORD` | Sí | Contraseña de la base de datos MySQL |
| `SECRET_KEY` | Sí | Clave para firmar los JWT. **Mínimo 32 caracteres.** |
| `PORT` | No | Puerto del servidor (por defecto `8080`) |

La URL y el usuario de la base de datos están en `src/main/resources/application.properties`.

### `application.properties`

| Propiedad | Valor |
|---|---|
| `spring.jpa.hibernate.ddl-auto` | `update`: crea y actualiza las tablas a partir de las entidades |
| `jwt.secret` | `${SECRET_KEY}` |
| `jwt.expiration-ms` | `36000000` (10 horas) |
| `server.port` | `${PORT:8080}` |

---

## Ejecución local

### Requisitos

- Java 21
- Acceso a una base de datos MySQL 8

### Pasos

```bash
# 1. Clonar
git clone https://github.com/JessicaMP/task_planner_backend.git
cd task_planner_backend

# 2. Variables de entorno (macOS / Linux)
export DB_PASSWORD="tu_password_de_mysql"
export SECRET_KEY="una-clave-secreta-de-al-menos-32-caracteres"

# 3. Ejecutar
./gradlew bootRun
```

En Windows, usa `set DB_PASSWORD=...` y `gradlew.bat bootRun`.

En IntelliJ IDEA, también puedes definir las variables en **Run → Edit Configurations → Environment variables**.

La API queda disponible en `http://localhost:8080`.

Para usar un MySQL local en lugar de la base en la nube, cambia `spring.datasource.url` y `spring.datasource.username` en `application.properties`:

```properties
spring.datasource.url=jdbc:mysql://127.0.0.1:3306/task_planner_db?useSSL=false&serverTimezone=America/Lima&allowPublicKeyRetrieval=true
spring.datasource.username=root
```

### Prueba rápida

```bash
# Registrar
curl -X POST http://localhost:8080/auth/register \
  -H "Content-Type: application/json" \
  -d '{"name":"Jess","email":"jess@mail.com","password":"123456"}'

# Listar tareas (reemplaza <TOKEN>)
curl http://localhost:8080/api/tasks \
  -H "Authorization: Bearer <TOKEN>"
```

---

## Despliegue

El proyecto incluye un `Dockerfile` multi-etapa:

1. **Build:** compila el JAR con Gradle sobre `eclipse-temurin:21-jdk`.
2. **Runtime:** ejecuta el JAR sobre `eclipse-temurin:21-jre`, con un usuario sin privilegios y un límite de memoria de 350 MB (`-Xmx350m`).

> La imagen está fijada a la arquitectura **linux/arm64**. Si tu proveedor usa servidores x86, elimina `--platform=linux/arm64` de las dos líneas `FROM`.

```bash
docker build -t task-planner-backend .
docker run -p 8080:8080 \
  -e DB_PASSWORD="..." \
  -e SECRET_KEY="..." \
  task-planner-backend
```

Para desplegarlo en la nube (por ejemplo, SnapDeploy):

1. Conecta el repositorio de GitHub.
2. Define las variables de entorno `DB_PASSWORD` y `SECRET_KEY`.
3. Despliega. El servicio debe quedar publicado con **HTTPS** para que el frontend de GitHub Pages pueda llamarlo.

### CORS

Los orígenes permitidos se configuran en `config/SecurityConfig.java`:

```java
config.setAllowedOrigins(List.of(
        "http://localhost:5500",
        "http://127.0.0.1:5500",
        "https://jessicamp.github.io"
));
```

> Un origen es solo protocolo + dominio (+ puerto): **sin ruta y sin barra final**.

---

## Autora

**Jessica** · [GitHub @JessicaMP](https://github.com/JessicaMP)
