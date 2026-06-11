# Script de Preparación y Despliegue para AWS (Windows PowerShell)

Write-Host "=============================================" -ForegroundColor Cyan
Write-Host "🚀 Preparando despliegue de FlowGov en AWS..." -ForegroundColor Cyan
Write-Host "=============================================" -ForegroundColor Cyan

# 1. Compilación de Frontend
Write-Host "`n📦 Compilando Frontend Angular para producción..." -ForegroundColor Yellow
cd "$PSScriptRoot/workflow-frontend"
npx ng build --configuration production

if ($LASTEXITCODE -eq 0) {
    Write-Host "✅ Compilación de Angular finalizada con éxito." -ForegroundColor Green
} else {
    Write-Host "❌ Error al compilar Angular. Por favor verifica los logs de arriba." -ForegroundColor Red
    Exit
}

Write-Host "`n---------------------------------------------" -ForegroundColor Gray
Write-Host "🌐 INSTRUCCIONES PARA DESPLEGAR EL FRONTEND EN AWS S3:" -ForegroundColor Green
Write-Host "---------------------------------------------" -ForegroundColor Gray
Write-Host "1. Asegúrate de tener instalada y configurada la AWS CLI (corre 'aws configure')."
Write-Host "2. Crea un bucket en S3 habilitado para alojamiento de sitios web estáticos."
Write-Host "3. Corre el siguiente comando para subir el frontend compilado a tu bucket:"
Write-Host "   aws s3 sync `"$PSScriptRoot/workflow-frontend/dist/workflow-frontend`" s3://TU_NOMBRE_DE_BUCKET --acl public-read" -ForegroundColor Yellow

Write-Host "`n---------------------------------------------" -ForegroundColor Gray
Write-Host "☕ INSTRUCCIONES PARA DESPLEGAR EL BACKEND EN AWS:" -ForegroundColor Green
Write-Host "---------------------------------------------" -ForegroundColor Gray
Write-Host "Opción A: AWS App Runner (Recomendado para Spring Boot)"
Write-Host "1. Sube tu código de workflow-backend a GitHub."
Write-Host "2. Entra a AWS App Runner en la consola de AWS, conecta tu repositorio y selecciona:"
Write-Host "   - Runtime: Corretto 17 (Java 17)"
Write-Host "   - Comando de compilación: mvn clean package -DskipTests"
Write-Host "   - Comando de inicio: java -jar target/workflow-backend-0.0.1-SNAPSHOT.jar"
Write-Host "   - Puerto: 8080"

Write-Host "`nOpción B: AWS EC2 (Servidor Virtual)"
Write-Host "1. Lanza una instancia EC2 (Ubuntu o Amazon Linux)."
Write-Host "2. Instala Java 17: sudo apt install openjdk-17-jre"
Write-Host "3. Sube el archivo .jar generado en target/ e inícialo con: java -jar archivo.jar"
Write-Host "=============================================" -ForegroundColor Cyan
