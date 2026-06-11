# Script de Carga del Proyecto a GitHub (Windows PowerShell)

Write-Host "=============================================" -ForegroundColor Cyan
Write-Host "🐙 Iniciando configuración de Git y GitHub..." -ForegroundColor Cyan
Write-Host "=============================================" -ForegroundColor Cyan

# 1. Configuración de .gitignore si no existe
$gitignoreContent = @(
    "# Compilaciones y dependencias"
    "node_modules/"
    "dist/"
    ".angular/"
    "target/"
    ".idea/"
    ".vscode/"
    "*.log"
    ".env"
) -join "`n"

if (-not (Test-Path "$PSScriptRoot/.gitignore")) {
    New-Item -Path "$PSScriptRoot/.gitignore" -ItemType File -Value $gitignoreContent -Force | Out-Null
    Write-Host "✅ Archivo .gitignore creado en la raíz." -ForegroundColor Green
}

# 2. Inicializar Git
if (-not (Test-Path "$PSScriptRoot/.git")) {
    cd "$PSScriptRoot"
    git init
    git branch -M main
    Write-Host "✅ Repositorio Git local inicializado." -ForegroundColor Green
}

# 3. Primer Commit
cd "$PSScriptRoot"
git add .
git commit -m "feat: modulo de flujos, bandeja de tramites, chatbot con voz, reports ia y tensorflow dashboard"

Write-Host "`n---------------------------------------------" -ForegroundColor Gray
Write-Host "🔗 ASOCIAR REPOSITORIO DE GITHUB:" -ForegroundColor Green
Write-Host "---------------------------------------------" -ForegroundColor Gray
Write-Host "Crea un repositorio vacío en tu cuenta de GitHub (ej: 'flowgov-ciclo2') y copia la URL."
Write-Host "Luego ingresa la URL aquí abajo:" -ForegroundColor Yellow

$repoUrl = Read-Host "URL de tu repositorio de GitHub (ej: https://github.com/tu-usuario/nombre-repo.git)"

if ($repoUrl -and $repoUrl.StartsWith("http")) {
    # Eliminar remoto existente por si acaso
    git remote remove origin 2>$null
    
    git remote add origin $repoUrl
    Write-Host "✅ Origen remoto 'origin' añadido." -ForegroundColor Green
    
    Write-Host "`n🚀 Subiendo el código a GitHub..." -ForegroundColor Yellow
    git push -u origin main
    
    if ($LASTEXITCODE -eq 0) {
        Write-Host "`n🎉 ¡Éxito! Tu código se ha subido correctamente a GitHub." -ForegroundColor Green
    } else {
        Write-Host "`n⚠️ Hubo un problema al subir los archivos. Asegúrate de tener permisos o de haber configurado tu SSH/Credenciales." -ForegroundColor Yellow
    }
} else {
    Write-Host "`n⚠️ URL inválida. Puedes asociar el repositorio manualmente usando:" -ForegroundColor Yellow
    Write-Host "   git remote add origin URL_DEL_REPOSITORIO"
    Write-Host "   git push -u origin main"
}
Write-Host "=============================================" -ForegroundColor Cyan

