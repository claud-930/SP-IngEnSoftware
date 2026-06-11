# Script de Automatización: Compilar Frontend y Empaquetar con Backend en un solo JAR
# (Windows PowerShell)

Write-Host '=============================================' -ForegroundColor Cyan
Write-Host '📦 Iniciando empaquetado unificado de FlowGov...' -ForegroundColor Cyan
Write-Host '=============================================' -ForegroundColor Cyan

$rootPath = $PSScriptRoot

# 1. Compilación de Frontend
Write-Host 'Compilando Frontend Angular para produccion...' -ForegroundColor Yellow
cd "$rootPath/workflow-frontend"
npx ng build --configuration production

if ($LASTEXITCODE -ne 0) {
    Write-Host 'Error al compilar el Frontend. Abortando...' -ForegroundColor Red
    Exit
}
Write-Host 'Frontend compilado con exito.' -ForegroundColor Green

# 2. Copiar archivos al backend
Write-Host 'Copiando archivos del frontend al backend...' -ForegroundColor Yellow
$staticDir = "$rootPath/workflow-backend/src/main/resources/static"

if (Test-Path $staticDir) {
    Remove-Item -Path "$staticDir/*" -Recurse -Force | Out-Null
} else {
    New-Item -ItemType Directory -Path $staticDir | Out-Null
}

$buildSourceDir = "$rootPath/workflow-frontend/dist/workflow-frontend/browser"
Copy-Item -Path "$buildSourceDir/*" -Destination $staticDir -Recurse -Force

Write-Host "Archivos copiados a $staticDir." -ForegroundColor Green

# 3. Compilación de Backend y Empaquetado JAR
Write-Host 'Compilando y empaquetando Backend Spring Boot...' -ForegroundColor Yellow
cd "$rootPath/workflow-backend"
mvn clean package -DskipTests

if ($LASTEXITCODE -ne 0) {
    Write-Host 'Error al compilar y empaquetar el Backend. Abortando...' -ForegroundColor Red
    Exit
}
Write-Host 'Backend empaquetado con exito.' -ForegroundColor Green

Write-Host '=============================================' -ForegroundColor Cyan
Write-Host 'Empaquetado unificado finalizado con exito!' -ForegroundColor Green
Write-Host 'El archivo JAR final se encuentra en:' -ForegroundColor Gray
Write-Host 'workflow-backend/target/workflow-backend-0.0.1-SNAPSHOT.jar' -ForegroundColor Yellow
Write-Host 'Para ejecutar el servidor de produccion localmente corre:' -ForegroundColor Gray
Write-Host 'java -jar workflow-backend/target/workflow-backend-0.0.1-SNAPSHOT.jar' -ForegroundColor Yellow
Write-Host '=============================================' -ForegroundColor Cyan
