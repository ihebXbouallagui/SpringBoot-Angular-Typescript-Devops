# Script to fix frontend URLs - Change 127.0.0.1 to localhost

Write-Host "Fixing frontend URLs (127.0.0.1 -> localhost)..." -ForegroundColor Yellow

$frontOfficeDir = "EZ-frontend/EZ-Front_Office"
$oldUrl = "http://127.0.0.1:8888"
$newUrl = "http://localhost:8888"

# Find all TypeScript files
$files = Get-ChildItem -Path $frontOfficeDir -Filter "*.ts" -Recurse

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
Write-Host "Fixed $filesChanged files in Front Office" -ForegroundColor Green
Write-Host "Changed: $oldUrl -> $newUrl" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Green
