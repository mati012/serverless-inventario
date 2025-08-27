# Sistema de Inventario Serverless (Simple)

**Objetivo:** Implementar un sistema *simple* con arquitectura Serverless para CRUD de **Productos** y **Bodegas**, sin frontend.  
Incluye:
- 1 Microservicio **BFF** (Spring Boot) que **orquesta** las llamadas a las funciones.
- 2 **Funciones serverless** (Java, Spring Cloud Function): `product-func` y `warehouse-func`.
- **Oracle XE** con script de esquema y datos mínimos.
- **Docker Compose** para ejecutar todo localmente.
- **Diagrama** de arquitectura (Mermaid).

> **Nota:** Se mantiene todo *sencillo*, con las piezas mínimas para cumplir el requerimiento.

## Diagrama (Arquitectura)

```mermaid
flowchart LR
    Client[(Cliente
(curl/Postman))] -->|JSON REST| BFF[Microservicio BFF
(Spring Boot)]
    subgraph Funciones Serverless (Java)
      PF[product-func
(Spring Cloud Function)] -->|JDBC| DB[(Oracle XE)]
      WF[warehouse-func
(Spring Cloud Function)] -->|JDBC| DB[(Oracle XE)]
    end
    BFF -->|HTTP| PF
    BFF -->|HTTP| WF
```

## Endpoints (BFF)

- **Productos**
  - `POST /api/productos` → crea producto (orquesta a `product-func:createProduct`)
  - `GET  /api/productos` → lista productos (orquesta a `product-func:listProducts`)
  - `GET  /api/productos/{id}` → obtiene producto por id (orquesta a `product-func:getProductById`)
  - `PUT  /api/productos/{id}` → actualiza (orquesta a `product-func:updateProduct`)
  - `DELETE /api/productos/{id}` → elimina (orquesta a `product-func:deleteProduct`)

- **Bodegas**
  - `POST /api/bodegas` → crea bodega (orquesta a `warehouse-func:createWarehouse`)
  - `GET  /api/bodegas` → lista bodegas (orquesta a `warehouse-func:listWarehouses`)
  - `GET  /api/bodegas/{id}` → obtiene bodega (orquesta a `warehouse-func:getWarehouseById`)
  - `PUT  /api/bodegas/{id}` → actualiza (orquesta a `warehouse-func:updateWarehouse`)
  - `DELETE /api/bodegas/{id}` → elimina (orquesta a `warehouse-func:deleteWarehouse`)

> Las funciones se exponen como **/function/{nombre}** vía `spring-cloud-starter-function-web`.

## Requisitos

- Java 17, Maven 3.9+
- Docker y Docker Compose

## Cómo ejecutar

1. **Clonar** el repo (o extraer el .zip).
2. **Compilar** los 3 módulos (opcional si se usa `docker compose build`):
   ```bash
   mvn -f bff/pom.xml -q -DskipTests package
   mvn -f functions/product-func/pom.xml -q -DskipTests package
   mvn -f functions/warehouse-func/pom.xml -q -DskipTests package
   ```
3. **Levantar** con Docker:
   ```bash
   docker compose up --build -d
   ```
   Espera ~30-60s a que Oracle quede *ready* (el contenedor aplica el script automáticamente).

4. **Probar** (ejemplos `curl`):
   ```bash
   # Crear bodega
   curl -X POST http://localhost:8080/api/bodegas -H "Content-Type: application/json" -d '{"nombre":"Central","direccion":"Av. Siempre Viva 123"}'

   # Crear producto (asignado a bodega id=1)
   curl -X POST http://localhost:8080/api/productos -H "Content-Type: application/json" -d '{"sku":"SKU-001","nombre":"Lapiz","stock":10,"bodegaId":1}'

   # Listar
   curl http://localhost:8080/api/bodegas
   curl http://localhost:8080/api/productos

   # Obtener por id
   curl http://localhost:8080/api/productos/1

   # Actualizar producto
   curl -X PUT http://localhost:8080/api/productos/1 -H "Content-Type: application/json" -d '{"nombre":"Lapiz HB","stock":15,"bodegaId":1}'

   # Eliminar
   curl -X DELETE http://localhost:8080/api/productos/1
   ```

## Variables y URLs (Docker / Docker Lab)

- El **BFF** expone `:8080`
- Funciones:
  - `product-func` en `:8081`
  - `warehouse-func` en `:8082`
- **Oracle XE** en `:1521` (servicio `oracle`), PDB: `XEPDB1`, usuario `INVENTARIO`.

Si Docker Lab te entrega otras URLs/hostnames, **ajusta**:
- Las variables de entorno `FUNC_PRODUCT_BASE_URL` y `FUNC_WAREHOUSE_BASE_URL` del BFF.
- Las variables de conexión a DB en cada función (`DB_URL`, `DB_USER`, `DB_PASSWORD`).

## Estructura

```
/bff
/functions
  /product-func
  /warehouse-func
/db
  oracle-schema.sql
docker-compose.yml
README.md
```

---

### Notas de implementación
- Funciones en Java con **Spring Cloud Function**, expuestas por HTTP con `spring-cloud-starter-function-web`. Esto permite usarlas localmente con Docker y moverlas a FaaS (AWS Lambda/Knative/Cloud Run) más adelante sin cambios grandes.
- Persistencia **simple** con `JdbcTemplate`. Consultas SQL claras y acotadas.
- Se incluye **script Oracle** que crea el esquema, usuario y tablas. El contenedor Oracle lo ejecuta automáticamente al iniciar.
- Enfocado en **simplicidad** y **cumplir el requerimiento** con lo mínimo.
