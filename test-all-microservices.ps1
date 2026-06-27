# Script pour tester tous les 14 microservices

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "TEST DE TOUS LES MICROSERVICES" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# Attendre que les services s'enregistrent dans Eureka
Write-Host "Attente de l'enregistrement des services dans Eureka (60 secondes)..." -ForegroundColor Yellow
Start-Sleep -Seconds 60

# Liste des microservices à tester
$microservices = @(
    @{Name="Training Service"; Endpoint="/api/formations"; Port=8185},
    @{Name="Avis Service"; Endpoint="/api/avis"; Port=8082},
    @{Name="Certifications Service"; Endpoint="/api/certifications"; Port=8088},
    @{Name="Portfolio Service"; Endpoint="/api/admin/portfolio"; Port=8086},
    @{Name="Payment Service"; Endpoint="/api/payments"; Port=8087},
    @{Name="Hackathon Service"; Endpoint="/api/hackathons"; Port=8081},
    @{Name="Job Offer Service"; Endpoint="/joboffer-service/joboffer/all"; Port=6010},
    @{Name="Postulation Service"; Endpoint="/postulation-service/postulation"; Port=6020},
    @{Name="Blog Service"; Endpoint="/api/blog-service/posts"; Port=8084},
    @{Name="Ticket Service"; Endpoint="/api/ticket-service/tickets"; Port=8083},
    @{Name="Validation Service"; Endpoint="/api/validation-service/testcases"; Port=8089},
    @{Name="Training Pack Service"; Endpoint="/api/training-packs"; Port=8095},
    @{Name="Communication Service"; Endpoint="/api/communications"; Port=8096},
    @{Name="Rewards Service"; Endpoint="/api/rewards"; Port=8094}
)

$workingServices = @()
$failingServices = @()

Write-Host "Test des microservices via l'API Gateway..." -ForegroundColor Cyan
Write-Host ""

foreach ($service in $microservices) {
    Write-Host "Testing $($service.Name)..." -ForegroundColor Yellow
    
    try {
        $url = "http://localhost:8888$($service.Endpoint)"
        $response = Invoke-WebRequest -Uri $url -Method Get -TimeoutSec 10 -ErrorAction Stop
        
        if ($response.StatusCode -eq 200) {
            Write-Host "  ✓ $($service.Name): OK (Status 200)" -ForegroundColor Green
            $workingServices += $service.Name
        } else {
            Write-Host "  ✗ $($service.Name): Status $($response.StatusCode)" -ForegroundColor Red
            $failingServices += @{Service=$service.Name; Error="Status $($response.StatusCode)"}
        }
    } catch {
        $errorMsg = $_.Exception.Message
        if ($errorMsg -like "*503*") {
            Write-Host "  ✗ $($service.Name): Service non disponible (503)" -ForegroundColor Red
            $failingServices += @{Service=$service.Name; Error="Service Unavailable (503)"}
        } elseif ($errorMsg -like "*404*") {
            Write-Host "  ⚠ $($service.Name): Endpoint non trouvé (404)" -ForegroundColor Yellow
            $failingServices += @{Service=$service.Name; Error="Endpoint not found (404)"}
        } else {
            Write-Host "  ✗ $($service.Name): Erreur - $errorMsg" -ForegroundColor Red
            $failingServices += @{Service=$service.Name; Error=$errorMsg}
        }
    }
    
    Start-Sleep -Milliseconds 500
}

# Résumé
Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "RÉSUMÉ DES TESTS" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "Services fonctionnels: $($workingServices.Count)/$($microservices.Count)" -ForegroundColor $(if ($workingServices.Count -eq $microservices.Count) { "Green" } else { "Yellow" })
Write-Host "Services en échec: $($failingServices.Count)/$($microservices.Count)" -ForegroundColor $(if ($failingServices.Count -eq 0) { "Green" } else { "Red" })
Write-Host ""

if ($workingServices.Count -gt 0) {
    Write-Host "✓ Services fonctionnels:" -ForegroundColor Green
    foreach ($svc in $workingServices) {
        Write-Host "  - $svc" -ForegroundColor Gray
    }
    Write-Host ""
}

if ($failingServices.Count -gt 0) {
    Write-Host "✗ Services en échec:" -ForegroundColor Red
    foreach ($svc in $failingServices) {
        Write-Host "  - $($svc.Service): $($svc.Error)" -ForegroundColor Gray
    }
    Write-Host ""
    
    Write-Host "Actions recommandées pour les services en échec:" -ForegroundColor Yellow
    Write-Host "1. Vérifier les logs:" -ForegroundColor White
    Write-Host "   docker-compose logs <service-name> --tail=50" -ForegroundColor Gray
    Write-Host ""
    Write-Host "2. Vérifier l'enregistrement dans Eureka:" -ForegroundColor White
    Write-Host "   http://localhost:8761" -ForegroundColor Gray
    Write-Host ""
    Write-Host "3. Redémarrer les services en échec:" -ForegroundColor White
    Write-Host "   docker-compose restart <service-name>" -ForegroundColor Gray
}

Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
