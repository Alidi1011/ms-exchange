# ms-exchange
Microservicio para gestionar cambio de moneda

# Ejecución con Docker Compose

Configura una contraseña segura para el usuario `sa` de SQL Server. En PowerShell:

```powershell
$env:MSSQL_SA_PASSWORD = "UnaClaveSegura_2026"
docker compose up --build
```

La contraseña debe cumplir los requisitos de complejidad de SQL Server. Compose construye la aplicación, levanta SQL Server 2022, crea la base `exchange` si aún no existe y espera a que la base esté lista antes de iniciar la aplicación. Los datos se conservan en el volumen `sqlserver-data`.

Para detener los servicios, ejecuta `docker compose down`. Para borrar también los datos persistidos, ejecuta `docker compose down --volumes`.

# Ejecución local

Con SQL Server disponible en `localhost:1433` y una base de datos `exchange` creada, ejecuta la aplicación con estas variables:

```powershell
$env:SPRING_DATASOURCE_URL = "jdbc:sqlserver://localhost:1433;databaseName=exchange;encrypt=true;trustServerCertificate=true"
$env:SPRING_DATASOURCE_USERNAME = "sa"
$env:SPRING_DATASOURCE_PASSWORD = "UnaClaveSegura_2026"
.\mvnw.cmd spring-boot:run
```

# OPENAPI

http://localhost:8081/swagger-ui/index.html

http://localhost:8081/v3/api-docs

# API de transacciones

`GET /transaction/{id}` consulta el detalle de una transacción por su identificador. Devuelve `200 OK` con la transacción si existe o `404 Not Found` si no existe. Requiere autenticación JWT.

# Reporte de cobertura con JaCoCo

Genera y ejecuta las pruebas, luego crea el reporte de cobertura:

```powershell
.\mvnw.cmd test
```

Abre el reporte HTML generado en `target/site/jacoco/index.html`.