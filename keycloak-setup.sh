#!/bin/bash

# Wait for Keycloak to be ready
echo "Waiting for Keycloak to be ready..."
until curl -sf http://localhost:9090/health/ready > /dev/null 2>&1; do
    echo "Keycloak is not ready yet, waiting..."
    sleep 5
done

echo "Keycloak is ready!"

# Get admin token
echo "Getting admin token..."
ADMIN_TOKEN=$(curl -s -X POST "http://localhost:9090/realms/master/protocol/openid-connect/token" \
  -H "Content-Type: application/x-www-form-urlencoded" \
  -d "username=admin" \
  -d "password=admin" \
  -d "grant_type=password" \
  -d "client_id=admin-cli" | jq -r '.access_token')

if [ -z "$ADMIN_TOKEN" ] || [ "$ADMIN_TOKEN" = "null" ]; then
    echo "Failed to get admin token"
    exit 1
fi

echo "Admin token obtained successfully"

# Create Ezlearning realm
echo "Creating Ezlearning realm..."
curl -s -X POST "http://localhost:9090/admin/realms" \
  -H "Authorization: Bearer $ADMIN_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "realm": "Ezlearning",
    "enabled": true,
    "displayName": "EZ Learning Platform",
    "registrationAllowed": true,
    "loginWithEmailAllowed": true,
    "duplicateEmailsAllowed": false,
    "resetPasswordAllowed": true,
    "editUsernameAllowed": false,
    "bruteForceProtected": true
  }'

echo "Ezlearning realm created"

# Create frontend client
echo "Creating frontend client..."
curl -s -X POST "http://localhost:9090/admin/realms/Ezlearning/clients" \
  -H "Authorization: Bearer $ADMIN_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "clientId": "frontend",
    "enabled": true,
    "publicClient": true,
    "directAccessGrantsEnabled": true,
    "standardFlowEnabled": true,
    "implicitFlowEnabled": false,
    "redirectUris": [
      "http://localhost:4200/*",
      "http://localhost:4200"
    ],
    "webOrigins": [
      "http://localhost:4200"
    ],
    "protocol": "openid-connect",
    "attributes": {
      "pkce.code.challenge.method": "S256"
    }
  }'

echo "Frontend client created"

# Create a test user
echo "Creating test user..."
curl -s -X POST "http://localhost:9090/admin/realms/Ezlearning/users" \
  -H "Authorization: Bearer $ADMIN_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "email": "test@ezlearning.com",
    "enabled": true,
    "emailVerified": true,
    "firstName": "Test",
    "lastName": "User"
  }'

echo "Test user created"

# Get user ID
USER_ID=$(curl -s -X GET "http://localhost:9090/admin/realms/Ezlearning/users?username=testuser" \
  -H "Authorization: Bearer $ADMIN_TOKEN" | jq -r '.[0].id')

# Set password for test user
echo "Setting password for test user..."
curl -s -X PUT "http://localhost:9090/admin/realms/Ezlearning/users/$USER_ID/reset-password" \
  -H "Authorization: Bearer $ADMIN_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "type": "password",
    "value": "test123",
    "temporary": false
  }'

echo "Password set for test user"
echo ""
echo "=========================================="
echo "Keycloak setup completed successfully!"
echo "=========================================="
echo "Realm: Ezlearning"
echo "Admin Console: http://localhost:9090/admin"
echo "Admin credentials: admin / admin"
echo ""
echo "Test User:"
echo "  Username: testuser"
echo "  Password: test123"
echo "  Email: test@ezlearning.com"
echo ""
echo "Frontend URL: http://localhost:4200"
echo "=========================================="
