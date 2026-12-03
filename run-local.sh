#!/bin/bash
#
# Script para rodar o EcoCuiabá API localmente sem Docker (usa H2 em memória)
#
# Pré-requisitos:
#   - Java 17+
#   - Maven 3.9+

set -e

echo "==========================================="
echo "   EcoCuiabá API - Execução Local (Sem Docker)"
echo "==========================================="
echo ""

# Verificar se Maven está disponível
if ! command -v mvn &> /dev/null; then
    echo "Erro: Maven não encontrado. Instale o Maven 3.9+ e adicione ao PATH."
    exit 1
fi

# Verificar versão do Java
if ! command -v java &> /dev/null; then
    echo "Erro: Java não encontrado. Instale o Java 17+ e adicione ao PATH."
    exit 1
fi

echo "Java encontrado: $(java -version 2>&1 | head -n 1)"
echo "Maven encontrado: $(mvn -version | head -n 1)"
echo ""

echo "Compilando e iniciando a aplicação com perfil 'local'..."
echo "Isso pode demorar na primeira execução (download de dependências)."
echo ""

mvn spring-boot:run -Dspring-boot.run.profiles=local