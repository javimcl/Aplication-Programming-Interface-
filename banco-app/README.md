# Banco App - Sistema de Gestión Bancaria

Aplicación Angular para la gestión de clientes, cuentas bancarias, movimientos y generación de reportes.

## 📋 Características

- **Gestión de Clientes**: CRUD completo para administración de clientes
- **Gestión de Cuentas**: Administración de cuentas bancarias (Ahorro/Corriente)
- **Gestión de Movimientos**: Registro de transacciones (Créditos/Débitos)
- **Reportes**: Visualización y exportación a PDF de movimientos por rango de fechas
- **Búsqueda Rápida**: Funcionalidad de búsqueda en todas las entidades
- **Validaciones**: Mensajes de validación en pantalla
- **Diseño Personalizado**: UI/UX sin frameworks de componentes pre-fabricados

## 🛠️ Tecnologías

- **Angular 19.2.0**: Framework principal
- **TypeScript 5.7.2**: Lenguaje de programación
- **Jest 30.2.0**: Framework de pruebas unitarias
- **jsPDF**: Generación de reportes PDF
- **RxJS 7.8.0**: Programación reactiva
- **CSS Puro**: Estilos personalizados sin frameworks

## 📁 Estructura del Proyecto

```
src/
├── app/
│   ├── components/
│   │   ├── clientes/          # Componente de gestión de clientes
│   │   ├── cuentas/           # Componente de gestión de cuentas
│   │   ├── movimientos/       # Componente de gestión de movimientos
│   │   ├── reportes/          # Componente de reportes y PDF
│   │   └── layout/            # Layout principal con navegación
│   ├── models/                # Interfaces y modelos de datos
│   ├── services/              # Servicios HTTP y lógica de negocio
│   └── app.routes.ts          # Configuración de rutas
└── styles.css                 # Estilos globales
```

## 🚀 Instalación

1. **Clonar el repositorio**
```bash
cd banco-app
```

2. **Instalar dependencias**
```bash
npm install
```

3. **Configurar el backend**
   - Asegúrate de que el backend esté corriendo en `http://localhost:8080`
   - Los endpoints esperados son:
     - `/api/clientes`
     - `/api/cuentas`
     - `/api/movimientos`
     - `/api/reportes`

## 💻 Desarrollo

**Iniciar servidor de desarrollo:**
```bash
npm start
```
Navega a `http://localhost:4200/`

**Ejecutar pruebas unitarias:**
```bash
npm test
```

**Ejecutar pruebas con cobertura:**
```bash
npm run test:coverage
```

**Compilar para producción:**
```bash
npm run build
```

## 🧪 Pruebas Unitarias

El proyecto incluye pruebas unitarias completas con Jest:

- ✅ **Servicios**: Pruebas de todos los servicios HTTP
- ✅ **Componentes**: Pruebas de lógica y comportamiento
- ✅ **Validaciones**: Cobertura de todas las validaciones
- ✅ **Integración**: Pruebas de interacción con servicios

**Cobertura de código**: Se busca alcanzar 100% de cobertura siguiendo buenas prácticas.

## 📊 Funcionalidades Principales

### Clientes
- Crear, editar, eliminar y buscar clientes
- Validación de campos obligatorios
- Gestión de estado (Activo/Inactivo)

### Cuentas
- Crear cuentas asociadas a clientes
- Tipos: Ahorro y Corriente
- Control de saldo inicial
- Búsqueda por identificación de cliente

### Movimientos
- Registro de créditos y débitos
- Actualización automática de saldos
- Búsqueda por cliente y número de cuenta
- Validación de fondos disponibles

### Reportes
- Filtrado por rango de fechas
- Visualización de movimientos con totales
- Exportación a PDF con formato profesional
- Cálculo de totales (créditos, débitos, saldo neto)

## 🎨 Diseño

La aplicación utiliza un diseño personalizado sin frameworks de UI:
- **Layout lateral**: Navegación con iconos y menú lateral
- **Formularios**: Diseño en grid responsivo
- **Tablas**: Visualización clara de datos
- **Mensajes**: Sistema de notificaciones success/error
- **Colores**: Paleta profesional y accesible

## 🔧 Buenas Prácticas Implementadas

- ✅ **Clean Code**: Código limpio y legible
- ✅ **SOLID**: Principios de diseño orientado a objetos
- ✅ **DRY**: No repetición de código
- ✅ **Separation of Concerns**: Separación clara de responsabilidades
- ✅ **Reactive Programming**: Uso de Observables
- ✅ **Type Safety**: TypeScript estricto
- ✅ **Component Isolation**: Componentes standalone
- ✅ **Service Layer**: Capa de servicios bien definida

## 📝 API Endpoints

El frontend consume los siguientes endpoints del backend:

### Clientes
- `POST /api/clientes` - Crear cliente
- `GET /api/clientes` - Obtener cliente por identificación
- `PUT /api/clientes` - Actualizar cliente
- `DELETE /api/clientes/{id}` - Eliminar cliente

### Cuentas
- `POST /api/cuentas` - Crear cuenta
- `GET /api/cuentas` - Obtener cuentas por identificación
- `PUT /api/cuentas` - Actualizar cuenta
- `DELETE /api/cuentas/{id}` - Eliminar cuenta

### Movimientos
- `POST /api/movimientos` - Crear movimiento
- `GET /api/movimientos` - Obtener movimientos
- `PUT /api/movimientos` - Actualizar movimiento
- `DELETE /api/movimientos/{id}` - Eliminar movimiento

### Reportes
- `GET /api/reportes?fecha={inicio},{fin}` - Obtener reporte por fechas

## 👨‍💻 Autor

Proyecto desarrollado como ejercicio técnico siguiendo especificaciones de buenas prácticas y arquitectura limpia.

## 📄 Licencia

Este proyecto es de uso educativo y demostrativo.
