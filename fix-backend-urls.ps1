# Script to fix backend URLs in Back Office

Write-Host "Fixing backend URLs in Back Office..." -ForegroundColor Yellow

$backOfficeDir = "EZ-frontend/EZ-Back_Office"
$oldUrl = "http://localhost:8090"
$newUrl = "http://localhost:8888"

# Find all TypeScript files
$files = Get-ChildItem -Path $backOfficeDir -Filter "*.ts" -Recurse

$filesChanged = 0

foreach ($file in $files) {
    $content = Get-Content $file.FullName -Raw
    
    if ($content -match [regex]::Escape($oldUrl)) {
        Write-Host "Fixing: $($file.FullName)" -ForegroundColor Cyan
        $newContent = $content -replace [regex]::Escape($oldUrl), $newUrl
        Set-Content -Path $file.FullName -Value $newContent -NoNewline
        $filesChanged++
    }
}

Write-Host ""
Write-Host "========================================" -ForegroundColor Green
Write-Host "Fixed $filesChanged files" -ForegroundColor Green
Write-Host "Changed: $oldUrl -> $newUrl" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Green
