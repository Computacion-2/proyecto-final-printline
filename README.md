# 🏋️ Aplicación de Actividad Física - Universidad Icesi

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

| Clase | Líneas | Métodos | Ramas | Estado |
|-------|--------|---------|-------|--------|
| UserServiceImpl | 96% | 100% | 100% | ✅ |
| RoleServiceImpl | 97% | 93% | 87% | ✅ |
| PermissionServiceImpl | 100% | 100% | 100% | ✅ |
| **Total** | **97%** | **95%** | **93%** | **✅** |

## 📊 Base de Datos

### Modelo de Datos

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
- 4 usuarios de prueba
- 5 espacios deportivos
- 10 ejercicios predefinidos
- 2 rutinas prediseñadas
- 3 eventos de ejemplo

### Acceso a H2 Console

```
URL: http://localhost:8080/h2-console
JDBC URL: jdbc:h2:mem:activitydb  (o jdbc:h2:file:./data/activitydb)
Usuario: sa
Contraseña: (vacío)
```

## 📦 Despliegue en Producción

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