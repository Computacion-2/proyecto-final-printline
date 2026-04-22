# 🏋️ Icesi Activa — Plataforma de Actividad Física Universitaria

### Samuel Rengifo A00404150

> Aplicación web desarrollada con **Spring Boot + Spring MVC + Thymeleaf** para la Universidad Icesi, orientada al fomento de hábitos saludables mediante la gestión de rutinas de ejercicio, seguimiento de progreso y comunicación entre estudiantes y entrenadores certificados.

---

## 🎬 Demo — Despliegue en Apache Tomcat (IAsLab)

> Demostración en vivo del despliegue de la aplicación en un PC del lab de IAsLab corriendo en Apache Tomcat.

**📺 Ver video en YouTube:**

```
https://youtu.be/L9sOJW3-GYQ
```

El video cubre:
- Demostración de flujos principales: login, rutinas, ejercicios y eventos
- Acceso con distintos roles

##  Detalles de Despliegue en Apache Tomcat

Aqui dettallo el empaquetado, transferencia y despliegue de la aplicación en un servidor con Apache Tomcat 10.

---

## 📦 1. Empaquetado de la aplicación

Se genera el archivo `.war` desde Maven:

```bash
mvn clean package
````

El artefacto resultante se encuentra en:

```bash
target/activity-0.0.1-SNAPSHOT.war
```

---

## 📤 2. Transferencia al servidor (SSH)

El archivo se transfiere al servidor mediante `scp`:

```bash
scp target/activity-0.0.1-SNAPSHOT.war computacion2@192.168.131.38:/home/computacion2/apache-tomcat-10.1.54/webapps/activity.war
```

---

## 🗂️ 3. Despliegue automático en Tomcat

Tomcat 10 detecta el archivo `.war` automáticamente y realiza:

* Descompresión del archivo
* Creación del contexto `/activity`
* Inicialización de Spring Boot dentro del contenedor

### 📁 Estructura generada:

```bash
webapps/
 ├── activity.war
 └── activity/
      ├── WEB-INF/
      ├── META-INF/
      └── clases compiladas
```

---

## ▶️ 4. Inicio del servidor

Tomcat se inicia con:

```bash
cd apache-tomcat-10.1.54/bin
./startup.sh
```

---

## 🌐 5. Acceso a la aplicación

La aplicación queda disponible en:

```text
http://192.168.131.38:8080/activity
```

### Endpoint de login:

```text
http://192.168.131.38:8080/activity/auth/login
```
---

## Usuarios de Prueba

Contraseña para todos: **`password123`**

| Email | Rol | Acceso |
|---|---|---|
| `admin@icesi.edu.co` | ADMIN | Panel completo |
| `entrenador@icesi.edu.co` | TRAINER | Ejercicios, rutinas, eventos, usuarios |
| `estudiante@icesi.edu.co` | STUDENT | Rutinas, ejercicios, eventos |
| `empleado@icesi.edu.co` | EMPLOYEE | Igual que STUDENT |
| `pedro@icesi.edu.co` | STUDENT | Rutinas, ejercicios, eventos |
| `laura@icesi.edu.co` | EMPLOYEE | Rutinas, ejercicios, eventos |
| `andres@icesi.edu.co` | STUDENT | Rutinas, ejercicios, eventos |
| `sofia@icesi.edu.co` | STUDENT | Rutinas, ejercicios, eventos |

---

## ⚠️ Troubleshooting básico

### ❌ 1. La aplicación no responde (404 o no carga)

Verifica que Tomcat esté corriendo:

```bash
ps aux | grep java
```

o revisa el puerto:

```bash
netstat -tlnp | grep 8080
```

---

### ❌ 2. Tomcat no está iniciado

Inicia el servidor:

```bash
cd apache-tomcat-10.1.54/bin
./startup.sh
```

---

### ❌ 3. El WAR no se despliega

Revisa logs de Tomcat:

```bash
tail -f ../logs/catalina.out
```

Busca errores de Spring Boot o despliegue.

---

### ❌ 4. El contexto /activity no existe

Verifica que el archivo esté en:

```bash
webapps/activity.war
```

y que Tomcat haya creado la carpeta:

```bash
webapps/activity/
```

---

## 📋 Tabla de Contenidos

- [Descripción General](#descripción-general)
- [Tecnologías Utilizadas](#tecnologías-utilizadas)
- [Arquitectura del Proyecto](#arquitectura-del-proyecto)
- [Estructura de Carpetas](#estructura-de-carpetas)
- [Modelos de Datos](#modelos-de-datos)
- [Roles y Control de Acceso](#roles-y-control-de-acceso)
- [API REST — Endpoints Completos](#api-rest--endpoints-completos)
- [Módulos MVC — Vistas Thymeleaf](#módulos-mvc--vistas-thymeleaf)
- [Servicios — Cobertura Completa](#servicios--cobertura-completa)
- [Arquitectura CSS](#arquitectura-css)
- [Seguridad con Spring Security](#seguridad-con-spring-security)
- [Pruebas Unitarias y Cobertura JaCoCo](#pruebas-unitarias-y-cobertura-jacoco)
- [Datos de Prueba (Seed)](#datos-de-prueba-seed)
- [Instalación y Ejecución](#instalación-y-ejecución)
- [Usuarios de Prueba](#usuarios-de-prueba)
- [Requerimientos Cubiertos](#requerimientos-cubiertos)

---

## Descripción General

**Icesi Activa** es una plataforma web que centraliza la gestión de actividad física dentro de la Universidad Icesi. Permite a estudiantes y colaboradores crear rutinas de ejercicio personalizadas, consultar un catálogo de ejercicios, registrarse en eventos deportivos y recibir orientación de entrenadores certificados.

El proyecto está completamente implementado en su **capa backend**, incluyendo:

- **Capa MVC completa** con controladores Thymeleaf, vistas con CSS dedicado y navegación por roles.
- **API REST completa** con `@RestController` para todos los módulos, lista para ser consumida por un frontend independiente (React en lo que falta del curso).
- **15 servicios** con lógica de negocio robusta y cobertura de pruebas del **95%** según JaCoCo.
- **Capa de seguridad** con Spring Security 6, BCrypt y control de acceso granular por rol y permiso.

---

## Tecnologías Utilizadas

| Categoría | Tecnología                                      |
|---|-------------------------------------------------|
| Lenguaje | Java 21                                         |
| Framework principal | Spring Boot 4.0.3                               |
| Capa web MVC | Spring MVC + Thymeleaf 3.1.3                    |
| Seguridad | Spring Security 7.0.3                           |
| Persistencia | Spring Data JPA + Hibernate 7.2.4                    |
| Base de datos | H2 (en memoria, desarrollo) 2.4.240                    |
| Build | Maven 3.8+                                          |
| Pruebas | JUnit 5 + Mockito 6.0.3 / 5.20.0                              |
| Cobertura | JaCoCo 0.8.10                                   |
| Servidor de despliegue | Apache Tomcat 10                                |
| Tipografías | Google Fonts — Syne + DM Sans                   |
| Estilos | CSS externo modular (dark theme, variables CSS) |
| Lombok | Reducción de boilerplate 1.18.42                       |

---

## Arquitectura del Proyecto

```
Cliente (Thymeleaf / Frontend externo)
          │
          ▼
  @Controller (MVC)          @RestController (API)
          │                          │
          └──────────┬───────────────┘
                     ▼
             Service (Interface + Impl)
                     │
                     ▼
             Repository (Spring Data JPA)
                     │
                     ▼
               Base de Datos (H2)
```

**Patrones aplicados:**
- **MVC** — separación Modelo / Vista / Controlador
- **Repository Pattern** — acceso a datos desacoplado
- **Service Layer** — lógica de negocio en interfaces e implementaciones
- **DTO** — `LoginRequest`, `RegisterRequest`, `AuthResponse`
- **Soft Delete** — registros desactivados lógicamente (`isActive = false`)

---

## Estructura de Carpetas

```
src/
├── main/
│   ├── java/com/icesi/activity/
│   │   ├── ActivityApplication.java
│   │   ├── ServletInitializer.java           ← para WAR / Tomcat
│   │   ├── config/
│   │   │   └── SecurityConfig.java
│   │   ├── controller/                       ← MVC (@Controller)
│   │   │   ├── AuthController.java
│   │   │   ├── HomeController.java
│   │   │   ├── UserViewController.java
│   │   │   ├── RoleViewController.java
│   │   │   ├── PermissionViewController.java
│   │   │   ├── ExerciseViewController.java
│   │   │   ├── RoutineViewController.java
│   │   │   └── EventViewController.java
│   │   ├── controller/api/                   ← REST (@RestController)
│   │   │   ├── WorkoutSessionApiController.java
│   │   │   ├── ProgressApiController.java
│   │   │   ├── TrainerAssignmentApiController.java
│   │   │   ├── RecommendationApiController.java
│   │   │   ├── MessageApiController.java
│   │   │   ├── NotificationApiController.java
│   │   │   ├── SpaceApiController.java
│   │   │   └── ReportApiController.java
│   │   ├── dto/
│   │   │   ├── AuthResponse.java
│   │   │   ├── LoginRequest.java
│   │   │   └── RegisterRequest.java
│   │   ├── model/                            ← 15 entidades JPA
│   │   │   ├── User.java / Role.java / UserRole.java
│   │   │   ├── SystemPermission.java / RolePermission.java
│   │   │   ├── Exercise.java / Routine.java / RoutineDetail.java
│   │   │   ├── WorkoutSession.java / Progress.java
│   │   │   ├── Event.java / EventRegistration.java / Space.java
│   │   │   ├── TrainerAssignment.java / Recommendation.java
│   │   │   ├── Message.java / Notification.java / Report.java
│   │   ├── repository/                       ← 16 repositorios JPA
│   │   ├── security/
│   │   │   ├── CustomUserDetails.java
│   │   │   └── CustomUserDetailsService.java
│   │   └── service/
│   │       ├── IAuthService.java / IUserService.java / IRoleService.java
│   │       ├── IPermissionService.java / IExerciseService.java
│   │       ├── IRoutineService.java / IEventService.java
│   │       ├── IWorkoutSessionService.java / IProgressService.java
│   │       ├── ITrainerAssignmentService.java / IRecommendationService.java
│   │       ├── IMessageService.java / INotificationService.java
│   │       ├── ISpaceService.java / IReportService.java
│   │       └── impl/                         ← 15 implementaciones
│   └── resources/
│       ├── application.properties
│       ├── data.sql
│       ├── static/css/
│       │   ├── base.css
│       │   ├── auth.css
│       │   ├── home.css
│       │   ├── features.css
│       │   └── admin.css
│       └── templates/
│           ├── home.html
│           ├── auth/{login,register}.html
│           ├── users/{list,detail}.html
│           ├── roles/{list,create,detail}.html
│           ├── permissions/{list,create,edit}.html
│           ├── exercises/{list,form,detail}.html
│           ├── routines/{list,form,detail}.html
│           └── events/{list,detail,form}.html
└── test/
    └── java/com/icesi/activity/
        ├── ActivityApplicationTests.java
        ├── security/
        │   └── SecurityLayerTest.java
        └── service/
            ├── AuthServiceTest.java
            ├── UserServiceTest.java / UserServiceEdgeCasesTest.java
            ├── UserServiceIntegrationTest.java
            ├── UserServiceCoverageTest.java
            ├── RoleServiceTest.java / RoleServiceEdgeCasesTest.java
            ├── PermissionServiceTest.java
            ├── ExerciseServiceTest.java
            ├── RoutineServiceTest.java
            ├── EventServiceTest.java
            ├── WorkoutSessionServiceTest.java
            ├── ProgressServiceTest.java
            ├── TrainerAssignmentRecommendationServiceTests.java
            ├── MessageNotificationServiceTests.java
            ├── SpaceReportServiceTests.java
            └── RolePermissionServiceCoverageTest.java
```

---

## Modelos de Datos

| Entidad | Tabla | Descripción |
|---|---|---|
| `User` | `users` | Estudiantes, colaboradores, entrenadores y admins |
| `Role` | `roles` | Roles del sistema |
| `UserRole` | `user_roles` | Relación M:M usuario-rol con estado activo |
| `SystemPermission` | `system_permissions` | Permisos atómicos |
| `RolePermission` | `role_permissions` | Relación M:M rol-permiso |
| `Exercise` | `exercises` | Catálogo de ejercicios |
| `Routine` | `routines` | Rutinas personales o plantillas |
| `RoutineDetail` | `routine_details` | Ejercicios dentro de una rutina |
| `WorkoutSession` | `workout_sessions` | Sesiones de entrenamiento |
| `Progress` | `progress` | Progreso registrado por sesión |
| `Event` | `events` | Eventos y clases |
| `EventRegistration` | `event_registrations` | Inscripciones a eventos |
| `Space` | `spaces` | Espacios físicos del campus |
| `TrainerAssignment` | `trainer_assignments` | Relación entrenador-usuario |
| `Recommendation` | `recommendations` | Recomendaciones del entrenador |
| `Message` | `messages` | Mensajería directa entre usuarios |
| `Notification` | `notifications` | Notificaciones del sistema |
| `Report` | `reports` | Reportes de progreso en PDF |

```mermaid
erDiagram
    USERS {
        NUMBER id PK
        VARCHAR email
        VARCHAR password_hash
        VARCHAR name
        TIMESTAMP registration_date
        NUMBER active
        TIMESTAMP last_access
        VARCHAR profile_picture
    }

    ROLES {
        NUMBER id PK
        VARCHAR name
        VARCHAR description
        NUMBER active
    }

    SYSTEM_PERMISSIONS {
        NUMBER id PK
        VARCHAR permission_name
        VARCHAR resource_name
        VARCHAR action_name
        VARCHAR description_text
    }

    SPACES {
        NUMBER id PK
        VARCHAR space_name
        VARCHAR space_type
        VARCHAR space_location
        NUMBER capacity_num
        VARCHAR equipment_desc
        TIMESTAMP opening_time
        TIMESTAMP closing_time
        NUMBER is_active
        NUMBER requires_booking
    }

    USER_ROLES {
        NUMBER user_id PK
        NUMBER role_id PK
        TIMESTAMP assigned_date
        NUMBER is_active
    }

    ROLE_PERMISSIONS {
        NUMBER role_id PK
        NUMBER permission_id PK
    }

    EXERCISES {
        NUMBER id PK
        VARCHAR exercise_name
        VARCHAR exercise_type
        VARCHAR exercise_desc
        NUMBER estimated_duration
        VARCHAR difficulty_level
        VARCHAR video_url
        VARCHAR image_url
        NUMBER is_active
        NUMBER is_predefined
        NUMBER created_by_user_id FK
    }

    ROUTINES {
        NUMBER id PK
        VARCHAR routine_name
        VARCHAR routine_desc
        NUMBER is_template
        TIMESTAMP creation_date
        DATE start_date
        DATE end_date
        NUMBER is_active
        NUMBER weekly_frequency
        NUMBER owner_user_id FK
        NUMBER created_by_user_id FK
    }

    ROUTINE_DETAILS {
        NUMBER id PK
        NUMBER order_number
        NUMBER repetitions
        NUMBER sets_number
        VARCHAR week_day
        NUMBER rest_seconds
        NUMBER weight_value
        VARCHAR notes_text
        NUMBER routine_id FK
        NUMBER exercise_id FK
    }

    WORKOUT_SESSIONS {
        NUMBER id PK
        DATE session_date
        TIMESTAMP start_time
        TIMESTAMP end_time
        VARCHAR notes_text
        NUMBER user_id FK
        NUMBER routine_id FK
    }

    PROGRESS {
        NUMBER id PK
        NUMBER completed_sets
        NUMBER completed_reps
        NUMBER completed_time
        NUMBER weight_used
        NUMBER effort_level
        VARCHAR notes_text
        NUMBER is_completed
        NUMBER heart_rate
        NUMBER distance_value
        NUMBER user_id FK
        NUMBER exercise_id FK
        NUMBER workout_session_id FK
    }

    EVENTS {
        NUMBER id PK
        VARCHAR event_name
        VARCHAR event_desc
        VARCHAR event_type
        TIMESTAMP event_date
        NUMBER duration_minutes
        NUMBER max_capacity
        NUMBER current_enrolled
        VARCHAR event_status
        NUMBER requires_registration
        TIMESTAMP creation_date
        VARCHAR image_url
        NUMBER price_amount
        NUMBER created_by_user_id FK
        NUMBER space_id FK
    }

    EVENT_REGISTRATIONS {
        NUMBER id PK
        TIMESTAMP registration_date
        NUMBER attended_flag
        NUMBER notification_sent
        NUMBER cancelled_flag
        TIMESTAMP cancellation_date
        NUMBER event_id FK
        NUMBER user_id FK
    }

    NOTIFICATIONS {
        NUMBER id PK
        VARCHAR notification_type
        VARCHAR notification_title
        VARCHAR notification_content
        TIMESTAMP send_date
        NUMBER read_flag
        TIMESTAMP read_date
        NUMBER reference_id
        VARCHAR reference_type
        VARCHAR priority_level
        NUMBER recipient_user_id FK
        NUMBER sender_user_id FK
    }

    MESSAGES {
        NUMBER id PK
        VARCHAR message_content
        TIMESTAMP send_date
        NUMBER read_flag
        TIMESTAMP read_date
        NUMBER sender_user_id FK
        NUMBER receiver_user_id FK
        NUMBER parent_message_id FK
    }

    TRAINER_ASSIGNMENTS {
        NUMBER id PK
        TIMESTAMP assignment_date
        TIMESTAMP end_date
        NUMBER is_active
        VARCHAR notes_text
        NUMBER trainer_user_id FK
        NUMBER user_id FK
    }

    RECOMMENDATIONS {
        NUMBER id PK
        VARCHAR recommendation_title
        TIMESTAMP recommendation_date
        VARCHAR recommendation_type
        VARCHAR recommendation_content
        NUMBER read_flag
        TIMESTAMP read_date
        DATE valid_until_date
        NUMBER trainer_user_id FK
        NUMBER user_id FK
    }

    REPORTS {
        NUMBER id PK
        TIMESTAMP generation_date
        VARCHAR report_type
        VARCHAR report_format
        DATE start_date
        DATE end_date
        VARCHAR report_title
        VARCHAR file_url
        NUMBER include_charts
        NUMBER user_id FK
        NUMBER generated_by_user_id FK
    }

    %% RELACIONES

    USERS ||--o{ USER_ROLES : user_id
    ROLES ||--o{ USER_ROLES : role_id

    ROLES ||--o{ ROLE_PERMISSIONS : role_id
    SYSTEM_PERMISSIONS ||--o{ ROLE_PERMISSIONS : permission_id

    USERS ||--o{ EXERCISES : created_by_user_id

    USERS ||--o{ ROUTINES : owner_user_id
    USERS ||--o{ ROUTINES : created_by_user_id

    ROUTINES ||--o{ ROUTINE_DETAILS : routine_id
    EXERCISES ||--o{ ROUTINE_DETAILS : exercise_id

    USERS ||--o{ WORKOUT_SESSIONS : user_id
    ROUTINES ||--o{ WORKOUT_SESSIONS : routine_id

    USERS ||--o{ PROGRESS : user_id
    EXERCISES ||--o{ PROGRESS : exercise_id
    WORKOUT_SESSIONS ||--o{ PROGRESS : workout_session_id

    USERS ||--o{ EVENTS : created_by_user_id
    SPACES ||--o{ EVENTS : space_id

    EVENTS ||--o{ EVENT_REGISTRATIONS : event_id
    USERS ||--o{ EVENT_REGISTRATIONS : user_id

    USERS ||--o{ NOTIFICATIONS : recipient_user_id
    USERS ||--o{ NOTIFICATIONS : sender_user_id

    USERS ||--o{ MESSAGES : sender_user_id
    USERS ||--o{ MESSAGES : receiver_user_id
    MESSAGES ||--o{ MESSAGES : parent_message_id

    USERS ||--o{ TRAINER_ASSIGNMENTS : trainer_user_id
    USERS ||--o{ TRAINER_ASSIGNMENTS : user_id

    USERS ||--o{ RECOMMENDATIONS : trainer_user_id
    USERS ||--o{ RECOMMENDATIONS : user_id

    USERS ||--o{ REPORTS : user_id
    USERS ||--o{ REPORTS : generated_by_user_id
```

---

## Roles y Control de Acceso

| Rol | Acceso |
|---|---|
| `ADMIN` | Gestión completa del sistema |
| `TRAINER` | Crear ejercicios/eventos, ver usuarios asignados, plantillas |
| `STUDENT` | Rutinas, ejercicios, eventos, inscripciones |
| `EMPLOYEE` | Igual que STUDENT |

---

## API REST — Endpoints Completos

Todos los endpoints REST están disponibles bajo el prefijo `/api/` y retornan JSON. Están diseñados para ser consumidos por cualquier cliente frontend.

### Autenticación y Usuarios existentes
| Ruta | Métodos | Descripción |
|---|---|---|
| `/api/users` | GET, POST | Listar / crear usuarios |
| `/api/users/{id}` | GET, PUT | Obtener / actualizar usuario |
| `/api/users/{id}/roles/{roleId}` | POST, DELETE | Asignar / quitar rol |
| `/api/roles` | GET, POST | Listar / crear roles |
| `/api/roles/{id}/permissions/{pid}` | POST, DELETE | Gestionar permisos del rol |
| `/api/permissions` | GET, POST, PUT, DELETE | CRUD de permisos |

### Nuevos endpoints — API completa

#### 🏋️ Sesiones de Entrenamiento `/api/sessions`
| Ruta | Método | Acceso | Descripción |
|---|---|---|---|
| `/api/sessions` | GET | ADMIN | Listar todas |
| `/api/sessions/{id}` | GET | Auth | Obtener por ID |
| `/api/sessions/my` | GET | Auth | Mis sesiones |
| `/api/sessions/my/recent?limit=5` | GET | Auth | Últimas N sesiones |
| `/api/sessions/my/stats` | GET | Auth | Estadísticas del usuario |
| `/api/sessions/user/{userId}` | GET | ADMIN/TRAINER | Sesiones de un usuario |
| `/api/sessions/user/{userId}/range` | GET | ADMIN/TRAINER | Por rango de fechas |
| `/api/sessions/start?routineId=` | POST | Auth | Iniciar sesión |
| `/api/sessions/{id}/end` | POST | Auth | Finalizar sesión |
| `/api/sessions/{id}` | PUT | Auth | Actualizar notas |
| `/api/sessions/{id}` | DELETE | ADMIN | Eliminar sesión |

#### 📊 Progreso `/api/progress`
| Ruta | Método | Acceso | Descripción |
|---|---|---|---|
| `/api/progress/my` | GET | Auth | Mi progreso |
| `/api/progress/my/stats` | GET | Auth | Estadísticas generales |
| `/api/progress/my/weekly` | GET | Auth | Desglose semanal por día |
| `/api/progress/my/range` | GET | Auth | Por rango de fechas |
| `/api/progress/user/{userId}/stats` | GET | ADMIN/TRAINER | Stats de un usuario |
| `/api/progress/user/{userId}/weekly` | GET | ADMIN/TRAINER | Weekly de un usuario |
| `/api/progress/session/{sessionId}` | GET | Auth | Por sesión |
| `/api/progress` | POST | Auth | Registrar progreso |
| `/api/progress/{id}` | PUT | Auth | Actualizar registro |

#### 🤝 Asignaciones de Entrenador `/api/assignments`
| Ruta | Método | Acceso | Descripción |
|---|---|---|---|
| `/api/assignments` | GET | ADMIN | Listar todas |
| `/api/assignments/trainer/{trainerId}` | GET | ADMIN/TRAINER | Por entrenador |
| `/api/assignments/user/{userId}` | GET | ADMIN/TRAINER | Del usuario |
| `/api/assignments` | POST | ADMIN | Asignar entrenador |
| `/api/assignments/{id}` | PUT | ADMIN | Actualizar notas |
| `/api/assignments/{id}` | DELETE | ADMIN | Desasignar |
| `/api/assignments/check` | GET | ADMIN/TRAINER | Verificar asignación |

#### 💡 Recomendaciones `/api/recommendations`
| Ruta | Método | Acceso | Descripción |
|---|---|---|---|
| `/api/recommendations/my` | GET | Auth | Mis recomendaciones |
| `/api/recommendations/my/unread` | GET | Auth | No leídas |
| `/api/recommendations/my/unread/count` | GET | Auth | Contador no leídas |
| `/api/recommendations/user/{userId}` | GET | ADMIN/TRAINER | Del usuario |
| `/api/recommendations` | POST | ADMIN/TRAINER | Crear recomendación |
| `/api/recommendations/{id}` | PUT | ADMIN/TRAINER | Actualizar |
| `/api/recommendations/{id}/read` | POST | Auth | Marcar como leída |

#### 💬 Mensajes `/api/messages`
| Ruta | Método | Acceso | Descripción |
|---|---|---|---|
| `/api/messages/inbox` | GET | Auth | Mensajes recibidos |
| `/api/messages/sent` | GET | Auth | Mensajes enviados |
| `/api/messages/unread/count` | GET | Auth | Contador no leídos |
| `/api/messages/conversation/{otherUserId}` | GET | Auth | Conversación completa |
| `/api/messages/contacts` | GET | Auth | IDs de contactos |
| `/api/messages/{id}/replies` | GET | Auth | Respuestas de un mensaje |
| `/api/messages` | POST | Auth | Enviar mensaje |
| `/api/messages/{id}/reply` | POST | Auth | Responder mensaje |
| `/api/messages/{id}/read` | POST | Auth | Marcar como leído |

#### 🔔 Notificaciones `/api/notifications`
| Ruta | Método | Acceso | Descripción |
|---|---|---|---|
| `/api/notifications/my` | GET | Auth | Mis notificaciones |
| `/api/notifications/my/unread` | GET | Auth | No leídas |
| `/api/notifications/my/unread/count` | GET | Auth | Contador |
| `/api/notifications/my/read-all` | POST | Auth | Marcar todas como leídas |
| `/api/notifications/{id}/read` | POST | Auth | Marcar una como leída |
| `/api/notifications` | POST | ADMIN/TRAINER | Enviar a un usuario |
| `/api/notifications/broadcast` | POST | ADMIN | Enviar a todos |

#### 🏢 Espacios `/api/spaces`
| Ruta | Método | Acceso | Descripción |
|---|---|---|---|
| `/api/spaces` | GET | Auth | Listar (filtros: type, activeOnly, openAccess) |
| `/api/spaces/{id}` | GET | Auth | Por ID |
| `/api/spaces` | POST | ADMIN | Crear espacio |
| `/api/spaces/{id}` | PUT | ADMIN | Actualizar |
| `/api/spaces/{id}` | DELETE | ADMIN | Desactivar |

#### 📄 Reportes `/api/reports`
| Ruta | Método | Acceso | Descripción |
|---|---|---|---|
| `/api/reports/my` | GET | Auth | Mis reportes |
| `/api/reports/my/since?from=` | GET | Auth | Reportes desde fecha |
| `/api/reports/user/{userId}` | GET | ADMIN/TRAINER | Reportes de un usuario |
| `/api/reports/generate` | POST | Auth | Generar reporte (WEEKLY/MONTHLY/EXERCISE/PROGRESS) |
| `/api/reports/{id}` | DELETE | ADMIN | Eliminar reporte |

---

## Módulos MVC — Vistas Thymeleaf

| Módulo | Rutas | Descripción |
|---|---|---|
| **Auth** | `/auth/login`, `/auth/register` | Login split-screen y registro |
| **Home** | `/home` | Dashboard personalizado por rol con módulos visibles según permisos |
| **Usuarios** | `/users`, `/users/{id}` | Lista con búsqueda en tiempo real, detalle con asignación de roles |
| **Roles** | `/roles`, `/roles/create`, `/roles/{id}` | Grid de tarjetas, formulario con selección visual de permisos |
| **Permisos** | `/permissions`, `/permissions/create`, `/permissions/{id}/edit` | Tabla, formulario con nombre auto-generado |
| **Ejercicios** | `/exercises`, `/exercises/{id}`, `/exercises/create` | Catálogo con filtros por tipo, formulario unificado, detalle con video |
| **Rutinas** | `/routines`, `/routines/{id}`, `/routines/create` | Mis rutinas + plantillas adoptables, detalle con agregar/quitar ejercicios |
| **Eventos** | `/events`, `/events/{id}`, `/events/create` | Grilla con barra de capacidad, inscripción, lista de asistentes |

---

## Servicios — Cobertura Completa

El proyecto implementa **15 servicios** que cubren todos los requerimientos funcionales:

| Servicio | Módulo | Operaciones clave |
|---|---|---|
| `AuthServiceImpl` | Autenticación | login, register, logout, isAuthenticated |
| `UserServiceImpl` | Usuarios | CRUD + asignar/quitar roles, filtrar por rol/estado |
| `RoleServiceImpl` | Roles | CRUD + gestión de permisos, roles activos |
| `PermissionServiceImpl` | Permisos | CRUD + filtros por recurso y acción |
| `ExerciseServiceImpl` | Ejercicios | CRUD + predefinidos, filtro por tipo/creador |
| `RoutineServiceImpl` | Rutinas | CRUD + agregar ejercicios, adoptar plantillas |
| `EventServiceImpl` | Eventos | CRUD + inscripción/cancelación con control de cupo |
| `WorkoutSessionServiceImpl` | Sesiones | Iniciar/finalizar sesiones, historial, conteo |
| `ProgressServiceImpl` | Progreso | Registrar progreso, estadísticas, desglose semanal por día |
| `TrainerAssignmentServiceImpl` | Asignaciones | Asignar entrenador con validación de rol, desasignar |
| `RecommendationServiceImpl` | Recomendaciones | Crear (solo trainers), marcar como leída, conteo no leídas |
| `MessageServiceImpl` | Mensajes | Enviar, responder, conversaciones, marcar como leído |
| `NotificationServiceImpl` | Notificaciones | Enviar, broadcast a todos, marcar todas como leídas |
| `SpaceServiceImpl` | Espacios | CRUD + acceso libre vs. reserva |
| `ReportServiceImpl` | Reportes | Generar reportes por tipo con título dinámico y fileUrl |

---

## Arquitectura CSS

Los estilos están organizados en **5 archivos CSS externos** ubicados en `src/main/resources/static/css/`. Ningún HTML contiene estilos inline.

| Archivo | Contenido |
|---|---|
| `base.css` | Sistema de diseño completo: variables CSS, reset, tipografía, navbar, cards, alerts, buttons (12 variantes), badges, forms, toggles, checkboxes, tables, stats, search bar, filter tabs, avatares, grids responsivos, media queries |
| `auth.css` | Split-screen hero+form (login), wrapper centrado (register), botón de submit, remember-me row |
| `home.css` | Greeting hero con gradiente radial, role badges por tipo, section headings, module cards con `--mc-accent` por color, badge `soon` |
| `features.css` | Tarjetas de ejercicios (con íconos por tipo), detalle de ejercicio, tarjetas de rutinas, exercise items, tarjetas y detalle completo de eventos con barra de capacidad |
| `admin.css` | Tabla de usuarios, perfil de usuario, role cards, gestión de permisos en roles, preview chip de permiso, action chips |

Cada HTML carga únicamente los CSS que necesita:
- Login/Register → `base.css` + `auth.css`
- Home → `base.css` + `home.css`
- Ejercicios/Rutinas/Eventos → `base.css` + `features.css`
- Usuarios/Roles/Permisos → `base.css` + `admin.css`

---

## Seguridad con Spring Security

### Configuración (`SecurityConfig.java`)

Dos `SecurityFilterChain` con `@Order`:

1. **Cadena H2** (`@Order(1)`) — acceso libre a `/h2-console/**` solo en desarrollo.
2. **Cadena principal** (`@Order(2)`) — control de acceso completo:

```java
.requestMatchers("/admin/**").hasRole("ADMIN")
.requestMatchers("/trainer/**").hasRole("TRAINER")
.requestMatchers("/users/**").hasAnyRole("ADMIN", "TRAINER")
.requestMatchers("/roles/**", "/permissions/**").hasRole("ADMIN")
.requestMatchers("/api/sessions/**").authenticated()
.requestMatchers("/api/progress/**").authenticated()
.requestMatchers("/api/assignments/**").hasAnyRole("ADMIN","TRAINER")
.requestMatchers("/api/recommendations/**").authenticated()
.requestMatchers("/api/messages/**").authenticated()
.requestMatchers("/api/notifications/**").authenticated()
.requestMatchers("/api/spaces/**").authenticated()
.requestMatchers("/api/reports/**").authenticated()
.requestMatchers("/exercises/**", "/routines/**", "/events/**").authenticated()
```

### Componentes de seguridad

| Componente | Descripción |
|---|---|
| `CustomUserDetailsService` | Carga el usuario por email, rechaza usuarios inactivos |
| `CustomUserDetails` | Expone email, hash, `isEnabled`, y construye authorities combinando roles (`ROLE_X`) y permisos atómicos |
| `DaoAuthenticationProvider` | Valida credenciales con BCrypt |
| `BCryptPasswordEncoder(strength=12)` | Encriptación de contraseñas |

---

## Pruebas Unitarias y Cobertura JaCoCo

### Resultado Final JaCoCo

```
Total: 95% instrucciones | 77% branches
com.icesi.activity.security: 100% instrucciones | 100% branches  ✅
com.icesi.activity.service.impl: 95% instrucciones | 77% branches ✅
```

### Detalle por servicio

| Clase | Instrucciones | Branches |
|---|---|---|
| `AuthServiceImpl` | 100% | 100% |
| `ExerciseServiceImpl` | 100% | 100% |
| `ReportServiceImpl` | 100% | 100% |
| `PermissionServiceImpl` | 100% | 100% |
| `CustomUserDetails` | 100% | n/a |
| `CustomUserDetailsService` | 100% | 100% |
| `RoutineServiceImpl` | 100% | 75% |
| `NotificationServiceImpl` | 95% | 91% |
| `WorkoutSessionServiceImpl` | 95% | 75% |
| `ProgressServiceImpl` | 94% | 77% |
| `MessageServiceImpl` | 93% | 78% |
| `TrainerAssignmentServiceImpl` | 93% | 66% |
| `RecommendationServiceImpl` | 93% | 65% |
| `RoleServiceImpl` | 92% | 75% |
| `SpaceServiceImpl` | 91% | 77% |
| `UserServiceImpl` | 91% | 90% |
| `EventServiceImpl` | 96% | 65% |

### Clases de test (17 archivos, ~250+ pruebas)

| Archivo | Servicio(s) cubierto(s) |
|---|---|
| `SecurityLayerTest.java` | `CustomUserDetails`, `CustomUserDetailsService` |
| `AuthServiceTest.java` | `AuthServiceImpl` |
| `UserServiceTest.java` + `EdgeCases` + `Integration` + `Coverage` | `UserServiceImpl` |
| `RoleServiceTest.java` + `EdgeCases` | `RoleServiceImpl` |
| `PermissionServiceTest.java` | `PermissionServiceImpl` |
| `ExerciseServiceTest.java` | `ExerciseServiceImpl` |
| `RoutineServiceTest.java` | `RoutineServiceImpl` |
| `EventServiceTest.java` | `EventServiceImpl` |
| `WorkoutSessionServiceTest.java` | `WorkoutSessionServiceImpl` |
| `ProgressServiceTest.java` | `ProgressServiceImpl` |
| `TrainerAssignmentRecommendationServiceTests.java` | `TrainerAssignmentServiceImpl`, `RecommendationServiceImpl` |
| `MessageNotificationServiceTests.java` | `MessageServiceImpl`, `NotificationServiceImpl` |
| `SpaceReportServiceTests.java` | `SpaceServiceImpl`, `ReportServiceImpl` |
| `RolePermissionServiceCoverageTest.java` | Gaps de `RoleServiceImpl`, `PermissionServiceImpl`, `RecommendationServiceImpl`, `SpaceServiceImpl` |
| `UserServiceCoverageTest.java` | Gaps de `UserServiceImpl` |
| `ActivityApplicationTests.java` | Context load |

### Ejecutar pruebas con reporte JaCoCo

```bash
# Ejecutar tests y generar reporte de cobertura
mvn clean test jacoco:report

# El reporte HTML queda en:
# target/site/jacoco/index.html

# Solo ejecutar tests
mvn test

# Ejecutar una clase específica
mvn test -Dtest=EventServiceTest
```
### Resultados de Cobertura

<img width="1085" height="158" alt="tests" src="https://github.com/user-attachments/assets/d0b9527b-1db7-44bc-bc6a-f0ae7a213c68" />

<img width="1089" height="395" alt="serviceTests" src="https://github.com/user-attachments/assets/990d3633-ed44-46c4-ae56-9d4fd507abe5" />

<img width="1095" height="137" alt="securityTests" src="https://github.com/user-attachments/assets/0287682d-e4bd-4e82-aa52-3b9ba44fe7dd" />

---

## Datos de Prueba (Seed)

El archivo `src/main/resources/data.sql` se carga automáticamente con H2. Incluye 24 permisos, 4 roles, 8 usuarios de prueba, ejercicios, rutinas, sesiones, progreso, eventos, notificaciones y mensajes de ejemplo.

---

## Instalación y Ejecución

### Prerrequisitos

- Java 21 o superior
- Maven 3.8+

### Ejecución en modo desarrollo

```bash
# Clonar el repositorio
git clone https://github.com/Computacion-2/proyecto-final-printline/
cd activity

# Compilar
mvn clean compile

# Ejecutar tests con cobertura
mvn test jacoco:report

# Levantar la aplicación
mvn spring-boot:run
```

- **Aplicación:** http://localhost:8080
- **Consola H2:** http://localhost:8080/h2-console
   - JDBC URL: `jdbc:h2:mem:testdb` | Usuario: `sa` | Contraseña: *(vacía)*

### Dependencias Maven clave

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-web</artifactId>
</dependency>
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-thymeleaf</artifactId>
</dependency>
<dependency>
    <groupId>org.thymeleaf.extras</groupId>
    <artifactId>thymeleaf-extras-springsecurity6</artifactId>
</dependency>
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-security</artifactId>
</dependency>
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-data-jpa</artifactId>
</dependency>
<dependency>
    <groupId>com.h2database</groupId>
    <artifactId>h2</artifactId>
    <scope>runtime</scope>
</dependency>
```

---

## Requerimientos Cubiertos

### Implementados ✅

| RF | Descripción | Capa |
|---|---|---|
| RF1 | Login con cuenta institucional, Spring Security + BCrypt | MVC + Security |
| RF2 | Crear y editar rutinas, elegir ejercicios predefinidos o personalizados | MVC + API |
| RF3 | Base de datos de ejercicios con tipo, descripción, duración, dificultad y video | MVC + API |
| RF4 | Registrar progreso diario/semanal (reps, tiempo, esfuerzo) | API REST |
| RF5 | Entrenadores visualizan rutinas y progreso de usuarios asignados | API REST |
| RF6 | Entrenadores generan recomendaciones personalizadas | API REST |
| RF7 | Entrenadores suben rutinas prediseñadas (plantillas adoptables) | MVC + API |
| RF8 | Sección de eventos y espacios con inscripción y control de cupo | MVC + API |
| RF9 | Panel administrativo: gestión de entrenadores, ejercicios y eventos | MVC + API |
| RF12 | Control de acceso por rol (ADMIN, TRAINER, STUDENT, EMPLOYEE) | Spring Security |
| RF13 | Interfaz responsiva con CSS modular y dark theme | Thymeleaf + CSS |

### Con servicio y API implementados, pendiente de vistas ⚙️

| RF | Descripción |
|---|---|
| RF10 | Historial de actividades — API disponible en `/api/progress/my` y `/api/sessions/my` |
| RF11 | Estadísticas de rendimiento — API disponible en `/api/progress/my/stats` y `/api/progress/my/weekly` |
| RF14 | Descarga de reportes PDF — API disponible en `/api/reports/generate`, vista pendiente |

### Pendientes de vista / WebSocket

| RF | Descripción |
|---|---|
| RF15 | Notificaciones en tiempo real (WebSockets) — servicio y broadcast implementados |
| RF16 | Mensajes instantáneos entrenador-usuario — servicio y API completos, WebSocket pendiente |

---

## Créditos

Desarrollado en el marco del curso de Desarrollo de Software de la **Universidad Icesi** — Cali, Colombia.

Proyecto: Plataforma de Actividad Física Universitaria — **Icesi Activa**
