# REST API con JWT y Spring Security

## Objetivo

Implementar un sistema de autenticación basado en JWT para los servicios REST utilizando Spring Security, Mappers y DTOs, con el fin de mejorar la seguridad y la gestión eficiente de las solicitudes y respuestas en la aplicación.

# Requerimientos

## 1. Integración de Controladores REST

### Crear los controladores principales de la aplicación

Incluyendo los relacionados con la autenticación.

### Por cada entidad se deben implementar los siguientes endpoints básicos:

- `GET` by id
- `GET` all
- `POST` Create
- `PUT` Update
- `DELETE` by id

### Requisitos adicionales

- Seguir las especificaciones REST para garantizar que la aplicación sea RESTful.
- Utilizar DTOs (Data Transfer Objects) para el manejo de los datos enviados y recibidos.
- Implementar el manejo adecuado de excepciones y códigos de error HTTP.
- Usar la librería MapStruct para las transformaciones entre entidades y DTOs:
    - `entityToDto`
    - `dtoToEntity`

---

## 2. Integración de JWT y Security

### Configuración de JWT

La configuración debe incluir:

- Detalles del usuario (`UserDetails`)
- Roles
- Fecha de inicio del token
- Fecha de expiración del token

### Configuración de seguridad

- Configurar un filtro de seguridad (`SecurityFilter`) para gestionar el acceso a:
    - Servicios públicos
    - Servicios restringidos mediante autenticación JWT

- Tener en cuenta:
    - Roles de cada usuario
    - Lógica de negocio del proyecto

### SecurityFilterChain

- Crear un nuevo método `SecurityFilterChain` para el módulo REST API.
- Mantener el método `SecurityFilterChain` desarrollado previamente para manejar las solicitudes MVC.

---

## 3. Creación de pruebas usando Postman

### Requisitos

- Desarrollar pruebas en Postman para verificar el correcto funcionamiento de todos los controladores REST especificados en el proyecto.
- Utilizar variables de entorno dentro de la colección.
- Puede hacer uso de:
    - Scripts de pre-solicitud (`pre-request`)
    - Scripts de post-respuesta (`post-response`)

### Objetivo

Automatizar y optimizar las pruebas.

### Adicional

- Crear la colección de modo que sea ejecutable de forma secuencial.

---

# Despliegue del Backend

- Realizar el despliegue del backend en el servidor Tomcat establecido.

---

# Documentación de API (+5% Extra)

- Generar la documentación usando la librería Swagger para todos los métodos de cada controlador REST.