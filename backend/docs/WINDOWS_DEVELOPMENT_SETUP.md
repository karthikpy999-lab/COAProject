# Windows Development Setup (Backend)

## 1. Install/verify tools
- Java 21 (`java -version`)
- Maven 3.9+ (`mvn -version`)
- MySQL 8.x (service running)

## 2. Configure environment variables (PowerShell)
```powershell
$env:DB_USERNAME='root'
$env:DB_PASSWORD='YOUR_LOCAL_PASSWORD'
$env:DB_URL='jdbc:mysql://localhost:3306/railcore_coa?createDatabaseIfNotExist=false&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC'
$env:SERVER_PORT='8080'
$env:APP_CORS_ALLOWED_ORIGINS='http://localhost:5173,http://localhost:3000'
```

## 3. Create DB/schema
```powershell
cd backend
mysql -u root -p < database/01_create_database.sql
mysql -u root -p < database/02_schema.sql
mysql -u root -p < database/03_seed_dev.sql
```

## 4. Run
```powershell
mvn spring-boot:run
```

## 5. Verify
- `GET http://localhost:8080/api/v1/health`
- `GET http://localhost:8080/api/v1/meta/config-options`
