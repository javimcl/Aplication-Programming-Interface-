#!/bin/bash

# ============================================================================
# Script de Testing con CURL - API Cliente
# ============================================================================
# Este script contiene todos los comandos curl para probar los endpoints
# de la API de Clientes
# ============================================================================

BASE_URL="http://localhost:8081"

echo "============================================================================"
echo "🧪 TESTS DE API - CLIENTES"
echo "============================================================================"
echo ""

# ----------------------------------------------------------------------------
# 1. Crear Cliente
# ----------------------------------------------------------------------------
echo "1️⃣  Crear Cliente"
echo "POST ${BASE_URL}/api/clientes"
echo ""
curl -X POST "${BASE_URL}/api/clientes" \
  -H "Content-Type: application/json" \
  -d '{
    "nombre": "Marianela Montalvo",
    "genero": "Femenino",
    "edad": 37,
    "identificacion": "172069351",
    "direccion": "Amazonas y NNUU",
    "telefono": "097548965",
    "contrasena": "5678",
    "estado": "True"
  }'
echo ""
echo ""

# ----------------------------------------------------------------------------
# 2. Obtener Cliente por Identificación
# ----------------------------------------------------------------------------
echo "2️⃣  Obtener Cliente por Identificación"
echo "GET ${BASE_URL}/api/clientes/172069351"
echo ""
curl -X GET "${BASE_URL}/api/clientes/172069351" \
  -H "Accept: application/json" \
  -H "Content-Type: application/json"
echo ""
echo ""

# ----------------------------------------------------------------------------
# 3. Obtener Todos los Clientes
# ----------------------------------------------------------------------------
echo "3️⃣  Obtener Todos los Clientes"
echo "GET ${BASE_URL}/api/clientes"
echo ""
curl -X GET "${BASE_URL}/api/clientes" \
  -H "Accept: application/json"
echo ""
echo ""

# ----------------------------------------------------------------------------
# 4. Actualizar Cliente
# ----------------------------------------------------------------------------
echo "4️⃣  Actualizar Cliente"
echo "PUT ${BASE_URL}/api/clientes"
echo ""
curl -X PUT "${BASE_URL}/api/clientes" \
  -H "Accept: application/json" \
  -H "Content-Type: application/json" \
  -d '{
    "nombre": "Marianela Montalvo",
    "genero": "Femenino",
    "edad": 37,
    "identificacion": "172069351",
    "direccion": "Amazonas n56 y NNUU",
    "telefono": "097548965",
    "contrasena": "5678",
    "estado": "True"
  }'
echo ""
echo ""

# ----------------------------------------------------------------------------
# 5. Eliminar Cliente
# ----------------------------------------------------------------------------
echo "5️⃣  Eliminar Cliente"
echo "DELETE ${BASE_URL}/api/clientes/172069351"
echo ""
curl -X DELETE "${BASE_URL}/api/clientes/172069351" \
  -H "Accept: application/json"
echo ""
echo ""

echo "============================================================================"
echo "✅ Tests completados"
echo "============================================================================"
