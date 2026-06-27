# Keycloak Setup Script for EZ Learning Platform

Write-Host "Waiting for Keycloak to be ready..." -ForegroundColor Yellow

# Wait for Keycloak to be ready
$maxAttempts = 30
$attempt = 0
$keycloakReady = $false

while (-not $keycloakReady -and $attempt -lt $maxAttempts) {
    try {
        Write-Host "Checking Keycloak at http://localhost:9090/realms/master..." -ForegroundColor Gray
        $response = Invoke-WebRequest -Uri "http://localhost:9090/realms/master" -Method Get -TimeoutSec 5 -ErrorAction Stop -UseBasicParsing
        if ($response.StatusCode -eq 200) {
            $keycloakReady = $true
            Write-Host "Keycloak is ready!" -ForegroundColor Green
        }
    } catch {
        $attempt++
        Write-Host "Keycloak is not ready yet: $($_.Exception.Message). Waiting... (Attempt $attempt/$maxAttempts)" -ForegroundColor Gray
        Start-Sleep -Seconds 5
    }
}

if (-not $keycloakReady) {
    Write-Host "Keycloak did not become ready in time. Please check the logs." -ForegroundColor Red
    exit 1
}

# Get admin token
Write-Host "Getting admin token..." -ForegroundColor Yellow

$tokenBody = @{
    username = "admin"
    password = "admin"
    grant_type = "password"
    client_id = "admin-cli"
}

try {
    $tokenResponse = Invoke-RestMethod -Uri "http://localhost:9090/realms/master/protocol/openid-connect/token" `
        -Method Post `
        -ContentType "application/x-www-form-urlencoded" `
        -Body $tokenBody

    $adminToken = $tokenResponse.access_token
    Write-Host "Admin token obtained successfully" -ForegroundColor Green
} catch {
    Write-Host "Failed to get admin token: $_" -ForegroundColor Red
    exit 1
}

# Create Ezlearning realm
Write-Host "Creating Ezlearning realm..." -ForegroundColor Yellow

$realmData = @{
    realm = "Ezlearning"
    enabled = $true
    displayName = "EZ Learning Platform"
    loginTheme = "ezlearning"
    registrationAllowed = $true
    loginWithEmailAllowed = $true
    duplicateEmailsAllowed = $false
    resetPasswordAllowed = $true
    editUsernameAllowed = $false
    bruteForceProtected = $true
} | ConvertTo-Json

$headers = @{
    "Authorization" = "Bearer $adminToken"
    "Content-Type" = "application/json"
}

try {
    Invoke-RestMethod -Uri "http://localhost:9090/admin/realms" `
        -Method Post `
        -Headers $headers `
        -Body $realmData `
        -ErrorAction SilentlyContinue
    Write-Host "Ezlearning realm created" -ForegroundColor Green
} catch {
    if ($_.Exception.Response.StatusCode -eq 409) {
        Write-Host "Ezlearning realm already exists, updating settings..." -ForegroundColor Yellow
        Invoke-RestMethod -Uri "http://localhost:9090/admin/realms/Ezlearning" `
            -Method Put `
            -Headers $headers `
            -Body $realmData
        Write-Host "Ezlearning realm updated" -ForegroundColor Green
    } else {
        Write-Host "Error creating realm: $_" -ForegroundColor Red
    }
}

# Create frontend client
Write-Host "Creating frontend client..." -ForegroundColor Yellow

$clientData = @{
    clientId = "frontend"
    enabled = $true
    publicClient = $true
    directAccessGrantsEnabled = $true
    standardFlowEnabled = $true
    implicitFlowEnabled = $false
    redirectUris = @(
        "http://localhost:4200/*",
        "http://localhost:4200",
        "http://localhost:4200/backoffice/*",
        "http://localhost:4200/backoffice"
    )
    webOrigins = @(
        "http://localhost:4200",
        "+"
    )
    protocol = "openid-connect"
    attributes = @{
        "pkce.code.challenge.method" = "S256"
    }
} | ConvertTo-Json -Depth 10

try {
    Invoke-RestMethod -Uri "http://localhost:9090/admin/realms/Ezlearning/clients" `
        -Method Post `
        -Headers $headers `
        -Body $clientData `
        -ErrorAction SilentlyContinue
    Write-Host "Frontend client created" -ForegroundColor Green
} catch {
    if ($_.Exception.Response.StatusCode -eq 409) {
        Write-Host "Frontend client already exists" -ForegroundColor Yellow
    } else {
        Write-Host "Error creating client: $_" -ForegroundColor Red
    }
}

# Create realm roles
Write-Host "Creating realm roles..." -ForegroundColor Yellow

$userRoleData = @{
    name = "user"
    description = "Standard user role for Front Office access"
} | ConvertTo-Json

$adminRoleData = @{
    name = "admin"
    description = "Administrator role for Back Office access"
} | ConvertTo-Json

try {
    Invoke-RestMethod -Uri "http://localhost:9090/admin/realms/Ezlearning/roles" `
        -Method Post `
        -Headers $headers `
        -Body $userRoleData `
        -ErrorAction SilentlyContinue
    Write-Host "User role created" -ForegroundColor Green
} catch {
    if ($_.Exception.Response.StatusCode -eq 409) {
        Write-Host "User role already exists" -ForegroundColor Yellow
    }
}

try {
    Invoke-RestMethod -Uri "http://localhost:9090/admin/realms/Ezlearning/roles" `
        -Method Post `
        -Headers $headers `
        -Body $adminRoleData `
        -ErrorAction SilentlyContinue
    Write-Host "Admin role created" -ForegroundColor Green
} catch {
    if ($_.Exception.Response.StatusCode -eq 409) {
        Write-Host "Admin role already exists" -ForegroundColor Yellow
    }
}

# Create test user (Front Office)
Write-Host "Creating test user (Front Office)..." -ForegroundColor Yellow

$userData = @{
    username = "testuser"
    email = "user@ezlearning.com"
    enabled = $true
    emailVerified = $true
    firstName = "Test"
    lastName = "User"
} | ConvertTo-Json

try {
    Invoke-RestMethod -Uri "http://localhost:9090/admin/realms/Ezlearning/users" `
        -Method Post `
        -Headers $headers `
        -Body $userData `
        -ErrorAction SilentlyContinue
    Write-Host "Test user created" -ForegroundColor Green
} catch {
    if ($_.Exception.Response.StatusCode -eq 409) {
        Write-Host "Test user already exists" -ForegroundColor Yellow
    } else {
        Write-Host "Error creating user: $_" -ForegroundColor Red
    }
}

# Get user ID and set password
try {
    $users = Invoke-RestMethod -Uri "http://localhost:9090/admin/realms/Ezlearning/users?username=testuser" `
        -Method Get `
        -Headers $headers

    if ($users.Count -gt 0) {
        $userId = $users[0].id

        # Set password for test user
        Write-Host "Setting password for test user..." -ForegroundColor Yellow

        $passwordData = @{
            type = "password"
            value = "test123"
            temporary = $false
        } | ConvertTo-Json

        Invoke-RestMethod -Uri "http://localhost:9090/admin/realms/Ezlearning/users/$userId/reset-password" `
            -Method Put `
            -Headers $headers `
            -Body $passwordData `
            -ErrorAction SilentlyContinue

        Write-Host "Password set for test user" -ForegroundColor Green

        # Assign user role
        Write-Host "Assigning user role to testuser..." -ForegroundColor Yellow
        
        $userRole = Invoke-RestMethod -Uri "http://localhost:9090/admin/realms/Ezlearning/roles/user" `
            -Method Get `
            -Headers $headers

        $roleAssignment = "[{`"id`":`"$($userRole.id)`",`"name`":`"$($userRole.name)`"}]"

        Invoke-RestMethod -Uri "http://localhost:9090/admin/realms/Ezlearning/users/$userId/role-mappings/realm" `
            -Method Post `
            -Headers $headers `
            -Body $roleAssignment `
            -ContentType "application/json" `
            -ErrorAction SilentlyContinue

        Write-Host "User role assigned to testuser" -ForegroundColor Green
    }
} catch {
    Write-Host "Error configuring test user: $_" -ForegroundColor Red
}

# Create test admin (Back Office)
Write-Host "Creating test admin (Back Office)..." -ForegroundColor Yellow

$adminData = @{
    username = "testadmin"
    email = "admin@ezlearning.com"
    enabled = $true
    emailVerified = $true
    firstName = "Test"
    lastName = "Admin"
} | ConvertTo-Json

try {
    Invoke-RestMethod -Uri "http://localhost:9090/admin/realms/Ezlearning/users" `
        -Method Post `
        -Headers $headers `
        -Body $adminData `
        -ErrorAction SilentlyContinue
    Write-Host "Test admin created" -ForegroundColor Green
} catch {
    if ($_.Exception.Response.StatusCode -eq 409) {
        Write-Host "Test admin already exists" -ForegroundColor Yellow
    } else {
        Write-Host "Error creating admin: $_" -ForegroundColor Red
    }
}

# Get admin ID and set password
try {
    $admins = Invoke-RestMethod -Uri "http://localhost:9090/admin/realms/Ezlearning/users?username=testadmin" `
        -Method Get `
        -Headers $headers

    if ($admins.Count -gt 0) {
        $adminId = $admins[0].id

        # Set password for test admin
        Write-Host "Setting password for test admin..." -ForegroundColor Yellow

        $passwordData = @{
            type = "password"
            value = "admin123"
            temporary = $false
        } | ConvertTo-Json

        Invoke-RestMethod -Uri "http://localhost:9090/admin/realms/Ezlearning/users/$adminId/reset-password" `
            -Method Put `
            -Headers $headers `
            -Body $passwordData `
            -ErrorAction SilentlyContinue

        Write-Host "Password set for test admin" -ForegroundColor Green

        # Assign admin role
        Write-Host "Assigning admin role to testadmin..." -ForegroundColor Yellow
        
        $adminRole = Invoke-RestMethod -Uri "http://localhost:9090/admin/realms/Ezlearning/roles/admin" `
            -Method Get `
            -Headers $headers

        $roleAssignment = "[{`"id`":`"$($adminRole.id)`",`"name`":`"$($adminRole.name)`"}]"

        Invoke-RestMethod -Uri "http://localhost:9090/admin/realms/Ezlearning/users/$adminId/role-mappings/realm" `
            -Method Post `
            -Headers $headers `
            -Body $roleAssignment `
            -ContentType "application/json" `
            -ErrorAction SilentlyContinue

        Write-Host "Admin role assigned to testadmin" -ForegroundColor Green
    }
} catch {
    Write-Host "Error configuring test admin: $_" -ForegroundColor Red
}

Write-Host ""
Write-Host "==========================================" -ForegroundColor Cyan
Write-Host "Keycloak setup completed successfully!" -ForegroundColor Green
Write-Host "==========================================" -ForegroundColor Cyan
Write-Host "Realm: Ezlearning" -ForegroundColor White
Write-Host "Admin Console: http://localhost:9090/admin" -ForegroundColor White
Write-Host "Admin credentials: admin / admin" -ForegroundColor White
Write-Host ""
Write-Host "Front Office User:" -ForegroundColor Cyan
Write-Host "  Username: testuser" -ForegroundColor White
Write-Host "  Password: test123" -ForegroundColor White
Write-Host "  Email: user@ezlearning.com" -ForegroundColor White
Write-Host "  Role: user" -ForegroundColor White
Write-Host "  Access: Front Office (http://localhost:4200)" -ForegroundColor White
Write-Host ""
Write-Host "Back Office Admin:" -ForegroundColor Magenta
Write-Host "  Username: testadmin" -ForegroundColor White
Write-Host "  Password: admin123" -ForegroundColor White
Write-Host "  Email: admin@ezlearning.com" -ForegroundColor White
Write-Host "  Role: admin" -ForegroundColor White
Write-Host "  Access: Back Office (http://localhost:4200/backoffice)" -ForegroundColor White
Write-Host ""
Write-Host "Frontend URL: http://localhost:4200" -ForegroundColor White
Write-Host "==========================================" -ForegroundColor Cyan
