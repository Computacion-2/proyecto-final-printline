# 🏋️ Icesi Activa — Taller MVC

> Aplicación web desarrollada con **Spring Boot + Spring MVC + Thymeleaf** para la Universidad Icesi, orientada al fomento de hábitos saludables mediante la gestión de rutinas de ejercicio, seguimiento de progreso y comunicación entre estudiantes y entrenadores certificados.

---

## 📋 Tabla de Contenidos

- [Descripción General](#descripción-general)
- [Tecnologías Utilizadas](#tecnologías-utilizadas)
- [Arquitectura del Proyecto](#arquitectura-del-proyecto)
- [Estructura de Carpetas](#estructura-de-carpetas)
- [Modelos de Datos](#modelos-de-datos)
- [Roles y Control de Acceso](#roles-y-control-de-acceso)
- [Módulos Implementados](#módulos-implementados)
- [Servicios y Operaciones CRUD](#servicios-y-operaciones-crud)
- [Vistas Thymeleaf](#vistas-thymeleaf)
- [Seguridad con Spring Security](#seguridad-con-spring-security)
- [Pruebas Unitarias](#pruebas-unitarias)
- [Datos de Prueba (Seed)](#datos-de-prueba-seed)
- [Instalación y Ejecución](#instalación-y-ejecución)
- [Usuarios de Prueba](#usuarios-de-prueba)
- [Requerimientos Cubiertos](#requerimientos-cubiertos)

---

## Descripción General

**Icesi Activa** es una plataforma web que centraliza la gestión de actividad física dentro de la Universidad Icesi. Permite a estudiantes y colaboradores crear rutinas de ejercicio personalizadas, consultar un catálogo de ejercicios, registrarse en eventos deportivos y recibir orientación de entrenadores certificados.

Esta primera fase implementa la capa **MVC completa** con Spring Boot: modelo de datos, capa de servicios, controladores, vistas Thymeleaf con diseño CSS personalizado y pruebas unitarias con JUnit 5 + Mockito.

---

## Tecnologías Utilizadas

| Categoría | Tecnología |
|---|---|
| Lenguaje | Java 21 |
| Framework principal | Spring Boot 3.x |
| Capa web | Spring MVC |
| Plantillas | Thymeleaf 3 + Thymeleaf Extras Spring Security 6 |
| Seguridad | Spring Security 6 |
| Persistencia | Spring Data JPA + Hibernate |
| Base de datos | H2 (en memoria, modo desarrollo) |
| ORM | JPA / Hibernate |
| Build | Maven |
| Pruebas | JUnit 5 + Mockito |
| Tipografías | Google Fonts (Syne + DM Sans) |
| Estilos | CSS personalizado (variables CSS, dark theme) |
| Lombok | Reducción de boilerplate (getters/setters/constructores) |

---

## Arquitectura del Proyecto

El proyecto sigue una arquitectura en capas estándar de Spring MVC:

```
Navegador
    │
    ▼
Controller (MVC) ──► Service (Interface + Impl) ──► Repository (JPA) ──► Base de Datos
    │                        │
    ▼                        ▼
Vista (Thymeleaf)      Modelo de Dominio (Entity)
```

**Patrones aplicados:**
- **MVC** — separación de responsabilidades entre Modelo, Vista y Controlador
- **Repository Pattern** — acceso a datos desacoplado mediante interfaces JPA
- **Service Layer** — lógica de negocio centralizada en interfaces e implementaciones
- **DTO** — objetos de transferencia para autenticación (`LoginRequest`, `RegisterRequest`, `AuthResponse`)
- **Soft Delete** — los registros no se eliminan físicamente, sino que se marcan como inactivos

---

## Estructura de Carpetas

```
src/
├── main/
│   ├── java/com/icesi/activity/
│   │   ├── ActivityApplication.java          # Punto de entrada Spring Boot
│   │   ├── config/
│   │   │   └── SecurityConfig.java           # Configuración Spring Security
│   │   ├── controller/
│   │   │   ├── AuthController.java           # Login / Registro
│   │   │   ├── HomeController.java           # Dashboard principal
│   │   │   ├── UserViewController.java       # CRUD Usuarios (MVC)
│   │   │   ├── RoleViewController.java       # CRUD Roles (MVC)
│   │   │   ├── PermissionViewController.java # CRUD Permisos (MVC)
│   │   │   ├── ExerciseViewController.java   # CRUD Ejercicios (MVC)
│   │   │   ├── RoutineViewController.java    # CRUD Rutinas (MVC)
│   │   │   ├── EventViewController.java      # CRUD Eventos (MVC)
│   │   │   ├── UserController.java           # API REST Usuarios
│   │   │   ├── RoleController.java           # API REST Roles
│   │   │   └── PermissionController.java     # API REST Permisos
│   │   ├── dto/
│   │   │   ├── AuthResponse.java
│   │   │   ├── LoginRequest.java
│   │   │   └── RegisterRequest.java
│   │   ├── model/
│   │   │   ├── User.java
│   │   │   ├── Role.java
│   │   │   ├── UserRole.java
│   │   │   ├── SystemPermission.java
│   │   │   ├── RolePermission.java
│   │   │   ├── Exercise.java
│   │   │   ├── Routine.java
│   │   │   ├── RoutineDetail.java
│   │   │   ├── WorkoutSession.java
│   │   │   ├── Progress.java
│   │   │   ├── Event.java
│   │   │   ├── EventRegistration.java
│   │   │   ├── Space.java
│   │   │   ├── TrainerAssignment.java
│   │   │   ├── Recommendation.java
│   │   │   ├── Notification.java
│   │   │   ├── Message.java
│   │   │   └── Report.java
│   │   ├── repository/
│   │   │   ├── UserRepository.java
│   │   │   ├── RoleRepository.java
│   │   │   ├── UserRoleRepository.java
│   │   │   ├── SystemPermissionRepository.java
│   │   │   ├── RolePermissionRepository.java
│   │   │   ├── ExerciseRepository.java
│   │   │   ├── RoutineRepository.java
│   │   │   ├── RoutineDetailRepository.java
│   │   │   ├── WorkoutSessionRepository.java
│   │   │   ├── ProgressRepository.java
│   │   │   ├── EventRepository.java
│   │   │   ├── EventRegistrationRepository.java
│   │   │   ├── SpaceRepository.java
│   │   │   ├── TrainerAssignmentRepository.java
│   │   │   ├── RecommendationRepository.java
│   │   │   └── ReportRepository.java
│   │   ├── security/
│   │   │   ├── CustomUserDetails.java        # Implementación UserDetails
│   │   │   └── CustomUserDetailsService.java # Carga usuario desde BD
│   │   └── service/
│   │       ├── IAuthService.java
│   │       ├── IUserService.java
│   │       ├── IRoleService.java
│   │       ├── IPermissionService.java
│   │       ├── IExerciseService.java
│   │       ├── IRoutineService.java
│   │       ├── IEventService.java
│   │       └── impl/
│   │           ├── AuthServiceImpl.java
│   │           ├── UserServiceImpl.java
│   │           ├── RoleServiceImpl.java
│   │           ├── PermissionServiceImpl.java
│   │           ├── ExerciseServiceImpl.java
│   │           ├── RoutineServiceImpl.java
│   │           └── EventServiceImpl.java
│   └── resources/
│       ├── application.properties
│       ├── data.sql                          # Datos semilla (H2)
│       └── templates/
│           ├── home.html                     # Dashboard por rol
│           ├── auth/
│           │   ├── login.html
│           │   └── register.html
│           ├── users/
│           │   ├── list.html
│           │   └── detail.html
│           ├── roles/
│           │   ├── list.html
│           │   ├── create.html
│           │   └── detail.html
│           ├── permissions/
│           │   ├── list.html
│           │   ├── create.html
│           │   └── edit.html
│           ├── exercises/
│           │   ├── list.html
│           │   ├── form.html
│           │   └── detail.html
│           ├── routines/
│           │   ├── list.html
│           │   ├── form.html
│           │   └── detail.html
│           └── events/
│               ├── list.html
│               ├── detail.html
│               └── form.html
└── test/
    └── java/com/icesi/activity/service/
        ├── ActivityApplicationTests.java
        ├── AuthServiceTest.java
        ├── ExerciseServiceTest.java
        ├── RoutineServiceTest.java
        ├── EventServiceTest.java
        ├── UserServiceTest.java
        ├── UserServiceEdgeCasesTest.java
        ├── UserServiceIntegrationTest.java
        ├── RoleServiceTest.java
        ├── RoleServiceEdgeCasesTest.java
        └── PermissionServiceTest.java
```

---

## Modelos de Datos

### Entidades principales

| Entidad | Tabla | Descripción |
|---|---|---|
| `User` | `users` | Estudiantes, colaboradores, entrenadores y admins |
| `Role` | `roles` | Roles del sistema (STUDENT, EMPLOYEE, TRAINER, ADMIN) |
| `UserRole` | `user_roles` | Relación M:M entre usuarios y roles (con estado activo) |
| `SystemPermission` | `system_permissions` | Permisos atómicos por recurso y acción |
| `RolePermission` | `role_permissions` | Relación M:M entre roles y permisos |
| `Exercise` | `exercises` | Catálogo de ejercicios con tipo, dificultad y video |
| `Routine` | `routines` | Rutinas de entrenamiento personales o plantillas |
| `RoutineDetail` | `routine_details` | Ejercicios dentro de una rutina (series, reps, día) |
| `WorkoutSession` | `workout_sessions` | Sesiones de entrenamiento registradas |
| `Progress` | `progress` | Progreso por ejercicio en cada sesión |
| `Event` | `events` | Eventos y clases con inscripción |
| `EventRegistration` | `event_registrations` | Inscripciones de usuarios a eventos |
| `Space` | `spaces` | Espacios físicos (gimnasio, canchas, etc.) |
| `TrainerAssignment` | `trainer_assignments` | Asignación de entrenadores a usuarios |
| `Recommendation` | `recommendations` | Recomendaciones del entrenador al usuario |

### Diagrama de relaciones clave

```
User ──< UserRole >── Role ──< RolePermission >── SystemPermission
 │
 ├──< Routine (owner) ──< RoutineDetail >── Exercise
 │
 ├──< WorkoutSession ──< Progress >── Exercise
 │
 ├──< EventRegistration >── Event ──> Space
 │
 └──< TrainerAssignment >── User (trainer)
```

---

## Roles y Control de Acceso

El sistema implementa **4 roles** con diferentes niveles de acceso:

| Rol | Descripción | Acceso principal |
|---|---|---|
| `ADMIN` | Administrador del sistema | Gestión completa: usuarios, roles, permisos, ejercicios, eventos |
| `TRAINER` | Entrenador certificado | Crear ejercicios/eventos, ver usuarios asignados, publicar plantillas |
| `STUDENT` | Estudiante universitario | Crear rutinas, ver ejercicios y eventos, inscribirse a eventos |
| `EMPLOYEE` | Colaborador Icesi | Mismos permisos que STUDENT |

### Matriz de permisos por módulo

| Módulo | ADMIN | TRAINER | STUDENT | EMPLOYEE |
|---|:---:|:---:|:---:|:---:|
| Gestión de usuarios | ✅ | 👁 (ver) | ❌ | ❌ |
| Gestión de roles | ✅ | ❌ | ❌ | ❌ |
| Gestión de permisos | ✅ | ❌ | ❌ | ❌ |
| Crear/editar ejercicios | ✅ | ✅ | ❌ | ❌ |
| Ver ejercicios | ✅ | ✅ | ✅ | ✅ |
| Crear/editar rutinas | ✅ | ✅ | ✅ | ✅ |
| Publicar plantillas | ✅ | ✅ | ❌ | ❌ |
| Crear/editar eventos | ✅ | ✅ | ❌ | ❌ |
| Inscribirse a eventos | ✅ | ✅ | ✅ | ✅ |
| Ver lista de asistentes | ✅ | ✅ | ❌ | ❌ |

---

## Módulos Implementados

### 1. Autenticación (`/auth`)

| Ruta | Método | Descripción |
|---|---|---|
| `/auth/login` | GET | Formulario de inicio de sesión |
| `/auth/login` | POST | Procesado por Spring Security |
| `/auth/register` | GET | Formulario de registro |
| `/auth/register` | POST | Registro de nuevo usuario |
| `/logout` | POST | Cierre de sesión |

### 2. Dashboard (`/home`)

Dashboard inteligente que muestra las secciones disponibles según el rol del usuario autenticado. Los módulos aún no implementados aparecen marcados como **PRÓX.** para indicar que vienen en fases futuras.

### 3. Usuarios (`/users`)

| Ruta | Método | Acceso | Descripción |
|---|---|---|---|
| `/users` | GET | ADMIN, TRAINER | Listar todos los usuarios |
| `/users/{id}` | GET | ADMIN, TRAINER | Detalle de usuario |
| `/users/{id}/deactivate` | POST | ADMIN | Desactivar usuario |
| `/users/{id}/activate` | POST | ADMIN | Activar usuario |
| `/users/{uid}/roles/{rid}/assign` | POST | ADMIN | Asignar rol a usuario |
| `/users/{uid}/roles/{rid}/remove` | POST | ADMIN | Quitar rol a usuario |

### 4. Roles (`/roles`)

| Ruta | Método | Acceso | Descripción |
|---|---|---|---|
| `/roles` | GET | ADMIN | Listar roles |
| `/roles/create` | GET / POST | ADMIN | Crear nuevo rol con permisos |
| `/roles/{id}` | GET | ADMIN | Detalle y gestión de permisos del rol |
| `/roles/{id}/deactivate` | POST | ADMIN | Desactivar rol |
| `/roles/{rid}/permissions/{pid}/add` | POST | ADMIN | Agregar permiso al rol |
| `/roles/{rid}/permissions/{pid}/remove` | POST | ADMIN | Quitar permiso del rol |

### 5. Permisos (`/permissions`)

| Ruta | Método | Acceso | Descripción |
|---|---|---|---|
| `/permissions` | GET | ADMIN | Listar permisos |
| `/permissions/create` | GET / POST | ADMIN | Crear permiso con nombre auto-generado |
| `/permissions/{id}/edit` | GET / POST | ADMIN | Editar descripción del permiso |
| `/permissions/{id}/delete` | POST | ADMIN | Eliminar permiso |

### 6. Ejercicios (`/exercises`)

| Ruta | Método | Acceso | Descripción |
|---|---|---|---|
| `/exercises` | GET | Todos | Catálogo con filtro por tipo |
| `/exercises/{id}` | GET | Todos | Detalle del ejercicio |
| `/exercises/create` | GET / POST | ADMIN, TRAINER | Crear ejercicio |
| `/exercises/{id}/edit` | GET / POST | ADMIN, TRAINER | Editar ejercicio |
| `/exercises/{id}/delete` | POST | ADMIN | Soft-delete (desactivar) |

### 7. Rutinas (`/routines`)

| Ruta | Método | Acceso | Descripción |
|---|---|---|---|
| `/routines` | GET | Autenticado | Mis rutinas + plantillas disponibles |
| `/routines/{id}` | GET | Autenticado | Detalle con ejercicios |
| `/routines/create` | GET / POST | Autenticado | Crear rutina o plantilla |
| `/routines/{id}/edit` | GET / POST | Autenticado | Editar rutina |
| `/routines/{id}/delete` | POST | Autenticado | Soft-delete |
| `/routines/{id}/exercises/add` | POST | Autenticado | Agregar ejercicio a la rutina |
| `/routines/{rid}/exercises/{did}/remove` | POST | Autenticado | Quitar ejercicio |
| `/routines/{id}/adopt` | POST | Autenticado | Adoptar plantilla como rutina propia |

### 8. Eventos (`/events`)

| Ruta | Método | Acceso | Descripción |
|---|---|---|---|
| `/events` | GET | Autenticado | Lista de eventos próximos con filtros |
| `/events/{id}` | GET | Autenticado | Detalle del evento |
| `/events/create` | GET / POST | ADMIN, TRAINER | Crear evento |
| `/events/{id}/edit` | GET / POST | ADMIN, TRAINER | Editar evento |
| `/events/{id}/delete` | POST | ADMIN, TRAINER | Cancelar evento (soft) |
| `/events/{id}/register` | POST | Autenticado | Inscribirse al evento |
| `/events/{id}/cancel-registration` | POST | Autenticado | Cancelar inscripción |

---

## Servicios y Operaciones CRUD

### `IAuthService` / `AuthServiceImpl`
| Método | Descripción |
|---|---|
| `login(LoginRequest)` | Valida credenciales, actualiza `lastAccess` y retorna `AuthResponse` |
| `register(RegisterRequest)` | Crea usuario, encripta contraseña con BCrypt, asigna rol por defecto |
| `logout(String email)` | Invalida sesión (delegado a Spring Security) |
| `isAuthenticated(String email)` | Verifica si el usuario existe y está activo |

### `IUserService` / `UserServiceImpl`
| Método | Descripción |
|---|---|
| `findAll()` | Lista todos los usuarios |
| `findById(Long id)` | Busca usuario por ID |
| `createUser(User, String roleName)` | Crea usuario y asigna rol inicial |
| `updateUser(Long id, User)` | Actualiza nombre y foto de perfil |
| `updateUserPassword(Long id, String)` | Actualiza contraseña con re-encriptación BCrypt |
| `deactivateUser(Long id)` | Soft-delete: `active = false` |
| `activateUser(Long id)` | Reactiva usuario |
| `assignRoleToUser(Long userId, Long roleId)` | Asigna o reactiva rol al usuario |
| `removeRoleFromUser(Long userId, Long roleId)` | Desactiva relación usuario-rol |
| `getUserRoles(Long userId)` | Lista los nombres de roles activos del usuario |
| `hasRole(Long userId, String roleName)` | Verifica si el usuario tiene un rol específico |

### `IRoleService` / `RoleServiceImpl`
| Método | Descripción |
|---|---|
| `findAll()` / `findById()` / `getActiveRoles()` | Consultas de roles |
| `createRole(Role, List<Long> permissionIds)` | Crea rol con al menos un permiso |
| `updateRole(Long id, Role)` | Actualiza descripción del rol |
| `deactivateRole(Long id)` | Soft-delete: `active = false` |
| `addPermissionToRole(Long roleId, Long permId)` | Agrega permiso al rol |
| `removePermissionFromRole(Long roleId, Long permId)` | Quita permiso del rol |
| `getPermissionsByRole(Long roleId)` | Lista permisos del rol |

### `IPermissionService` / `PermissionServiceImpl`
| Método | Descripción |
|---|---|
| `findAll()` / `findById()` / `findByName()` | Consultas |
| `createPermission(SystemPermission)` | Crea permiso validando nombre único |
| `updatePermission(Long id, SystemPermission)` | Actualiza descripción |
| `deletePermission(Long id)` | Eliminación física del permiso |
| `getPermissionsByResource(String)` / `getPermissionsByAction(String)` | Filtros |

### `IExerciseService` / `ExerciseServiceImpl`
| Método | Descripción |
|---|---|
| `findAll()` / `findById()` / `findActive()` | Consultas generales |
| `findPredefined()` | Solo ejercicios oficiales |
| `findByType(String)` | Filtra por tipo (CARDIO, FUERZA, etc.) |
| `findByCreator(Long userId)` | Ejercicios creados por un usuario |
| `create(Exercise, Long userId)` | Crea ejercicio y asigna creador |
| `update(Long id, Exercise)` | Actualiza todos los campos del ejercicio |
| `delete(Long id)` | Soft-delete: `isActive = false` |

### `IRoutineService` / `RoutineServiceImpl`
| Método | Descripción |
|---|---|
| `findAll()` / `findById()` / `findByOwner()` | Consultas |
| `findTemplates()` | Plantillas disponibles |
| `findActiveByOwner(Long userId)` | Rutinas activas propias |
| `create(Routine, Long userId)` | Crea rutina asignando owner y fechas |
| `update(Long id, Routine)` | Actualiza campos editables |
| `delete(Long id)` | Soft-delete |
| `addExercise(Long routineId, RoutineDetail)` | Agrega ejercicio con orden automático |
| `removeExercise(Long detailId)` | Elimina ejercicio de la rutina |
| `getDetails(Long routineId)` | Lista ejercicios de la rutina |
| `adoptTemplate(Long templateId, Long userId)` | Copia plantilla como rutina personal |

### `IEventService` / `EventServiceImpl`
| Método | Descripción |
|---|---|
| `findAll()` / `findById()` / `findUpcoming()` | Consultas |
| `findByType(String)` / `findBySpace(Long)` | Filtros |
| `create(Event, Long userId)` | Crea evento con valores por defecto |
| `update(Long id, Event)` | Actualiza campos del evento |
| `delete(Long id)` | Soft-delete: `eventStatus = CANCELADO` |
| `register(Long eventId, Long userId)` | Inscribe usuario, valida cupo y registro previo |
| `cancelRegistration(Long eventId, Long userId)` | Cancela inscripción y reduce conteo |
| `getRegistrations(Long eventId)` | Lista participantes del evento |
| `findRegisteredByUser(Long userId)` | Eventos activos en los que está inscrito el usuario |
| `isRegistered(Long eventId, Long userId)` | Verifica si el usuario está inscrito |

---

## Vistas Thymeleaf

Todas las vistas implementan un **diseño dark theme** consistente con variables CSS y tipografías de Google Fonts (Syne + DM Sans). El sistema utiliza `sec:authorize` para mostrar u ocultar elementos según el rol del usuario.

| Plantilla | Ruta URL | Descripción |
|---|---|---|
| `home.html` | `/home` | Dashboard personalizado por rol |
| `auth/login.html` | `/auth/login` | Split-screen: hero + formulario de login |
| `auth/register.html` | `/auth/register` | Registro de nuevo usuario |
| `users/list.html` | `/users` | Tabla con búsqueda en tiempo real y estadísticas |
| `users/detail.html` | `/users/{id}` | Perfil + asignación/eliminación de roles |
| `roles/list.html` | `/roles` | Grid de tarjetas con chips de permisos |
| `roles/create.html` | `/roles/create` | Formulario con selección visual de permisos |
| `roles/detail.html` | `/roles/{id}` | Gestión de permisos del rol (añadir/quitar) |
| `permissions/list.html` | `/permissions` | Tabla con acciones y chips de acción |
| `permissions/create.html` | `/permissions/create` | Formulario con nombre auto-generado (recurso + acción) |
| `permissions/edit.html` | `/permissions/{id}/edit` | Editar descripción |
| `exercises/list.html` | `/exercises` | Grid con filtros por tipo y búsqueda |
| `exercises/form.html` | `/exercises/create` o `/edit` | Formulario único (crear/editar) con toggle predefinido |
| `exercises/detail.html` | `/exercises/{id}` | Detalle completo con link a video |
| `routines/list.html` | `/routines` | Mis rutinas + plantillas disponibles |
| `routines/form.html` | `/routines/create` o `/edit` | Formulario con toggle de plantilla |
| `routines/detail.html` | `/routines/{id}` | Detalle con listado de ejercicios y formulario de adición |
| `events/list.html` | `/events` | Grid con filtros, barra de capacidad y estado de inscripción |
| `events/detail.html` | `/events/{id}` | Detalle con inscripción, capacidad y lista de asistentes |
| `events/form.html` | `/events/create` o `/edit` | Formulario completo del evento |

---

## Seguridad con Spring Security

### Configuración (`SecurityConfig.java`)

La aplicación configura **dos `SecurityFilterChain`**:

1. **Cadena H2** (`@Order(1)`): permite acceso sin restricciones a `/h2-console/**` con CSRF y frameOptions deshabilitados, exclusivamente para desarrollo.

2. **Cadena principal** (`@Order(2)`): implementa:
   - Rutas públicas: `/auth/login`, `/auth/register`, recursos estáticos
   - Rutas protegidas por rol mediante `.requestMatchers()`
   - Login personalizado con URL `/auth/login` y redirección a `/home`
   - Logout con invalidación de sesión y eliminación de cookie `JSESSIONID`
   - Remember-me con vigencia de 24 horas
   - Gestión de sesión única por usuario con URL de expiración

### Componentes de seguridad

| Componente | Clase | Descripción |
|---|---|---|
| `UserDetailsService` | `CustomUserDetailsService` | Carga el `User` desde BD por email y construye `CustomUserDetails` |
| `UserDetails` | `CustomUserDetails` | Expone email, password hash, estado y authorities (roles + permisos) |
| `AuthenticationProvider` | `DaoAuthenticationProvider` | Valida credenciales usando `CustomUserDetailsService` + BCrypt |
| `AuthenticationManager` | Bean en `SecurityConfig` | Coordinador del proceso de autenticación |
| `PasswordEncoder` | `BCryptPasswordEncoder(strength=12)` | Encriptación segura de contraseñas |

### Cómo se asignan las authorities

`CustomUserDetails.getAuthorities()` construye la lista de authorities combinando:
- **Roles** como `ROLE_ADMIN`, `ROLE_TRAINER`, `ROLE_STUDENT`, `ROLE_EMPLOYEE`
- **Permisos** atómicos como `CREATE_ROUTINE`, `VIEW_EXERCISES`, `MANAGE_USERS`, etc.

Esto permite control de acceso tanto a nivel de ruta (con `.hasRole()`) como a nivel de método (con `@PreAuthorize`).

---

## Pruebas Unitarias

El proyecto cuenta con **11 clases de test** que cubren todos los servicios de la aplicación, utilizando JUnit 5 y Mockito bajo el patrón **Given / When / Then**.

### Resumen de cobertura

| Clase de Test | Servicio cubierto | Nº tests | Tipo |
|---|---|:---:|---|
| `AuthServiceTest` | `AuthServiceImpl` | 13 | Unitario |
| `UserServiceTest` | `UserServiceImpl` | ~12 | Unitario |
| `UserServiceEdgeCasesTest` | `UserServiceImpl` | ~5 | Unitario (casos borde) |
| `UserServiceIntegrationTest` | `UserServiceImpl` | ~3 | Integración (H2) |
| `RoleServiceTest` | `RoleServiceImpl` | ~10 | Unitario |
| `RoleServiceEdgeCasesTest` | `RoleServiceImpl` | ~5 | Unitario (casos borde) |
| `PermissionServiceTest` | `PermissionServiceImpl` | ~8 | Unitario |
| `ExerciseServiceTest` | `ExerciseServiceImpl` | 14 | Unitario |
| `RoutineServiceTest` | `RoutineServiceImpl` | 20 | Unitario |
| `EventServiceTest` | `EventServiceImpl` | 22 | Unitario |
| `ActivityApplicationTests` | Contexto Spring | 1 | Integración |

### Escenarios cubiertos por módulo

**AuthServiceTest** — login (credenciales correctas, email inexistente, usuario inactivo, contraseña incorrecta, actualización de `lastAccess`, rol por defecto), register (email duplicado, encriptación de contraseña, `active=true`, rol inexistente), logout (sin interacción con repositorios), `isAuthenticated` (activo/inactivo/no existe).

**ExerciseServiceTest** — creación con creador inexistente, `isPredefined` null defaultea a false, update de todos los campos, soft-delete, findActive filtra inactivos, findPredefined, findByType, findByCreator.

**RoutineServiceTest** — creación con owner inexistente, `startDate` y `isTemplate` defaults, update y delete, findActiveByOwner excluye inactivas, addExercise con orden automático y weekDay default, removeExercise, adoptTemplate (copia de detalles, rutina no es plantilla, usuario no existe, plantilla vacía).

**EventServiceTest** — creación con valores por defecto (status ACTIVO, enrolled=0), update, soft-delete a CANCELADO, findUpcoming delega en repositorio, register (sin cupos, ya inscrito, evento/usuario inexistente, re-registro tras cancelación), cancelRegistration (decrementa enrolled, sin registro activo), isRegistered, getRegistrations filtra por evento, findRegisteredByUser excluye cancelados.

### Ejecutar los tests

```bash
mvn test
```

Para ejecutar una clase específica:

```bash
mvn test -Dtest=EventServiceTest
```

---

## Datos de Prueba (Seed)

El archivo `src/main/resources/data.sql` se carga automáticamente al iniciar la aplicación en modo H2. Incluye:

**Permisos creados (22):** `CREATE_ROUTINE`, `VIEW_ROUTINES`, `UPDATE_ROUTINE`, `DELETE_ROUTINE`, `CREATE_EXERCISE`, `VIEW_EXERCISES`, `UPDATE_EXERCISE`, `DELETE_EXERCISE`, `MANAGE_USERS`, `VIEW_USERS`, `CREATE_EVENT`, `VIEW_EVENTS`, `UPDATE_EVENT`, `DELETE_EVENT`, `ASSIGN_TRAINERS`, `VIEW_REPORTS`, `GENERATE_REPORTS`, `VIEW_PROGRESS`, `RECORD_PROGRESS`, `SEND_MESSAGES`, `VIEW_MESSAGES`, `RECEIVE_NOTIFICATIONS`, `MANAGE_SPACES`, `VIEW_SPACES`.

**Roles y sus permisos:**
- `STUDENT` / `EMPLOYEE` — Rutinas, ejercicios (solo lectura), progreso, eventos, mensajes
- `TRAINER` — Todo lo anterior + crear ejercicios, ver usuarios asignados, reportes
- `ADMIN` — Todos los permisos del sistema

**Usuarios de prueba:** 8 usuarios precargados con contraseña `password123` (encriptada con BCrypt).

---

## Instalación y Ejecución

### Prerrequisitos

- Java 21 o superior
- Maven 3.8+
- Git

### Pasos

```bash
# 1. Clonar el repositorio
git clone https://github.com/tu-usuario/icesi-activa.git
cd icesi-activa

# 2. Compilar el proyecto
mvn clean compile

# 3. Ejecutar los tests
mvn test

# 4. Levantar la aplicación
mvn spring-boot:run
```

La aplicación estará disponible en: **http://localhost:8080**

La consola H2 (solo desarrollo) en: **http://localhost:8080/h2-console**
- JDBC URL: `jdbc:h2:mem:testdb`
- Usuario: `sa` | Contraseña: *(vacía)*

### Dependencias Maven principales

```xml
<dependencies>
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
    <dependency>
        <groupId>org.projectlombok</groupId>
        <artifactId>lombok</artifactId>
        <optional>true</optional>
    </dependency>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-test</artifactId>
        <scope>test</scope>
    </dependency>
</dependencies>
```

---

## Usuarios de Prueba

Todos los usuarios tienen la contraseña: **`password123`**

| Email | Rol | Acceso |
|---|---|---|
| `admin@icesi.edu.co` | ADMIN | Panel completo: usuarios, roles, permisos, ejercicios, eventos |
| `entrenador@icesi.edu.co` | TRAINER | Ejercicios, rutinas (plantillas), eventos, ver usuarios |
| `estudiante@icesi.edu.co` | STUDENT | Rutinas, ejercicios, eventos, inscripciones |
| `empleado@icesi.edu.co` | EMPLOYEE | Igual que STUDENT |
| `pedro@icesi.edu.co` | STUDENT | Rutinas, ejercicios, eventos |
| `laura@icesi.edu.co` | EMPLOYEE | Rutinas, ejercicios, eventos |
| `andres@icesi.edu.co` | STUDENT | Rutinas, ejercicios, eventos |
| `sofia@icesi.edu.co` | STUDENT | Rutinas, ejercicios, eventos |

---

## Requerimientos Cubiertos

### Fase 1 — MVC

| # | Requerimiento | Estado |
|---|---|:---:|
| RF2 | Crear y editar rutinas de ejercicio eligiendo ejercicios predefinidos o personalizados | ✅ |
| RF3 | Base de datos de ejercicios con nombre, tipo, descripción, duración, dificultad y video | ✅ |
| RF8 | Sección de eventos y espacios disponibles (horarios, clases, torneos) con inscripción | ✅ |
| RF12 | Seguridad de datos y control de acceso por rol (usuario, entrenador, administrador) | ✅ |
| RF13 | Interfaz accesible y responsiva (escritorio y móvil) con CSS personalizado | ✅ |

### Etapas de implementación completadas

| Etapa | Descripción | Estado |
|---|---|:---:|
| 1 | Integración de servicios (auth + CRUD de usuarios, roles y permisos) | ✅ |
| 2 | Integración con Spring Security (AuthProvider, AuthManager, control de acceso) | ✅ |
| 3 | Controladores MVC y vistas Thymeleaf con estilos CSS | ✅ |
| 4 | Pruebas unitarias con JUnit 5 + Mockito (cobertura de todos los servicios) | ✅ |

### Pendiente para fases futuras

| RF | Descripción |
|---|---|
| RF4 | Registro de progreso diario/semanal (repeticiones, tiempo, nivel de esfuerzo) |
| RF5 | Entrenadores visualizan rutinas y progreso de sus asignados |
| RF6 | Entrenadores generan recomendaciones personalizadas |
| RF7 | Entrenadores suben rutinas prediseñadas para adopción |
| RF9 | Panel administrativo para gestionar entrenadores y base de ejercicios |
| RF10 | Historial de actividades, rutinas pasadas y métricas |
| RF11 | Estadísticas con gráficos de progreso semanal/mensual |
| RF14 | Descarga de reportes de progreso en PDF |
| RF15 | Notificaciones en tiempo real (WebSockets) al abrir eventos |
| RF16 | Mensajes de entrenadores a usuarios con notificación instantánea |

---

## Créditos

Desarrollado en el marco del curso de Desarrollo de Software de la **Universidad Icesi** — Cali, Colombia.

Proyecto: Plataforma de Actividad Física Universitaria — **Icesi Activa**