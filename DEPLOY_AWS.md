# Guía de Despliegue en AWS Free Tier

> **Aplicación:** Icesi Activa — Spring Boot 4.0.3 · Java 17 · WAR → Apache Tomcat 10
> **Infraestructura:** EC2 t2.micro (app) + RDS MySQL db.t3.micro (base de datos)
> Ambos servicios están cubiertos por el **Free Tier de AWS (12 meses)**.

---

## Índice

1. [Prerrequisitos](#1-prerrequisitos)
2. [Crear instancia EC2](#2-crear-instancia-ec2)
3. [Crear base de datos en RDS (MySQL)](#3-crear-base-de-datos-en-rds-mysql)
4. [Configurar Security Groups](#4-configurar-security-groups)
5. [Configurar la instancia EC2](#5-configurar-la-instancia-ec2)
6. [Instalar Java 17 y Tomcat 10](#6-instalar-java-17-y-tomcat-10)
7. [Preparar la aplicación para producción](#7-preparar-la-aplicación-para-producción)
8. [Construir y desplegar el WAR](#8-construir-y-desplegar-el-war)
9. [Acceder a la aplicación](#9-acceder-a-la-aplicación)
10. [Opción alternativa: solo EC2 con H2 persistente](#10-opción-alternativa-solo-ec2-con-h2-persistente)

---

## 1. Prerrequisitos

- Cuenta de AWS activa con Free Tier habilitado.
- Java 17 y Maven instalados localmente.
- Par de claves SSH generado (o se crea en el paso 2).
- El proyecto compila correctamente: `cd activity && mvn clean package -DskipTests`.

---

## 2. Crear instancia EC2

### 2.1 Abrir el asistente de lanzamiento

1. En la consola AWS → **EC2 → Instances → Launch instances**.
2. **Name:** `icesi-activa-app`

### 2.2 Elegir AMI y tipo

| Campo | Valor |
|-------|-------|
| AMI | **Amazon Linux 2023** (Free tier eligible) |
| Instance type | **t2.micro** (1 vCPU · 1 GB RAM — Free Tier) |

### 2.3 Par de claves SSH

- Si no tienes uno: **Create new key pair** → nombre `icesi-activa-key` → tipo RSA → `.pem`.
- Descarga y guarda el `.pem` en un lugar seguro.
- En Linux/macOS: `chmod 400 icesi-activa-key.pem`

### 2.4 Configuración de red

- **VPC:** default
- **Subnet:** cualquier pública
- **Auto-assign public IP:** Enable
- **Security Group:** crear uno nuevo llamado `sg-icesi-activa` (se configura en el paso 4).

### 2.5 Almacenamiento

- **8 GB** gp3 (el mínimo del Free Tier es suficiente).

### 2.6 Lanzar

Haz clic en **Launch instance** y espera que pase a estado **running**.

---

## 3. Crear base de datos en RDS (MySQL)

> Si prefieres evitar RDS y usar H2 con persistencia en disco, salta al [paso 10](#10-opción-alternativa-solo-ec2-con-h2-persistente).

1. En la consola AWS → **RDS → Create database**.
2. **Creation method:** Standard create.
3. **Engine:** MySQL · **Version:** 8.0.x

### Configuración Free Tier

| Campo | Valor |
|-------|-------|
| Template | **Free tier** |
| DB instance identifier | `icesi-activa-db` |
| Master username | `admin` |
| Master password | *(elige una contraseña segura)* |
| Instance class | `db.t3.micro` |
| Storage | 20 GB gp2 · **desactiva** autoscaling |
| Public access | **No** (acceso solo desde EC2) |
| VPC | default (mismo que EC2) |
| VPC Security Group | crear `sg-rds-icesi` (se configura en paso 4) |

4. **Additional configuration → Initial database name:** `activitydb`
5. Haz clic en **Create database**.
   Tarda ~5 minutos. Anota el **Endpoint** que aparece en la vista de la instancia (ej. `icesi-activa-db.xxxx.us-east-1.rds.amazonaws.com`).

---

## 4. Configurar Security Groups

### Security Group de EC2 — `sg-icesi-activa`

| Tipo | Puerto | Origen | Propósito |
|------|--------|--------|-----------|
| SSH | 22 | Tu IP (`/32`) | Acceso SSH desde tu máquina |
| Custom TCP | 8080 | 0.0.0.0/0 | Tomcat HTTP |
| Custom TCP | 8443 | 0.0.0.0/0 | Tomcat HTTPS (opcional) |

> Para restringir el acceso a 8080 a tu IP solamente, usa `<tu-ip>/32` en vez de `0.0.0.0/0`.

### Security Group de RDS — `sg-rds-icesi`

| Tipo | Puerto | Origen | Propósito |
|------|--------|--------|-----------|
| MySQL/Aurora | 3306 | `sg-icesi-activa` | Solo EC2 puede conectarse |

Para añadir el origen como otro SG: en la regla de entrada, en **Source** selecciona **Custom** y escribe el ID del security group de EC2.

---

## 5. Configurar la instancia EC2

Conéctate via SSH:

```bash
ssh -i icesi-activa-key.pem ec2-user@<PUBLIC_IP_EC2>
```

Actualiza el sistema:

```bash
sudo dnf update -y
```

---

## 6. Instalar Java 17 y Tomcat 10

### 6.1 Java 17

```bash
sudo dnf install -y java-17-amazon-corretto-headless
java -version   # debe mostrar OpenJDK 17
```

### 6.2 Descargar Tomcat 10

```bash
cd /opt
sudo wget https://dlcdn.apache.org/tomcat/tomcat-10/v10.1.40/bin/apache-tomcat-10.1.40.tar.gz
sudo tar -xzf apache-tomcat-10.1.40.tar.gz
sudo mv apache-tomcat-10.1.40 tomcat10
sudo rm apache-tomcat-10.1.40.tar.gz
```

> Verifica la versión más reciente de Tomcat 10 en: https://tomcat.apache.org/download-10.cgi

### 6.3 Crear usuario dedicado

```bash
sudo useradd -r -m -U -d /opt/tomcat10 -s /bin/false tomcat
sudo chown -R tomcat:tomcat /opt/tomcat10
sudo chmod -R 755 /opt/tomcat10/bin/*.sh
```

### 6.4 Crear servicio systemd

```bash
sudo tee /etc/systemd/system/tomcat.service > /dev/null <<'EOF'
[Unit]
Description=Apache Tomcat 10
After=network.target

[Service]
Type=forking
User=tomcat
Group=tomcat
Environment="JAVA_HOME=/usr/lib/jvm/java-17-amazon-corretto"
Environment="CATALINA_HOME=/opt/tomcat10"
ExecStart=/opt/tomcat10/bin/startup.sh
ExecStop=/opt/tomcat10/bin/shutdown.sh
Restart=on-failure

[Install]
WantedBy=multi-user.target
EOF

sudo systemctl daemon-reload
sudo systemctl enable tomcat
sudo systemctl start tomcat
sudo systemctl status tomcat
```

### 6.5 Instalar cliente MySQL (para verificar conexión)

```bash
sudo dnf install -y mariadb105
mysql -h <RDS_ENDPOINT> -u admin -p activitydb
# Si conecta, la red está correcta. Escribe 'exit' para salir.
```

---

## 7. Preparar la aplicación para producción

### 7.1 Crear perfil de producción

En tu máquina local, crea el archivo:

**`activity/src/main/resources/application-prod.properties`**

```properties
# ============================================
# BASE DE DATOS — RDS MySQL
# ============================================
spring.datasource.url=jdbc:mysql://<RDS_ENDPOINT>:3306/activitydb?useSSL=true&requireSSL=false&serverTimezone=UTC
spring.datasource.driverClassName=com.mysql.cj.jdbc.Driver
spring.datasource.username=admin
spring.datasource.password=<RDS_PASSWORD>

# ============================================
# JPA / HIBERNATE
# ============================================
spring.jpa.hibernate.ddl-auto=update
spring.jpa.database-platform=org.hibernate.dialect.MySQLDialect
spring.jpa.show-sql=false
spring.jpa.defer-datasource-initialization=true

# ============================================
# INICIALIZACIÓN SQL
# ============================================
spring.sql.init.mode=always
spring.sql.init.data-locations=classpath:data.sql

# ============================================
# H2 CONSOLE — deshabilitar en producción
# ============================================
spring.h2.console.enabled=false

# ============================================
# LOGGING — reducir verbosidad
# ============================================
logging.level.org.hibernate.SQL=WARN
logging.level.com.icesi.activity=INFO
logging.level.org.springframework.security=WARN

# ============================================
# SESIÓN
# ============================================
server.servlet.session.cookie.secure=true

# ============================================
# JWT
# ============================================
app.jwt.secret=<CAMBIA_POR_UN_SECRETO_DE_64_CARACTERES_BASE64>
app.jwt.expiration=86400000
```

> **Genera un secreto JWT seguro:**
> ```bash
> openssl rand -base64 64
> ```

### 7.2 Agregar dependencia MySQL al pom.xml

Añade dentro de `<dependencies>` en `activity/pom.xml`:

```xml
<dependency>
    <groupId>com.mysql</groupId>
    <artifactId>mysql-connector-j</artifactId>
    <scope>runtime</scope>
</dependency>
```

> Spring Boot 4.0.3 gestiona la versión automáticamente.

### 7.3 Configurar el contexto de la aplicación en Tomcat

Crea/edita `activity/src/main/webapp/META-INF/context.xml`:

```xml
<?xml version="1.0" encoding="UTF-8"?>
<Context path="/activity">
</Context>
```

---

## 8. Construir y desplegar el WAR

### 8.1 Empaquetar con el perfil de producción (local)

```bash
cd activity
mvn clean package -Dspring.profiles.active=prod -DskipTests
```

El WAR se genera en: `target/activity-0.0.1-SNAPSHOT.war`

### 8.2 Transferir el WAR a EC2

```bash
scp -i icesi-activa-key.pem \
    target/activity-0.0.1-SNAPSHOT.war \
    ec2-user@<PUBLIC_IP_EC2>:/tmp/activity.war
```

### 8.3 Desplegar en Tomcat

En la instancia EC2 (via SSH):

```bash
# Detener Tomcat
sudo systemctl stop tomcat

# Limpiar despliegue anterior (si existe)
sudo rm -rf /opt/tomcat10/webapps/activity /opt/tomcat10/webapps/activity.war

# Copiar nuevo WAR
sudo cp /tmp/activity.war /opt/tomcat10/webapps/activity.war
sudo chown tomcat:tomcat /opt/tomcat10/webapps/activity.war

# Pasar el perfil activo a Tomcat
sudo tee /opt/tomcat10/bin/setenv.sh > /dev/null <<'EOF'
export JAVA_OPTS="-Dspring.profiles.active=prod -Xms256m -Xmx512m"
EOF
sudo chmod +x /opt/tomcat10/bin/setenv.sh
sudo chown tomcat:tomcat /opt/tomcat10/bin/setenv.sh

# Iniciar Tomcat
sudo systemctl start tomcat
```

### 8.4 Verificar logs de arranque

```bash
sudo tail -f /opt/tomcat10/logs/catalina.out
```

Busca la línea:
```
Started ActivityApplication in X.XXX seconds
```

---

## 9. Acceder a la aplicación

| Recurso | URL |
|---------|-----|
| App web (MVC) | `http://<PUBLIC_IP_EC2>:8080/activity` |
| Login MVC | `http://<PUBLIC_IP_EC2>:8080/activity/auth/login` |
| API REST | `http://<PUBLIC_IP_EC2>:8080/activity/api/auth/login` |
| Swagger UI | `http://<PUBLIC_IP_EC2>:8080/activity/swagger-ui/index.html` |
| OpenAPI JSON | `http://<PUBLIC_IP_EC2>:8080/activity/v3/api-docs` |

### Usuarios de prueba (del data.sql)

| Email | Contraseña | Rol |
|-------|-----------|-----|
| admin@icesi.edu.co | password123 | ADMIN |
| trainer1@icesi.edu.co | password123 | TRAINER |
| student1@icesi.edu.co | password123 | STUDENT |
| employee1@icesi.edu.co | password123 | EMPLOYEE |

---

## 10. Opción alternativa: solo EC2 con H2 persistente

Si quieres evitar RDS y mantener todo en la instancia EC2, usa H2 en modo archivo en vez de en memoria. No requiere cambiar dependencias.

Crea `activity/src/main/resources/application-prod.properties` con:

```properties
# H2 en disco (persiste entre reinicios de Tomcat)
spring.datasource.url=jdbc:h2:file:/opt/tomcat10/data/activitydb;DB_CLOSE_DELAY=-1;MODE=LEGACY
spring.datasource.driverClassName=org.h2.Driver
spring.datasource.username=sa
spring.datasource.password=

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=false
spring.jpa.defer-datasource-initialization=true

spring.sql.init.mode=always
spring.sql.init.data-locations=classpath:data.sql

spring.h2.console.enabled=false

logging.level.org.hibernate.SQL=WARN
logging.level.com.icesi.activity=INFO
logging.level.org.springframework.security=WARN

server.servlet.session.cookie.secure=false

app.jwt.secret=<SECRETO_BASE64_64_CHARS>
app.jwt.expiration=86400000
```

Crea el directorio de datos en EC2:

```bash
sudo mkdir -p /opt/tomcat10/data
sudo chown tomcat:tomcat /opt/tomcat10/data
```

Luego sigue los pasos 8.1 → 8.4 normalmente. Esta opción **no requiere RDS** y cabe completamente en el Free Tier de EC2.

> **Limitación:** H2 en archivo no es apta para múltiples instancias concurrentes ni para volúmenes de datos grandes. Para producción real, usa MySQL en RDS.

---

## Resumen de costos Free Tier

| Servicio | Límite mensual gratuito (12 meses) |
|----------|----------------------------------|
| EC2 t2.micro | 750 horas |
| RDS db.t3.micro MySQL | 750 horas · 20 GB almacenamiento |
| Transferencia de datos saliente | 100 GB/mes |
| Elastic IP (si se asigna y usa) | 1 IP gratuita mientras esté asociada |

> Después de los 12 meses de Free Tier, o si superas los límites, se aplican cargos. Activa las **alertas de facturación** en AWS Billing → Budgets para evitar sorpresas.
