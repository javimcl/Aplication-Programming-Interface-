#!/bin/bash

# ============================================================================
# Script de Testing con CURL - API Cuenta Bancaria
# ============================================================================
# Este script contiene todos los comandos curl para probar los endpoints
# de las APIs de Cuentas y Movimientos
# ============================================================================

BASE_URL="http://localhost:8082"

echo "============================================================================"
echo "🧪 TESTS DE API - CUENTA BANCARIA"
echo "============================================================================"
echo ""

# ============================================================================
# CUENTAS API
# ============================================================================

echo "📋 CUENTAS API"
echo "============================================================================"
echo ""

# ----------------------------------------------------------------------------
# 1. Crear Cuenta
# ----------------------------------------------------------------------------
echo "1️⃣  Crear Cuenta"
echo "POST ${BASE_URL}/api/cuentas"
echo ""
curl -X POST "${BASE_URL}/api/cuentas" \
  -H "Accept: application/json" \
  -H "Content-Type: application/json" \
  -d '{
    "identificacion": "172069350",
    "numeroCuenta": 585545,
    "tipoCuenta": "Corriente",
    "saldoInicial": 1000
  }'
echo ""
echo ""

# ----------------------------------------------------------------------------
# 2. Obtener Cuentas por Identificación
# ----------------------------------------------------------------------------
echo "2️⃣  Obtener Cuentas por Identificación"
echo "GET ${BASE_URL}/api/cuentas/1720693502"
echo ""
curl -X GET "${BASE_URL}/api/cuentas/1720693502" \
  -H "Accept: application/json" \
  -H "Content-Type: application/json"
echo ""
echo ""

# ----------------------------------------------------------------------------
# 3. Actualizar Cuenta
# ----------------------------------------------------------------------------
echo "3️⃣  Actualizar Cuenta"
echo "PUT ${BASE_URL}/api/cuentas"
echo ""
curl -X PUT "${BASE_URL}/api/cuentas" \
  -H "Accept: application/json" \
  -H "Content-Type: application/json" \
  -d '{
    "identificacion": "1720693502",
    "estado": "True",
    "numeroCuenta": 495878,
    "saldoInicial": 0,
    "tipoCuenta": "Ahorros"
  }'
echo ""
echo ""

# ----------------------------------------------------------------------------
# 4. Eliminar Cuenta
# ----------------------------------------------------------------------------
echo "4️⃣  Eliminar Cuenta"
echo "DELETE ${BASE_URL}/api/cuentas/3"
echo ""
curl -X DELETE "${BASE_URL}/api/cuentas/3" \
  -H "Accept: application/json" \
  -H "Content-Type: application/json"
echo ""
echo ""

# ============================================================================
# MOVIMIENTOS API
# ============================================================================

echo "============================================================================"
echo "💰 MOVIMIENTOS API"
echo "============================================================================"
echo ""

# ----------------------------------------------------------------------------
# 5. Crear Movimiento
# ----------------------------------------------------------------------------
echo "5️⃣  Crear Movimiento (Crédito)"
echo "POST ${BASE_URL}/api/movimientos"
echo ""
curl -X POST "${BASE_URL}/api/movimientos" \
  -H "Accept: application/json" \
  -H "Content-Type: application/json" \
  -d '{
    "numeroCuenta": 495878,
    "tipoMovimiento": "credito",
    "valor": 150
  }'
echo ""
echo ""

# ----------------------------------------------------------------------------
# 6. Obtener Movimientos por Número de Cuenta
# ----------------------------------------------------------------------------
echo "6️⃣  Obtener Movimientos por Número de Cuenta"
echo "GET ${BASE_URL}/api/movimientos/495878"
echo ""
curl -X GET "${BASE_URL}/api/movimientos/495878" \
  -H "Accept: application/json" \
  -H "Content-Type: application/json"
echo ""
echo ""

# ----------------------------------------------------------------------------
# 7. Actualizar Movimiento
# ----------------------------------------------------------------------------
echo "7️⃣  Actualizar Movimiento (Débito)"
echo "PUT ${BASE_URL}/api/movimientos"
echo ""
curl -X PUT "${BASE_URL}/api/movimientos" \
  -H "Accept: application/json" \
  -H "Content-Type: application/json" \
  -d '{
    "numeroCuenta": 495878,
    "tipoMovimiento": "debito",
    "valor": 150
  }'
echo ""
echo ""

# ----------------------------------------------------------------------------
# 8. Eliminar Movimiento
# ----------------------------------------------------------------------------
echo "8️⃣  Eliminar Movimiento"
echo "DELETE ${BASE_URL}/api/movimientos/3"
echo ""
curl -X DELETE "${BASE_URL}/api/movimientos/3" \
  -H "Accept: application/json" \
  -H "Content-Type: application/json"
echo ""
echo ""

# ----------------------------------------------------------------------------
# 9. Generar Reporte
# ----------------------------------------------------------------------------
echo "9️⃣  Generar Reporte de Movimientos"
echo "GET ${BASE_URL}/api/movimientos/reportes?identificacion=1720693502&fecha=2024-05-01"
echo ""
curl -X GET "${BASE_URL}/api/movimientos/reportes?identificacion=1720693502&fecha=2024-05-01" \
  -H "Accept: application/json" \
  -H "Content-Type: application/json"
echo ""
echo ""

echo "============================================================================"
echo "✅ Tests completados"
echo "============================================================================"
