# Portfolio Service API - Test Examples (CURL)

## Internal / Sync Endpoints (Simulate issuance)

### Synchronize Issued Certificate
```bash
curl -X POST http://localhost:8086/api/internal/portfolio/sync-certificate \
-H "Content-Type: application/json" \
-d '{
  "learnerId": 1001,
  "certificateId": 5001,
  "certificateTitle": "Spring Boot Expert",
  "courseTitle": "Mastering Microservices",
  "issueDate": "2026-04-08",
  "certificateStatus": "VALID",
  "learnerName": "Aymen Selmi"
}'
```

## Admin Endpoints (Management)

### List all portfolios
```bash
curl -X GET http://localhost:8086/api/admin/portfolio
```

### Manual Creation
```bash
curl -X POST http://localhost:8086/api/admin/portfolio/manual-create \
-H "Content-Type: application/json" \
-d '{
  "learnerId": 2002,
  "learnerName": "Admin Test User",
  "certificateId": 9999,
  "certificateTitle": "Test Cert",
  "courseTitle": "Test Course",
  "issueDate": "2026-04-01",
  "certificateStatus": "VALID"
}'
```

## User Endpoints (Front-Office)

### Get Learner Portfolio
```bash
curl -X GET http://localhost:8086/api/portfolio/1001/certificates
```

### Update Visibility
```bash
curl -X PUT "http://localhost:8086/api/portfolio/certificates/1/visibility?learnerId=1001" \
-H "Content-Type: application/json" \
-d '{ "visibility": "PUBLIC" }'
```

### Generate Share Link
```bash
curl -X POST "http://localhost:8086/api/portfolio/certificates/1/share?learnerId=1001"
```

## Public Endpoints (Verification)

### Verify Public Certificate
```bash
curl -X GET http://localhost:8086/api/public/certificates/share/{token}
```
