# Sistema Bancario - Cuenta Bancaria API

Sistema de gestión bancaria con arquitectura de microservicios desarrollado con Spring Boot 3.5, Angular 19 y PostgreSQL 14.

## 📋 Tabla de Contenidos

- [Descripción](#descripción)
- [Arquitectura](#arquitectura)
- [Requisitos Previos](#requisitos-previos)
- [Instalación y Despliegue](#instalación-y-despliegue)
- [Uso del Sistema](#uso-del-sistema)
- [Estructura del Proyecto](#estructura-del-proyecto)
- [Tecnologías](#tecnologías)

## 📖 Descripción

Sistema bancario completo que permite la gestión de clientes, cuentas bancarias y movimientos financieros. El sistema está compuesto por:

- **Backend**: Dos microservicios independientes (Cliente y Cuenta) desarrollados con Spring Boot
- **Frontend**: Aplicación web desarrollada con Angular 19
- **Base de Datos**: PostgreSQL 14

## 🏗️ Arquitectura

```
┌─────────────────┐
│   Frontend      │
│   Angular 19    │
│   Puerto: 80    │
└────────┬────────┘
         │
    ┌────┴────┐
    │         │
┌───▼────┐ ┌──▼──────┐
│Cliente │ │ Cuenta  │
│MS      │ │ MS      │
│:8081   │ │ :8082   │
└───┬────┘ └──┬──────┘
    │         │
    └────┬────┘
         │
    ┌────▼────────┐
    │ PostgreSQL  │
    │    :5432    │
    └─────────────┘
```

## 🔧 Requisitos Previos

Antes de comenzar, asegúrate de tener instalado:

- **Docker Desktop** (versión 20.10 o superior)
  - [Descargar para Windows](https://www.docker.com/products/docker-desktop)
  - [Descargar para Mac](https://www.docker.com/products/docker-desktop)
  - [Descargar para Linux](https://docs.docker.com/desktop/install/linux-install/)
- **Git** (para clonar el repositorio)
- **Java 21** (solo si deseas ejecutar los servicios localmente sin Docker)
- **Gradle 8.x** (incluido en el proyecto vía wrapper)

### Verificar Instalación de Docker

```bash
docker --version
docker compose version
```

## 🚀 Instalación y Despliegue

### Opción 1: Despliegue Automatizado (Recomendado)

#### Paso 1: Clonar el Repositorio

```bash
git clone <URL_DEL_REPOSITORIO>
cd cuenta-bancaria-api-root
```

#### Paso 2: Ejecutar el Script de Despliegue

**En Linux/Mac:**
```bash
chmod +x deploy.sh
./deploy.sh
```

**En Windows (Git Bash o WSL):**
```bash
./deploy.sh
```

#### Paso 3: Seleccionar Opción de Despliegue

El script mostrará un menú interactivo:

```
╔════════════════════════════════════════════════════════════╗
║        Sistema Bancario - Despliegue Docker               ║
║                                                            ║
║  Servicios:                                                ║
║    - PostgreSQL 14 (puerto 5432)                           ║
║    - Microservicio Cliente (puerto 8081)                   ║
║    - Microservicio Cuenta (puerto 8082)                    ║
║    - Frontend Angular (puerto 80)                          ║
╚════════════════════════════════════════════════════════════╝

Selecciona una opción:
1) Desplegar todos los servicios (build + up)
2) Desplegar en modo detached (background)
3) Detener todos los servicios
4) Detener y eliminar volúmenes
5) Ver logs de todos los servicios
6) Ver estado de los servicios
7) Reconstruir un servicio específico
8) Compilar solo proyectos Gradle
9) Salir
```

**Opciones recomendadas:**
- **Opción 1**: Para ver los logs en tiempo real (ideal para desarrollo)
- **Opción 2**: Para ejecutar en segundo plano (ideal para producción)

#### Paso 4: Esperar a que los Servicios Inicien

El proceso tomará aproximadamente 2-5 minutos:

1. ✅ Compilación de proyectos Gradle (jl-msa-cliente y jl-msa-cuenta)
2. ✅ Construcción de imágenes Docker
3. ✅ Inicio de PostgreSQL
4. ✅ Inicio de microservicios
5. ✅ Inicio del frontend Angular

#### Paso 5: Verificar que Todo Esté Funcionando

```bash
docker compose ps
```

Deberías ver algo como:

```
NAME              IMAGE                                    STATUS
postgres14        postgres:14-alpine                       Up
jl-msa-cliente    cuenta-bancaria-api-root-jl-msa-cliente  Up
jl-msa-cuenta     cuenta-bancaria-api-root-jl-msa-cuenta   Up
banco-app         cuenta-bancaria-api-root-banco-app       Up
```

### Opción 2: Despliegue Manual

Si prefieres ejecutar los comandos manualmente:

#### Paso 1: Clonar el Repositorio

```bash
git clone <URL_DEL_REPOSITORIO>
cd cuenta-bancaria-api-root
```

#### Paso 2: Compilar los Proyectos Gradle

```bash
# Compilar microservicio de clientes
cd jl-msa-cliente
chmod +x gradlew
./gradlew clean build -x test
cd ..

# Compilar microservicio de cuentas
cd jl-msa-cuenta
chmod +x gradlew
./gradlew clean build -x test
cd ..
```

#### Paso 3: Construir y Levantar los Contenedores

```bash
# Construir imágenes y levantar servicios
docker compose up --build -d

# Ver logs en tiempo real (opcional)
docker compose logs -f
```

#### Paso 4: Verificar el Estado

```bash
docker compose ps
```

## 🎯 Uso del Sistema

### Acceder a la Aplicación

Una vez que todos los servicios estén corriendo:

- **Frontend Web**: [http://localhost](http://localhost)
- **API Cliente**: [http://localhost:8081/api/clientes](http://localhost:8081/api/clientes)
- **API Cuenta**: [http://localhost:8082/api/cuentas](http://localhost:8082/api/cuentas)
- **Base de Datos**: `localhost:5432` (usuario: `postgres`, password: `admin`)

### Probar los Endpoints

Puedes usar la colección de Postman incluida en el proyecto:

```bash
Cuenta Bancaria.postman_collection.json
```

Importa este archivo en Postman para tener todos los endpoints preconfigurados.

### Ver Logs de los Servicios

```bash
# Ver logs de todos los servicios
docker compose logs -f

# Ver logs de un servicio específico
docker compose logs -f jl-msa-cliente
docker compose logs -f jl-msa-cuenta
docker compose logs -f banco-app
docker compose logs -f postgres14
```

### Detener los Servicios

```bash
# Detener sin eliminar datos
docker compose down

# Detener y eliminar volúmenes (borra la base de datos)
docker compose down -v
```

### Reiniciar un Servicio Específico

```bash
# Reiniciar microservicio de clientes
docker compose restart jl-msa-cliente

# Reconstruir y reiniciar
docker compose up -d --build jl-msa-cliente
```

## 📁 Estructura del Proyecto

```
cuenta-bancaria-api-root/
├── jl-msa-cliente/              # Microservicio de Clientes (Gradle)
│   ├── src/
│   ├── build.gradle
│   ├── Dockerfile.simple
│   └── gradlew
├── jl-msa-cuenta/               # Microservicio de Cuentas (Gradle)
│   ├── src/
│   ├── build.gradle
│   ├── Dockerfile.simple
│   └── gradlew
├── banco-app/                   # Frontend Angular 19
│   ├── src/
│   ├── Dockerfile
│   └── package.json
├── docker-compose.yaml          # Orquestación de servicios
├── deploy.sh                    # Script de despliegue automatizado
├── BaseDatos.sql                # Script de inicialización de BD
└── README.md                    # Este archivo
```

## 🛠️ Tecnologías

### Backend

- **Java 21**
- **Spring Boot 3.5.10**
- **Spring Data JPA**
- **Spring Validation**
- **PostgreSQL Driver**
- **Lombok**
- **MapStruct 1.5.5**
- **OpenAPI Generator 7.13.0**
- **Gradle 8.x**

### Frontend

- **Angular 19**
- **TypeScript**
- **RxJS**
- **Angular HttpClient**
- **jsPDF** (generación de reportes)

### Base de Datos

- **PostgreSQL 14**

### DevOps

- **Docker & Docker Compose**
- **Nginx** (servidor web para Angular)

## 🔍 Solución de Problemas

### Error: "Puerto ya en uso"

Si algún puerto está ocupado, puedes:

1. Detener el proceso que usa el puerto
2. Modificar el puerto en `docker-compose.yaml`
3. El script `deploy.sh` te advertirá y preguntará si deseas continuar

### Error: "No se encuentra el JAR"

Asegúrate de compilar los proyectos antes de construir las imágenes Docker:

```bash
./deploy.sh
# Selecciona opción 8: "Compilar solo proyectos Gradle"
```

### Error: "Cannot connect to Docker daemon"

Asegúrate de que Docker Desktop esté corriendo:

```bash
# Verificar estado de Docker
docker info
```

### Los servicios no inician correctamente

```bash
# Ver logs detallados
docker compose logs -f

# Reiniciar todos los servicios
docker compose down
docker compose up --build
```

## 📝 Notas Adicionales

- Los datos de la base de datos persisten en un volumen Docker llamado `data-postgres-cb`
- El frontend se reconstruye automáticamente en cada despliegue
- Los microservicios usan perfiles de Spring Boot (por defecto: `default`)
- La base de datos se inicializa automáticamente con el script `BaseDatos.sql`

## 📞 Soporte

Para reportar problemas o solicitar ayuda, por favor crea un issue en el repositorio del proyecto.

---

**Desarrollado con ❤️ usando Spring Boot, Angular y Docker**