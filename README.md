# Product Service (Spring Boot + MongoDB + Resilience4j)

Simple microservice that manages products (CRUD) following SOLID principles.
Includes Resilience4j circuit breaker, retry and bulkhead configuration.

## Run locally

1. Start Mongo:
   ```bash
   docker run -p 27017:27017 -d --name mongo mongo:6
   ```
2. Build and run:
   ```bash
   mvn clean package
   java -jar target/product-service-1.0.0.jar
   ```
3. Endpoints:
   - GET /api/products
   - GET /api/products/{id}
   - POST /api/products
   - PUT /api/products/{id}
   - DELETE /api/products/{id}

## Run with Docker Compose
```bash
docker compose up --build
```

