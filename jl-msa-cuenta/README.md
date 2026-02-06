# jl-msa-cuenta

Microservicio de gestión de cuentas bancarias.

## Especificaciones Técnicas

- **Java:** 21
- **Spring Boot:** 3.5.10
- **Build Tool:** Gradle
- **Package Base:** com.pichincha

## Características

- Gestión de cuentas bancarias
- Registro de movimientos (créditos y débitos)
- Integración con microservicio de clientes mediante Feign
- Generación de reportes por fechas
- Base de datos PostgreSQL
- Soporte para H2 en testing

## Dependencias Principales

- Spring Boot Starter Data JPA
- Spring Boot Starter Web
- Spring Boot Starter Validation
- Spring Cloud OpenFeign
- MapStruct 1.6.3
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

### Cuentas

- `POST /api/cuentas` - Crear cuenta
- `GET /api/cuentas/{identificacion}` - Obtener cuentas por identificación de cliente
- `PUT /api/cuentas` - Actualizar cuenta
- `DELETE /api/cuentas/{id}` - Eliminar cuenta

### Movimientos

- `POST /api/movimientos` - Crear movimiento
- `GET /api/movimientos/{numeroCuenta}` - Obtener movimientos por número de cuenta
- `PUT /api/movimientos` - Actualizar movimiento
- `DELETE /api/movimientos/{id}` - Eliminar movimiento
- `GET /api/movimientos/reportes?identificacion={id}&fecha={fecha1,fecha2}` - Generar reporte

## Docker

La aplicación incluye un Dockerfile para containerización.

```bash
docker build -t jl-msa-cuenta .
docker run -p 8082:8082 jl-msa-cuenta
```

## Estructura del Proyecto

```
src/
├── main/
│   ├── java/com/pichincha/cuenta/
│   │   ├── clients/          # Clientes Feign
│   │   ├── controller/       # Controladores REST
│   │   ├── enumeration/      # Enumeraciones
│   │   ├── exception/        # Excepciones personalizadas
│   │   ├── model/            # Modelos y entidades
│   │   ├── repository/       # Repositorios JPA
│   │   └── service/          # Servicios de negocio
│   └── resources/
│       └── application.properties
└── test/
    └── java/com/pichincha/cuenta/
```