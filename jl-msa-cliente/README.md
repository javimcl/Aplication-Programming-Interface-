# jl-msa-cliente

Microservicio de gestión de clientes.

## Especificaciones Técnicas

- **Java:** 21
- **Spring Boot:** 3.5.10
- **Build Tool:** Gradle
- **Package Base:** com.pichincha

## Características

- Gestión de clientes (CRUD completo)
- Validación de datos de entrada
- Base de datos PostgreSQL
- Soporte para H2 en testing

## Dependencias Principales

- Spring Boot Starter Data JPA
- Spring Boot Starter Web
- Spring Boot Starter Validation
- PostgreSQL Driver
- Lombok

## Configuración

La configuración de la aplicación se encuentra en `src/main/resources/application.properties`.

### Base de Datos

Por defecto, la aplicación está configurada para conectarse a PostgreSQL:

```properties
spring.datasource.url=jdbc:postgresql://postgres13:5432/cuenta_bancaria
spring.datasource.username=postgres
spring.datasource.password=admin
```

## Compilación y Ejecución

### Compilar el proyecto

```bash
./gradlew build
```

### Ejecutar la aplicación

```bash
./gradlew bootRun
```

### Ejecutar tests

```bash
./gradlew test
```

## API Endpoints

### Clientes

- `POST /api/clientes` - Crear cliente
- `GET /api/clientes` - Obtener todos los clientes
- `GET /api/clientes/{identificacion}` - Obtener cliente por identificación
- `PUT /api/clientes` - Actualizar cliente
- `DELETE /api/clientes/{identificacion}` - Eliminar cliente

## Docker

La aplicación incluye un Dockerfile para containerización.

```bash
docker build -t jl-msa-cliente .
docker run -p 8081:8081 jl-msa-cliente
```

## Estructura del Proyecto

```
src/
├── main/
│   ├── java/com/pichincha/cliente/
│   │   ├── controller/       # Controladores REST
│   │   ├── exception/        # Excepciones personalizadas
│   │   ├── model/            # Modelos y entidades
│   │   ├── repository/       # Repositorios JPA
│   │   └── service/          # Servicios de negocio
│   └── resources/
│       └── application.properties
└── test/
    └── java/com/pichincha/cliente/
```

## Migración desde jl-msa-cliente

Este proyecto es una migración del proyecto original `jl-msa-cliente` con las siguientes actualizaciones:

- Migración de Maven a Gradle
- Actualización de Java 11 a Java 21
- Actualización de Spring Boot 2.7.1 a 3.5.10
- Cambio de paquete base de `org.sofka` a `com.pichincha`
- Actualización de javax.* a jakarta.*
- Eliminación de información de autoría en el código
