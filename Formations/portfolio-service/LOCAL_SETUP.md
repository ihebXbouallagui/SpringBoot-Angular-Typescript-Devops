# Local Setup Notes

## Why `portfolio_db` may not appear

- The database is created only when `portfolio-service` starts successfully.
- `application.properties` uses:
  - `spring.datasource.url=jdbc:mysql://localhost:3306/portfolio_db?createDatabaseIfNotExist=true...`
  - `spring.jpa.hibernate.ddl-auto=update`
- If MySQL user does not have `CREATE DATABASE` permission, automatic DB creation fails.

## Manual fallback SQL (if needed)

```sql
CREATE DATABASE IF NOT EXISTS portfolio_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

Then restart `portfolio-service`.

## Recovery when startup order caused missing sync data

If certifications were created while `portfolio-service` was down, replay sync with:

```bash
curl -X POST "http://localhost:8082/api/certifications/internal/portfolio-resync"
```

Then refresh front-office `/portfolio`.
