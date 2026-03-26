# 🏋️ Aplicación de Actividad Física - Universidad Icesi

### Samuel Jose Rengifo A00404150

## 📋 Descripción del Proyecto

Aplicación web para la gestión de actividad física en la Universidad Icesi, que permite a estudiantes y colaboradores crear rutinas de entrenamiento, registrar progreso, recibir retroalimentación de entrenadores certificados y estar informados sobre eventos y espacios disponibles en tiempo real.

## 🎯 Funcionalidades Principales

- ✅ Sistema de autenticación y autorización
- ✅ Gestión de usuarios con roles (Estudiante, Empleado, Entrenador, Administrador)
- ✅ Creación y edición de rutinas de ejercicio
- ✅ Base de datos de ejercicios predefinidos
- ✅ Registro de progreso diario/semanal
- ✅ Asignación de entrenadores a usuarios
- ✅ Recomendaciones personalizadas
- ✅ Gestión de eventos y espacios deportivos
- ✅ Notificaciones y mensajería
- ✅ Reportes de progreso
- ✅ API REST completa

## 🛠️ Tecnologías Utilizadas

| Tecnología | Descripción |
|------------|-------------|
| Java | Lenguaje de programación |
| Spring Boot | Framework principal |
| Spring Data JPA | ORM y persistencia |
| H2 Database | Base de datos en memoria |
| Maven | Gestor de dependencias |
| JUnit 5 | Pruebas unitarias     |
| Mockito | Mocking para pruebas  |
| JaCoCo | Cobertura de código   |
| Tomcat | Servidor de aplicaciones |

## 📁 Estructura del Proyecto

```
activity/
├── src/
│   ├── main/
│   │   ├── java/com/icesi/activity/
│   │   │   ├── ActivityApplication.java      # Clase principal
│   │   │   ├── config/                       # Configuración
│   │   │   ├── controller/                   # Controladores REST
│   │   │   ├── model/                        # Entidades JPA
│   │   │   ├── repository/                   # Repositorios JPA
│   │   │   └── service/                      # Servicios
│   │   │       ├── IUserService.java
│   │   │       ├── IRoleService.java
│   │   │       ├── IPermissionService.java
│   │   │       └── impl/                     # Implementaciones
│   │   └── resources/
│   │       ├── application.properties        # Configuración
│   │       └── data.sql                      # Datos iniciales
│   └── test/
│       └── java/com/icesi/activity/
│           └── service/                      # Pruebas unitarias
└── pom.xml                                   # Dependencias Maven
```

## 🚀 Instalación y Configuración

### Prerrequisitos

- Java 11 o superior
- Maven 3.8+
- Tomcat 10/11 (para despliegue WAR)

### 1. Clonar el Repositorio

```bash
git clone https://github.com/Computacion-2/proyecto-final-printline.git
cd activity
```

### 2. Configurar la Base de Datos

Editar `src/main/resources/application.properties`:

```properties
# Para desarrollo (H2 en memoria)
spring.datasource.url=jdbc:h2:mem:activitydb
spring.datasource.driverClassName=org.h2.Driver
spring.datasource.username=sa
spring.datasource.password=

# Para producción (H2 con persistencia)
spring.datasource.url=jdbc:h2:file:./data/activitydb;AUTO_SERVER=TRUE
```

### 3. Compilar el Proyecto

```bash
# Limpiar y compilar
mvn clean compile

# Ejecutar pruebas
mvn test

# Empaquetar
mvn package
```

## 🏃 Ejecutar la Aplicación

### Opción 1: Ejecutar con Maven (Desarrollo)

```bash
mvn spring-boot:run
```

### Opción 2: Ejecutar JAR (Producción)

```bash
# Construir JAR
mvn clean package

# Ejecutar JAR
java -jar target/activity-1.0.0.jar
```

### Opción 3: Desplegar en Tomcat (WAR)

```bash
# 1. Construir WAR
mvn clean package

# 2. Copiar WAR a Tomcat
cp target/activity-1.0.0.war $TOMCAT_HOME/webapps/activity.war

# 3. Iniciar Tomcat
cd $TOMCAT_HOME/bin
./startup.sh    # Linux/Mac
# startup.bat   # Windows
```

## 🌐 Acceso a la Aplicación

Una vez iniciada, accede a:

| Recurso | URL | Descripción |
|---------|-----|-------------|
| API | http://localhost:8080/api | Endpoints REST |
| H2 Console | http://localhost:8080/h2-console | Consola de base de datos |

### Credenciales por Defecto

| Email | Rol | Contraseña |
|-------|-----|------------|
| estudiante@icesi.edu.co | STUDENT | password123 |
| empleado@icesi.edu.co | EMPLOYEE | password123 |
| entrenador@icesi.edu.co | TRAINER | password123 |
| admin@icesi.edu.co | ADMIN | password123 |

## 📡 API REST Endpoints

A pesar de que el taller no completaba necesariamente implementar los controladores, se implementaron 3 controladores para las clases principales de este taller, Permission, Role y User, probando lo ya confirmado con los tests unitarios.

Al final del readme adjunto una coleccion de Postman (.json) para probar los endpoints.

### Usuarios (`/api/users`)

| Método | Endpoint | Descripción |
|--------|----------|-------------|
| POST | `/api/users?roleName=STUDENT` | Crear usuario |
| GET | `/api/users` | Listar todos |
| GET | `/api/users/{id}` | Obtener por ID |
| GET | `/api/users/email/{email}` | Obtener por email |
| PUT | `/api/users/{id}` | Actualizar usuario |
| DELETE | `/api/users/{id}` | Desactivar usuario |
| POST | `/api/users/{userId}/roles/{roleId}` | Asignar rol |
| DELETE | `/api/users/{userId}/roles/{roleId}` | Remover rol |

### Roles (`/api/roles`)

| Método | Endpoint | Descripción |
|--------|----------|-------------|
| POST | `/api/roles?permissionIds=1,2,3` | Crear rol con permisos |
| GET | `/api/roles` | Listar roles |
| GET | `/api/roles/{id}` | Obtener por ID |
| GET | `/api/roles/name/{name}` | Obtener por nombre |
| PUT | `/api/roles/{id}` | Actualizar rol |
| DELETE | `/api/roles/{id}` | Desactivar rol |
| GET | `/api/roles/{roleId}/permissions` | Obtener permisos |
| POST | `/api/roles/{roleId}/permissions/{permissionId}` | Agregar permiso |
| DELETE | `/api/roles/{roleId}/permissions/{permissionId}` | Remover permiso |

### Permisos (`/api/permissions`)

| Método | Endpoint | Descripción |
|--------|----------|-------------|
| POST | `/api/permissions` | Crear permiso |
| GET | `/api/permissions` | Listar permisos |
| GET | `/api/permissions/{id}` | Obtener por ID |
| GET | `/api/permissions/name/{name}` | Obtener por nombre |
| PUT | `/api/permissions/{id}` | Actualizar permiso |
| DELETE | `/api/permissions/{id}` | Eliminar permiso |

### Ejemplos de Peticiones

```bash
# Crear usuario
curl -X POST "http://localhost:8080/api/users?roleName=STUDENT" \
  -H "Content-Type: application/json" \
  -d '{
    "email": "nuevo@icesi.edu.co",
    "passwordHash": "password123",
    "name": "Nuevo Usuario"
  }'

# Listar usuarios
curl http://localhost:8080/api/users

# Crear rol con permisos
curl -X POST "http://localhost:8080/api/roles?permissionIds=1,2,3" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "COORDINATOR",
    "description": "Coordinador de actividades"
  }'
```

## 🧪 Pruebas

### Ejecutar Pruebas Unitarias

```bash
# Todas las pruebas
mvn test

# Pruebas específicas
mvn test -Dtest=UserServiceTest
mvn test -Dtest=RoleServiceTest
mvn test -Dtest=PermissionServiceTest
```

### Reporte de Cobertura con JaCoCo

```bash
# Generar reporte
mvn clean test jacoco:report

# Ver reporte
open target/site/jacoco/index.html   # Mac
start target/site/jacoco/index.html  # Windows
xdg-open target/site/jacoco/index.html # Linux
```

### Resultados de Cobertura

<img width="2056" height="330" alt="image" src="https://github.com/user-attachments/assets/09652ba1-d027-43ff-b2ed-e092478792ed" />

## 📊 Base de Datos

### Modelo de Datos

El modelo se adapto y se corrigio en bases a la retroalimentacion dada por el profe, es decir se agrego la tabla WORKOUT_SESSION para agrupar entradas de PROGRESS por sesión.

Tambien se agrego flag is_predefined en EXERCISE. Igualmente se agrego la tabla SPACE para gestionar espacios físicos y vincular EVENT a SPACE.

Se agrego el campo order_no en ROUTINE_DETAIL y por ultimo, se aumento el límite de MESSAGE.content a 2000+ caracteres.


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

El modelo incluye 18 tablas principales:

| Tabla | Descripción |
|-------|-------------|
| users | Usuarios del sistema |
| roles | Roles (STUDENT, TRAINER, ADMIN) |
| system_permissions | Permisos del sistema |
| user_roles | Asignación de roles a usuarios |
| role_permissions | Asignación de permisos a roles |
| spaces | Espacios deportivos |
| exercises | Ejercicios (predefinidos y personalizados) |
| routines | Rutinas de entrenamiento |
| routine_details | Detalles de rutinas (ejercicios) |
| workout_sessions | Sesiones de entrenamiento |
| progress | Progreso por sesión |
| events | Eventos deportivos |
| event_registrations | Inscripciones a eventos |
| notifications | Notificaciones |
| messages | Mensajes entre usuarios |
| trainer_assignments | Asignación entrenador-usuario |
| recommendations | Recomendaciones de entrenadores |
| reports | Reportes generados |

### Datos Iniciales

La aplicación carga automáticamente datos iniciales desde `data.sql`:

- 24 permisos del sistema
- 4 roles predefinidos
- 8 usuarios de prueba
- 5 espacios deportivos
- 22 ejercicios predefinidos
- 5 rutinas prediseñadas
- 6 eventos de ejemplo

Entre otros datos para que cada tabla tenga al menos registros.

### Acceso a H2 Console

```
URL: http://localhost:8080/h2-console
JDBC URL: jdbc:h2:mem:activitydb  (o jdbc:h2:file:./data/activitydb)
Usuario: sa
Contraseña: (vacío)
```

## 📦 Despliegue

Como lo solicito el profe, al final solamente se tomo el .war de esta version y se guardo en el directorio /deploy en la raiz del repositorio.

Pero igualmente aqui quedan las instrucciones de despliegue para probar los endpoints en la red local.

### Despliegue en Tomcat

```bash
# 1. Configurar application.properties para producción
# Usar: spring.datasource.url=jdbc:h2:file:./data/activitydb;AUTO_SERVER=TRUE

# 2. Construir WAR
mvn clean package

# 3. Copiar a Tomcat en el nodo y ubicacion donde se descomprimio Tomcat
cp target/activity-1.0.0.war $TOMCAT_HOME/webapps/activity.war

# 4. Iniciar Tomcat
cd $TOMCAT_HOME/bin
./startup.sh

# 5. Verificar despliegue, se recomienda renombrar el .war
# para que al momento de descomprimirse sea mas facil de acceder
curl http://localhost:8080/activity/api/users
```

## 🐛 Resolución de Problemas Comunes

### Error: Puerto 8080 ya en uso
```bash
# Encontrar proceso usando puerto
lsof -i :8080   # Linux/Mac
netstat -ano | findstr :8080  # Windows

# Matar proceso
kill -9 <PID>   # Linux/Mac
taskkill /PID <PID> /F  # Windows
```

## 📊 Métricas de Calidad

| Métrica | Valor | Estado |
|---------|-------|--------|
| Cobertura de código | 97% | ✅ Excelente |
| Pruebas unitarias | 33+ | ✅ Completas |
| Endpoints API | 20+ | ✅ Documentados |
| Entidades JPA | 18 | ✅ Implementadas |
| Repositorios | 18 | ✅ Implementados |
---

## 🎯 **Resumen de Comandos Rápidos**

```bash
# ============================================
# COMANDOS ÚTILES PARA EL PROYECTO
# ============================================

# Compilar y probar
mvn clean compile          # Compilar
mvn test                   # Ejecutar pruebas
mvn package                # Crear JAR/WAR

# Ejecutar
mvn spring-boot:run        # Desarrollo
java -jar target/activity-1.0.0.jar  # Producción

# Reporte de cobertura
mvn clean test jacoco:report
open target/site/jacoco/index.html

# Tomcat
./startup.sh               # Iniciar Tomcat
./shutdown.sh              # Detener Tomcat
```

Este README.md proporciona toda la documentación necesaria para que cualquier desarrollador pueda instalar, configurar, ejecutar y probar la aplicación ;)

## **Coleccion para probar endpoints en Postman**

La colección incluye los controladores para permisos, roles y usuarios.

### Instrucciones para usar

1. **Importar la colección de Postman:**

    * Importa la colección directamente en Postman o arrastra el .json al workspace de Postman.

2. **Configuración:**

    * Asegúrate de tener tu servidor corriendo en `http://localhost:8080`.

3. **EndPoints:**

    * La colección contiene los siguientes controladores y sus respectivos métodos:

```json
{
  "info": {
    "name": "API App Bienestar",
    "description": "Colección de pruebas para la API de actividad física",
    "schema": "https://schema.getpostman.com/json/collection/v2.1.0/collection.json"
  },
  "item": [
    {
      "name": "Permission Controller",
      "item": [
        {
          "name": "POST - Create Permission",
          "request": {
            "method": "POST",
            "header": [
              {
                "key": "Content-Type",
                "value": "application/json"
              }
            ],
            "body": {
              "mode": "raw",
              "raw": "{\n    \"permissionName\": \"CREATE_REPORT\",\n    \"resourceName\": \"REPORT\",\n    \"actionName\": \"CREATE\",\n    \"descriptionText\": \"Permiso para generar reportes PDF\"\n}"
            },
            "url": {
              "raw": "http://localhost:8080/api/permissions",
              "protocol": "http",
              "host": ["localhost"],
              "port": "8080",
              "path": [ "api", "permissions"]
            }
          }
        },
        {
          "name": "GET - All Permissions",
          "request": {
            "method": "GET",
            "url": {
              "raw": "http://localhost:8080/api/permissions",
              "protocol": "http",
              "host": ["localhost"],
              "port": "8080",
              "path": [ "api", "permissions"]
            }
          }
        },
        {
          "name": "GET - Permission by ID",
          "request": {
            "method": "GET",
            "url": {
              "raw": "http://localhost:8080/api/permissions/1",
              "protocol": "http",
              "host": ["localhost"],
              "port": "8080",
              "path": [ "api", "permissions", "1"]
            }
          }
        },
        {
          "name": "GET - Permission by Name",
          "request": {
            "method": "GET",
            "url": {
              "raw": "http://localhost:8080/api/permissions/name/CREATE_REPORT",
              "protocol": "http",
              "host": ["localhost"],
              "port": "8080",
              "path": [ "api", "permissions", "name", "CREATE_REPORT"]
            }
          }
        },
        {
          "name": "PUT - Update Permission",
          "request": {
            "method": "PUT",
            "header": [
              {
                "key": "Content-Type",
                "value": "application/json"
              }
            ],
            "body": {
              "mode": "raw",
              "raw": "{\n    \"descriptionText\": \"Permiso actualizado para generar reportes en PDF con gráficos\"\n}"
            },
            "url": {
              "raw": "http://localhost:8080/api/permissions/1",
              "protocol": "http",
              "host": ["localhost"],
              "port": "8080",
              "path": [ "api", "permissions", "1"]
            }
          }
        },
        {
          "name": "DELETE - Delete Permission",
          "request": {
            "method": "DELETE",
            "url": {
              "raw": "http://localhost:8080/api/permissions/1",
              "protocol": "http",
              "host": ["localhost"],
              "port": "8080",
              "path": [ "api", "permissions", "1"]
            }
          }
        }
      ]
    },
    {
      "name": "Role Controller",
      "item": [
        {
          "name": "POST - Create Role with Permissions",
          "request": {
            "method": "POST",
            "header": [
              {
                "key": "Content-Type",
                "value": "application/json"
              }
            ],
            "body": {
              "mode": "raw",
              "raw": "{\n    \"name\": \"COORDINATOR\",\n    \"description\": \"Coordinador de actividades deportivas\"\n}"
            },
            "url": {
              "raw": "http://localhost:8080/api/roles?permissionIds=1,2,3",
              "protocol": "http",
              "host": ["localhost"],
              "port": "8080",
              "path": [ "api", "roles"],
              "query": [
                {
                  "key": "permissionIds",
                  "value": "1,2,3"
                }
              ]
            }
          }
        },
        {
          "name": "GET - All Roles",
          "request": {
            "method": "GET",
            "url": {
              "raw": "http://localhost:8080/api/roles",
              "protocol": "http",
              "host": ["localhost"],
              "port": "8080",
              "path": [ "api", "roles"]
            }
          }
        },
        {
          "name": "GET - Role by ID",
          "request": {
            "method": "GET",
            "url": {
              "raw": "http://localhost:8080/api/roles/1",
              "protocol": "http",
              "host": ["localhost"],
              "port": "8080",
              "path": [ "api", "roles", "1"]
            }
          }
        },
        {
          "name": "GET - Role by Name",
          "request": {
            "method": "GET",
            "url": {
              "raw": "http://localhost:8080/api/roles/name/STUDENT",
              "protocol": "http",
              "host": ["localhost"],
              "port": "8080",
              "path": [ "api", "roles", "name", "STUDENT"]
            }
          }
        },
        {
          "name": "PUT - Update Role",
          "request": {
            "method": "PUT",
            "header": [
              {
                "key": "Content-Type",
                "value": "application/json"
              }
            ],
            "body": {
              "mode": "raw",
              "raw": "{\n    \"description\": \"Estudiante universitario - actualizado con nuevos permisos\"\n}"
            },
            "url": {
              "raw": "http://localhost:8080/api/roles/1",
              "protocol": "http",
              "host": ["localhost"],
              "port": "8080",
              "path": [ "api", "roles", "1"]
            }
          }
        },
        {
          "name": "DELETE - Deactivate Role",
          "request": {
            "method": "DELETE",
            "url": {
              "raw": "http://localhost:8080/api/roles/1",
              "protocol": "http",
              "host": ["localhost"],
              "port": "8080",
              "path": [ "api", "roles", "1"]
            }
          }
        },
        {
          "name": "POST - Add Permission to Role",
          "request": {
            "method": "POST",
            "url": {
              "raw": "http://localhost:8080/api/roles/1/permissions/5",
              "protocol": "http",
              "host": ["localhost"],
              "port": "8080",
              "path": [ "api", "roles", "1", "permissions", "5"]
            }
          }
        },
        {
          "name": "DELETE - Remove Permission from Role",
          "request": {
            "method": "DELETE",
            "url": {
              "raw": "http://localhost:8080/api/roles/1/permissions/5",
              "protocol": "http",
              "host": ["localhost"],
              "port": "8080",
              "path": [ "api", "roles", "1", "permissions", "5"]
            }
          }
        },
        {
          "name": "GET - Get Role Permissions",
          "request": {
            "method": "GET",
            "url": {
              "raw": "http://localhost:8080/api/roles/1/permissions",
              "protocol": "http",
              "host": ["localhost"],
              "port": "8080",
              "path": [ "api", "roles", "1", "permissions"]
            }
          }
        }
      ]
    },
    {
      "name": "User Controller",
      "item": [
        {
          "name": "PUT - Update User",
          "request": {
            "method": "PUT",
            "header": [
              {
                "key": "Content-Type",
                "value": "application/json"
              }
            ],
            "body": {
              "mode": "raw",
              "raw": "{\n    \"name\": \"Juan Carlos Estudiante Actualizado\",\n    \"profilePicture\": \"https://storage.icesi.edu.co/profiles/juan-2025.jpg\"\n}"
            },
            "url": {
              "raw": "http://localhost:8080/api/users/1",
              "protocol": "http",
              "host": ["localhost"],
              "port": "8080",
              "path": [ "api", "users", "1"]
            }
          }
        }
      ]
    }
  ]
}
```

### Recomendaciones

* **Prueba las rutas**: Usa Postman para probar cada uno de los endpoints de la colección.
* **Asegúrate de que el servidor esté en ejecución**: Antes de hacer las peticiones, verifica que el servidor esté disponible en `localhost:8080`.
