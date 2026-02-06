#!/bin/bash

# Script de despliegue para el sistema bancario
# Autor: Sistema Bancario
# Descripción: Despliega los tres microservicios con Docker Compose

set -e

# Colores para output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# Función para imprimir mensajes
print_message() {
    echo -e "${BLUE}[INFO]${NC} $1"
}

print_success() {
    echo -e "${GREEN}[SUCCESS]${NC} $1"
}

print_warning() {
    echo -e "${YELLOW}[WARNING]${NC} $1"
}

print_error() {
    echo -e "${RED}[ERROR]${NC} $1"
}

# Banner
echo "╔════════════════════════════════════════════════════════════╗"
echo "║        Sistema Bancario - Despliegue Docker               ║"
echo "║                                                            ║"
echo "║  Servicios:                                                ║"
echo "║    - PostgreSQL 14 (puerto 5432)                           ║"
echo "║    - Microservicio Cliente (puerto 8081)                   ║"
echo "║    - Microservicio Cuenta (puerto 8082)                    ║"
echo "║    - Frontend Angular (puerto 80)                          ║"
echo "╚════════════════════════════════════════════════════════════╝"
echo ""

# Verificar que Docker está instalado
if ! command -v docker &> /dev/null; then
    print_error "Docker no está instalado. Por favor instala Docker Desktop."
    exit 1
fi

# Verificar que Docker Compose está disponible
if ! docker compose version &> /dev/null; then
    print_error "Docker Compose no está disponible."
    exit 1
fi

print_success "Docker y Docker Compose están instalados correctamente"

# Verificar que los puertos están disponibles
check_port() {
    local port=$1
    if lsof -Pi :$port -sTCP:LISTEN -t >/dev/null 2>&1; then
        print_warning "El puerto $port ya está en uso"
        return 1
    fi
    return 0
}

print_message "Verificando puertos disponibles..."
PORTS_OK=true
check_port 80 || PORTS_OK=false
check_port 5432 || PORTS_OK=false
check_port 8081 || PORTS_OK=false
check_port 8082 || PORTS_OK=false

if [ "$PORTS_OK" = false ]; then
    print_warning "Algunos puertos están en uso. ¿Deseas continuar de todos modos? (y/n)"
    read -r response
    if [[ ! "$response" =~ ^[Yy]$ ]]; then
        print_error "Despliegue cancelado"
        exit 1
    fi
fi

# Función para compilar proyectos Gradle
compile_gradle_projects() {
    print_message "Compilando proyectos Gradle..."
    
    # Compilar jl-msa-cliente
    print_message "Compilando jl-msa-cliente..."
    cd jl-msa-cliente
    if [ -f "./gradlew" ]; then
        chmod +x ./gradlew
        ./gradlew clean build -x test
    else
        print_error "No se encontró gradlew en jl-msa-cliente"
        cd ..
        return 1
    fi
    cd ..
    print_success "jl-msa-cliente compilado exitosamente"
    
    # Compilar jl-msa-cuenta
    print_message "Compilando jl-msa-cuenta..."
    cd jl-msa-cuenta
    if [ -f "./gradlew" ]; then
        chmod +x ./gradlew
        ./gradlew clean build -x test
    else
        print_error "No se encontró gradlew en jl-msa-cuenta"
        cd ..
        return 1
    fi
    cd ..
    print_success "jl-msa-cuenta compilado exitosamente"
    
    print_success "Todos los proyectos Gradle compilados correctamente"
    return 0
}

# Menú de opciones
echo ""
echo "Selecciona una opción:"
echo "1) Desplegar todos los servicios (build + up)"
echo "2) Desplegar en modo detached (background)"
echo "3) Detener todos los servicios"
echo "4) Detener y eliminar volúmenes"
echo "5) Ver logs de todos los servicios"
echo "6) Ver estado de los servicios"
echo "7) Reconstruir un servicio específico"
echo "8) Compilar solo proyectos Gradle"
echo "9) Salir"
echo ""
read -p "Opción: " option

case $option in
    1)
        compile_gradle_projects || exit 1
        print_message "Desplegando todos los servicios..."
        docker compose up --build
        ;;
    2)
        compile_gradle_projects || exit 1
        print_message "Desplegando en modo detached..."
        docker compose up -d --build
        print_success "Servicios desplegados en background"
        echo ""
        print_message "Para ver los logs ejecuta: docker compose logs -f"
        print_message "Para ver el estado ejecuta: docker compose ps"
        echo ""
        print_message "Accede a la aplicación en: http://localhost"
        ;;
    3)
        print_message "Deteniendo todos los servicios..."
        docker compose down
        print_success "Servicios detenidos"
        ;;
    4)
        print_warning "Esto eliminará todos los datos de la base de datos. ¿Estás seguro? (y/n)"
        read -r response
        if [[ "$response" =~ ^[Yy]$ ]]; then
            print_message "Deteniendo servicios y eliminando volúmenes..."
            docker compose down -v
            print_success "Servicios detenidos y volúmenes eliminados"
        else
            print_message "Operación cancelada"
        fi
        ;;
    5)
        print_message "Mostrando logs (Ctrl+C para salir)..."
        docker compose logs -f
        ;;
    6)
        print_message "Estado de los servicios:"
        docker compose ps
        echo ""
        print_message "Verificando salud de los servicios..."
        
        # Verificar PostgreSQL
        if docker compose ps postgres14 | grep -q "Up"; then
            print_success "PostgreSQL está corriendo"
        else
            print_error "PostgreSQL no está corriendo"
        fi
        
        # Verificar jl-msa-cliente
        if docker compose ps jl-msa-cliente | grep -q "Up"; then
            print_success "Microservicio Cliente está corriendo"
        else
            print_error "Microservicio Cliente no está corriendo"
        fi
        
        # Verificar jl-msa-cuenta
        if docker compose ps jl-msa-cuenta | grep -q "Up"; then
            print_success "Microservicio Cuenta está corriendo"
        else
            print_error "Microservicio Cuenta no está corriendo"
        fi
        
        # Verificar banco-app
        if docker compose ps banco-app | grep -q "Up"; then
            print_success "Frontend está corriendo"
        else
            print_error "Frontend no está corriendo"
        fi
        ;;
    7)
        echo "Selecciona el servicio a reconstruir:"
        echo "1) jl-msa-cliente"
        echo "2) jl-msa-cuenta"
        echo "3) banco-app"
        read -p "Servicio: " service_option
        
        case $service_option in
            1)
                print_message "Compilando jl-msa-cliente..."
                cd jl-msa-cliente
                chmod +x ./gradlew
                ./gradlew clean build -x test
                cd ..
                print_message "Reconstruyendo jl-msa-cliente..."
                docker compose up -d --build jl-msa-cliente
                print_success "jl-msa-cliente reconstruido"
                ;;
            2)
                print_message "Compilando jl-msa-cuenta..."
                cd jl-msa-cuenta
                chmod +x ./gradlew
                ./gradlew clean build -x test
                cd ..
                print_message "Reconstruyendo jl-msa-cuenta..."
                docker compose up -d --build jl-msa-cuenta
                print_success "jl-msa-cuenta reconstruido"
                ;;
            3)
                print_message "Reconstruyendo banco-app..."
                docker compose up -d --build banco-app
                print_success "banco-app reconstruido"
                ;;
            *)
                print_error "Opción inválida"
                exit 1
                ;;
        esac
        ;;
    8)
        compile_gradle_projects
        ;;
    9)
        print_message "Saliendo..."
        exit 0
        ;;
    *)
        print_error "Opción inválida"
        exit 1
        ;;
esac

print_success "Operación completada"
