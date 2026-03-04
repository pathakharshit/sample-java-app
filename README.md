# Keploy Schema Coverage — Sample Java App

A Spring Boot app with **8 endpoints** designed specifically to test Keploy schema coverage.

## Endpoints

### ✅ DETERMINISTIC (will be GREEN — same response every call)
| Method | Path | Description |
|---|---|---|
| GET | `/api/health` | Always `{ status: "UP" }` |
| GET | `/api/products` | Fixed 4-product list |
| GET | `/api/products/{id}` | Fixed product by id (1–4) |
| POST | `/api/products` | Echoes body with stable ID |
| DELETE | `/api/products/{id}` | Deterministic delete response |

### ❌ NON-DETERMINISTIC (will be RED — different response each call)
| Method | Path | Description |
|---|---|---|
| GET | `/api/products/random` | Random product each call |
| GET | `/api/timestamp` | Current time — always different |
| GET | `/api/uuid` | Random UUID each call |

---

## Build & Run

```bash
cd sample-java-app
mvn clean package -DskipTests
java -jar target/sample-app-1.0.0.jar
```

App runs on **http://localhost:8080**  
Swagger UI: **http://localhost:8080/swagger-ui.html**  
OpenAPI spec: **http://localhost:8080/v3/api-docs**

---

## Test with Keploy

### Step 1 — Record test cases
```bash
keploy record -c "java -jar target/sample-app-1.0.0.jar"
```

Then hit the deterministic endpoints:
```bash
curl http://localhost:8080/api/health
curl http://localhost:8080/api/products
curl http://localhost:8080/api/products/1
curl http://localhost:8080/api/products/2
curl -X POST http://localhost:8080/api/products \
  -H "Content-Type: application/json" \
  -d '{"name":"Keyboard","price":79.99,"category":"Electronics"}'
curl -X DELETE http://localhost:8080/api/products/3
```

Also hit the non-deterministic ones (they'll be recorded but fail on replay):
```bash
curl http://localhost:8080/api/products/random
curl http://localhost:8080/api/timestamp
curl http://localhost:8080/api/uuid
```

### Step 2 — Replay (test mode)
```bash
keploy test -c "java -jar target/sample-app-1.0.0.jar" --delay 10
```

### Expected result:
- ✅ `/api/health`, `/api/products`, `/api/products/{id}`, `/api/products` (POST/DELETE) → **PASS** → GREEN in schema coverage
- ❌ `/api/products/random`, `/api/timestamp`, `/api/uuid` → **FAIL** → RED in schema coverage
