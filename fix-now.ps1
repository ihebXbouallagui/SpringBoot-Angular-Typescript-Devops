# SOLUTION RAPIDE - Redémarrer les services problématiques

Write-Host "CORRECTION RAPIDE EN COURS..." -ForegroundColor Cyan
Write-Host ""

# Redémarrer les services critiques
Write-Host "1. Redémarrage des services Job Offers et Postulations..." -ForegroundColor Yellow
docker-compose restart joboffer-service postulation-service certifications-service portfolio-service

Write-Host ""
Write-Host "2. Attente de 30 secondes..." -ForegroundColor Yellow
Start-Sleep -Seconds 30

Write-Host ""
Write-Host "3. Test des services..." -ForegroundColor Yellow

# Test Job Offers
Write-Host "   - Job Offers: " -NoNewline -ForegroundColor White
try {
    $response = Invoke-WebRequest -Uri "http://localhost:8888/joboffer-service/joboffer/all" -TimeoutSec 5 -ErrorAction Stop
    if ($response.StatusCode -eq 200) {
        Write-Host "OK" -ForegroundColor Green
    } else {
        Write-Host "ERREUR ($($response.StatusCode))" -ForegroundColor Red
    }
} catch {
    Write-Host "ERREUR (Service non disponible)" -ForegroundColor Red
}

# Test Certifications
Write-Host "   - Certifications: " -NoNewline -ForegroundColor White
try {
    $response = Invoke-WebRequest -Uri "http://localhost:8888/api/certifications" -TimeoutSec 5 -ErrorAction Stop
    if ($response.StatusCode -eq 200) {
        Write-Host "OK" -ForegroundColor Green
    } else {
        Write-Host "ERREUR ($($response.StatusCode))" -ForegroundColor Red
    }
} catch {
    Write-Host "ERREUR (Service non disponible)" -ForegroundColor Red
}

# Test Portfolio
Write-Host "   - Portfolio: " -NoNewline -ForegroundColor White
try {
    $response = Invoke-WebRequest -Uri "http://localhost:8888/api/admin/portfolio" -TimeoutSec 5 -ErrorAction Stop
    if ($response.StatusCode -eq 200) {
        Write-Host "OK" -ForegroundColor Green
    } else {
        Write-Host "ERREUR ($($response.StatusCode))" -ForegroundColor Red
    }
} catch {
    Write-Host "ERREUR (Service non disponible)" -ForegroundColor Red
}

Write-Host ""
Write-Host "TERMINÉ !" -ForegroundColor Green
Write-Host ""
Write-Host "Testez maintenant :" -ForegroundColor Cyan
Write-Host "  http://localhost:4200" -ForegroundColor White
Write-Host ""
Write-Host "Si les services ne fonctionnent toujours pas :" -ForegroundColor Yellow
Write-Host "  1. Vérifiez Eureka: http://localhost:8761" -ForegroundColor White
Write-Host "  2. Consultez SOLUTION_URGENTE.md" -ForegroundColor White
