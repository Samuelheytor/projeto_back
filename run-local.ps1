<#
.SYNOPSIS
    Script para rodar o EcoCuiabá API localmente sem Docker (usa H2 em memória)

.DESCRIPTION
    Este script compila e executa a aplicação com o perfil 'local',
    que usa um banco de dados H2 em memória com suporte a geolocalização (H2GIS).
    Não requer Docker, PostgreSQL ou PostGIS instalados.

.PREREQUISITES
    - Java 17+
    - Maven 3.9+

.EXAMPLE
    .\run-local.ps1
#>

param()

Write-Host "===========================================" -ForegroundColor Cyan
Write-Host "   EcoCuiabá API - Execução Local (Sem Docker)" -ForegroundColor Cyan
Write-Host "===========================================" -ForegroundColor Cyan
Write-Host ""

# Verificar se Maven está disponível
if (-not (Get-Command mvn -ErrorAction SilentlyContinue)) {
    Write-Error "Maven não encontrado. Instale o Maven 3.9+ e adicione ao PATH."
    exit 1
}

# Verificar versão do Java
$javaVersion = java -version 2>&1 | Select-String "version"
if (-not $javaVersion) {
    Write-Error "Java não encontrado. Instale o Java 17+ e adicione ao PATH."
    exit 1
}

Write-Host "Java encontrado: $javaVersion" -ForegroundColor Green
Write-Host "Maven encontrado: $(mvn -version | Select-Object -First 1)" -ForegroundColor Green
Write-Host ""

Write-Host "Compilando e iniciando a aplicação com perfil 'local'..." -ForegroundColor Yellow
Write-Host "Isso pode demorar na primeira execução (download de dependências)." -ForegroundColor Yellow
Write-Host ""

try {
    mvn spring-boot:run -Dspring-boot.run.profiles=local
}
catch {
    Write-Error "Erro ao executar a aplicação: $_"
    exit 1
}