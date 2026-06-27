# Script complet pour corriger tous les services et vérifier leur fonctionnement

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "CORRECTION COMPLETE DE TOUS LES SERVICES" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# 1. Vérifier que tous les services sont démarrés
Write-Host "1. Vérification de l'état des services..." -ForegroundColor Yellow
$services = docker-compose ps --format json | ConvertFrom-Json

$downServices = @()
foreach ($service in $services) {
    if ($service.State -ne "running") {
        $downServices += $service.Service
    }
}

if ($downServices.Count -gt 0) {
    Write-Host "   Services arrêtés détectés: $($downServices -join ', ')" -ForegroundColor Red
    Write-Host "   Redémarrage des services..." -ForegroundColor Yellow
    docker-compose up -d
    Start-Sleep -Seconds 30
} else {
    Write-Host "   ✓ Tous les services sont en cours d'exécution" -ForegroundColor Green
}

# 2. Vérifier Keycloak
Write-Host "`n2. Vérification de Keycloak..." -ForegroundColor Yellow
try {
    $keycloakResponse = Invoke-WebRequest -Uri "http://localhost:9090/realms/master" -Method Get -TimeoutSec 5 -ErrorAction Stop
    if ($keycloakResponse.StatusCode -eq 200) {
        Write-Host "   ✓ Keycloak fonctionne" -ForegroundColor Green
    }
} catch {
    Write-Host "   ✗ Keycloak ne répond pas, redémarrage..." -ForegroundColor Red
    docker-compose restart keycloak
    Write-Host "   Attente du démarrage de Keycloak (2 minutes)..." -ForegroundColor Yellow
    Start-Sleep -Seconds 120
    
    Write-Host "   Reconfiguration de Keycloak..." -ForegroundColor Yellow
    & powershell -ExecutionPolicy Bypass -File keycloak-setup.ps1
}

# 3. Vérifier l'API Gateway
Write-Host "`n3. Vérification de l'API Gateway..." -ForegroundColor Yellow
try {
    $gatewayResponse = Invoke-WebRequest -Uri "http://localhost:8888/actuator/health" -Method Get -TimeoutSec 5 -ErrorAction SilentlyContinue
    Write-Host "   ✓ API Gateway fonctionne" -ForegroundColor Green
} catch {
    Write-Host "   ✗ API Gateway ne répond pas" -ForegroundColor Red
    Write-Host "   Vérification des logs..." -ForegroundColor Yellow
    docker-compose logs api-gateway --tail=20
}

# 4. Vérifier Eureka et les services enregistrés
Write-Host "`n4. Vérification d'Eureka Discovery..." -ForegroundColor Yellow
try {
    $eurekaResponse = Invoke-WebRequest -Uri "http://localhost:8761/eureka/apps" -Method Get -TimeoutSec 5 -ErrorAction Stop
    $registeredServices = ([xml]$eurekaResponse.Content).applications.application.name
    Write-Host "   ✓ Eureka fonctionne" -ForegroundColor Green
    Write-Host "   Services enregistrés: $($registeredServices.Count)" -ForegroundColor Cyan
    foreach ($svc in $registeredServices) {
        Write-Host "     - $svc" -ForegroundColor Gray
    }
} catch {
    Write-Host "   ✗ Eureka ne répond pas" -ForegroundColor Red
}

# 5. Tester les endpoints critiques
Write-Host "`n5. Test des endpoints critiques..." -ForegroundColor Yellow

$endpoints = @(
    @{Name="Certifications"; Url="http://localhost:8888/api/certifications"},
    @{Name="Job Offers"; Url="http://localhost:8888/joboffer-service/company"},
    @{Name="Training Packs"; Url="http://localhost:8888/api/training-packs"},
    @{Name="Communications"; Url="http://localhost:8888/api/communications"},
    @{Name="Portfolio"; Url="http://localhost:8888/api/admin/portfolio"}
)

$failedEndpoints = @()
foreach ($endpoint in $endpoints) {
    try {
        $response = Invoke-WebRequest -Uri $endpoint.Url -Method Get -TimeoutSec 5 -ErrorAction Stop
        if ($response.StatusCode -eq 200) {
            Write-Host "   ✓ $($endpoint.Name): OK" -ForegroundColor Green
        } else {
            Write-Host "   ✗ $($endpoint.Name): Status $($response.StatusCode)" -ForegroundColor Red
            $failedEndpoints += $endpoint.Name
        }
    } catch {
        Write-Host "   ✗ $($endpoint.Name): Erreur - $($_.Exception.Message)" -ForegroundColor Red
        $failedEndpoints += $endpoint.Name
    }
}

# 6. Vérifier les logs des services en échec
if ($failedEndpoints.Count -gt 0) {
    Write-Host "`n6. Analyse des services en échec..." -ForegroundColor Yellow
    Write-Host "   Services à vérifier: $($failedEndpoints -join ', ')" -ForegroundColor Red
    
    # Mapping des noms de services
    $serviceMapping = @{
        "Job Offers" = "joboffer-service"
        "Certifications" = "certifications-service"
        "Training Packs" = "training-pack-service"
        "Communications" = "communication-service"
        "Portfolio" = "portfolio-service"
    }
    
    foreach ($failed in $failedEndpoints) {
        if ($serviceMapping.ContainsKey($failed)) {
            $serviceName = $serviceMapping[$failed]
            Write-Host "`n   Logs de $serviceName :" -ForegroundColor Cyan
            docker-compose logs $serviceName --tail=10
        }
    }
}

# 7. Résumé final
Write-Host "`n========================================" -ForegroundColor Cyan
Write-Host "RÉSUMÉ DE LA VÉRIFICATION" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan

if ($failedEndpoints.Count -eq 0) {
    Write-Host "✓ TOUS LES SERVICES FONCTIONNENT CORRECTEMENT" -ForegroundColor Green
    Write-Host "`nVous pouvez maintenant utiliser l'application:" -ForegroundColor White
    Write-Host "  - Frontend: http://localhost:4200" -ForegroundColor Cyan
    Write-Host "  - Back Office: http://localhost:4200/backoffice/" -ForegroundColor Cyan
    Write-Host "  - Identifiants: testuser / test123" -ForegroundColor Cyan
} else {
    Write-Host "✗ CERTAINS SERVICES ONT DES PROBLÈMES" -ForegroundColor Red
    Write-Host "`nServices en échec: $($failedEndpoints -join ', ')" -ForegroundColor Red
    Write-Host "`nActions recommandées:" -ForegroundColor Yellow
    Write-Host "  1. Vérifier les logs ci-dessus" -ForegroundColor White
    Write-Host "  2. Redémarrer les services en échec:" -ForegroundColor White
    foreach ($failed in $failedEndpoints) {
        if ($serviceMapping.ContainsKey($failed)) {
            Write-Host "     docker-compose restart $($serviceMapping[$failed])" -ForegroundColor Gray
        }
    }
    Write-Host "  3. Vérifier Eureka: http://localhost:8761" -ForegroundColor White
}

Write-Host "`n========================================" -ForegroundColor Cyan
